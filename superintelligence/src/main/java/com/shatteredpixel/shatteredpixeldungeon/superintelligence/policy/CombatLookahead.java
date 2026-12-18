package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge;
import com.watabou.utils.PathFinder;

import java.util.HashMap;
import java.util.HashSet;

final class CombatLookahead {

	private static final double DEATH = -1e12;
	private static final double VICTORY = 1e12;

	private CombatLookahead(){}

	static boolean applicable(){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return false;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!mob.isAlive() || Tactics.leftAlone( mob ) || Tactics.invulnerable( mob )) continue;
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300
					&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300) mob).isSupercharged()) continue;
			if (Dungeon.level.adjacent( mob.pos, hero.pos )) return true;
		}
		return false;
	}

	static Action choose( SPDEnv env, float[] mask ){
		Hero hero = Dungeon.hero;
		int baseHp = hero.HP;
		int baseHt = hero.HT;
		float[] allowed = mask.clone();
		HashMap<Integer, Mobs.Info> base = snapshotMobs();
		StateSnapshot state = StateSnapshot.capture( env );
		Action best = null;
		double bestScore = Double.NEGATIVE_INFINITY;
		try {
			for (Action action : Action.values()){
				if (!candidate( action, allowed )) continue;
				state.restore( env );
				env.step( action, 0 );
				double score = value( env, base, baseHp, baseHt );
				if (action == Action.WAIT || action == Action.SEARCH) score -= 0.5;
				if (score > bestScore){
					bestScore = score;
					best = action;
				}
			}
		} finally {
			state.restore( env );
		}
		return best;
	}

	private static boolean candidate( Action action, float[] mask ){
		if (action.directional()) return action.index < mask.length && mask[ action.index ] > 0.5f;
		return action == Action.WAIT || action == Action.SEARCH || action == Action.REST;
	}

	private static final class Mobs {
		static final class Info {
			final int hp;
			final int ht;
			final boolean hostile;

			Info( int hp, int ht, boolean hostile ){
				this.hp = hp;
				this.ht = ht;
				this.hostile = hostile;
			}
		}
	}

	private static HashMap<Integer, Mobs.Info> snapshotMobs(){
		HashMap<Integer, Mobs.Info> map = new HashMap<>();
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive()) continue;
			boolean hostile = !Tactics.leftAlone( mob ) && !Tactics.invulnerable( mob );
			map.put( mob.id(), new Mobs.Info( mob.HP, Math.max( 1, mob.HT ), hostile ));
		}
		return map;
	}

	private static double value( SPDEnv env, HashMap<Integer, Mobs.Info> base, int baseHp, int baseHt ){
		if (env.endReason() == com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel.TerminateReason.VICTORY
				|| Statistics.amuletObtained || Statistics.ascended) return VICTORY;
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || !env.running()
				|| env.endReason() == com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel.TerminateReason.DEATH) return DEATH;
		double score = 1200.0 * hero.HP / Math.max( 1, hero.HT );
		if (hero.buff( Burning.class ) != null && !Dungeon.level.water[ hero.pos ]) score -= 300;
		if (Travel.harmful( Dungeon.level, hero.pos )) score -= 400;
		if (WindowBridge.open() || env.mode() != com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode.WORLD) score -= 5000;

		HashSet<Integer> seen = new HashSet<>();
		int nearest = Integer.MAX_VALUE;
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive()) continue;
			seen.add( mob.id());
			Mobs.Info info = base.get( mob.id());
			if (info != null){
				int dealt = Math.max( 0, info.hp - mob.HP );
				if (dealt > 0) score += 450.0 * dealt / Math.max( 1, info.ht );
				if (info.hostile){
					int distance = Dungeon.level.distance( hero.pos, mob.pos );
					if (distance < nearest) nearest = distance;
					if (distance == 1) score -= 110;
					else if (distance == 2) score -= 28;
					else if (distance == 3) score -= 6;
				}
			} else if (!Tactics.leftAlone( mob )){
				score -= 350.0 * mob.HP / Math.max( 1, mob.HT );
				int distance = Dungeon.level.distance( hero.pos, mob.pos );
				if (distance < nearest) nearest = distance;
				if (distance <= 2) score -= 80;
			}
		}
		for (java.util.Map.Entry<Integer, Mobs.Info> entry : base.entrySet()){
			Mobs.Info info = entry.getValue();
			if (!info.hostile || seen.contains( entry.getKey())) continue;
			score += 900;
			if (info.ht > 100) score += 1200;
		}
		if (nearest != Integer.MAX_VALUE) score -= 4.0 * Math.min( nearest, 8 );
		return score;
	}
}
