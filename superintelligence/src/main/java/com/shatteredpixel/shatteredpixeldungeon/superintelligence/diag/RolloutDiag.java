package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.Cli;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.CliOptions;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.RolloutSearch;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

import java.util.HashMap;
import java.util.Map;

public final class RolloutDiag {

	private RolloutDiag(){}

	public static void main( String[] args ){
		int episodes = Integer.parseInt( args[ 0 ] );
		HeroClass hero = HeroClass.valueOf( args[ 1 ].toUpperCase() );
		String prefix = args[ 2 ];
		int horizon = args.length > 3 ? Integer.parseInt( args[ 3 ] ) : 6;
		CliOptions options = CliOptions.parse( java.util.Arrays.copyOfRange( args, 4, args.length ));
		Cli.boot( options );
		EnvConfig config = Cli.configFor( options );
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		int[] secondary = new int[ 1 ];
		long start = System.nanoTime();
		int wins = 0;
		double depthSum = 0;
		Map<String, Integer> deaths = new HashMap<>();
		for (int e = 0; e < episodes; e++){
			String seed = prefix + e;
			env.reset( seed, hero );
			DescentBot bot = new DescentBot();
			while (env.running()){
				Action action = bot.act( env, secondary );
				Action searched = RolloutSearch.choose( env, action, secondary, horizon );
				if (searched != null){
					action = searched;
					secondary[ 0 ] = 0;
				}
				env.step( action, secondary[ 0 ] );
			}
			int depth = Statistics.deepestFloor;
			depthSum += depth;
			boolean win = env.endReason() == RewardModel.TerminateReason.VICTORY;
			if (win) wins++;
			String mob = "none";
			if (!win && Dungeon.hero != null && Dungeon.level != null){
				Mob nearest = null;
				int best = Integer.MAX_VALUE;
				for (Mob m : Dungeon.level.mobs){
					if (!m.isAlive()) continue;
					int d = Dungeon.level.distance( Dungeon.hero.pos, m.pos );
					if (d < best){ best = d; nearest = m; }
				}
				if (nearest != null) mob = nearest.getClass().getSimpleName();
				deaths.merge( mob, 1, Integer::sum );
			}
			System.out.printf( "  %s %s depth=%d turns=%d reason=%s%n",
					hero, seed, depth, env.turnsTotal(), env.endReason() );
			System.out.flush();
		}
		System.out.printf( "[OK] rollout %s: win %d/%d depth %.3f in %.1f s deaths=%s%n",
				hero, wins, episodes, depthSum / episodes, ( System.nanoTime() - start ) / 1e9, deaths );
	}
}
