package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PoolRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.scenario.RoomForcing;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class TravelHazardCases {

	static final int CHECKS = 9;

	private static final String SEED = "SCN-1";

	private static final List< Class< ? extends SpecialRoom > > ROOMS = List.of( PoolRoom.class, SentryRoom.class, ToxicGasRoom.class );

	private static Consumer< String > fail;

	private TravelHazardCases(){}

	static void run( Consumer< String > report ){
		fail = report;
		checkASeenHazardRoomHoldsNoItemTarget();
		checkASeenHazardRoomIsNoFrontier();
		checkAnUnseenRoomIsStillExplored();
		checkAHeroInsideAHazardTravelsOut();
		checkPiranhaWaterClosesOnceThePiranhaIsSeen();
		checkAHeroOnTheShoreLeavesBeforeTravellingOn();
		checkNoTravelPathCrossesAPassiveExile();
		checkTravelStopsShortOfStairsItCannotTake();
		checkSkeletonRemainsAreLeftAlone();
	}

	private static SPDEnv fresh(){
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( SEED, HeroClass.WARRIOR );
		Dungeon.hero.HP = Dungeon.hero.HT = 1000;
		return env;
	}

	private static SpecialRoom roomOnDepthTwo( SPDEnv env, Class< ? extends SpecialRoom > type ){
		RoomForcing.special( type ).run();
		if (RewardFixtures.descend( env )) env.step( Action.WAIT, 0 );
		if (Dungeon.depth == 2 && Dungeon.level instanceof RegularLevel){
			for (Room room : ((RegularLevel) Dungeon.level).rooms()){
				if (type.isInstance( room ) && besideDoor( type.cast( room ), true ) >= 0 && besideDoor( type.cast( room ), false ) >= 0) return type.cast( room );
			}
		}
		fail.accept( "no " + type.getSimpleName() + " with an open cell on each side of its door on depth 2 of " + SEED
				+ ", so this case measured nothing" );
		return null;
	}

	private static Point point( int cell ){
		return Dungeon.level.cellToPoint( cell );
	}

	private static boolean within( Room room, int cell ){
		Point p = point( cell );
		return p.x >= room.left && p.x <= room.right && p.y >= room.top && p.y <= room.bottom;
	}

	private static int besideDoor( SpecialRoom room, boolean inside ){
		int door = Dungeon.level.pointToCell( room.entrance() );
		for (int d : PathFinder.NEIGHBOURS4){
			if (room.inside( point( door + d )) == inside && Dungeon.level.passable[ door + d ]) return door + d;
		}
		return -1;
	}

	private static void know( Room room, boolean interior ){
		Level level = Dungeon.level;
		for (int c = 0; c < level.length(); c++) level.visited[ c ] = interior || !room.inside( point( c ));
	}

	private static void stand( int cell ){
		ScrollOfTeleportation.appear( Dungeon.hero, cell );
		Dungeon.observe();
		Travel.invalidate();
	}

	private static void checkASeenHazardRoomHoldsNoItemTarget(){
		for (Class< ? extends SpecialRoom > type : ROOMS){
			SpecialRoom room = roomOnDepthTwo( fresh(), type );
			if (room == null) continue;
			for (Heap heap : new ArrayList<>( Dungeon.level.heaps.valueList() )) if (!room.inside( point( heap.pos ))) heap.destroy();
			if (Dungeon.level.heaps.valueList().isEmpty()){
				fail.accept( "the " + type.getSimpleName() + " on depth 2 of " + SEED + " holds no heap, so its loot could not be tested" );
				continue;
			}
			know( room, true );
			stand( besideDoor( room, false ));
			int target = Travel.target( Action.TRAVEL_ITEM, false );
			if (target >= 0) fail.accept( "outside a " + type.getSimpleName() + " the hero has seen, TRAVEL_ITEM targets the heap at " + target
					+ " inside it, so the teacher and the policy walk in for the loot" );
		}
	}

	private static void checkASeenHazardRoomIsNoFrontier(){
		SpecialRoom room = roomOnDepthTwo( fresh(), SentryRoom.class );
		if (room == null) return;
		know( room, false );
		Dungeon.level.visited[ besideDoor( room, true ) ] = true;
		stand( besideDoor( room, false ));
		int target = Travel.target( Action.TRAVEL_EXPLORE, false );
		if (target >= 0) fail.accept( "with one cell of a SentryRoom seen and the rest of the floor known, TRAVEL_EXPLORE targets " + target
				+ (within( room, target ) ? " in the room" : " outside it") + ", so exploring walks into the sentry's fire" );
	}

	private static void checkAnUnseenRoomIsStillExplored(){
		SpecialRoom room = roomOnDepthTwo( fresh(), SentryRoom.class );
		if (room == null) return;
		know( room, false );
		stand( besideDoor( room, false ));
		int target = Travel.target( Action.TRAVEL_EXPLORE, false );
		if (target != Dungeon.level.pointToCell( room.entrance() )) fail.accept( "with nothing inside a SentryRoom seen, TRAVEL_EXPLORE targets "
				+ target + " and not its door, so travel acts on a room the hero has not looked into" );
	}

	private static void checkAHeroInsideAHazardTravelsOut(){
		SPDEnv env = fresh();
		SpecialRoom room = roomOnDepthTwo( env, PoolRoom.class );
		if (room == null) return;
		know( room, true );
		stand( besideDoor( room, true ));
		env.step( Action.WAIT, 0 );
		for (int i = 0; i < 12 && env.running() && within( room, Dungeon.hero.pos ); i++) env.step( Action.TRAVEL_STAIRS, 0 );
		if (within( room, Dungeon.hero.pos )) fail.accept( "a hero inside a seen PoolRoom was still in it after 12 TRAVEL_STAIRS steps, at "
				+ Dungeon.hero.pos + ": a hazard the hero stands in must stay open to walk out of" );
	}

	private static boolean open( int cell ){
		Level level = Dungeon.level;
		return level.heroFOV[ cell ] && level.passable[ cell ] && !level.avoid[ cell ] && Actor.findChar( cell ) == null
				&& level.heaps.get( cell ) == null && level.getTransition( cell ) == null;
	}

	private static void checkPiranhaWaterClosesOnceThePiranhaIsSeen(){
		fresh();
		Level level = Dungeon.level;
		int pool = -1;
		for (int c = 0; c < level.length() && pool < 0; c++){
			if (level.distance( Dungeon.hero.pos, c ) >= 3 && open( c ) && open( c + 1 )) pool = c;
		}
		if (pool < 0){
			fail.accept( "no two open cells in view on depth 1 of " + SEED + ", so piranha water could not be tested" );
			return;
		}
		int shore = -1;
		for (int d : PathFinder.NEIGHBOURS8) if (shore < 0 && pool + d != pool + 1 && open( pool + d )) shore = pool + d;
		Level.set( pool, Terrain.WATER );
		Level.set( pool + 1, Terrain.WATER );
		if (shore < 0 || !Travel.walkable( level )[ pool + 1 ] || !Travel.walkable( level )[ shore ]){
			fail.accept( "water with no piranha seen in it, or its shore at " + shore + ", is closed to travel at " + ( pool + 1 ));
			return;
		}
		Piranha piranha = Piranha.random();
		piranha.pos = pool;
		GameScene.add( piranha );
		Dungeon.observe();
		if (Travel.walkable( level )[ pool + 1 ]){
			fail.accept( "water joined to a piranha in view at " + pool + " is still open to travel, so TRAVEL_ITEM wades in" );
			return;
		}
		if (Travel.walkable( level )[ shore ]){
			fail.accept( "the shore at " + shore + " beside piranha water is still open to travel: a piranha bites whatever stands next to its water" );
			return;
		}
		Travel.rules = 1;
		boolean shoreUnderOne = Travel.walkable( level )[ shore ], waterUnderOne = Travel.walkable( level )[ pool + 1 ];
		Travel.rules = 0;
		boolean waterUnderZero = Travel.walkable( level )[ pool + 1 ];
		Travel.rules = Travel.RULES;
		if (!shoreUnderOne || waterUnderOne || !waterUnderZero) fail.accept( "travel rules 1 must close piranha water and leave its shore open, and"
				+ " rules 0 must leave both open, or recordings made under them replay differently: shore under 1 " + shoreUnderOne
				+ ", water under 1 " + waterUnderOne + ", water under 0 " + waterUnderZero );
		Travel.remember();
		level.heroFOV[ pool ] = false;
		if (Travel.walkable( level )[ pool + 1 ]) fail.accept( "piranha water reopened to travel as soon as the piranha left view" );
	}

	private static void checkAHeroOnTheShoreLeavesBeforeTravellingOn(){
		fresh();
		Level level = Dungeon.level;
		int width = level.width(), at = -1;
		for (int c = width + 1; c < level.length() - width - 4 && at < 0; c++){
			if (open( c - 1 ) && open( c ) && open( c + 1 ) && open( c + 2 ) && open( c + 3 ) && level.insideMap( c + 1 - width )
					&& level.insideMap( c + 1 + width ) && level.distance( Dungeon.hero.pos, c ) >= 2) at = c;
		}
		if (at < 0){
			fail.accept( "no run of five open cells in view on depth 1 of " + SEED + ", so leaving a shore could not be tested" );
			return;
		}
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) heap.destroy();
		for (int water : new int[]{ at + 1 - width, at + 1, at + 1 + width }) Level.set( water, Terrain.WATER );
		level.drop( new Food(), at + 3 );
		Piranha piranha = new Piranha();
		piranha.pos = at + 1;
		GameScene.add( piranha );
		stand( at );
		int step = Travel.step( Action.TRAVEL_ITEM, false );
		if (step < 0 || step % width != at % width - 1) fail.accept( "on the shore at " + at + " of piranha water, with a ration across it, TRAVEL_ITEM"
				+ " steps to " + step + ": a hero inside a hazard must take the shortest way out before it travels on" );
	}

	private static void checkNoTravelPathCrossesAPassiveExile(){
		fresh();
		Level level = Dungeon.level;
		int cell = -1;
		for (int d : PathFinder.NEIGHBOURS8) if (cell < 0 && open( Dungeon.hero.pos + d )) cell = Dungeon.hero.pos + d;
		if (cell < 0){
			fail.accept( "no open cell beside the hero on depth 1 of " + SEED + ", so a Gnoll Exile could not be placed" );
			return;
		}
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) heap.destroy();
		level.drop( new Food(), cell );
		GnollExile exile = new GnollExile();
		exile.pos = cell;
		GameScene.add( exile );
		Dungeon.observe();
		Travel.invalidate();
		if (Travel.step( Action.TRAVEL_ITEM, false ) == cell) fail.accept( "TRAVEL_ITEM steps onto a passive Gnoll Exile standing on a ration at "
				+ cell + ", and a step onto a mob is an attack" );
		exile.state = exile.HUNTING;
		Travel.invalidate();
		if (!Travel.passThrough( level )[ cell ]) fail.accept( "a hunting Gnoll Exile's cell is closed to travel, so travel no longer fights its way through" );
	}

	private static void checkSkeletonRemainsAreLeftAlone(){
		fresh();
		Level level = Dungeon.level;
		int cell = -1;
		for (int c = 0; c < level.length() && cell < 0; c++) if (level.distance( Dungeon.hero.pos, c ) >= 2 && open( c )) cell = c;
		if (cell < 0){
			fail.accept( "no open cell in view on depth 1 of " + SEED + ", so no remains could be placed" );
			return;
		}
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) heap.destroy();
		level.drop( new Food(), cell ).type = Heap.Type.SKELETON;
		Dungeon.observe();
		Travel.invalidate();
		int target = Travel.target( Action.TRAVEL_ITEM, false );
		boolean path = Travel.passThrough( level )[ cell ];
		Travel.rules = 3;
		Travel.invalidate();
		int before = Travel.target( Action.TRAVEL_ITEM, false );
		Travel.rules = Travel.RULES;
		Travel.invalidate();
		if (target >= 0 || path) fail.accept( "skeleton remains in view at " + cell + " are " + ( target >= 0 ? "a TRAVEL_ITEM target" : "open to travel paths" )
				+ ": a cursed item in them raises a wraith, which killed 34 of 500 teachers" );
		if (before != cell) fail.accept( "under travel rules 3 the remains at " + cell + " are not the TRAVEL_ITEM target (" + before
				+ "), so recordings made before this rule replay differently" );
	}

	private static void checkTravelStopsShortOfStairsItCannotTake(){
		fresh();
		Level level = Dungeon.level;
		int exit = level.getTransition( LevelTransition.Type.REGULAR_EXIT ).cell(), beside = -1;
		for (int d : PathFinder.NEIGHBOURS8) if (beside < 0 && level.passable[ exit + d ] && Actor.findChar( exit + d ) == null) beside = exit + d;
		java.util.Arrays.fill( level.visited, true );
		stand( beside );
		if (Travel.step( Action.TRAVEL_STAIRS, false ) != exit){
			fail.accept( "beside the known stairs TRAVEL_STAIRS does not step onto them, so this case measured nothing" );
			return;
		}
		GnollExile exile = new GnollExile();
		exile.pos = exit;
		GameScene.add( exile );
		Dungeon.observe();
		Travel.invalidate();
		if (Travel.step( Action.TRAVEL_STAIRS, false ) >= 0) fail.accept( "with a passive Gnoll Exile standing on the stairs TRAVEL_STAIRS still steps"
				+ " onto its cell: the step is an attack on it, or with the quest ghost there a talk that spends no time, 7 stalls in 1500 runs" );
		Actor.remove( exile );
		level.mobs.remove( exile );
		level.locked = true;
		Travel.invalidate();
		if (Travel.step( Action.TRAVEL_STAIRS, false ) >= 0) fail.accept( "on a sealed floor TRAVEL_STAIRS is still offered: the step into the"
				+ " locked exit spends no time, 10 stalls on floor 5 in 1500 runs" );
		level.locked = false;
	}
}
