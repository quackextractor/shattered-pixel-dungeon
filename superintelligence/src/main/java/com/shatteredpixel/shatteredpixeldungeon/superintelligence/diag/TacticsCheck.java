package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.Tactics;
import com.watabou.utils.PathFinder;

public class TacticsCheck {

	private static final int CHECKS = 13;
	private static final String[] SEEDS = { "TACT-A", "TACT-B", "TACT-C", "TACT-D", "TACT-E", "TACT-F", "TACT-G", "TACT-H", "TACT-I", "TACT-J" };

	private static SPDEnv env;

	public static void main( String[] args ){
		HeadlessServices.install( Scratch.dir( "tacticscheck" ) );
		HeadlessServices.disableSaving( true );
		env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );

		checkASwarmIsFoughtInAHall();
		checkADoorBuysASurpriseAttack();
		checkDanceAvoidsToxicGas();
		checkAFastEnemyIsNotDanced();
		checkAChargeIsDodged();
		checkAChargeIsDodgedTwoMovesAhead();
		checkCoverBreaksACharge();
		checkACorneredTeacherStepsOut();
		checkGooIsNotDanced();
		checkGooIsLuredOffWater();
		checkTheTeacherRestsBeforeABoss();

		checkAPlanIsOfferedAsAMacro();
		checkAnItemIsOfferedAsAMacro();
		System.exit( GateReport.report( "combat tactics", CHECKS ) );
	}

	private static int[] doorway(){
		Level level = Dungeon.level;
		int width = level.width();
		for (int c = 0; c < level.length(); c++){
			if (!Tactics.isDoor( level, c ) || !level.insideMap( c )) continue;
			for (int d : new int[]{ 1, -1, width, -width }){
				int a = c + d, b = c + 2 * d, m = c + 3 * d, past = c - d;
				if (past < 0 || m < 0 || m >= level.length()) continue;
				if (level.passable[ a ] && level.passable[ b ] && level.passable[ m ] && level.passable[ past ]
						&& Actor.findChar( a ) == null && Actor.findChar( m ) == null && Actor.findChar( past ) == null){
					return new int[]{ c, a, m, past };
				}
			}
		}
		return null;
	}

	private static int[] stage( HeroClass heroClass ){
		for (String seed : SEEDS){
			env.reset( seed, heroClass );
			int[] door = doorway();
			if (door == null) continue;
			java.util.Arrays.fill( Dungeon.level.visited, true );
			Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon );
			Dungeon.hero.pos = door[ 1 ];
			Dungeon.observe();
			return door;
		}
		GateReport.fail( "no seed of " + SEEDS.length + " has a clear doorway on floor 1" );
		return null;
	}

	private static void checkADoorBuysASurpriseAttack(){
		int[] door = stage( HeroClass.WARRIOR );
		if (door == null) return;
		placeHunting( new Gnoll(), door[ 2 ] );
		int before = Statistics.sneakAttacks;
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 14 && env.running() && Statistics.sneakAttacks == before; i++){
			Dungeon.hero.HP = Dungeon.hero.HT;
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
		}
		if (Statistics.sneakAttacks == before) GateReport.fail( "a gnoll chased the hero with a door beside it and no surprise attack landed in 14 steps; hero at " + Dungeon.hero.pos + " door " + door[ 0 ] );
	}

	private static void checkDanceAvoidsToxicGas(){
		int[] door = stage( HeroClass.WARRIOR );
		if (door == null) return;
		GameScene.add( Blob.seed( door[ 3 ], 200, ToxicGas.class ));
		env.step( Action.WAIT, 0 );
		placeHunting( new Gnoll(), door[ 2 ] );
		Dungeon.hero.HP = Dungeon.hero.HT;
		int gas = door[ 3 ];
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running(); i++){
			Action action = bot.act( env, secondary );
			if (action == null) break;
			int dest = target( action );
			if (dest == gas || Travel.harmful( Dungeon.level, dest )){
				GateReport.fail( "a door dance stepped onto toxic gas at " + dest + " while evading a gnoll" );
				return;
			}
			env.step( action, secondary[ 0 ] );
		}
	}

	private static void checkAPlanIsOfferedAsAMacro(){
		int[] door = stage( HeroClass.WARRIOR );
		if (door == null) return;
		placeHunting( new Gnoll(), door[ 2 ] );
		DescentBot bot = new DescentBot();
		env.step( Action.WAIT, 0 );
		int label = bot.label( env, com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy.HEAD_ACTION );
		float[] mask = env.actionMask().clone();
		bot.offerMacros( mask );
		Action step = bot.primitive( Action.TACTIC );
		if (label != Action.TACTIC.index || mask[ Action.TACTIC.index ] < 0.5f || mask[ Action.HUNT.index ] > 0.5f || step == null || !step.directional()){
			GateReport.fail( "a door dance was labelled " + label + " with step " + step + " and TACTIC offered " + mask[ Action.TACTIC.index ] );
		}
	}

	private static void checkAnItemIsOfferedAsAMacro(){
		env.reset( SEEDS[ 0 ], HeroClass.WARRIOR );
		Dungeon.hero.HP = 1;
		placeHunting( new Gnoll(), openCellInView( 3 ) );
		env.step( Action.WAIT, 0 );
		Dungeon.hero.HP = 1;
		DescentBot bot = new DescentBot();
		int label = bot.label( env, com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy.HEAD_ACTION );
		float[] mask = env.actionMask().clone();
		bot.offerMacros( mask );
		if (label != Action.ITEM.index || mask[ Action.ITEM.index ] < 0.5f || bot.primitive( Action.ITEM ) != Action.USE){
			GateReport.fail( "a dying hero with a waterskin was labelled " + label + " and ITEM offered " + mask[ Action.ITEM.index ] );
		}
	}

	private static void checkAFastEnemyIsNotDanced(){
		int[] door = stage( HeroClass.WARRIOR );
		if (door == null) return;
		Crab crab = new Crab();
		placeHunting( crab, door[ 2 ] );
		Action first = null;
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		int start = Dungeon.hero.pos;
		for (int i = 0; i < 6 && env.running() && !Dungeon.level.adjacent( crab.pos, Dungeon.hero.pos ); i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		first = bot.act( env, secondary );
		if (!first.directional() || crab.pos != Dungeon.hero.pos + first.dx + first.dy * Dungeon.level.width()){
			GateReport.fail( "a crab moves twice a turn and the teacher chose " + first + " beside it instead of hitting it; hero left " + start );
		}
	}

	private static void placeHunting( Mob mob, int cell ){
		mob.pos = cell;
		mob.state = mob.HUNTING;
		GameScene.add( mob, 0f );
		Dungeon.level.occupyCell( mob );
		Dungeon.observe();
	}

	private static int openCellInView( int least ){
		int hero = Dungeon.hero.pos;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (Dungeon.level.heroFOV[ c ] && Dungeon.level.passable[ c ] && Actor.findChar( c ) == null
					&& Dungeon.level.distance( hero, c ) >= least) return c;
		}
		return -1;
	}

	private static int hallWithin( int steps ){
		Level level = Dungeon.level;
		PathFinder.buildDistanceMap( Dungeon.hero.pos, level.passable, steps );
		for (int c = 0; c < level.length(); c++){
			if (PathFinder.distance[ c ] <= steps && level.visited[ c ] && Tactics.isHall( level, c )) return c;
		}
		return -1;
	}

	private static Goo gooBesideHero( int cellsAway ){
		for (String seed : SEEDS){
			env.reset( seed, HeroClass.WARRIOR );
			Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon );
			int hero = Dungeon.hero.pos;
			for (int c = 0; c < Dungeon.level.length(); c++){
				if (Dungeon.level.heroFOV[ c ] && Dungeon.level.passable[ c ] && Actor.findChar( c ) == null
						&& Dungeon.level.distance( hero, c ) == cellsAway && !Tactics.isDoor( Dungeon.level, c )){
					Goo goo = new Goo();
					placeHunting( goo, c );
					return goo;
				}
			}
		}
		GateReport.fail( "no seed has a free cell " + cellsAway + " from the hero, so Goo was not tested" );
		return null;
	}

	private static void checkAChargeIsDodged(){
		int hero = arena();
		if (hero < 0) return;
		Goo goo = gooInArena( hero - Dungeon.level.width(), 1 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		Action first = bot.act( env, secondary );
		if (Dungeon.level.distance( goo.pos, target( first )) != 2){
			GateReport.fail( "Goo began charging a triple-damage hit in open ground and the teacher chose " + first + " instead of backing off" );
			return;
		}
		env.step( first, secondary[ 0 ] );
		Action second = bot.act( env, secondary );
		if (goo.pumpedUp() == 0 || inChargeReach( goo.pos, target( second ))){
			GateReport.fail( "one move before the charge lands in open ground the teacher chose " + second + " (charge " + goo.pumpedUp()
					+ "), which stays in Goo's reach" );
		}
	}

	private static final int CHARGE_LINE = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID;

	private static boolean inChargeReach( int goo, int cell ){
		return Dungeon.level.distance( goo, cell ) <= 2 && new Ballistica( goo, cell, CHARGE_LINE ).collisionPos == cell
				&& new Ballistica( cell, goo, CHARGE_LINE ).collisionPos == goo;
	}

	private static int target( Action action ){
		return action.directional() ? Dungeon.hero.pos + action.dx + action.dy * Dungeon.level.width() : Dungeon.hero.pos;
	}

	private static int arena(){
		env.reset( SEEDS[ 0 ], HeroClass.WARRIOR );
		Level level = Dungeon.level;
		int width = level.width();
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon );
		for (Mob mob : new java.util.ArrayList<>( level.mobs )){
			Actor.remove( mob );
			level.mobs.remove( mob );
		}
		for (int c = 0; c < level.length(); c++){
			boolean clear = true;
			for (int dy = -3; dy <= 3 && clear; dy++){
				for (int dx = -3; dx <= 3 && clear; dx++){
					int n = c + dx + dy * width;
					clear = n >= 0 && n < level.length() && level.insideMap( n ) && n % width == c % width + dx && level.heaps.get( n ) == null
							&& level.getTransition( n ) == null && level.traps.get( n ) == null && level.plants.get( n ) == null;
				}
			}
			if (!clear) continue;
			for (int dy = -3; dy <= 3; dy++) for (int dx = -3; dx <= 3; dx++) Level.set( c + dx + dy * width, Terrain.EMPTY );
			java.util.Arrays.fill( level.visited, true );
			Dungeon.hero.HP = Dungeon.hero.HT = 1000;
			Dungeon.hero.pos = c;
			return c;
		}
		GateReport.fail( "no 7x7 block free of heaps, traps and stairs on floor 1 of " + SEEDS[ 0 ] + ", so no arena could be carved" );
		return -1;
	}

	private static Goo gooInArena( int cell, int pumped ){
		Goo goo = new Goo();
		goo.pos = cell;
		goo.state = goo.HUNTING;
		GameScene.add( goo, 1.5f );
		Dungeon.level.occupyCell( goo );
		try {
			java.lang.reflect.Field field = Goo.class.getDeclaredField( "pumpedUp" );
			field.setAccessible( true );
			field.setInt( goo, pumped );
		} catch (ReflectiveOperationException e){
			GateReport.fail( "pumpedUp could not be set: " + e );
		}
		Dungeon.observe();
		env.step( Action.WAIT, 0 );
		Travel.invalidate();
		return goo;
	}

	private static void checkAChargeIsDodgedTwoMovesAhead(){
		int hero = arena();
		if (hero < 0) return;
		int width = Dungeon.level.width(), wet = hero + width + 1;
		for (int wall : new int[]{ hero + width, hero + 2 * width - 2, hero + 2 * width - 1, hero + 2 * width }) Level.set( wall, Terrain.WALL );
		Level.set( wet, Terrain.WATER );
		Goo goo = gooInArena( hero - width, 1 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		Action first = bot.act( env, secondary );
		if (target( first ) != wet){
			GateReport.fail( "Goo began its charge with the hero's back to a wall; the only way out of its reach in two moves is through the"
					+ " water at " + wet + " and the teacher chose " + first + " toward " + target( first ) + ", a dead end" );
			return;
		}
		env.step( first, secondary[ 0 ] );
		Action second = bot.act( env, secondary );
		if (goo.pumpedUp() > 0 && inChargeReach( goo.pos, target( second ))){
			GateReport.fail( "one move before the charge lands the teacher chose " + second + ", which stays in Goo's reach" );
		}
	}

	private static void checkCoverBreaksACharge(){
		int hero = arena();
		if (hero < 0) return;
		int width = Dungeon.level.width();
		Level.set( hero - 1, Terrain.WALL );
		Goo goo = gooInArena( hero - width - 1, 2 );
		Action step = new DescentBot().act( env, new int[ 1 ] );
		if (!step.directional() || inChargeReach( goo.pos, target( step ))){
			GateReport.fail( "one move before the charge lands, with a wall to step behind, the teacher chose " + step
					+ " toward " + target( step ) + " and stayed in Goo's line" );
		}
	}

	private static void checkACorneredTeacherStepsOut(){
		int hero = arena();
		if (hero < 0) return;
		int width = Dungeon.level.width();
		Goo goo = gooInArena( hero - width + 1, 0 );
		Action open = new DescentBot().act( env, new int[ 1 ] );
		if (target( open ) != goo.pos){
			GateReport.fail( "in the open beside a Goo that is not charging the teacher chose " + open + " instead of hitting it" );
			return;
		}
		for (int dy = -3; dy <= 3; dy++){
			for (int dx = -3; dx <= 3; dx++) if (dx < 0 || dy > 0) Level.set( hero + dx + dy * width, Terrain.WALL );
		}
		Dungeon.observe();
		Travel.invalidate();
		Action cornered = new DescentBot().act( env, new int[ 1 ] );
		if (!cornered.directional() || target( cornered ) == goo.pos){
			GateReport.fail( "in a corner beside Goo, with no cell to dodge its next charge from, the teacher chose " + cornered
					+ " instead of stepping to open ground" );
		}
	}

	private static void checkGooIsNotDanced(){
		int[] door = stage( HeroClass.WARRIOR );
		if (door == null) return;
		Goo goo = new Goo();
		placeHunting( goo, door[ 2 ] );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && !Dungeon.level.adjacent( goo.pos, Dungeon.hero.pos ); i++){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
			if (Dungeon.hero.pos == door[ 0 ] || Dungeon.hero.pos == door[ 3 ]){
				GateReport.fail( "the teacher went through the door at " + door[ 0 ] + " to wait for Goo: a doorway leaves no room to dodge its charge" );
				return;
			}
		}
	}

	private static void checkGooIsLuredOffWater(){
		Goo goo = gooBesideHero( 1 );
		if (goo == null) return;
		Dungeon.level.water[ goo.pos ] = true;
		goo.HP = goo.HT - 20;
		env.step( Action.WAIT, 0 );
		Action action = new DescentBot().act( env, new int[ 1 ] );
		Dungeon.level.water[ goo.pos ] = false;
		int target = Dungeon.hero.pos + action.dx + action.dy * Dungeon.level.width();
		if (!action.directional() || target == goo.pos){
			GateReport.fail( "Goo stands on water healing 1 HP a turn and the teacher chose " + action + " instead of drawing it off" );
		}
	}

	private static Action teacherAt( int depth ){
		env.reset( SEEDS[ 0 ], HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food );
		java.util.Arrays.fill( Dungeon.level.visited, true );
		for (int c = 0; c < Dungeon.level.length(); c++) Dungeon.level.mapped[ c ] = true;
		Dungeon.level.heaps.clear();
		Dungeon.hero.HP = Dungeon.hero.HT * 8 / 10;
		int was = Dungeon.depth;
		env.step( Action.WAIT, 0 );
		Dungeon.depth = depth;
		Action action = new DescentBot().act( env, new int[ 1 ] );
		Dungeon.depth = was;
		return action;
	}

	private static void checkTheTeacherRestsBeforeABoss(){
		Action ordinary = teacherAt( 1 );
		Action boss = teacherAt( 4 );
		if (ordinary == Action.REST) GateReport.fail( "at 80% health on an ordinary floor the teacher rested with the stairs known" );
		if (boss != Action.REST) GateReport.fail( "at 80% health with Goo below the teacher chose " + boss + "; the floor seals once Goo wakes" );
	}

	private static void checkASwarmIsFoughtInAHall(){
		for (String seed : SEEDS){
			env.reset( seed, HeroClass.WARRIOR );
			if (Tactics.isHall( Dungeon.level, Dungeon.hero.pos ) || hallWithin( 8 ) < 0) continue;
			int cell = openCellInView( 3 );
			if (cell < 0) continue;
			Swarm swarm = new Swarm();
			placeHunting( swarm, cell );
			DescentBot bot = new DescentBot();
			int[] secondary = new int[ 1 ];
			for (int i = 0; i < 14 && env.running(); i++){
				Dungeon.hero.HP = Dungeon.hero.HT;
				if (Tactics.isHall( Dungeon.level, Dungeon.hero.pos )) return;
				env.step( bot.act( env, secondary ), secondary[ 0 ] );
			}
			GateReport.fail( seed + ": a swarm hunted the hero 3 cells away with a hall in reach and it stayed in the open" );
			return;
		}
		GateReport.fail( "no seed of " + SEEDS.length + " starts in a room with a hall in reach, so swarms were not tested" );
	}
}
