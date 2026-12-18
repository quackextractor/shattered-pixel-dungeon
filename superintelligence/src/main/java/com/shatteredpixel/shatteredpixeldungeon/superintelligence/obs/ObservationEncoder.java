package com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import java.util.Arrays;
import java.util.List;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.badlogic.gdx.utils.IntMap;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.ActionMapper;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.watabou.utils.PathFinder;


public class ObservationEncoder {


	private static final int MARGIN = 2;

	private final EnvConfig config;


	private final float[] grid;

	private final int gridWidth;
	private final int gridHeight;


	private final float[] inventory;


	private final float[] heroFeatures;

	private final int spanX;
	private final int spanY;
	private final float stepX;
	private final float stepY;
	private final int[] columnOffset, rowOffset;

	private final ActionMapper mapper;

	public ObservationEncoder( EnvConfig config, ActionMapper mapper ){
		this.config = config;
		this.mapper = mapper;
		this.gridWidth = config.gridWidth;
		this.gridHeight = config.gridHeight;
		this.grid = new float[GridChannel.spatialCount() * gridWidth * gridHeight];
		this.touched = new int[ grid.length ];
		this.inventory = new float[config.maxSlots * InventoryEncoder.FEATURES_PER_SLOT];
		this.heroFeatures = new float[HeroEncoder.FEATURES];
		this.spanX = gridWidth + MARGIN * 2;
		this.spanY = gridHeight + MARGIN * 2;
		this.stepX = (float) spanX / gridWidth;
		this.stepY = (float) spanY / gridHeight;
		this.columnOffset = new int[ gridWidth ];
		this.rowOffset = new int[ gridHeight ];
		for (int gx = 0; gx < gridWidth; gx++) columnOffset[ gx ] = Math.round( gx * stepX );
		for (int gy = 0; gy < gridHeight; gy++) rowOffset[ gy ] = Math.round( gy * stepY );
		this.PLANE_AREA = gridWidth * gridHeight;
		this.planeByteBase = new int[ GridChannel.spatialCount() ];
		for (int i = 0; i < planeByteBase.length; i++) planeByteBase[ i ] = i * (PLANE_AREA >>> 3);
		this.planeBase = new int[ GridChannel.count() ];
		this.fractionalBase = new int[ GridChannel.count() ];
		int fractionalPlanes = 0;
		for (GridChannel c : GridChannel.values()){
			int plane = PLANE_INDEX[ c.ordinal() ];
			planeBase[ c.ordinal() ] = plane < 0 ? -1 : plane * PLANE_AREA;
			if (plane >= 0 && c.fractional) fractionalPlanes++;
		}
		this.packed = new byte[ ((grid.length + 7) >>> 3) + fractionalPlanes * PLANE_AREA ];
		int nextFractional = (grid.length + 7) >>> 3;
		for (GridChannel c : GridChannel.values()){
			if (PLANE_INDEX[ c.ordinal() ] >= 0 && c.fractional){
				fractionalBase[ c.ordinal() ] = nextFractional;
				nextFractional += PLANE_AREA;
			} else {
				fractionalBase[ c.ordinal() ] = -1;
			}
		}
		bWall = planeBase[ GridChannel.WALL.ordinal() ];
		bOpaque = planeBase[ GridChannel.OPAQUE.ordinal() ];
		bVisible = planeBase[ GridChannel.VISIBLE.ordinal() ];
		bExplored = planeBase[ GridChannel.EXPLORED.ordinal() ];
		bFogged = planeBase[ GridChannel.FOGGED.ordinal() ];
		bEdge = planeBase[ GridChannel.VISIBLE_EDGE.ordinal() ];
		bEnemy = planeBase[ GridChannel.ENEMY.ordinal() ];
		bNeutral = planeBase[ GridChannel.NEUTRAL.ordinal() ];
		bAlly = planeBase[ GridChannel.ALLY.ordinal() ];
		bHeap = planeBase[ GridChannel.HEAP.ordinal() ];
		bGroundItem = planeBase[ GridChannel.GROUND_ITEM.ordinal() ];
		bTransition = planeBase[ GridChannel.TRANSITION.ordinal() ];
		bExitBeacon = planeBase[ GridChannel.EXIT_BEACON.ordinal() ];
		bLockedDoor = planeBase[ GridChannel.LOCKED_DOOR.ordinal() ];
		bTrapDisarmed = planeBase[ GridChannel.TRAP_DISARMED.ordinal() ];
		bTrapActive = planeBase[ GridChannel.TRAP_ACTIVE.ordinal() ];
		bAlchemy = planeBase[ GridChannel.ALCHEMY.ordinal() ];
		bHighGrass = planeBase[ GridChannel.HIGH_GRASS.ordinal() ];
		bChasm = planeBase[ GridChannel.CHASM.ordinal() ];
		bBoulder = planeBase[ GridChannel.BOULDER.ordinal() ];
		bHero = planeBase[ GridChannel.HERO.ordinal() ];
		bThreatening = planeBase[ GridChannel.THREATENING.ordinal() ];
		bEnemyHp = planeBase[ GridChannel.ENEMY_HP.ordinal() ];
		bEnemyKind = planeBase[ GridChannel.ENEMY_KIND.ordinal() ];
		bEnemyAsleep = planeBase[ GridChannel.ENEMY_ASLEEP.ordinal() ];
		bEnemyHunting = planeBase[ GridChannel.ENEMY_HUNTING.ordinal() ];
		bEnemyCharging = planeBase[ GridChannel.ENEMY_CHARGING.ordinal() ];
		bWater = planeBase[ GridChannel.WATER.ordinal() ];
		bDoor = planeBase[ GridChannel.DOOR.ordinal() ];
		bItemKind = planeBase[ GridChannel.ITEM_KIND.ordinal() ];
		fEdge = fractionalBase[ GridChannel.VISIBLE_EDGE.ordinal() ];
		fEnemyHp = fractionalBase[ GridChannel.ENEMY_HP.ordinal() ];
		fEnemyKind = fractionalBase[ GridChannel.ENEMY_KIND.ordinal() ];
		fItemKind = fractionalBase[ GridChannel.ITEM_KIND.ordinal() ];
	}

	public float[] grid(){ ensureGrid(); return grid; }

	public byte[] packed(){ return packed; }

	public int[] touched(){ ensureGrid(); return touched; }

	public int touchedCount(){ ensureGrid(); return touchedCount; }

	private boolean gridDirty = true;

	public static final class Snapshot {
		float[] grid, inventory, heroFeatures;
		long[] rowBits;
		byte[] packed;
		int[] touched, exploredByFloor;
		boolean dirty;
		int touchedCount, inventorySlots, lastExplored, lastFloor, seenTransitionCell;
	}

	public Snapshot snapshot(){
		Snapshot s = new Snapshot();
		s.grid = grid.clone();
		s.inventory = inventory.clone();
		s.heroFeatures = heroFeatures.clone();
		s.rowBits = rowBits.clone();
		s.packed = packed.clone();
		s.touched = touched.clone();
		s.exploredByFloor = exploredByFloor.clone();
		s.dirty = gridDirty;
		s.touchedCount = touchedCount;
		s.inventorySlots = inventorySlots;
		s.lastExplored = lastExplored;
		s.lastFloor = lastFloor;
		s.seenTransitionCell = seenTransitionCell;
		return s;
	}

	public void restore( Snapshot s ){
		System.arraycopy( s.grid, 0, grid, 0, grid.length );
		System.arraycopy( s.inventory, 0, inventory, 0, inventory.length );
		System.arraycopy( s.heroFeatures, 0, heroFeatures, 0, heroFeatures.length );
		System.arraycopy( s.rowBits, 0, rowBits, 0, rowBits.length );
		System.arraycopy( s.packed, 0, packed, 0, packed.length );
		System.arraycopy( s.touched, 0, touched, 0, touched.length );
		System.arraycopy( s.exploredByFloor, 0, exploredByFloor, 0, exploredByFloor.length );
		gridDirty = s.dirty;
		touchedCount = s.touchedCount;
		inventorySlots = s.inventorySlots;
		lastExplored = s.lastExplored;
		lastFloor = s.lastFloor;
		seenTransitionCell = s.seenTransitionCell;
		for (int i = 0; i < charCount; i++) cellChars[ charCells[ i ] ] = null;
		for (int i = 0; i < heapCellCount; i++) heapByCell[ heapCells[ i ] ] = null;
		for (int i = 0; i < trapCellCount; i++) trapByCell[ trapCells[ i ] ] = null;
		lookupLevel = null;
		lookupTransitions = null;
		charCount = 0;
		heapCellCount = 0;
		trapCellCount = 0;
	}

	private void ensureGrid(){
		if (!gridDirty) return;
		gridDirty = false;
		Arrays.fill( grid, 0f );
		int tc = 0;
		int area = PLANE_AREA;
		for (GridChannel c : GridChannel.values()){
			int plane = PLANE_INDEX[ c.ordinal() ];
			if (plane < 0) continue;
			int base = plane * area;
			int end = Math.min( grid.length, base + area );
			if (c.fractional){
				int fb = fractionalBase[ c.ordinal() ];
				for (int i = base, p = 0; i < end; i++, p++){
					int v = packed[ fb + p ] & 0xFF;
					if (v != 0){
						grid[ i ] = v / (float) GridChannel.LEVELS;
						touched[ tc++ ] = i;
					}
				}
			} else {
				for (int i = base; i < end; i++){
					if (((packed[ i >>> 3 ] >>> ( i & 7 )) & 1) != 0){
						grid[ i ] = 1f;
						touched[ tc++ ] = i;
					}
				}
			}
		}
		touchedCount = tc;
	}
	public float[] inventory(){ return inventory; }
	public float[] hero(){ return heroFeatures; }

	public int gridWidth(){ return gridWidth; }
	public int gridHeight(){ return gridHeight; }
	public int spatialChannels(){ return GridChannel.spatialCount(); }


	public int gridSize(){
		return grid.length;
	}


	public int encode(){
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;

		Arrays.fill( packed, (byte) 0 );
		gridDirty = true;
		int slots = Math.min( config.maxSlots, mapper.slots().size() );
		Arrays.fill( inventory, 0, Math.max( slots, inventorySlots ) * InventoryEncoder.FEATURES_PER_SLOT, 0f );
		inventorySlots = slots;

		int len = level.length();
		boolean[] visited = level.visited, mapped = level.mapped, passable = level.passable;
		int explored = 0, open = 0, seen = 0;
		for (int i = 0; i < len; i++){
			boolean v = visited[ i ];
			boolean p = passable[ i ];
			if (v) explored++;
			if (p){
				open++;
				if (v || mapped[ i ]) seen++;
			}
		}
		int newlyExplored = countNewlyExplored( explored );
		float exploredFloor = open == 0 ? 0f : seen / (float) open;

		int charCount = Actor.charsInto( charBuffer );
		if (charCount < 0){
			charBuffer = new Char[ -charCount ];
			Actor.charsInto( charBuffer );
			charCount = -charCount;
		}
		indexChars( charBuffer, charCount, len );
		indexLevelObjects( level, len );
		buildSpatial( level, hero );
		InventoryEncoder.encode( mapper.slots(), inventory, config.maxSlots );
		HeroEncoder.encode( hero, heroFeatures, exploredFloor );
		LocalView.encodeIndexed( level, hero, heroFeatures, HeroEncoder.BASE_FEATURES, cellChars, trapByCell );

		return newlyExplored;
	}

	private Char[] cellChars = new Char[ 0 ];
	private int[] charCells = new int[ 0 ];
	private int charCount;

	private void indexChars( Char[] chars, int count, int len ){
		for (int i = 0; i < charCount; i++) cellChars[ charCells[ i ] ] = null;
		charCount = 0;
		if (cellChars.length < len){
			cellChars = new Char[ len ];
			charCells = new int[ len ];
		}
		for (int i = 0; i < count; i++){
			Char ch = chars[ i ];
			int pos = ch.pos;
			if (pos < 0 || pos >= len || cellChars[ pos ] != null) continue;
			cellChars[ pos ] = ch;
			charCells[ charCount++ ] = pos;
		}
	}

	private Char charAt( int cell ){
		return cell >= 0 && cell < cellChars.length ? cellChars[ cell ] : null;
	}

	private Level lookupLevel;
	private IntMap<Heap> lookupHeaps;
	private IntMap<Trap> lookupTraps;
	private List<LevelTransition> lookupTransitions;
	private Heap[] heapByCell;
	private Trap[] trapByCell;
	private boolean[] transitionByCell;
	private int[] heapCells, trapCells;
	private int heapCellCount, trapCellCount;

	private void indexLevelObjects( Level level, int len ){
		if (lookupLevel != level || lookupTransitions != level.transitions || transitionByCell == null
				|| transitionByCell.length < len){
			lookupLevel = level;
			lookupHeaps = level.heaps;
			lookupTraps = level.traps;
			lookupTransitions = level.transitions;
			heapByCell = new Heap[ len ];
			trapByCell = new Trap[ len ];
			transitionByCell = new boolean[ len ];
			heapCells = new int[ len ];
			trapCells = new int[ len ];
			heapCellCount = 0;
			trapCellCount = 0;
			int width = level.width(), height = level.height();
			for (LevelTransition tr : level.transitions){
				int x0 = Math.max( 0, tr.left ), x1 = Math.min( width - 1, tr.right );
				int y0 = Math.max( 0, tr.top ), y1 = Math.min( height - 1, tr.bottom );
				for (int y = y0; y <= y1; y++){
					int row = y * width;
					for (int x = x0; x <= x1; x++) transitionByCell[ row + x ] = true;
				}
			}
		} else {
			for (int i = 0; i < heapCellCount; i++) heapByCell[ heapCells[ i ] ] = null;
			for (int i = 0; i < trapCellCount; i++) trapByCell[ trapCells[ i ] ] = null;
			heapCellCount = 0;
			trapCellCount = 0;
		}
		for (Heap heap : level.heaps.valueList()){
			int pos = heap.pos;
			if (pos < 0 || pos >= len) continue;
			heapByCell[ pos ] = heap;
			heapCells[ heapCellCount++ ] = pos;
		}
		for (Trap trap : level.traps.valueList()){
			int pos = trap.pos;
			if (pos < 0 || pos >= len) continue;
			trapByCell[ pos ] = trap;
			trapCells[ trapCellCount++ ] = pos;
		}
	}



	private void buildSpatial( Level level, Hero hero ){
		int width = level.width();
		int height = level.height();

		int originX = hero.pos % width - spanX / 2;
		int originY = hero.pos / width - spanY / 2;

		int gx0 = 0;
		while (gx0 < gridWidth && originX + columnOffset[ gx0 ] < 0) gx0++;
		int gx1 = gridWidth;
		while (gx1 > gx0 && originX + columnOffset[ gx1 - 1 ] >= width) gx1--;
		int gy0 = 0;
		while (gy0 < gridHeight && originY + rowOffset[ gy0 ] < 0) gy0++;
		int gy1 = gridHeight;
		while (gy1 > gy0 && originY + rowOffset[ gy1 - 1 ] >= height) gy1--;

		boolean[] fov = level.heroFOV, visited = level.visited, mapped = level.mapped;
		boolean[] passable = level.passable, losBlocking = level.losBlocking, water = level.water;
		int[] map = level.map;
		int fovLen = fov.length;

		boolean rowMode = (gridWidth & 7) == 0;
		for (int gy = gy0; gy < gy1; gy++){
			int sy = originY + rowOffset[ gy ];
			int rowBase = sy * width;
			int pRow = gy * gridWidth;
			long wallBits = 0, opaqueBits = 0, visibleBits = 0, exploredBits = 0, foggedBits = 0, waterBits = 0;
			int active = WALL_MASK | OPAQUE_MASK | VISIBLE_MASK | EXPLORED_MASK | FOGGED_MASK | WATER_MASK;

			for (int gx = gx0; gx < gx1; gx++){
				int sx = originX + columnOffset[ gx ];
				int cell = rowBase + sx;
				boolean visible = cell < fovLen && fov[ cell ];
				boolean explored = visited[ cell ];
				boolean seen = mapped[ cell ];
				if (!explored && !seen && !visible) continue;
				int p = pRow + gx;
				long bit = 1L << gx;
				int terrain = map[ cell ];
				Heap cellHeap = heapByCell[ cell ];
				boolean pass = passable[ cell ];
				if (!pass) wallBits |= bit;
				if (losBlocking[ cell ]) opaqueBits |= bit;
				if (visible) visibleBits |= bit;
				if (explored){
					exploredBits |= bit;
					if (!visible) foggedBits |= bit;
				}
				if (water[ cell ]) waterBits |= bit;
				int terrainPlane = TERRAIN_KNOWN_PLANE[ terrain ];
				if (terrainPlane >= 0){
					rowBits[ terrainPlane ] |= bit;
					active |= 1 << terrainPlane;
				}
				if (cellHeap != null && !cellHeap.isEmpty() && cellHeap.seen){
					putQuantLevel( fItemKind, p, itemKindLevel( cellHeap ) );
				}
				if (visible){
					int visiblePlane = TERRAIN_VISIBLE_PLANE[ terrain ];
					if (visiblePlane >= 0){
						rowBits[ visiblePlane ] |= bit;
						active |= 1 << visiblePlane;
					}
					Trap trap = trapByCell[ cell ];
					if (trap != null && trap.visible){
						rowBits[ trap.active ? P_TRAP_ACTIVE : P_TRAP_DISARMED ] |= bit;
						active |= trap.active ? TRAP_ACTIVE_MASK : TRAP_DISARMED_MASK;
					}
					if (transitionByCell[ cell ]){
						rowBits[ P_TRANSITION ] |= bit;
						active |= TRANSITION_MASK;
					}
					if (cellHeap != null && !cellHeap.isEmpty()){
						rowBits[ P_HEAP ] |= bit;
						active |= HEAP_MASK;
						if (cellHeap.seen && groundItem( cellHeap )){
							rowBits[ P_GROUND_ITEM ] |= bit;
							active |= GROUND_ITEM_MASK;
						}
					}
					Char ch = cell < cellChars.length ? cellChars[ cell ] : null;
					if (ch != null && ch != hero){
						if (ch.alignment == Char.Alignment.ENEMY){
							rowBits[ P_ENEMY ] |= bit;
							active |= ENEMY_MASK;
						} else if (ch.alignment == Char.Alignment.ALLY){
							rowBits[ P_ALLY ] |= bit;
							active |= ALLY_MASK;
						} else {
							rowBits[ P_NEUTRAL ] |= bit;
							active |= NEUTRAL_MASK;
						}
						if (isThreatening( (Mob) ch )){
							rowBits[ P_THREATENING ] |= bit;
							active |= THREATENING_MASK;
						}
						if (ch.alignment == Char.Alignment.ENEMY){
							Mob mob = (Mob) ch;
							putQuantLevel( fEnemyHp, p, ch.HT > 0 ? GridChannel.level( (float) ch.HP / ch.HT ) : 0 );
							putQuantLevel( fEnemyKind, p, ENEMY_KIND_LEVELS.get( ch.getClass() ) );
							if (mob.state == mob.SLEEPING){
								rowBits[ P_ASLEEP ] |= bit;
								active |= ENEMY_ASLEEP_MASK;
							}
							if (mob.state == mob.HUNTING){
								rowBits[ P_HUNTING ] |= bit;
								active |= ENEMY_HUNTING_MASK;
							}
							if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo
									&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo) mob).pumpedUp() > 0){
								rowBits[ P_CHARGING ] |= bit;
								active |= ENEMY_CHARGING_MASK;
							}
						}
					}
					if (cell == hero.pos){
						rowBits[ P_HERO ] |= bit;
						active |= HERO_MASK;
					}
					if (pass){
						int n = 0;
						for (int step : PathFinder.NEIGHBOURS8){
							int n2 = cell + step;
							if (n2 >= 0 && n2 < fovLen && fov[ n2 ] && passable[ n2 ]) n++;
						}
						int edge = EDGE_LEVEL[ n ];
						if (edge != 0) putQuantLevel( fEdge, p, edge );
					}
				}
			}
			rowBits[ P_WALL ] = wallBits;
			rowBits[ P_OPAQUE ] = opaqueBits;
			rowBits[ P_VISIBLE ] = visibleBits;
			rowBits[ P_EXPLORED ] = exploredBits;
			rowBits[ P_FOGGED ] = foggedBits;
			rowBits[ P_WATER ] = waterBits;
			writeRow( gy, rowMode, rowBits, active );
		}

		applyExitBeacon( level, hero );
	}

	private void writeRow( int gy, boolean rowMode, long[] rowBits, int active ){
		if (rowMode){
			int rowByteBase = gy * (gridWidth >>> 3);
			int bytes = gridWidth >>> 3;
			while (active != 0){
				int plane = Integer.numberOfTrailingZeros( active );
				active &= active - 1;
				long bits = rowBits[ plane ];
				if (bits == 0) continue;
				rowBits[ plane ] = 0;
				int base = planeByteBase[ plane ] + rowByteBase;
				for (int b = 0; b < bytes; b++){
					packed[ base + b ] = (byte) (bits >>> (b << 3));
				}
			}
		} else {
			int pRow = gy * gridWidth;
			while (active != 0){
				int plane = Integer.numberOfTrailingZeros( active );
				active &= active - 1;
				long bits = rowBits[ plane ];
				if (bits == 0) continue;
				rowBits[ plane ] = 0;
				int planeStart = plane * PLANE_AREA;
				while (bits != 0){
					int gx = Long.numberOfTrailingZeros( bits );
					bits &= bits - 1;
					int at = planeStart + pRow + gx;
					int bi = at >>> 3;
					packed[ bi ] |= (byte) (1 << (at & 7));
				}
			}
		}
	}


	private void applyExitBeacon( Level level, Hero hero ){
		if (level == null || hero == null) return;

		int cell = seenTransitionCell;
		if (cell < 0){
			cell = com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.StairPotential.exitCell( level );
			if (cell < 0 ) return;
			if (!level.visited[ cell ] ) return;
			seenTransitionCell = cell;
		}

		if (!level.visited[ cell ]) return;

		int p = gridIndex( level, hero, cell );
		if (p < 0) p = edgeIndex( level, hero, cell );
		if (p >= 0) putAt( bExitBeacon, p );
	}


	private int edgeIndex( Level level, Hero hero, int cell ){
		int width = level.width();
		int hx = hero.pos % width;
		int hy = hero.pos / width;
		int cx = cell % width;
		int cy = cell / width;

		int dx = cx - hx;
		int dy = cy - hy;
		if (dx == 0 && dy == 0) return -1;

		double reachX = spanX / 2.0 - 1;
		double reachY = spanY / 2.0 - 1;

		double t = Double.MAX_VALUE;
		if (dx != 0) t = Math.min( t, reachX / Math.abs( dx ) );
		if (dy != 0) t = Math.min( t, reachY / Math.abs( dy ) );
		if (t > 1 ) t = 1;
		if (t == Double.MAX_VALUE) return -1;

		int tx = (int) Math.round( hx + dx * t );
		int ty = (int) Math.round( hy + dy * t );

		int gx = Math.round( (tx - ( hx - spanX / 2 )) / stepX );
		int gy = Math.round( (ty - ( hy - spanY / 2 )) / stepY );

		gx = Math.max( 0, Math.min( gridWidth - 1, gx ));
		gy = Math.max( 0, Math.min( gridHeight - 1, gy ));
		return gx + gy * gridWidth;
	}


	private int gridIndex( Level level, Hero hero, int cell ){
		int width = level.width();
		int cx = cell % width;
		int cy = cell / width;

		int hx = hero.pos % width;
		int hy = hero.pos / width;

		int gx = Math.round( (cx - ( hx - spanX / 2 )) / stepX );
		int gy = Math.round( (cy - ( hy - spanY / 2 )) / stepY );

		if (gx < 0 || gx >= gridWidth || gy < 0 || gy >= gridHeight ) return -1;
		return gx + gy * gridWidth;
	}




	private static int itemKindLevel( Heap heap ){
		if (heap.type != Heap.Type.HEAP) return ITEM_LEVEL[ 6 ];
		Item top = heap.peek();
		if (top instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food) return ITEM_LEVEL[ 1 ];
		if (top instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll) return ITEM_LEVEL[ 2 ];
		if (top instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion) return ITEM_LEVEL[ 3 ];
		if (top instanceof com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem) return ITEM_LEVEL[ 4 ];
		if (top instanceof com.shatteredpixel.shatteredpixeldungeon.items.Gold) return ITEM_LEVEL[ 5 ];
		return ITEM_LEVEL[ 6 ];
	}

	private boolean heapSeen( Heap heap ){
		return heap.seen;
	}


	private boolean groundItem( Heap heap ){
		for (Item item : heap.items){
			if (item.value() > 0) return true;
			if (item instanceof MissileWeapon) return true;
		}
		return false;
	}


	private boolean isThreatening( Mob mob ){
		if (!mob.isAlive() || mob.alignment == Char.Alignment.ALLY) return false;
		if (mob.invisible > 0) return false;
if (!Dungeon.level.adjacent( mob.pos, Dungeon.hero.pos )) return false;
		return mob.state == mob.HUNTING;
	}


	private static final int[] PLANE_INDEX = new int[ GridChannel.count() ];
	private static final int PLANE_SIZE;


	private final int PLANE_AREA;
	private final long[] rowBits = new long[ GridChannel.spatialCount() ];
	private final int[] planeByteBase;
	private final int[] planeBase;
	private final int[] fractionalBase;
	private final byte[] packed;
	private final int bWall, bOpaque, bVisible, bExplored, bFogged, bEdge;
	private final int bEnemy, bNeutral, bAlly, bHeap, bGroundItem, bTransition, bExitBeacon;
	private final int bLockedDoor, bTrapDisarmed, bTrapActive, bAlchemy, bHighGrass, bChasm, bBoulder;
	private final int bHero, bThreatening, bEnemyHp, bEnemyKind, bEnemyAsleep, bEnemyHunting, bEnemyCharging;
	private final int bWater, bDoor, bItemKind;
	private final int fEdge, fEnemyHp, fEnemyKind, fItemKind;

	static {
		int n = 0;
		for (GridChannel c : GridChannel.values()){
			PLANE_INDEX[ c.ordinal() ] = (c.kind == GridChannel.Kind.SCALAR) ? -1 : n++;
		}
		PLANE_SIZE = n;
	}

	private static int planeBit( GridChannel c ){
		return 1 << PLANE_INDEX[ c.ordinal() ];
	}

	private static final int P_WALL = PLANE_INDEX[ GridChannel.WALL.ordinal() ];
	private static final int P_OPAQUE = PLANE_INDEX[ GridChannel.OPAQUE.ordinal() ];
	private static final int P_VISIBLE = PLANE_INDEX[ GridChannel.VISIBLE.ordinal() ];
	private static final int P_EXPLORED = PLANE_INDEX[ GridChannel.EXPLORED.ordinal() ];
	private static final int P_FOGGED = PLANE_INDEX[ GridChannel.FOGGED.ordinal() ];
	private static final int P_WATER = PLANE_INDEX[ GridChannel.WATER.ordinal() ];
	private static final int P_TRAP_ACTIVE = PLANE_INDEX[ GridChannel.TRAP_ACTIVE.ordinal() ];
	private static final int P_TRAP_DISARMED = PLANE_INDEX[ GridChannel.TRAP_DISARMED.ordinal() ];
	private static final int P_DOOR = PLANE_INDEX[ GridChannel.DOOR.ordinal() ];
	private static final int P_HIGH_GRASS = PLANE_INDEX[ GridChannel.HIGH_GRASS.ordinal() ];
	private static final int P_CHASM = PLANE_INDEX[ GridChannel.CHASM.ordinal() ];
	private static final int P_ALCHEMY = PLANE_INDEX[ GridChannel.ALCHEMY.ordinal() ];
	private static final int P_LOCKED_DOOR = PLANE_INDEX[ GridChannel.LOCKED_DOOR.ordinal() ];
	private static final int P_BOULDER = PLANE_INDEX[ GridChannel.BOULDER.ordinal() ];
	private static final int P_TRANSITION = PLANE_INDEX[ GridChannel.TRANSITION.ordinal() ];
	private static final int P_HEAP = PLANE_INDEX[ GridChannel.HEAP.ordinal() ];
	private static final int P_GROUND_ITEM = PLANE_INDEX[ GridChannel.GROUND_ITEM.ordinal() ];
	private static final int P_ENEMY = PLANE_INDEX[ GridChannel.ENEMY.ordinal() ];
	private static final int P_ALLY = PLANE_INDEX[ GridChannel.ALLY.ordinal() ];
	private static final int P_NEUTRAL = PLANE_INDEX[ GridChannel.NEUTRAL.ordinal() ];
	private static final int P_THREATENING = PLANE_INDEX[ GridChannel.THREATENING.ordinal() ];
	private static final int P_ASLEEP = PLANE_INDEX[ GridChannel.ENEMY_ASLEEP.ordinal() ];
	private static final int P_HUNTING = PLANE_INDEX[ GridChannel.ENEMY_HUNTING.ordinal() ];
	private static final int P_CHARGING = PLANE_INDEX[ GridChannel.ENEMY_CHARGING.ordinal() ];
	private static final int P_HERO = PLANE_INDEX[ GridChannel.HERO.ordinal() ];

	private static final int WALL_MASK = planeBit( GridChannel.WALL );
	private static final int OPAQUE_MASK = planeBit( GridChannel.OPAQUE );
	private static final int VISIBLE_MASK = planeBit( GridChannel.VISIBLE );
	private static final int EXPLORED_MASK = planeBit( GridChannel.EXPLORED );
	private static final int FOGGED_MASK = planeBit( GridChannel.FOGGED );
	private static final int WATER_MASK = planeBit( GridChannel.WATER );
	private static final int DOOR_MASK = planeBit( GridChannel.DOOR );
	private static final int HIGH_GRASS_MASK = planeBit( GridChannel.HIGH_GRASS );
	private static final int CHASM_MASK = planeBit( GridChannel.CHASM );
	private static final int ALCHEMY_MASK = planeBit( GridChannel.ALCHEMY );
	private static final int LOCKED_DOOR_MASK = planeBit( GridChannel.LOCKED_DOOR );
	private static final int BOULDER_MASK = planeBit( GridChannel.BOULDER );
	private static final int TRANSITION_MASK = planeBit( GridChannel.TRANSITION );
	private static final int TRAP_ACTIVE_MASK = planeBit( GridChannel.TRAP_ACTIVE );
	private static final int TRAP_DISARMED_MASK = planeBit( GridChannel.TRAP_DISARMED );
	private static final int HEAP_MASK = planeBit( GridChannel.HEAP );
	private static final int GROUND_ITEM_MASK = planeBit( GridChannel.GROUND_ITEM );
	private static final int ENEMY_MASK = planeBit( GridChannel.ENEMY );
	private static final int ALLY_MASK = planeBit( GridChannel.ALLY );
	private static final int NEUTRAL_MASK = planeBit( GridChannel.NEUTRAL );
	private static final int THREATENING_MASK = planeBit( GridChannel.THREATENING );
	private static final int ENEMY_ASLEEP_MASK = planeBit( GridChannel.ENEMY_ASLEEP );
	private static final int ENEMY_HUNTING_MASK = planeBit( GridChannel.ENEMY_HUNTING );
	private static final int ENEMY_CHARGING_MASK = planeBit( GridChannel.ENEMY_CHARGING );
	private static final int HERO_MASK = planeBit( GridChannel.HERO );
	private static final int[] TERRAIN_KNOWN_PLANE = new int[ 256 ];
	private static final int[] TERRAIN_VISIBLE_PLANE = new int[ 256 ];
	private static final int[] EDGE_LEVEL = new int[ 9 ];
	private static final int[] ITEM_LEVEL = new int[ 7 ];
	private static final int[] ENEMY_KIND_LEVEL = new int[ 63 ];
	private static final ClassValue<Integer> ENEMY_KIND_LEVELS = new ClassValue<>() {
		@Override
		protected Integer computeValue( Class<?> type ){
			return ENEMY_KIND_LEVEL[ Math.floorMod( type.getSimpleName().hashCode(), 63 ) ];
		}
	};

	static {
		java.util.Arrays.fill( TERRAIN_KNOWN_PLANE, -1 );
		java.util.Arrays.fill( TERRAIN_VISIBLE_PLANE, -1 );
		TERRAIN_KNOWN_PLANE[ Terrain.DOOR ] = P_DOOR;
		TERRAIN_KNOWN_PLANE[ Terrain.OPEN_DOOR ] = P_DOOR;
		TERRAIN_VISIBLE_PLANE[ Terrain.HIGH_GRASS ] = P_HIGH_GRASS;
		TERRAIN_VISIBLE_PLANE[ Terrain.FURROWED_GRASS ] = P_HIGH_GRASS;
		TERRAIN_VISIBLE_PLANE[ Terrain.CHASM ] = P_CHASM;
		TERRAIN_VISIBLE_PLANE[ Terrain.ALCHEMY ] = P_ALCHEMY;
		TERRAIN_VISIBLE_PLANE[ Terrain.LOCKED_DOOR ] = P_LOCKED_DOOR;
		TERRAIN_VISIBLE_PLANE[ Terrain.LOCKED_EXIT ] = P_LOCKED_DOOR;
		TERRAIN_VISIBLE_PLANE[ Terrain.CRYSTAL_DOOR ] = P_LOCKED_DOOR;
		TERRAIN_VISIBLE_PLANE[ Terrain.HERO_LKD_DR ] = P_LOCKED_DOOR;
		TERRAIN_VISIBLE_PLANE[ Terrain.MINE_BOULDER ] = P_BOULDER;
		TERRAIN_VISIBLE_PLANE[ Terrain.MINE_CRYSTAL ] = P_BOULDER;
		for (int i = 0; i <= 8; i++) EDGE_LEVEL[ i ] = GridChannel.level( GridChannel.quantise( i / 8f ) );
		for (int i = 1; i <= 6; i++) ITEM_LEVEL[ i ] = GridChannel.level( GridChannel.quantise( i / 7f ) );
		for (int i = 0; i < 63; i++) ENEMY_KIND_LEVEL[ i ] = GridChannel.level( GridChannel.quantise( (1 + i) / 64f ) );
	}


	private int inventorySlots;

	private void putAt( int base, int p ){
		int at = base + p;
		packed[ at >>> 3 ] |= (byte) (1 << (at & 7));
	}

	private void putQuantLevel( int fracBase, int p, int level ){
		if (level != 0) packed[ fracBase + p ] = (byte) level;
	}

	private Char[] charBuffer = new Char[ 16 ];
	private final int[] touched;

	private int touchedCount;


	private int lastExplored = 0;
	private int lastFloor = -1;
	private final int[] exploredByFloor = new int[ 4096 ];
	private final java.util.HashMap<Integer, Integer> exploredOverflow = new java.util.HashMap<>();

	private int countNewlyExplored( int explored ){
		int floor = Dungeon.depth * 64 + Dungeon.branch;
		boolean inArray = floor >= 0 && floor < exploredByFloor.length;
		if (floor != lastFloor){
			lastFloor = floor;
			lastExplored = inArray ? exploredByFloor[ floor ] : exploredOverflow.getOrDefault( floor, 0 );
		}

		int delta = explored - lastExplored;
		lastExplored = explored;
		if (delta != 0){
			if (inArray) exploredByFloor[ floor ] = explored;
			else exploredOverflow.put( floor, explored );
		}
		return Math.max( 0, delta );
	}


	public int exploredOnFloor(){
		return lastExplored;
	}


	public void resetExplored(){
		enterFloor();
		Arrays.fill( exploredByFloor, 0 );
		exploredOverflow.clear();
	}


	public void enterFloor(){
		lastExplored = 0;
		lastFloor = -1;
		seenTransitionCell = -1;
	}


	private int seenTransitionCell = -1;
}
