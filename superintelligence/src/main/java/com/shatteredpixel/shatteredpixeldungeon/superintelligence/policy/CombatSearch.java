package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

public final class CombatSearch {

	private CombatSearch(){}

	public static boolean relevant(){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return false;
		Level level = Dungeon.level;
		int count = hero.visibleEnemies();
		int adjacent = 0;
		int close = 0;
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			boolean skip = !mob.isAlive() || mob.state != mob.HUNTING || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob );
			if (skip) continue;
			int distance = level.distance( hero.pos, mob.pos );
			if (distance <= 1) adjacent++;
			if (distance <= 3) close++;
		}
		return adjacent >= 1 || close >= 2 || (hero.HP * 2 <= hero.HT && close >= 1);
	}

	public static Action choose( SPDEnv env, float[] mask ){
		if (env.mode() != EnvMode.WORLD || !relevant()) return null;
		StateSnapshot base = StateSnapshot.capture( env );
		int baseDepth = env.depth();
		Action best = null;
		double bestScore = Double.NEGATIVE_INFINITY;
		try{
			Action[] candidates = new Action[ 10 ];
			int size = 0;
			for (Action action : Action.values()){
				if (action.directional() && action.index < mask.length && mask[ action.index ] > 0.5f
						&& safeDirection( Dungeon.level, action )){
					candidates[ size++ ] = action;
				}
			}
			if (Action.WAIT.index < mask.length && mask[ Action.WAIT.index ] > 0.5f) candidates[ size++ ] = Action.WAIT;
			if (Action.SEARCH.index < mask.length && mask[ Action.SEARCH.index ] > 0.5f) candidates[ size++ ] = Action.SEARCH;
			for (int i = 0; i < size; i++){
				Action action = candidates[ i ];
				base.restore( env );
				double reward = 0;
				try{
					reward = env.step( action, 0 );
				} catch (RuntimeException e){
					base.restore( env );
					continue;
				}
				if (env.depth() != baseDepth){
					base.restore( env );
					continue;
				}
				double score = value( env, baseDepth, reward );
				if (score > bestScore){
					bestScore = score;
					best = action;
				}
			}
		} finally {
			base.restore( env );
		}
		return best;
	}

	private static double value( SPDEnv env, int baseDepth, double reward ){
		if (!env.running()){
			return env.endReason() == RewardModel.TerminateReason.VICTORY ? 1e9 : -1e9 - env.turnsTotal() * 0.001;
		}
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return -1e9;
		Level level = Dungeon.level;
		double score = hero.HP * 6.0;
		double threat = 0;
		int adjacent = 0;
		for (Mob mob : level.mobs){
			if (!mob.isAlive() || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			int distance = level.distance( hero.pos, mob.pos );
			boolean hunting = mob.state == mob.HUNTING;
			double weight = distance <= 1 ? 4.0 : distance <= 2 ? 2.2 : distance <= 3 ? 1.3 : distance <= 5 ? 0.5 : 0.0;
			if (!hunting && distance <= 1) weight *= 0.15;
			if (!hunting && distance > 1) weight = 0.0;
			if (distance <= 1 && hunting) adjacent++;
			threat += mob.HP * weight;
		}
		score -= threat * 1.15;
		int open = 0;
		for (int d : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int n = hero.pos + d;
			if (n >= 0 && n < level.length() && level.passable[ n ]) open++;
		}
		if (adjacent > 0) score -= open * 1.2;
		if (hero.rooted && adjacent > 0) score -= 12;
		if (Travel.harmful( level, hero.pos )) score -= 12;
		if (hero.buff( Burning.class ) != null) score -= 10;
		if (hero.buff( Poison.class ) != null) score -= 4;
		for (Mob mob : level.mobs){
			if (mob.isAlive() && mob.pos == hero.pos) score -= 100;
		}
		return score + reward * 0.01;
	}

	private static boolean safeDirection( Level level, Action action ){
		int cell = Dungeon.hero.pos + action.dx + action.dy * level.width();
		if (cell < 0 || cell >= level.length() || !level.insideMap( cell )) return false;
		Char ch = Actor.findChar( cell );
		if (ch instanceof Mob) return true;
		return level.passable[ cell ] && !level.avoid[ cell ] && !Travel.trapBlocks( level, cell );
	}
}


