package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.Cli;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.CliOptions;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class RetryDiag {

	private RetryDiag(){}

	public static void main( String[] args ){
		int attempts = Integer.parseInt( args[ 0 ] );
		HeroClass hero = HeroClass.valueOf( args[ 1 ].toUpperCase() );
		String seed = args[ 2 ];
		float epsilon = args.length > 3 ? Float.parseFloat( args[ 3 ] ) : 0.02f;
		CliOptions options = CliOptions.parse( Arrays.copyOfRange( args, 4, args.length ));
		Cli.boot( options );
		EnvConfig config = Cli.configFor( options );
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		run( env, hero, seed, attempts, epsilon );
	}

	private static void run( SPDEnv env, HeroClass hero, String seed, int attempts, float epsilon ){
		long start = System.nanoTime();
		env.reset( seed, hero );
		StateSnapshot checkpoint = StateSnapshot.capture( env );
		int checkpointDepth = Dungeon.depth;
		int used = 0;
		int maxDepth = 1;
		while (true){
			DescentBot bot = new DescentBot();
			Random rnd = new Random( 0x9E3779B97F4A7C15L * ( used + 1 ) + seed.hashCode() );
			while (env.running()){
				if (Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.depth > checkpointDepth){
					checkpointDepth = Dungeon.depth;
					checkpoint = StateSnapshot.capture( env );
				}
				int[] secondary = new int[ 1 ];
				Action action = bot.act( env, secondary );
				if (env.mode() == EnvMode.WORLD && Dungeon.hero != null
						&& rnd.nextFloat() < epsilon){
					Action random = Dungeon.hero.visibleEnemies() == 0
							? randomWorld( env, rnd )
							: randomCombat( env, rnd );
					if (random != null){
						action = random;
						secondary[ 0 ] = 0;
					}
				}
				env.step( action, secondary[ 0 ] );
			}
			boolean win = env.endReason() == RewardModel.TerminateReason.VICTORY;
			maxDepth = Math.max( maxDepth, Statistics.deepestFloor );
			if (win){
				System.out.printf( "[OK] retry %s %s won on attempt %d depth=%d in %.1f s%n",
						hero, seed, used + 1, Statistics.deepestFloor, ( System.nanoTime() - start ) / 1e9 );
				return;
			}
			used++;
			if (attempts <= 30 || used % 200 == 0){
				System.out.printf( "  attempt %d depth=%d turns=%d reason=%s hp=%s/%s pos=%s%n",
						used, Statistics.deepestFloor, env.turnsTotal(), env.endReason(),
						Dungeon.hero == null ? "?" : Dungeon.hero.HP,
						Dungeon.hero == null ? "?" : Dungeon.hero.HT,
						Dungeon.hero == null ? "?" : Dungeon.hero.pos );
				System.out.flush();
			}
			if (used >= attempts){
				System.out.printf( "[WARN] retry %s %s failed %d attempts maxDepth=%d in %.1f s%n",
						hero, seed, attempts, maxDepth, ( System.nanoTime() - start ) / 1e9 );
				return;
			}
			checkpoint.restore( env );
		}
	}

	private static Action randomCombat( SPDEnv env, Random rnd ){
		float[] mask = env.actionMask();
		boolean[] hazards = Travel.hazards( Dungeon.level );
		int w = Dungeon.level.width();
		List<Action> choices = new ArrayList<>();
		for (Action a : Action.values()){
			if (!a.directional() || a.index >= mask.length || mask[ a.index ] < 0.5f) continue;
			int cell = Dungeon.hero.pos + a.dy * w + a.dx;
			if (cell < 0 || cell >= Dungeon.level.length()) continue;
			boolean attack = Dungeon.level.findMob( cell ) != null;
			if (!attack && (!Dungeon.level.passable[ cell ] || hazards[ cell ])) continue;
			choices.add( a );
		}
		if (choices.isEmpty()) return null;
		return choices.get( rnd.nextInt( choices.size() ));
	}

	private static Action randomWorld( SPDEnv env, Random rnd ){
		float[] mask = env.actionMask();
		List<Action> choices = new ArrayList<>();
		for (Action a : Action.values()){
			if (a.index >= mask.length || mask[ a.index ] < 0.5f) continue;
			if (a.directional() || a == Action.WAIT || a == Action.SEARCH || a == Action.REST
					|| a == Action.TRAVEL_STAIRS || a == Action.TRAVEL_EXPLORE || a == Action.TRAVEL_ITEM){
				choices.add( a );
			}
		}
		return choices.isEmpty() ? null : choices.get( rnd.nextInt( choices.size() ));
	}
}
