package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel.PylonEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.StairPotential;
import com.watabou.utils.PathFinder;

public final class Travel {

	private static final java.util.Set< Class< ? > > HARMFUL = java.util.Set.of( ToxicGas.class, CorrosiveGas.class,
			ConfusionGas.class, ParalyticGas.class, StenchGas.class, Fire.class, Inferno.class, Electricity.class,
			Freezing.class, Blizzard.class, PylonEnergy.class );

	private static final float GAS_MEMORY_TURNS = 30f;

	public static final int RULES = 5;

	public static int rules = RULES;

	private static Level committedLevel;

	private static Level gasLevel;
	private static float[] gasSeenAt;
	private static int committed = -1;

	private static int version, cachedVersion = -1, cachedPos;
	private static float cachedNow;
	private static boolean cachedImmune;
	private static Level cachedLevel;
	private static boolean[] cached, cachedPass, cachedHazards;
	private static final int[] steps = new int[ 3 ];
	private static final boolean[] stepKnown = new boolean[ 3 ];
	private static Level leftLevel;
	private static final java.util.BitSet left = new java.util.BitSet();
	private static boolean frontierEarly;
	private static int frontierBest;

	private Travel(){}

	public static int target( Action action, boolean commit ){
		if (Dungeon.level == null || Dungeon.hero == null) return -1;
		if (action == Action.TRAVEL_ITEM) return item();
		return action == Action.TRAVEL_STAIRS ? stairs() : frontier( commit );
	}

	public static int step( Action action, boolean commit ){
		if (Dungeon.level == null || Dungeon.hero == null) return -1;
		cachedWalkable( Dungeon.level );
		int i = action == Action.TRAVEL_STAIRS ? 0 : action == Action.TRAVEL_EXPLORE ? 1 : 2;
		if (stepKnown[ i ]){
			if (commit && i == 1 && !frontierEarly){
				committedLevel = Dungeon.level;
				committed = frontierBest;
			}
			if (commit && i == 2 && steps[ i ] == Dungeon.hero.pos) left.set( steps[ i ] );
			return steps[ i ];
		}
		steps[ i ] = freshStep( action, commit );
		stepKnown[ i ] = true;
		if (commit && i == 2 && steps[ i ] == Dungeon.hero.pos) left.set( steps[ i ] );
		return steps[ i ];
	}

	private static int freshStep( Action action, boolean commit ){
		int target = target( action, commit );
		if (target == Dungeon.hero.pos) return action == Action.TRAVEL_ITEM || action == Action.TRAVEL_STAIRS ? target : -1;
		if (target < 0) return -1;
		boolean[] base = cachedWalkable( Dungeon.level );
		int exit = rules >= 2 ? wayOut( base ) : -1;
		if (exit >= 0) target = exit;
		boolean[] walk = cachedPass;
		boolean oldTarget = walk[ target ];
		boolean restore = false;
		if (Actor.findChar( target ) == null && oldTarget != base[ target ]){
			walk[ target ] = base[ target ];
			restore = true;
		}
		int step = PathFinder.getStep( Dungeon.hero.pos, target, walk );
		if (restore) walk[ target ] = oldTarget;
		if (step < 0 || !Dungeon.level.adjacent( Dungeon.hero.pos, step )) return -1;
		if (trapBlocks( Dungeon.level, step )) return -1;
		Char there = rules >= 3 ? Actor.findChar( step ) : null;
		return there instanceof NPC || (there instanceof Mob && peaceful( (Mob) there )) ? -1 : step;
	}

	private static int wayOut( boolean[] base ){
		boolean[] hazard = TravelHazards.cells( Dungeon.level );
		if (!hazard[ Dungeon.hero.pos ]) return -1;
		PathFinder.buildDistanceMap( Dungeon.hero.pos, cachedPass );
		int exit = -1;
		for (int c = 0; c < hazard.length; c++){
			if (hazard[ c ] || !base[ c ] || PathFinder.distance[ c ] == Integer.MAX_VALUE) continue;
			if (exit < 0 || PathFinder.distance[ c ] < PathFinder.distance[ exit ]) exit = c;
		}
		return exit;
	}

	public static boolean[] passThrough( Level level ){
		cachedWalkable( level );
		return cachedPass.clone();
	}

	public static boolean[] passThroughView( Level level ){
		cachedWalkable( level );
		return cachedPass;
	}

	public static void invalidate(){
		version++;
	}

	private static boolean[] cachedWalkable( Level level ){
		boolean immune = Dungeon.hero != null && Dungeon.hero.buff( BlobImmunity.class ) != null;
		if (cached == null || cachedVersion != version || cachedLevel != level || cachedPos != Dungeon.hero.pos
				|| cachedNow != Actor.now() || cachedImmune != immune){
			int len = level.length();
			if (cachedHazards == null || cachedHazards.length != len) cachedHazards = new boolean[ len ];
			TravelHazards.fill( level, cachedHazards );
			if (cached == null || cached.length != len) cached = new boolean[ len ];
			walkable( level, cached, cachedHazards );
			if (cachedPass == null || cachedPass.length != len) cachedPass = cached.clone();
			else System.arraycopy( cached, 0, cachedPass, 0, len );
			cachedPass = passThrough( level, cachedPass );
			stepKnown[ 0 ] = stepKnown[ 1 ] = stepKnown[ 2 ] = false;
			cachedVersion = version;
			cachedLevel = level;
			cachedPos = Dungeon.hero.pos;
			cachedNow = Actor.now();
			cachedImmune = immune;
		}
		return cached;
	}

	private static boolean[] passThrough( Level level, boolean[] walk ){
		for (Heap heap : level.heaps.valueList()){
			if ((heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.CRYSTAL_CHEST) && !keyed( heap )) walk[ heap.pos ] = false;
			if (rules >= 4 && (heap.type == Heap.Type.SKELETON || heap.type == Heap.Type.TOMB)) walk[ heap.pos ] = false;
		}
		for (Mob mob : level.mobs){
			if (mob instanceof NPC || peaceful( mob )) walk[ mob.pos ] = false;
		}
		for (int c = 0; c < walk.length; c++){
			if (level.map[ c ] == Terrain.ALCHEMY) walk[ c ] = false;
		}
		return walk;
	}

	public static boolean peaceful( Mob mob ){
		return mob.state == mob.PASSIVE && (mob instanceof GnollExile || (rules >= 3 && mob instanceof Statue));
	}

	private static int stairs(){
		Level level = Dungeon.level;
		int exit = StairPotential.exitCell( level );
		if (exit < 0 || !known( level, exit ) || (rules >= 3 && level.locked)) return -1;
		if (level.map[ exit ] == Terrain.LOCKED_EXIT && Notes.keyCount( new WornKey( Dungeon.depth )) == 0) return -1;
		return exit;
	}

	private static boolean keyed( Heap heap ){
		if (rules < 5 || Dungeon.branch != 0) return false;
		if (heap.type == Heap.Type.LOCKED_CHEST) return Notes.keyCount( new GoldenKey( Dungeon.depth )) > 0;
		if (heap.type == Heap.Type.CRYSTAL_CHEST) return Notes.keyCount( new CrystalKey( Dungeon.depth )) > 0;
		return false;
	}

	private static boolean collectable( Heap heap ){
		if (heap.peek() instanceof Dewdrop){
			if (Dungeon.depth < 20) return false;
			Hero hero = Dungeon.hero;
			Waterskin skin = hero == null ? null : hero.belongings.getItem( Waterskin.class );
			if (hero == null || skin == null || skin.isFull()) return false;
			return hero.visibleEnemies() == 0;
		}
		if (keyed( heap )) return true;
		if (rules >= 4 && heap.type == Heap.Type.SKELETON) return false;
		if (heap.type != Heap.Type.HEAP && heap.type != Heap.Type.CHEST && heap.type != Heap.Type.SKELETON
				&& heap.type != Heap.Type.REMAINS) return false;
		return true;
	}

	private static int item(){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		cachedWalkable( level );
		if (leftLevel != level){
			leftLevel = level;
			left.clear();
		}
		boolean built = false;
		int best = -1;
		boolean[] hazards = TravelHazards.cells( level );
		for (Heap heap : level.heaps.valueList()){
			if (!known( level, heap.pos ) || !collectable( heap ) || left.get( heap.pos )) continue;
			if (heap.pos == hero) return hero;
			if (hazards[ heap.pos ]) continue;
			if (!built){
				PathFinder.buildDistanceMap( hero, cachedPass );
				built = true;
			}
			if (PathFinder.distance[ heap.pos ] == Integer.MAX_VALUE) continue;
			if (best < 0 || PathFinder.distance[ heap.pos ] < PathFinder.distance[ best ]) best = heap.pos;
		}
		return best;
	}

	private static int frontier( boolean commit ){
		Level level = Dungeon.level;
		int hero = Dungeon.hero.pos;
		cachedWalkable( level );
		PathFinder.buildDistanceMap( hero, cachedPass );
		if (committedLevel == level && committed >= 0 && committed != hero
				&& PathFinder.distance[ committed ] != Integer.MAX_VALUE && bordersUnknown( level, committed )){
			frontierEarly = true;
			return committed;
		}
		int best = -1;
		boolean[] hazards = TravelHazards.cells( level );
		for (int c = 0; c < level.length(); c++){
			if (c == hero || hazards[ c ] || PathFinder.distance[ c ] == Integer.MAX_VALUE || !bordersUnknown( level, c )) continue;
			if (best < 0 || PathFinder.distance[ c ] < PathFinder.distance[ best ]) best = c;
		}
		frontierEarly = false;
		frontierBest = best;
		if (commit){
			committedLevel = level;
			committed = best;
		}
		return best;
	}

	private static boolean bordersUnknown( Level level, int cell ){
		for (int d : PathFinder.NEIGHBOURS8){
			int n = cell + d;
			if (n >= 0 && n < level.length() && !known( level, n )) return true;
		}
		return false;
	}

	public static boolean[] walkable( Level level ){
		boolean[] walk = new boolean[ level.length() ];
		walkable( level, walk, TravelHazards.cells( level ) );
		return walk;
	}

	public static boolean[] hazards( Level level ){
		return TravelHazards.cells( level );
	}

	private static void walkable( Level level, boolean[] walk, boolean[] hazard ){
		for (int c = 0; c < walk.length; c++){
			walk[ c ] = level.passable[ c ] && known( level, c ) && !level.avoid[ c ];
			Trap trap = level.traps.get( c );
			if (trap != null && trap.visible && trap.active) walk[ c ] = false;
		}
		for (int ti = 0; ti < level.transitions.size(); ti++){
			LevelTransition t = level.transitions.get( ti );
			if (t.type != LevelTransition.Type.REGULAR_EXIT) walk[ t.cell() ] = false;
		}
		int len = walk.length;
		boolean immune = Dungeon.hero != null && Dungeon.hero.buff( BlobImmunity.class ) != null;
		boolean[] fov = level.heroFOV;
		if (!immune){
			for (Blob blob : level.blobs.values()){
				if (blob.volume <= 0 || !HARMFUL.contains( blob.getClass() )) continue;
				int[] cur = blob.cur;
				for (int c = 0; c < len; c++){
					if (cur[ c ] <= 0 || !fov[ c ]) continue;
					walk[ c ] = false;
					for (int d : PathFinder.NEIGHBOURS8){
						int n = c + d;
						if (n >= 0 && n < len) walk[ n ] = false;
					}
				}
			}
			if (gasLevel == level && gasSeenAt != null){
				float now = Actor.now();
				for (int c = 0; c < len; c++){
					if (now - gasSeenAt[ c ] >= GAS_MEMORY_TURNS) continue;
					walk[ c ] = false;
					for (int d : PathFinder.NEIGHBOURS8){
						int n = c + d;
						if (n >= 0 && n < len) walk[ n ] = false;
					}
				}
			}
		}
		if (!hazard[ Dungeon.hero.pos ]) for (int c = 0; c < walk.length; c++) if (hazard[ c ]) walk[ c ] = false;
		walk[ Dungeon.hero.pos ] = true;
	}

	public static void remember(){
		Level level = Dungeon.level;
		if (level == null) return;
		TravelHazards.remember( level );
		if (gasLevel != level){
			gasLevel = level;
			gasSeenAt = new float[ level.length() ];
			java.util.Arrays.fill( gasSeenAt, Float.NEGATIVE_INFINITY );
		}
		boolean[] harmful = harmfulCells( level );
		for (int c = 0; c < gasSeenAt.length; c++){
			if (harmful[ c ]) gasSeenAt[ c ] = Actor.now();
		}
	}

	private static boolean[] harmfulCells( Level level ){
		boolean[] out = new boolean[ level.length() ];
		for (Blob blob : level.blobs.values()){
			if (blob.volume <= 0 || !HARMFUL.contains( blob.getClass() )) continue;
			for (int c = 0; c < out.length; c++) if (blob.cur[ c ] > 0 && level.heroFOV[ c ]) out[ c ] = true;
		}
		return out;
	}

	public static boolean harmful( Level level, int cell ){
		for (Blob blob : level.blobs.values()){
			if (blob.volume > 0 && blob.cur[ cell ] > 0 && level.heroFOV[ cell ] && HARMFUL.contains( blob.getClass() )) return true;
		}
		return false;
	}

	public static boolean harmfulAny( Level level, int cell ){
		for (Blob blob : level.blobs.values()){
			if (blob.volume > 0 && blob.cur[ cell ] > 0 && HARMFUL.contains( blob.getClass() )) return true;
		}
		return false;
	}

	public static float explored( Level level ){
		int open = 0, seen = 0;
		for (int c = 0; c < level.length(); c++){
			if (!level.passable[ c ]) continue;
			open++;
			if (known( level, c )) seen++;
		}
		return open == 0 ? 0f : seen / (float) open;
	}

	public static boolean known( Level level, int cell ){
		return level.visited[ cell ] || level.mapped[ cell ];
	}

	public static boolean trapBlocks( Level level, int cell ){
		if (level.visited[ cell ] || level.mapped[ cell ]) return false;
		Trap trap = level.traps.get( cell );
		return trap != null && trap.visible && trap.active;
	}
}
