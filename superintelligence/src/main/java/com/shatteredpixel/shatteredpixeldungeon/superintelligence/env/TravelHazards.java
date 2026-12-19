package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel.PylonEnergy;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PoolRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.watabou.utils.PathFinder;

import java.util.Arrays;
import java.util.Set;

final class TravelHazards {

	private static final Set< Class< ? > > ROOMS = Set.of( PoolRoom.class, SentryRoom.class, ToxicGasRoom.class );

	private static Level piranhaLevel;
	private static boolean[] piranhaWater;
	private static int[] floodQueue = new int[ 0 ];

	private TravelHazards(){}

	static boolean[] cells( Level level ){
		if (Travel.rules < 1) return new boolean[ level.length() ];
		boolean[] out = new boolean[ level.length() ];
		fill( level, out );
		return out;
	}

	static void fill( Level level, boolean[] out ){
		Arrays.fill( out, false );
		if (Travel.rules < 1) return;
		if (piranhaLevel == level && piranhaWater != null && piranhaWater.length == out.length){
			System.arraycopy( piranhaWater, 0, out, 0, out.length );
		}
		floodPiranhaWater( level, out );
		for (com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob blob : level.blobs.values()){
			if (!(blob instanceof PylonEnergy) || blob.volume <= 0) continue;
			for (int c = 0; c < out.length; c++){
				if (level.water[ c ] || blob.cur[ c ] > 0) out[ c ] = true;
			}
		}
		if (level instanceof RegularLevel){
			for (Room room : ((RegularLevel) level).rooms()){
				if (ROOMS.contains( room.getClass() ) && seenInside( level, room )) mark( level, room, out );
			}
		}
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
		if (floodQueue.length < out.length) floodQueue = new int[ out.length ];
		for (Mob mob : level.mobs){
			if (!(mob instanceof Piranha) || !mob.isAlive() || out[ mob.pos ]) continue;
			int head = 0, tail = 0;
			floodQueue[ tail++ ] = mob.pos;
			out[ mob.pos ] = true;
			while (head < tail){
				int cell = floodQueue[ head++ ];
				for (int d : PathFinder.NEIGHBOURS8){
					int n = cell + d;
					if (n < 0 || n >= out.length || out[ n ]) continue;
					if (!level.water[ n ]){
						if (Travel.rules >= 2) out[ n ] = true;
						continue;
					}
					out[ n ] = true;
					floodQueue[ tail++ ] = n;
				}
			}
		}
	}
}
