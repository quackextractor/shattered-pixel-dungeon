package com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.ActionMapper;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.HeroEncoder;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.InventoryEncoder;

import com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.Replay;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class EpisodeCollector {


	public static final int TAIL_STEPS = 20;


	public int tailSteps = TAIL_STEPS;


	public EpisodeCollector tailSteps( int steps ){
		this.tailSteps = steps;
		return this;
	}

	public int chunkLength(){
		return chunkLength;
	}


	public static final int DEFAULT_MAX_SAMPLED = 2048;

	private final EnvConfig config;
	private final PolicyNetwork network;
	private final Random rng;
	private final Random samplingRng;

	private final float gamma;
	private final float lambda;
	private final float sampleRate;
	private final int maxSampled;
	private final int chunkLength;

	private final int gridSize;
	private final int inventorySize;
	private final int heroSize;


	public interface Listener {

		void onEpisodeStart( String seedText, String heroClass );


		void onDecision( EnvMode mode, Action action, int secondary );


		default void onStep( int heroPosition, float reward ){}

		default void onStep( int heroPosition, float reward, boolean accepted ){
			onStep( heroPosition, reward );
		}
	}

	private Listener listener;

	private float valueMean = 0f;
	private float valueStd = 1f;


	public void valueScale( float mean, float std ){
		this.valueMean = mean;
		this.valueStd = std;
	}

	private float baseline(){
		return valueMean + valueStd * network.value();
	}


	private com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.WorldSnapshot trace;


	private String tracePath;

	private int tracedEpisodes;

	private final EpisodeRecord record = new EpisodeRecord();


	private int episodes;


	private int[] tailStepRing = new int[ TAIL_STEPS ];
	private Transition[] tailTransitions = new Transition[ TAIL_STEPS ];
	private int tailHead, tailSize;

	private final float[] actionProbs;
	private final float[] slotProbs;
	private final float[] targetProbs;

	public static final int DEFAULT_CHUNK_LENGTH = 16;

	private final ContiguousChunkSampler sampler = new ContiguousChunkSampler();

	private com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot teacher;

	public void teacher( com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot teacher ){
		this.teacher = teacher;
	}

	private static final int ITEM_FOLLOW_STEPS = 3;

	public static boolean teacherPicksNext( Action chosen, Action primitive ){
		return chosen == Action.ITEM || (chosen == Action.TACTIC && primitive == Action.TALENT);
	}

	private int followingItem;

	private float temperature = 1f;

	private final float[] logProbabilityHolder = new float[ 1 ];

	private long labelled, agreed;

	private long[][] confusion;

	public void confusion( long[][] counts ){
		confusion = counts;
	}

	public void temperature( float temperature ){
		this.temperature = temperature;
	}

	public double teacherAgreement(){
		return labelled == 0 ? 0 : (double) agreed / labelled;
	}

	public EpisodeCollector( EnvConfig config, PolicyNetwork network, Random rng, Random samplingRng,
			float gamma, float lambda, float sampleRate ){
		this( config, network, rng, samplingRng, gamma, lambda, sampleRate, DEFAULT_MAX_SAMPLED );
	}

	public EpisodeCollector( EnvConfig config, PolicyNetwork network, Random rng, Random samplingRng,
			float gamma, float lambda, float sampleRate, int maxSampled ){
		this( config, network, rng, samplingRng, gamma, lambda, sampleRate, maxSampled,
				DEFAULT_CHUNK_LENGTH );
	}

	public EpisodeCollector( EnvConfig config, PolicyNetwork network, Random rng, Random samplingRng,
			float gamma, float lambda, float sampleRate, int maxSampled, int chunkLength ){

		this.config = config;
		this.network = network;
		this.rng = rng;
		this.samplingRng = samplingRng;
		this.gamma = gamma;
		this.lambda = lambda;
		this.sampleRate = sampleRate;
		this.maxSampled = maxSampled;
		this.chunkLength = Math.max( 1, chunkLength );

		this.gridSize = config.spatialChannels() * config.gridWidth * config.gridHeight;
		this.inventorySize = config.maxSlots * InventoryEncoder.FEATURES_PER_SLOT;
		this.heroSize = HeroEncoder.FEATURES;

		this.actionProbs = new float[ Action.size() ];
		this.slotProbs = new float[ config.maxSlots ];
		this.targetProbs = new float[ ActionMapper.TARGET_COUNT ];
	}


	public EpisodeRecord run( SPDEnv env, String seed, HeroClass heroClass, long policySeed ){
		rng.setSeed( policySeed );
		samplingRng.setSeed( ~policySeed );
		return run( env, seed, heroClass );
	}

	public EpisodeRecord run( SPDEnv env, String seed, HeroClass heroClass ){
		record.release();
		clearTail();
		sampler.reset();

		env.reset( seed, heroClass );
		network.resetState();
		if (teacher != null) teacher.reset();
		followingItem = 0;
		record.episode( ++episodes );

		if (listener != null){
			listener.onEpisodeStart( env.seedText(), heroClass.name() );
		}

		while (env.running()){
			int liveHead = headFor( env );
			int taught = -1;
			if (teacher != null){
				taught = teacher.label( env, liveHead );
				teacher.offerMacros( env.actionMask() );
			}
			Transition snapshot = snapshot( env );
			snapshot.teacherIndex = taught;
			forward( env );

			int actionIndex = Policy.sample( network.actionLogits(), env.actionMask(), rng, temperature, logProbabilityHolder );
			float actionLogProbability = logProbabilityHolder[ 0 ];
			int slotIndex = Policy.sample( network.slotLogits(), env.slotMask(), rng, temperature, logProbabilityHolder );
			float slotLogProbability = logProbabilityHolder[ 0 ];
			int targetIndex = Policy.sample( network.targetLogits(), env.targetMask(), rng, temperature, logProbabilityHolder );
			float targetLogProbability = logProbabilityHolder[ 0 ];
			if (followingItem > 0 && taught >= 0){
				if (liveHead == Policy.HEAD_SLOT){
					slotIndex = taught;
					slotLogProbability = Policy.logProbability( network.slotLogits(), env.slotMask(), taught, temperature );
				} else if (liveHead == Policy.HEAD_TARGET){
					targetIndex = taught;
					targetLogProbability = Policy.logProbability( network.targetLogits(), env.targetMask(), taught, temperature );
				}
			}

			int chosen;
			float logProbability;
			switch (liveHead) {
				case Policy.HEAD_SLOT:
					chosen = slotIndex;
					logProbability = slotLogProbability;
					break;
				case Policy.HEAD_TARGET:
					chosen = targetIndex;
					logProbability = targetLogProbability;
					break;
				default:
					chosen = actionIndex;
					logProbability = actionLogProbability;
					break;
			}
			if (snapshot.teacherIndex >= 0){
				labelled++;
				if (snapshot.teacherIndex == chosen) agreed++;
				if (confusion != null && liveHead == Policy.HEAD_ACTION) confusion[ snapshot.teacherIndex ][ chosen ]++;
			}

			int stepIndex = record.stepCount();

			if (wantsByDraw( stepIndex )) record.retain( stepIndex, snapshot );

			addTail( stepIndex, snapshot );
			while (tailSize > tailSteps ){
				Transition dropped = tailTransitions[ tailHead ];
				tailTransitions[ tailHead ] = null;
				tailHead = (tailHead + 1) % tailTransitions.length;
				tailSize--;
				if (!record.isRetained( dropped )) dropped.release();
			}

		if (liveHead != Policy.HEAD_ACTION){
			actionIndex = subModeAction( env, liveHead == Policy.HEAD_TARGET ? targetIndex : slotIndex ).index;
		}
		Action chosenAction = Action.fromIndex( actionIndex );
		Action action = chosenAction.kind == Action.Kind.MACRO ? teacher.primitive( chosenAction ) : chosenAction;
		followingItem = teacherPicksNext( chosenAction, action ) ? ITEM_FOLLOW_STEPS
				: liveHead == Policy.HEAD_ACTION ? 0 : Math.max( 0, followingItem - 1 );
		int secondary = liveHead == Policy.HEAD_TARGET ? targetIndex : action == Action.INTERACT ? 0 : slotIndex;

		EnvMode mode = env.mode();

		if ( listener != null ) listener.onDecision( mode, action, secondary );
		if (teacher != null) teacher.executed( env, action, secondary );

		float reward = (float) env.step( action, secondary );

		if (trace != null) trace.sample( "step", record.stepCount() );

			int heroPosition = env.heroPosition();

			if (listener != null) listener.onStep( heroPosition, reward, env.lastStepActed() );

			record.add( reward, baseline(), !env.running(), liveHead, actionIndex, secondary,
					logProbability );

			if (!env.running()){
				forward( env );
				record.finalValue( baseline() );
			}
		}

		for (int i = 0; i < tailSize; i++){
			int at = (tailHead + i) % tailTransitions.length;
			Transition held = tailTransitions[ at ];
			if (!record.isRetained( held )) record.retain( tailStepRing[ at ], held );
		}
		clearTail();

		record.computeAdvantages( gamma, lambda );
		network.resetState();

		flushTrace( env.seedText() );

		return record;
	}


	public List< Transition > demonstrate( SPDEnv env, Replay replay, HeroClass heroClass, int episodeId ){
		List< Transition > out = new ArrayList<>();
		env.reset( replay.seedText, heroClass );
		network.resetState();
		for (int i = 0; i < replay.steps.size() && env.running(); i++){
			Replay.Step step = replay.steps.get( i );
			Action action = Action.valueOf( step.action );
			Transition t = snapshot( env );
			forward( env );
			t.liveHead = headFor( env );
			t.actionIndex = action.index;
			t.slotIndex = step.slot;
			t.teacherIndex = t.liveHead == Policy.HEAD_ACTION ? action.index
					: t.liveHead == Policy.HEAD_SLOT && env.slotMask()[ step.slot ] < 0.5f ? -1 : step.slot;
			t.demonstration = true;
			t.episodeId = episodeId;
			t.stepIndex = i;
			out.add( t );
			env.step( action, step.slot );
		}
		network.resetState();
		return out;
	}


	private void forward( SPDEnv env ){
		if (network.packedOnly()){
			network.forwardPacked( env.gridPacked(), null, null, 0, env.inventory(), env.heroFeatures() );
		} else {
			network.forwardPacked( env.gridPacked(), env.grid(), env.gridTouched(), env.gridTouchedCount(),
					env.inventory(), env.heroFeatures() );
		}
	}

	private boolean wantsByDraw( int stepIndex ){
		return sampler.shouldSample( stepIndex, 0, tailSteps, sampleRate, chunkLength,
				record.sampledCount(), maxSampled, samplingRng );
	}


	private Transition snapshot( SPDEnv env ){
		Transition t = take();
		t.copyPacked( env.gridPacked() );
		System.arraycopy( env.inventory(), 0, t.inventory, 0, inventorySize );
		System.arraycopy( env.heroFeatures(), 0, t.hero, 0, heroSize );
		System.arraycopy( env.actionMask(), 0, t.actionMask, 0, t.actionMask.length );
		System.arraycopy( env.slotMask(), 0, t.slotMask, 0, t.slotMask.length );
		System.arraycopy( env.targetMask(), 0, t.targetMask, 0, t.targetMask.length );
		network.saveState( t.recurrentState );
		return t;
	}


	private void addTail( int step, Transition transition ){
		if (tailSize == tailTransitions.length){
			int capacity = tailTransitions.length * 2;
			int[] steps = new int[ capacity ];
			Transition[] transitions = new Transition[ capacity ];
			for (int i = 0; i < tailSize; i++){
				int old = (tailHead + i) % tailTransitions.length;
				steps[ i ] = tailStepRing[ old ];
				transitions[ i ] = tailTransitions[ old ];
			}
			tailStepRing = steps;
			tailTransitions = transitions;
			tailHead = 0;
		}
		int at = (tailHead + tailSize) % tailTransitions.length;
		tailStepRing[ at ] = step;
		tailTransitions[ at ] = transition;
		tailSize++;
	}

	private void clearTail(){
		for (int i = 0; i < tailSize; i++){
			tailTransitions[ (tailHead + i) % tailTransitions.length ] = null;
		}
		tailHead = 0;
		tailSize = 0;
	}

	private Transition take(){
		return Transition.take( gridSize, inventorySize, heroSize,
				Action.size(), config.maxSlots, ActionMapper.TARGET_COUNT, network.stateSize() );
	}

	private float[] probabilitiesFor( int head ){
		switch (head) {
			case Policy.HEAD_SLOT:   return slotProbs;
			case Policy.HEAD_TARGET: return targetProbs;
			default:                return actionProbs;
		}
	}

	public static Action subModeAction( SPDEnv env, int chosen ){
		float[] mask = env.actionMask();
		if (env.mode() != EnvMode.TARGETING && chosen == ActionMapper.cancelSlot( env.slotMask().length )) return Action.CANCEL;
		switch (env.mode()) {
			case TARGETING:
				return ActionMapper.aimAction( chosen );
			case SLOT:
				Action verb = env.slotVerb();
				return mask[ verb.index ] > 0.5f ? verb : Action.CANCEL;
			case INVENTORY:
				return mask[ Action.USE.index ] > 0.5f ? Action.USE : Action.CANCEL;
			case TALENT:
			case ALCHEMY:
			case MENU:
				return mask[ Action.MENU_SELECT.index ] > 0.5f ? Action.MENU_SELECT : Action.CANCEL;
			default:
				return null;
		}
	}

	private static boolean anyOffered( float[] mask ){
		for (float m : mask) if (m > 0.5f) return true;
		return false;
	}

	public static int headFor( SPDEnv env ){
		switch (env.mode()) {
			case SLOT:
			case INVENTORY:
			case TALENT: return Policy.HEAD_SLOT;
			case ALCHEMY:
			case MENU: return anyOffered( env.slotMask() ) ? Policy.HEAD_SLOT : Policy.HEAD_ACTION;
			case TARGETING: return Policy.HEAD_TARGET;
			default:        return Policy.HEAD_ACTION;
		}
	}


	public void listener( Listener listener ){
		this.listener = listener;
	}


	public void trace( String path ){
		tracePath = (path == null || path.trim().isEmpty()) ? null : path;
		if (tracePath == null) trace = null;

		else trace = new com.shatteredpixel.shatteredpixeldungeon.superintelligence.replay.WorldSnapshot()
				.cells( false );
	}


	private void flushTrace( String seed ){
		if (trace == null || tracePath == null) return;
		try {

			trace.writeTo( java.nio.file.Paths.get(
					tracePath + "-" + (++tracedEpisodes) + "-" + seed + ".txt" ));
		} catch (java.io.IOException e){
			System.err.println( "[WARN] could not write the world trace to " + tracePath + ": "
					+ e.getMessage() );
		}
		trace = null;
	}
}
