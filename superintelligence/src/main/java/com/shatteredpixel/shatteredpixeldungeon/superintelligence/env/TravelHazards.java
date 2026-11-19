package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PoolRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.watabou.utils.PathFinder;

import java.util.ArrayDeque;
import java.util.Set;

final class TravelHazards {

	private static final Set< Class< ? > > ROOMS = Set.of( PoolRoom.class, SentryRoom.class, ToxicGasRoom.class );

	private static Level piranhaLevel;
	private static boolean[] piranhaWater;

	private TravelHazards(){}

	static boolean[] cells( Level level ){
		if (Travel.rules < 1) return new boolean[ level.length() ];
		boolean[] out = piranhaLevel == level ? piranhaWater.clone() : new boolean[ level.length() ];
		floodPiranhaWater( level, out );
		if (level instanceof RegularLevel){
			for (Room room : ((RegularLevel) level).rooms()){
				if (ROOMS.contains( room.getClass() ) && seenInside( level, room )) mark( level, room, out );
			}
		}
		return out;
	}

	static void remember( Level level ){
		if (piranhaLevel != level){
			piranhaLevel = level;
			piranhaWater = new boolean[ level.length() ];
		}
		floodPiranhaWater( level, piranhaWater );
	}

	private static boolean seenInside( Level level, Room room ){
		for (int y = room.top + 1; y < room.bottom; y++){
			for (int x = room.left + 1; x < room.right; x++) if (Travel.known( level, x + y * level.width() )) return true;
		}
		return false;
	}

	private static void mark( Level level, Room room, boolean[] out ){
		for (int y = room.top; y <= room.bottom; y++){
			for (int x = room.left; x <= room.right; x++) out[ x + y * level.width() ] = true;
		}
	}

	private static void floodPiranhaWater( Level level, boolean[] out ){
		for (Mob mob : level.mobs){
			if (!(mob instanceof Piranha) || !level.heroFOV[ mob.pos ] || out[ mob.pos ]) continue;
			ArrayDeque< Integer > open = new ArrayDeque<>();
			open.add( mob.pos );
			out[ mob.pos ] = true;
			while (!open.isEmpty()){
				int cell = open.poll();
				for (int d : PathFinder.NEIGHBOURS8){
					int n = cell + d;
					if (n < 0 || n >= out.length || out[ n ]) continue;
					if (!level.water[ n ]){
						if (Travel.rules >= 2) out[ n ] = true;
						continue;
					}
					out[ n ] = true;
					open.add( n );
				}
			}
		}
	}
}
