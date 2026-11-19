package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TenguDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.watabou.utils.PathFinder;

final class TenguArena {

	private static final int PAUSE_EXIT_ROW = 8;

	private TenguArena(){}

	static Action leavePause( float[] mask ){
		Level level = Dungeon.level;
		if (!(level instanceof PrisonBossLevel) || ((PrisonBossLevel) level).state() != PrisonBossLevel.State.FIGHT_PAUSE || Dungeon.hero.rooted) return null;
		boolean[] walk = new boolean[ level.length() ];
		for (int c = 0; c < walk.length; c++) walk[ c ] = level.passable[ c ] && !level.avoid[ c ];
		for (Mob mob : level.mobs) walk[ mob.pos ] = false;
		int hero = Dungeon.hero.pos;
		PathFinder.buildDistanceMap( hero, walk );
		int best = -1;
		for (int c = 0; c < walk.length; c++){
			if (c / level.width() > PAUSE_EXIT_ROW || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (best < 0 || PathFinder.distance[ c ] < PathFinder.distance[ best ]) best = c;
		}
		return best < 0 || best == hero ? null : DescentBot.toward( mask, hero, PathFinder.getStep( hero, best, walk ));
	}

	static void closeDartTraps( Level level, boolean[] walk ){
		for (Trap trap : level.traps.valueList()) if (trap instanceof TenguDartTrap && trap.active) walk[ trap.pos ] = false;
	}
}
