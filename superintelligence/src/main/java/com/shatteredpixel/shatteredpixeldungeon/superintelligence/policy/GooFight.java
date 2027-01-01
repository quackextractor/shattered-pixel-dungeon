package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.watabou.utils.PathFinder;

final class GooFight {

	static Action dryStepAway( float[] mask, Hero hero, Level level, int from ){
		boolean[] walk = Tactics.evasiveWalk( level );
		int here = level.distance( hero.pos, from );
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + d;
			if (cell < 0 || cell >= level.length() || !walk[ cell ] || level.water[ cell ]) continue;
			if (level.distance( cell, from ) > here) return DescentBot.toward( mask, hero.pos, cell );
		}
		PathFinder.buildDistanceMap( hero.pos, walk, 3 );
		int best = -1;
		for (int c = 0; c < level.length(); c++){
			if (level.water[ c ] || PathFinder.distance[ c ] > 3) continue;
			if (best < 0 || PathFinder.distance[ c ] < PathFinder.distance[ best ]) best = c;
		}
		if (best < 0) return null;
		int step = PathFinder.getStep( hero.pos, best, walk );
		return step < 0 ? null : DescentBot.toward( mask, hero.pos, step );
	}

	private static boolean inChargeReach( Level level, int goo, int cell ){
		return level.distance( cell, goo ) <= Tactics.CHARGE_REACH && new Ballistica( goo, cell, Tactics.CHARGE_LINE ).collisionPos == cell
				&& new Ballistica( cell, goo, Tactics.CHARGE_LINE ).collisionPos == goo;
	}

	private static int openness( Level level, boolean[] walk, int cell ){
		int open = 0, width = level.width();
		for (int dy = -2; dy <= 2; dy++){
			for (int dx = -2; dx <= 2; dx++){
				int c = cell + dx + dy * width;
				if (c >= 0 && c < walk.length && walk[ c ]) open++;
			}
		}
		return open;
	}

	static Action toOpenGround( float[] mask, Hero hero, Level level ){
		boolean[] walk = Tactics.evasiveWalk( level );
		int best = -1, bestOpen = openness( level, walk, hero.pos );
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + d;
			if (cell < 0 || cell >= walk.length || !walk[ cell ]) continue;
			int open = openness( level, walk, cell );
			if (open > bestOpen){
				bestOpen = open;
				best = cell;
			}
		}
		return best < 0 ? null : DescentBot.toward( mask, hero.pos, best );
	}

	static int shelter( Hero hero, Level level, Goo goo, int moves ){
		boolean[] walk = Tactics.evasiveWalk( level );
		PathFinder.buildDistanceMap( hero.pos, walk, moves );
		int[] steps = PathFinder.distance.clone();
		int best = -1;
		for (int c = 0; c < level.length(); c++){
			if (c == hero.pos || steps[ c ] > moves || inChargeReach( level, goo.pos, c )) continue;
			if (best < 0 || steps[ c ] < steps[ best ]
					|| (steps[ c ] == steps[ best ] && level.distance( c, goo.pos ) > level.distance( best, goo.pos ))) best = c;
		}
		return best;
	}
}
