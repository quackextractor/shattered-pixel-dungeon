package com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl;

import java.util.Random;


public class Policy {


	public static final int HEAD_ACTION = 0;
	public static final int HEAD_SLOT   = 1;
	public static final int HEAD_TARGET = 2;

	private Policy() {}


	public static int sample( float[] logits, float[] mask, Random rng ){
		float max = Float.NEGATIVE_INFINITY;
		boolean any = false;

		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f ){
				any = true;
				if (logits[ i ] > max ) max = logits[ i ];
			}
		}
		if (!any) return 0;

		double total = 0;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f ) total += Math.exp( logits[ i ] - max );
		}

		double target = rng.nextDouble() * total;
		double cumulative = 0;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] <= 0.5f ) continue;
			cumulative += Math.exp( logits[ i ] - max );
			if (cumulative >= target ) return i;
		}

		for (int i = logits.length - 1; i >= 0; i--){
			if (mask[ i ] > 0.5f ) return i;
		}
		return 0;
	}


	public static int sample( float[] logits, float[] mask, Random rng, float temperature ){
		if (temperature == 1f) return sample( logits, mask, rng );
		float[] scaled = new float[ logits.length ];
		float scale = temperature > 0f ? 1f / temperature : 1e6f;
		for (int i = 0; i < logits.length; i++) scaled[ i ] = logits[ i ] * scale;
		return sample( scaled, mask, rng );
	}


	public static int sample( float[] logits, float[] mask, Random rng, float temperature, float[] logProbabilityOut ){
		if (temperature != 1f){
			float[] scaled = new float[ logits.length ];
			float scale = temperature > 0f ? 1f / temperature : 1e6f;
			for (int i = 0; i < logits.length; i++) scaled[ i ] = logits[ i ] * scale;
			logits = scaled;
		}
		float max = Float.NEGATIVE_INFINITY;
		boolean any = false;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f){
				any = true;
				if (logits[ i ] > max ) max = logits[ i ];
			}
		}
		if (!any){
			logProbabilityOut[ 0 ] = (float) Math.log( 1e-8f );
			return 0;
		}
		double total = 0;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f) total += Math.exp( logits[ i ] - max );
		}
		double target = rng.nextDouble() * total;
		double cumulative = 0;
		int chosen = -1;
		double chosenExp = 0;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] <= 0.5f) continue;
			double e = Math.exp( logits[ i ] - max );
			cumulative += e;
			if (chosen < 0 && cumulative >= target ){
				chosen = i;
				chosenExp = e;
			}
		}
		if (chosen < 0){
			for (int i = logits.length - 1; i >= 0; i--){
				if (mask[ i ] > 0.5f){
					chosen = i;
					chosenExp = Math.exp( logits[ chosen ] - max );
					break;
				}
			}
		}
		float probability = (float) (chosenExp / total);
		logProbabilityOut[ 0 ] = (float) Math.log( Math.max( probability, 1e-8f ) );
		return chosen;
	}


	public static float logProbability( float[] logits, float[] mask, int chosen, float temperature ){
		float scale = temperature == 1f ? 1f : (temperature > 0f ? 1f / temperature : 1e6f);
		float max = Float.NEGATIVE_INFINITY;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f){
				float v = temperature == 1f ? logits[ i ] : logits[ i ] * scale;
				if (v > max) max = v;
			}
		}
		double total = 0;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f){
				float v = temperature == 1f ? logits[ i ] : logits[ i ] * scale;
				total += Math.exp( v - max );
			}
		}
		float v = temperature == 1f ? logits[ chosen ] : logits[ chosen ] * scale;
		float probability = total > 0 ? (float) (Math.exp( v - max ) / total) : 0f;
		return (float) Math.log( Math.max( probability, 1e-8f ) );
	}


	public static void probabilities( float[] logits, float[] mask, float[] out ){
		float max = Float.NEGATIVE_INFINITY;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f && logits[ i ] > max ) max = logits[ i ];
		}

		double total = 0;
		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f ) total += Math.exp( logits[ i ] - max );
		}

		java.util.Arrays.fill( out, 0f );
		if (total <= 0) return;

		for (int i = 0; i < logits.length; i++){
			if (mask[ i ] > 0.5f ){
				out[ i ] = (float) (Math.exp( logits[ i ] - max ) / total );
			}
		}
	}


	public static float entropy( float[] probs ){
		double h = 0;
		for (float p : probs){
			if (p > 1e-12f) h -= p * Math.log( p );
		}
		return (float) h;
	}


	public static boolean accumulatePolicyGradient( float[] probabilities, float[] mask,
			int chosenIndex, float oldLogProbability, float advantage,
			float epsilon, float entropyCoeff, float[] outGradient ){

		float newProbability = Math.max( probabilities[ chosenIndex ], 1e-8f );
		float ratio = (float) Math.exp( (float) Math.log( newProbability ) - oldLogProbability );

		float low = 1f - epsilon;
		float high = 1f + epsilon;
		boolean clipBinding = ratio < low || ratio > high;
		boolean gradientStopped = (advantage > 0f && ratio > high) || (advantage < 0f && ratio < low);

		float dLogProbability = gradientStopped ? 0f : advantage * ratio;

		for (int i = 0; i < probabilities.length; i++){
			if (mask[ i ] <= 0.5f ) continue;
			float oneHot = i == chosenIndex ? 1f : 0f;
			outGradient[ i ] -= dLogProbability * (oneHot - probabilities[ i ]);
		}

		if (entropyCoeff != 0f){
			float h = entropy( probabilities );
			for (int i = 0; i < probabilities.length; i++){
				if (mask[ i ] <= 0.5f ) continue;
				float p = probabilities[ i ];
				if (p <= 1e-8f) continue;

				outGradient[ i ] -= entropyCoeff * ( -p * ( (float) Math.log( p ) + h ) );
			}
		}

		return clipBinding;
	}


	public static void accumulateImitationGradient( float[] probabilities, float[] mask, int teacher, float weight,
			float[] outGradient ){
		if (weight <= 0f || teacher < 0 || teacher >= mask.length || mask[ teacher ] <= 0.5f) return;
		for (int k = 0; k < probabilities.length; k++){
			if (mask[ k ] > 0.5f) outGradient[ k ] += weight * (probabilities[ k ] - (k == teacher ? 1f : 0f));
		}
	}

	public static float logProbability( float[] probabilities, int index ){
		return (float) Math.log( Math.max( probabilities[ index ], 1e-8f ) );
	}


	public static float valueGradient( float predicted, float target, float maxResidual ){
		float delta = predicted - target;
		if (maxResidual > 0f) return Math.max( -maxResidual, Math.min( maxResidual, delta ));
		return delta;
	}


	public static float valueLoss( float predicted, float target, boolean huber ){
		float delta = predicted - target;
		if (!huber) return 0.5f * delta * delta;

		float magnitude = Math.abs( delta );
		return magnitude <= 1f ? 0.5f * delta * delta : magnitude - 0.5f;
	}


	public static void computeEpisodeAdvantages( float[] rewards, float[] values, float[] terminal,
			int count, float finalValue, float gamma, float lambda,
			float[] advantages, float[] returns ){

		float lastGae = 0f;
		for (int i = count - 1; i >= 0; i--){
			float nextValue = (i == count - 1) ? finalValue : values[ i + 1 ];
			float nonTerminal = terminal[ i ] != 0f ? 0f : 1f;
			float delta = rewards[ i ] + gamma * nextValue * nonTerminal - values[ i ];
			lastGae = delta + gamma * lambda * nonTerminal * lastGae;
			advantages[ i ] = lastGae;
			returns[ i ] = lastGae + values[ i ];
		}
	}
}
