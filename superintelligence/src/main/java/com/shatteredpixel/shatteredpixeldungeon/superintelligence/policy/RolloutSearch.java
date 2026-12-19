package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

public final class RolloutSearch {

	private RolloutSearch(){}

	public static Action choose( SPDEnv env, Action teacherAction, int[] teacherSecondary, int horizon ){
		if (env.mode() != EnvMode.WORLD || !CombatSearch.relevant()) return null;
		if (teacherAction.kind != Action.Kind.WORLD && teacherAction.kind != Action.Kind.TIME) return null;
		if (teacherSecondary[ 0 ] != 0) return null;
		StateSnapshot base = StateSnapshot.capture( env );
		int baseDepth = env.depth();
		double baseThreat = threat( Dungeon.level, Dungeon.hero );
		Action best = null;
		double bestScore = Double.NEGATIVE_INFINITY;
		Action[] candidates = candidates( env, teacherAction );
		try{
			for (Action candidate : candidates){
				base.restore( env );
				try{
					env.step( candidate, 0 );
				} catch (RuntimeException e){
					base.restore( env );
					continue;
				}
				double score = rollout( env, baseDepth, baseThreat, horizon );
				if (score > bestScore){
					bestScore = score;
					best = candidate;
				}
			}
		} finally {
			base.restore( env );
		}
		return best;
	}

	private static double rollout( SPDEnv env, int baseDepth, double baseThreat, int horizon ){
		DescentBot bot = new DescentBot();
		int steps = 0;
		int[] secondary = new int[ 1 ];
		while (env.running() && steps < horizon){
			if (!Dungeon.hero.isAlive()) break;
			Action action = bot.act( env, secondary );
			try{
				env.step( action, secondary[ 0 ] );
			} catch (RuntimeException e){
				break;
			}
			steps++;
		}
		if (!env.running()){
			if (env.endReason() == RewardModel.TerminateReason.VICTORY) return 1e12;
			return -1e9 + steps * 1000.0 + env.depth() * 100000.0;
		}
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return -1e9 + steps * 1000.0 + env.depth() * 100000.0;
		double score = env.depth() * 100000.0 + hero.HP * 8.0;
		score += (baseThreat - threat( Dungeon.level, hero )) * 1.5;
		score += steps * 0.01;
		return score;
	}

	private static double threat( Level level, Hero hero ){
		double threat = 0;
		for (Mob mob : level.mobs){
			if (!mob.isAlive() || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			int distance = level.distance( hero.pos, mob.pos );
			double weight = distance <= 1 ? 5.0 : distance <= 2 ? 3.0 : distance <= 3 ? 1.8 : distance <= 5 ? 0.7 : 0.2;
			if (mob.state != mob.HUNTING && distance > 1) weight *= 0.2;
			threat += mob.HP * weight;
		}
		return threat;
	}

	private static Action[] candidates( SPDEnv env, Action teacherAction ){
		float[] mask = env.actionMask();
		Action[] list = new Action[ 12 ];
		int n = 0;
		list[ n++ ] = teacherAction;
		for (Action action : Action.values()){
			if (action == teacherAction || !action.directional()) continue;
			if (action.index >= mask.length || mask[ action.index ] < 0.5f) continue;
			if (!safeDirection( Dungeon.level, action )) continue;
			list[ n++ ] = action;
		}
		if (Action.WAIT.index < mask.length && mask[ Action.WAIT.index ] > 0.5f && teacherAction != Action.WAIT){
			list[ n++ ] = Action.WAIT;
		}
		Action[] result = new Action[ n ];
		System.arraycopy( list, 0, result, 0, n );
		return result;
	}

	private static boolean safeDirection( Level level, Action action ){
		int cell = Dungeon.hero.pos + action.dx + action.dy * level.width();
		if (cell < 0 || cell >= level.length() || !level.insideMap( cell )) return false;
		Char ch = Actor.findChar( cell );
		if (ch instanceof Mob) return true;
		return level.passable[ cell ] && !level.avoid[ cell ] && !Travel.harmful( level, cell )
				&& !Travel.trapBlocks( level, cell );
	}
}
