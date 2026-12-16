package com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.GridChannel;
import java.util.ArrayDeque;
public class Transition {
	public byte[] grid;
	public int gridCells;
	private static final boolean[] FRACTIONAL = GridChannel.fractionalPlanes();
	private static float[] zeros = new float[ 0 ];
	private static volatile Layout cachedLayout;
	private static final class Layout {
		final int cells, area, bits;
		final byte[] planeOf;
		final int[] planeStart, levelAt;
		Layout( int cells ){
			this.cells = cells;
			this.area = planeArea( cells );
			this.bits = bitBytes( cells );
			this.planeOf = new byte[ cells ];
			this.planeStart = new int[ FRACTIONAL.length ];
			this.levelAt = new int[ FRACTIONAL.length ];
			int at = bits;
			for (int plane = 0; plane < FRACTIONAL.length; plane++){
				planeStart[ plane ] = plane * area;
				levelAt[ plane ] = FRACTIONAL[ plane ] ? at : -1;
				if (FRACTIONAL[ plane ]) at += area;
				int start = plane * area;
				int end = Math.min( cells, start + area );
				for (int i = start; i < end; i++) planeOf[ i ] = (byte) plane;
			}
		}
	}
	private static Layout layout( int cells ){
		Layout l = cachedLayout;
		if (l != null && l.cells == cells) return l;
		synchronized (Transition.class){
			l = cachedLayout;
			if (l == null || l.cells != cells){
				l = new Layout( cells );
				cachedLayout = l;
			}
			return l;
		}
	}
	private byte[] dirtyGrid;
	private int[] dirty = new int[ 0 ];
	private int dirtyCount;

	private void beginPack(){
		if (dirtyGrid != grid){
			dirtyGrid = grid;
			dirtyCount = 0;
			java.util.Arrays.fill( grid, (byte) 0 );
			return;
		}
		for (int k = 0; k < dirtyCount; k++) grid[ dirty[ k ] ] = 0;
		dirtyCount = 0;
	}

	private void noteDirty( int index ){
		if (dirtyCount == dirty.length){
			dirty = java.util.Arrays.copyOf( dirty, Math.max( 64, dirty.length * 2 ) );
		}
		dirty[ dirtyCount++ ] = index;
	}
	public void copyPacked( byte[] src ){
		int n = Math.min( src.length, grid.length );
		System.arraycopy( src, 0, grid, 0, n );
		if (n < grid.length) java.util.Arrays.fill( grid, n, grid.length, (byte) 0 );
		dirtyGrid = null;
		dirtyCount = 0;
	}
	public void packGrid( float[] src ){
		Layout l = layout( gridCells );
		beginPack();
		int n = Math.min( src.length, gridCells );
		for (int plane = 0; plane < FRACTIONAL.length; plane++){
			int start = l.planeStart[ plane ];
			int end = Math.min( n, start + l.area );
			if (FRACTIONAL[ plane ]){
				int out = l.levelAt[ plane ] - start;
				for (int i = start; i < end; i++){
					byte v = (byte) GridChannel.level( src[ i ] );
					if (v != 0){
						int at = out + i;
						if (grid[ at ] == 0) noteDirty( at );
						grid[ at ] = v;
					}
				}
				continue;
			}
			if (zeros.length < end - start) zeros = new float[ end - start ];
			for (int i = start; i < end; i++){
				int skip = java.util.Arrays.mismatch( src, i, end, zeros, 0, end - i );
				if (skip < 0) break;
				i += skip;
				if (src[ i ] <= 0.5f ) continue;
				int at = i >>> 3;
				if (grid[ at ] == 0) noteDirty( at );
				grid[ at ] |= (byte) (1 << ( i & 7 ));
			}
		}
	}
	public void packGrid( float[] src, int[] touched, int count ){
		Layout l = layout( gridCells );
		beginPack();
		int n = Math.min( src.length, gridCells );
		byte[] planeOf = l.planeOf;
		int[] planeStart = l.planeStart;
		int[] levelAt = l.levelAt;
		for (int k = 0; k < count; k++){
			int i = touched[ k ];
			if (i >= n) continue;
			int plane = planeOf[ i ] & 0xFF;
			int level = levelAt[ plane ];
			if (level >= 0){
				byte v = (byte) GridChannel.level( src[ i ] );
				if (v != 0){
					int at = level + i - planeStart[ plane ];
					if (grid[ at ] == 0) noteDirty( at );
					grid[ at ] = v;
				}
			} else if (src[ i ] > 0.5f){
				int at = i >>> 3;
				if (grid[ at ] == 0) noteDirty( at );
				grid[ at ] |= (byte) (1 << ( i & 7 ));
			}
		}
	}

	public void unpackGrid( float[] dst ){
		int n = Math.min( dst.length, gridCells );
		int area = planeArea( gridCells );
		int levels = bitBytes( gridCells );
		for (int plane = 0; plane < FRACTIONAL.length; plane++){
			int start = plane * area;
			int end = Math.min( n, start + area );
			if (FRACTIONAL[ plane ]){
				for (int i = start; i < end; i++){
					dst[ i ] = ( grid[ levels + i - start ] & 0xFF ) / (float) GridChannel.LEVELS;
				}
				levels += area;
				continue;
			}
			for (int i = start; i < end; i++){
				dst[ i ] = ( ( grid[ i >>> 3 ] >>> ( i & 7 ) ) & 1 ) != 0 ? 1f : 0f;
			}
		}
	}
	public static int packedGridBytes( int cells ){
		int fractional = 0;
		for (boolean f : FRACTIONAL) if (f) fractional++;
		return bitBytes( cells ) + fractional * planeArea( cells );
	}
	private static int bitBytes( int cells ){
		return ( cells + 7 ) >>> 3;
	}
	private static int planeArea( int cells ){
		if (cells % FRACTIONAL.length != 0){
			throw new IllegalArgumentException( cells + " grid cells do not split into "
					+ FRACTIONAL.length + " spatial planes" );
		}
		return cells / FRACTIONAL.length;
	}
	public float[] inventory;
	public float[] hero;
	public float[] actionMask;
	public float[] slotMask;
	public float[] targetMask;
	public float[] recurrentState;
	public int liveHead;
	public int episodeId = -1;
	public int stepIndex = -1;
	public int actionIndex;
	public int slotIndex;
	public int teacherIndex = -1;
	public boolean demonstration;
	public float oldLogProbability;
	public float value;
	public float reward;
	public boolean terminal;
	public float nextValue;
	public float returnValue;
	public float advantage;
	private static final ArrayDeque<Transition> POOL = new ArrayDeque<>();
	private static final int MAX_POOLED = 8192;
	private boolean pooled = false;
	boolean retained;
	public static Transition take( int gridSize, int inventorySize, int heroSize,
			int actionCount, int slotCount, int targetCount, int recurrentStateSize ){
		Transition t = POOL.poll();
		if (t == null) t = new Transition();
		t.gridCells = gridSize;
		int gridBytes = packedGridBytes( gridSize );
		if (t.grid == null || t.grid.length != gridBytes){
			t.grid = new byte[ gridBytes ];
			t.dirtyGrid = t.grid;
			t.dirtyCount = 0;
			t.dirty = new int[ 0 ];
		}
		t.inventory = fit( t.inventory, inventorySize );
		t.hero    = fit( t.hero,    heroSize );
		t.actionMask = fit( t.actionMask, actionCount );
		t.slotMask   = fit( t.slotMask,   slotCount );
		t.targetMask = fit( t.targetMask, targetCount );
		t.recurrentState = recurrentStateSize > 0
				? fit( t.recurrentState, recurrentStateSize )
				: null;
		t.oldLogProbability = 0;
		t.value = 0;
		t.reward = 0;
		t.nextValue = 0;
		t.returnValue = 0;
		t.advantage = 0;
		t.terminal = false;
		t.liveHead = Policy.HEAD_ACTION;
		t.episodeId = -1;
		t.stepIndex = -1;
		t.actionIndex = 0;
		t.slotIndex = 0;
		t.teacherIndex = -1;
		t.demonstration = false;
		t.pooled = false;
		t.retained = false;
		return t;
	}
	public static Transition take( int gridSize, int inventorySize, int heroSize,
			int actionCount, int slotCount, int targetCount ){
		return take( gridSize, inventorySize, heroSize, actionCount, slotCount, targetCount, 0 );
	}
	private static float[] fit( float[] existing, int len ){
		return (existing != null && existing.length == len) ? existing : new float[ len ];
	}
	private static byte[] fit( byte[] existing, int len ){
		return (existing != null && existing.length == len) ? existing : new byte[ len ];
	}
	public void release(){
		if (pooled) return;
		pooled = true;
		if (POOL.size() < MAX_POOLED) POOL.addLast( this );
	}
}
