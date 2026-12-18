package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;

public final class SearchBench {

	private SearchBench(){}

	public static void main( String[] args ){
		HeadlessServices.install( Scratch.dir( "searchbench" ));
		HeadlessServices.disableSaving( true );
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( "EVAL-0", HeroClass.DUELIST );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		while (env.running() && (env.turnsTotal() < 80 || env.mode() != EnvMode.WORLD)){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
		}
		StateSnapshot base = StateSnapshot.capture( env );
		for (int i = 0; i < 20; i++){
			base.restore( env );
			state( env );
		}
		long t0 = System.nanoTime();
		int n = 100;
		for (int i = 0; i < n; i++){
			StateSnapshot s = StateSnapshot.capture( env );
			s.restore( env );
		}
		long cap = System.nanoTime() - t0;
		System.out.printf( "capture+restore %.2f ms%n", cap / 1e6 / n );
		Action[] moves = { Action.MOVE_N, Action.MOVE_S, Action.MOVE_E, Action.MOVE_W, Action.WAIT };
		t0 = System.nanoTime();
		for (int i = 0; i < 40; i++){
			for (Action a : moves){
				base.restore( env );
				if (env.actionMask()[ a.index ] > 0.5f) env.step( a, 0 );
			}
		}
		long sim = System.nanoTime() - t0;
		System.out.printf( "simulate per candidate %.2f ms%n", sim / 1e6 / (40 * moves.length) );
	}

	private static void state( SPDEnv env ){
		if (env.depth() < 0) System.out.println( "ended" );
	}
}
