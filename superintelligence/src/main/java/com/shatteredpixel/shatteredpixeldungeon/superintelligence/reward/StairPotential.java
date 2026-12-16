package com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;

public final class StairPotential {

	public static final int UNREACHABLE = Integer.MAX_VALUE;

	private Level levelRef;
	private int[] distance = new int[ 0 ];
	private int width;
	private int height;
	private int[] terrain = new int[ 0 ];
	private boolean[] passableSnapshot = new boolean[ 0 ];
	private int[] queue = new int[ 0 ];
	private int[] queueX = new int[ 0 ];
	private int[] queueY = new int[ 0 ];
	private int[] neighbourOffsets = new int[ 8 ];
	private int fieldExit = -1;
	private int builds;

	private static final int[] DX = { -1, 1, 0, 0, -1, 1, -1, 1 };
	private static final int[] DY = { 0, 0, -1, 1, -1, -1, 1, 1 };

	public void reset(){
		levelRef = null;
		distance = new int[ 0 ];
		terrain = new int[ 0 ];
		passableSnapshot = new boolean[ 0 ];
	}

	public int distanceFrom( int from ){
		Level level = Dungeon.level;
		if (level == null || from < 0 || from >= level.length()) return UNREACHABLE;

		int exit = exitCell( level );
		if (exit < 0) return UNREACHABLE;

		ensureField( level, exit );

		if (from >= distance.length) return UNREACHABLE;
		int d = distance[ from ];
		return d < 0 ? UNREACHABLE : d;
	}

	public float potential( int from ){
		int d = distanceFrom( from );
		return d == UNREACHABLE ? 0f : -d;
	}

	public float shaping( float gamma, int from, int to ){
		Level level = Dungeon.level;
		if (level == null) return 0f;
		int exit = exitCell( level );
		if (exit < 0) return 0f;
		ensureField( level, exit );
		return gamma * potentialAt( to ) - potentialAt( from );
	}

	private float potentialAt( int cell ){
		if (cell < 0 || cell >= distance.length) return 0f;
		int d = distance[ cell ];
		return d < 0 ? 0f : -d;
	}

	public static int exitCell( Level level ){
		LevelTransition exit = level.getTransition( LevelTransition.Type.REGULAR_EXIT );
		return exit != null && exit.type == LevelTransition.Type.REGULAR_EXIT ? exit.cell() : -1;
	}

	public int builds(){
		return builds;
	}

	private void ensureField( Level level, int exit ){
		int len = level.length();
		if (levelRef == level
				&& fieldExit == exit
				&& width == level.width()
				&& height == level.height()
				&& distance.length == len
				&& terrain.length == len
				&& java.util.Arrays.equals( level.map, terrain )){
			return;
		}
		if (levelRef == level
				&& fieldExit == exit
				&& width == level.width()
				&& height == level.height()
				&& distance.length == len
				&& terrain.length == len
				&& passableSnapshot.length == len
				&& java.util.Arrays.equals( level.passable, passableSnapshot )){
			boolean chasmChanged = false;
			int[] map = level.map;
			for (int i = 0; i < len; i++){
				if ((terrain[ i ] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM)
						!= (map[ i ] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM)){
					chasmChanged = true;
					break;
				}
			}
			if (!chasmChanged){
				System.arraycopy( map, 0, terrain, 0, len );
				return;
			}
		}

		builds++;
		levelRef = level;
		if (terrain.length != len) terrain = new int[ len ];
		System.arraycopy( level.map, 0, terrain, 0, len );
		if (passableSnapshot.length != len) passableSnapshot = new boolean[ len ];
		System.arraycopy( level.passable, 0, passableSnapshot, 0, len );
		fieldExit = exit;
		width = level.width();
		height = level.height();
		if (distance.length != len) distance = new int[ len ];
		java.util.Arrays.fill( distance, -1 );
		if (queue.length != len){
			queue = new int[ len ];
			queueX = new int[ len ];
			queueY = new int[ len ];
		}
		for (int i = 0; i < 8; i++) neighbourOffsets[ i ] = DX[ i ] + DY[ i ] * width;
		int head = 0;
		int tail = 0;

		if (exit < 0 || exit >= len || !level.passable[ exit ]){
			if (exit < 0 || exit >= len) return;
		}

		distance[ exit ] = 0;
		queue[ tail ] = exit;
		queueX[ tail ] = exit % width;
		queueY[ tail ] = exit / width;
		tail++;

		while (head < tail){
			int cell = queue[ head ];
			int cx = queueX[ head ];
			int cy = queueY[ head ];
			head++;
			int next = distance[ cell ] + 1;
			for (int i = 0; i < 8; i++){
				int nx = cx + DX[ i ];
				int ny = cy + DY[ i ];
				if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;
				int neighbour = cell + neighbourOffsets[ i ];
				if (distance[ neighbour ] >= 0) continue;
				if (!level.passable[ neighbour ]) continue;
				if (level.map[ neighbour ] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM) continue;
				distance[ neighbour ] = next;
				queue[ tail ] = neighbour;
				queueX[ tail ] = nx;
				queueY[ tail ] = ny;
				tail++;
			}
		}
	}
}