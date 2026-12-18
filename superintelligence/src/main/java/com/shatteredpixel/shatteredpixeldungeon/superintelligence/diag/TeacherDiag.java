package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.Cli;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.CliOptions;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TeacherDiag {

	private TeacherDiag(){}

	public static void main( String[] args ){
		int episodes = Integer.parseInt( args[ 0 ] );
		String heroArg = args.length > 1 ? args[ 1 ].toUpperCase() : "CLERIC";
		String prefix = args.length > 2 ? args[ 2 ] : "EVAL-";
		CliOptions options = CliOptions.parse( java.util.Arrays.copyOfRange( args, 3, args.length ));
		Cli.boot( options );
		EnvConfig config = Cli.configFor( options );
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		if (heroArg.equals( "ALL" )){
			for (HeroClass hc : HeroClass.values()) run( episodes, hc, prefix, env );
			return;
		}
		run( episodes, HeroClass.valueOf( heroArg ), prefix, env );
	}

	private static void run( int episodes, HeroClass hero, String prefix, SPDEnv env ){
		int[] secondary = new int[ 1 ];
		long start = System.nanoTime();
		int wins = 0;
		double depthSum = 0;
		Map<String, Integer> deathMobs = new HashMap<>();
		for (int e = 0; e < episodes; e++){
			String seed = prefix + e;
			env.reset( seed, hero );
			DescentBot bot = new DescentBot();
			while (env.running()) env.step( bot.act( env, secondary ), secondary[ 0 ] );
			int depth = Statistics.deepestFloor;
			depthSum += depth;
			boolean win = env.endReason() == RewardModel.TerminateReason.VICTORY;
			if (win) wins++;
			Hero h = Dungeon.hero;
			List<String> bag = new ArrayList<>();
			if (h != null){
				bag.add( "w=" + item( h.belongings.weapon() ) + " a=" + item( h.belongings.armor() ) );
				for (Item it : h.belongings.backpack.items){
					bag.add( item( it ));
				}
			}
			List<String> flee = new ArrayList<>();
			if (Dungeon.level != null){
				for (Mob m : Dungeon.level.mobs){
					if (m.isAlive()) flee.add( m.getClass().getSimpleName() + "@" + m.HP + "/" + m.HT );
				}
			}
			if (!win){
				Mob nearest = null;
				if (h != null && Dungeon.level != null && Dungeon.level.mobs != null){
					int best = Integer.MAX_VALUE;
					for (Mob m : Dungeon.level.mobs){
						if (!m.isAlive()) continue;
						int d = Dungeon.level.distance( h.pos, m.pos );
						if (d < best){ best = d; nearest = m; }
					}
				}
				String mob = nearest == null ? "none" : nearest.getClass().getSimpleName();
				deathMobs.merge( mob, 1, Integer::sum );
			}
			System.out.printf( "  %s %s depth=%d turns=%d reason=%s hp=%s/%s str=%s lvl=%s xp=%s g=%s bag=%s mobs=%s%n",
					hero, seed, depth, env.turnsTotal(), env.endReason(),
					h == null ? "?" : h.HP, h == null ? "?" : h.HT,
					h == null ? "?" : h.STR(), h == null ? "?" : h.lvl, h == null ? "?" : h.exp,
					Dungeon.gold, String.join( ",", bag ), String.join( ",", flee ));
			System.out.flush();
		}
		System.out.printf( "[OK] diag %s: win %d/%d depth %.3f in %.1f s deaths=%s%n",
				hero, wins, episodes, depthSum / episodes, ( System.nanoTime() - start ) / 1e9, deathMobs );
	}

	private static String item( Item it ){
		if (it == null) return "none";
		String s = it.getClass().getSimpleName();
		if (it.level() != 0) s += "+" + it.level();
		if (it instanceof PotionOfHealing || it instanceof ScrollOfUpgrade) s = "!" + s;
		return s;
	}
}
