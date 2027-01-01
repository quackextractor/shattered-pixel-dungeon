package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.List;

final class Positioning {

	private static final int PIRANHA_ESCAPE = 8;

	private Positioning(){}

	static Action leavePiranha( float[] mask, Hero hero, Level level ){
		List< Mob > piranhas = piranhas( level );
		if (piranhas.isEmpty()) return null;
		boolean beside = false;
		for (Mob mob : piranhas) if (level.adjacent( mob.pos, hero.pos )) beside = true;
		if (!beside) return null;
		if (!level.water[ hero.pos ]){
			boolean[] walk = Tactics.evasiveWalk( level );
			for (int d : PathFinder.NEIGHBOURS8){
				int cell = hero.pos + d;
				if (cell < 0 || cell >= level.length() || !walk[ cell ] || level.water[ cell ]) continue;
				boolean safe = true;
				for (Mob mob : piranhas) if (level.adjacent( mob.pos, cell )) safe = false;
				if (safe) return DescentBot.toward( mask, hero.pos, cell );
			}
			return null;
		}
		boolean[] walk = Tactics.evasiveWalk( level );
		PathFinder.buildDistanceMap( hero.pos, walk, PIRANHA_ESCAPE );
		int best = -1;
		int bestDistance = Integer.MAX_VALUE;
		int bestPiranha = -1;
		for (int c = 0; c < level.length(); c++){
			if (c == hero.pos || level.water[ c ] || !walk[ c ] || PathFinder.distance[ c ] > PIRANHA_ESCAPE) continue;
			int danger = piranhaDistance( level, c, piranhas );
			if (danger <= 2) continue;
			if (best < 0 || PathFinder.distance[ c ] < bestDistance
					|| (PathFinder.distance[ c ] == bestDistance && danger > bestPiranha)){
				best = c;
				bestDistance = PathFinder.distance[ c ];
				bestPiranha = danger;
			}
		}
		if (best < 0){
			for (int c = 0; c < level.length(); c++){
				if (c == hero.pos || level.water[ c ] || !walk[ c ] || PathFinder.distance[ c ] > PIRANHA_ESCAPE) continue;
				int danger = piranhaDistance( level, c, piranhas );
				if (best < 0 || danger > bestPiranha
						|| (danger == bestPiranha && PathFinder.distance[ c ] < bestDistance)){
					best = c;
					bestPiranha = danger;
					bestDistance = PathFinder.distance[ c ];
				}
			}
		}
		if (best < 0) return null;
		int step = PathFinder.getStep( hero.pos, best, walk );
		return step < 0 ? null : DescentBot.toward( mask, hero.pos, step );
	}

	private static List< Mob > piranhas( Level level ){
		List< Mob > found = new ArrayList<>();
		for (Mob mob : level.mobs) if (mob instanceof Piranha && mob.isAlive()) found.add( mob );
		return found;
	}

	private static int piranhaDistance( Level level, int cell, List< Mob > piranhas ){
		int best = Integer.MAX_VALUE;
		for (Mob mob : piranhas) best = Math.min( best, level.distance( mob.pos, cell ) );
		return best;
	}
}
