package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.StairPotential;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;

import java.util.ArrayList;
import java.util.List;

public class TravelCheck {

	private static final int CHECKS = 11 + TravelHazardCases.CHECKS;

	private static final String[] SEEDS = { "TRAVEL-A", "TRAVEL-B", "TRAVEL-C", "TRAVEL-D", "TRAVEL-E", "TRAVEL-F" };

	private static final List< String > failures = new ArrayList<>();

	public static void main( String[] args ){
		HeadlessServices.install( Scratch.dir( "travelcheck" ));
		HeadlessServices.disableSaving( true );

		checkUnseenStairsAreNotATarget();
		checkTravelOnlyStepsOntoKnownCells();
		checkTravellingAloneDescends();
		checkTravelNeverCrossesTheUpstairs();
		checkCachedTravelMatchesFresh();
		checkTravelFetchesASeenItem();
		checkAnItemOutOfSightIsNotATarget();
		checkTheTeacherCollects();
		checkARootedHeroIsOfferedNoMove();
		checkMagicalSleepIsNotAStall();
		checkKeyedChestsAreTravelTargets();
		TravelHazardCases.run( TravelCheck::fail );

		if (failures.isEmpty()){
			System.out.println( "[OK]     travel actions: " + CHECKS + " checks passed" );
		} else {
			System.out.println( "[ERROR]  travel actions: " + failures.size() + " of " + CHECKS + " checks failed" );
			for (String f : failures) System.out.println( "        " + f );
			System.exit( 1 );
		}
	}

	private static int seenCellAway( int least ){
		int hero = Dungeon.hero.pos;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (Dungeon.level.heroFOV[ c ] && Dungeon.level.passable[ c ] && !Dungeon.level.avoid[ c ]
					&& Dungeon.level.distance( hero, c ) >= least && Dungeon.level.heaps.get( c ) == null) return c;
		}
		return -1;
	}

	private static int rations(){
		int n = 0;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Item item : Dungeon.hero.belongings.backpack.items){
			if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food) n += item.quantity();
		}
		return n;
	}

	private static void checkARootedHeroIsOfferedNoMove(){
		SPDEnv env = fresh( SEEDS[ 0 ] );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots.class, 8f );
		env.step( Action.WAIT, 0 );
		for (Action a : Action.values()){
			boolean moves = a.directional() || a == Action.TRAVEL_EXPLORE || a == Action.TRAVEL_STAIRS || a == Action.TRAVEL_ITEM;
			if (moves && env.actionMask()[ a.index ] > 0.5f){
				fail( a + " is offered to a rooted hero, and it spends no time, so an episode stalls on it" );
				return;
			}
		}
	}

	private static void checkMagicalSleepIsNotAStall(){
		SPDEnv env = fresh( SEEDS[ 0 ] );
		Dungeon.hero.HP = 5;
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep.class );
		env.step( Action.WAIT, 0 );
		if (!env.running() || Dungeon.hero.HP < Dungeon.hero.HT){
			fail( "a hero put to sleep at 5 HP did not sleep to full: running " + env.running() + " HP " + Dungeon.hero.HP + " end " + env.endReason() );
		}
	}

	private static void checkTravelFetchesASeenItem(){
		SPDEnv env = fresh( SEEDS[ 0 ] );
		int cell = seenCellAway( 3 );
		if (cell < 0){
			fail( "no seen cell 3 away, so no fetch could be tested" );
			return;
		}
		Dungeon.level.drop( new com.shatteredpixel.shatteredpixeldungeon.items.food.Food(), cell );
		Dungeon.observe();
		int before = rations();
		for (int i = 0; i < 30 && env.running() && rations() == before; i++){
			env.step( env.actionMask()[ Action.TRAVEL_ITEM.index ] > 0.5f ? Action.TRAVEL_ITEM : Action.WAIT, 0 );
		}
		if (rations() <= before) fail( "TRAVEL_ITEM never fetched a ration lying in view " + cell );
	}

	private static void checkAnItemOutOfSightIsNotATarget(){
		for (String seed : SEEDS){
			SPDEnv env = fresh( seed );
			if (env.actionMask()[ Action.TRAVEL_ITEM.index ] < 0.5f) continue;
			com.shatteredpixel.shatteredpixeldungeon.items.Heap near = null;
			for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : Dungeon.level.heaps.valueList()){
				if (Dungeon.level.visited[ heap.pos ]) near = heap;
			}
			if (near == null) fail( seed + ": TRAVEL_ITEM is offered with no item seen, so the mask hands over where loot is" );
		}
	}

	private static void checkTheTeacherCollects(){
		SPDEnv env = fresh( SEEDS[ 0 ] );
		int cell = seenCellAway( 3 );
		if (cell < 0){
			fail( "no seen cell 3 away, so the teacher could not be tested" );
			return;
		}
		Dungeon.level.drop( new com.shatteredpixel.shatteredpixeldungeon.items.food.Food(), cell );
		Dungeon.observe();
		int before = rations();
		com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot bot = new com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 30 && env.running() && rations() == before; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (rations() <= before) fail( "DescentBot walked past a ration in view" );
	}

	private static void checkUnseenStairsAreNotATarget(){
		for (String seed : SEEDS){
			SPDEnv env = fresh( seed );
			int exit = StairPotential.exitCell( Dungeon.level );
			boolean known = exit >= 0 && (Dungeon.level.visited[ exit ] || Dungeon.level.mapped[ exit ]);
			if (!known && env.actionMask()[ Action.TRAVEL_STAIRS.index ] > 0.5f){
				fail( seed + ": TRAVEL_STAIRS is offered before the hero has seen the stairs at " + exit
						+ ", so the mask hands over where the exit is" );
				return;
			}
		}
		System.out.println( "  TRAVEL_STAIRS is masked until the stairs have been seen, " + SEEDS.length + " seeds" );
	}

	private static void checkTravelOnlyStepsOntoKnownCells(){
		int steps = 0;
		for (String seed : SEEDS){
			SPDEnv env = fresh( seed );
			for (int i = 0; i < 300 && env.running() && Dungeon.depth == 1; i++){
				if (env.mode() != EnvMode.WORLD || env.actionMask()[ Action.TRAVEL_EXPLORE.index ] < 0.5f) break;
				int before = Dungeon.hero.pos;
				boolean[] known = new boolean[ Dungeon.level.length() ];
				for (int c = 0; c < known.length; c++) known[ c ] = Dungeon.level.visited[ c ] || Dungeon.level.mapped[ c ];
				env.step( Action.TRAVEL_EXPLORE, 0 );
				if (!env.lastStepActed()){
					fail( seed + ": TRAVEL_EXPLORE was offered at " + before + " and refused" );
					return;
				}
				int after = Dungeon.hero.pos;
				if (after != before && Dungeon.depth == 1 && !known[ after ]){
					fail( seed + ": TRAVEL_EXPLORE walked " + before + " -> " + after + ", a cell the hero had never seen" );
					return;
				}
				steps++;
			}
		}
		if (steps == 0){
			fail( "TRAVEL_EXPLORE was never offered on a fresh floor, so this case measured nothing" );
			return;
		}
		System.out.println( "  " + steps + " TRAVEL_EXPLORE steps, every one accepted and onto a seen cell" );
	}

	private static void checkTravellingAloneDescends(){
		int descended = 0;
		StringBuilder detail = new StringBuilder();
		for (String seed : SEEDS){
			SPDEnv env = fresh( seed );
			int i = 0;
			for (; i < 3000 && env.running() && Dungeon.depth == 1; i++){
				if (env.mode() != EnvMode.WORLD){
					env.step( Action.CANCEL, 0 );
					continue;
				}
				float[] mask = env.actionMask();
				Action a = adjacentEnemy() && mask[ Action.INTERACT.index ] > 0.5f ? Action.INTERACT
						: mask[ Action.TRAVEL_STAIRS.index ] > 0.5f ? Action.TRAVEL_STAIRS
						: mask[ Action.TRAVEL_EXPLORE.index ] > 0.5f ? Action.TRAVEL_EXPLORE : Action.SEARCH;
				env.step( a, 0 );
			}
			if (Dungeon.depth > 1) descended++;
			detail.append( ' ' ).append( seed ).append( '=' ).append( Dungeon.depth > 1 ? "down@" + i : env.endReason().name() + "@" + i );
		}
		if (descended * 2 < SEEDS.length){
			fail( "fighting what is adjacent, else TRAVEL_STAIRS, else TRAVEL_EXPLORE, else SEARCH, descended on " + descended
					+ " of " + SEEDS.length + " seeds:" + detail );
			return;
		}
		System.out.println( "  travel alone descends on " + descended + " of " + SEEDS.length + " seeds:" + detail );
	}

	private static boolean adjacentEnemy(){
		for (Mob mob : Dungeon.hero.getVisibleEnemies()){
			if (mob.isAlive() && Dungeon.level.adjacent( mob.pos, Dungeon.hero.pos )) return true;
		}
		return false;
	}

	private static void checkTravelNeverCrossesTheUpstairs(){
		SPDEnv env = fresh( SEEDS[ 0 ] );
		if (!RewardFixtures.descend( env ) || !env.running()){
			fail( "could not reach depth 2 on " + SEEDS[ 0 ] + ", so this case measured nothing" );
			return;
		}
		env.step( Action.WAIT, 0 );
		LevelTransition up = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_ENTRANCE );
		for (int i = 0; i < 10 && env.running() && up != null && Dungeon.hero.pos == up.cell(); i++){
			env.step( env.mode() == EnvMode.WORLD ? RewardFixtures.legalMove( env ) : Action.CANCEL, 0 );
		}
		if (Dungeon.depth != 2 || up == null || Dungeon.hero.pos == up.cell()){
			fail( "the hero did not stand on depth 2 off its upstairs (depth " + Dungeon.depth + ", hero " + Dungeon.hero.pos + ", upstairs " + (up == null ? -1 : up.cell()) + "), so this case measured nothing" );
			return;
		}
		if (Travel.walkable( Dungeon.level )[ up.cell() ]){
			fail( "travel paths may cross the upstairs at " + up.cell() + ", so TRAVEL_EXPLORE climbs a floor"
					+ " (goexplore DEMO-3 did, depth 4 -> 3)" );
			return;
		}
		System.out.println( "  travel paths avoid the upstairs at " + up.cell() + " on depth 2" );
	}

	private static void checkCachedTravelMatchesFresh(){
		int decisions = 0;
		for (String seed : SEEDS){
			SPDEnv env = fresh( seed );
			java.util.Random rng = new java.util.Random( seed.hashCode() );
			float[] mask = new float[ env.actionMask().length ];
			for (int i = 0; i < 400 && env.running(); i++){
				if (env.mode() == EnvMode.WORLD){
					int[] cachedSteps = { Travel.step( Action.TRAVEL_STAIRS, false ), Travel.step( Action.TRAVEL_EXPLORE, false ) };
					boolean[] cached = Travel.passThrough( Dungeon.level );
					System.arraycopy( env.actionMask(), 0, mask, 0, mask.length );
					Travel.remember();
					boolean[] remembered = Travel.passThrough( Dungeon.level );
					Travel.invalidate();
					boolean[] fresh = Travel.passThrough( Dungeon.level );
					int[] freshSteps = { Travel.step( Action.TRAVEL_STAIRS, false ), Travel.step( Action.TRAVEL_EXPLORE, false ) };
					if (!java.util.Arrays.equals( cachedSteps, freshSteps )){
						fail( seed + " step " + i + ": a cached travel step " + java.util.Arrays.toString( cachedSteps )
								+ " differs from a fresh one " + java.util.Arrays.toString( freshSteps ));
						return;
					}
					if (!java.util.Arrays.equals( remembered, fresh )){
						fail( seed + " step " + i + ": remembering the gas the hero sees changed the travel map at the same moment" );
						return;
					}
					float[] freshMask = new float[ mask.length ];
					env.mapper().actionMask( env.mode(), freshMask );
					boolean sameMask = true;
					for (Action a : new Action[]{ Action.TRAVEL_STAIRS, Action.TRAVEL_EXPLORE }) sameMask &= mask[ a.index ] == freshMask[ a.index ];
					if (!java.util.Arrays.equals( cached, fresh ) || !sameMask){
						fail( seed + " step " + i + ": " + ( sameMask ? "the cached travel map differs from a fresh one"
								: "a travel action's mask bit differs from one rebuilt on a fresh travel map" ));
						return;
					}
					decisions++;
				}
				float[] zero = new float[ Math.max( env.actionMask().length, Math.max( env.slotMask().length, env.targetMask().length ))];
				int action = Policy.sample( java.util.Arrays.copyOf( zero, env.actionMask().length ), env.actionMask(), rng );
				int slot = Policy.sample( java.util.Arrays.copyOf( zero, env.slotMask().length ), env.slotMask(), rng );
				int target = Policy.sample( java.util.Arrays.copyOf( zero, env.targetMask().length ), env.targetMask(), rng );
				env.step( Action.values()[ action ], env.mode() == EnvMode.TARGETING ? target : slot );
			}
		}
		System.out.println( "  at " + decisions + " decisions over random play the cached travel map and the action mask"
				+ " equal fresh ones" );
	}

	private static SPDEnv fresh( String seed ){
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( seed, HeroClass.WARRIOR );
		return env;
	}

	private static void checkKeyedChestsAreTravelTargets(){
		int checked = 0;
		checked += keyedChest( com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.LOCKED_CHEST,
				new com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey( Dungeon.depth ));
		checked += keyedChest( com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CRYSTAL_CHEST,
				new com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey( Dungeon.depth ));
		if (checked != 2) fail( "a keyed chest could not be placed in view, so this case measured nothing" );
	}

	private static int keyedChest( com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type type,
			com.shatteredpixel.shatteredpixeldungeon.items.keys.Key key ){
		SPDEnv env = fresh( SEEDS[ 0 ] );
		int cell = seenCellAway( 3 );
		if (cell < 0) return 0;
		try {
			for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap
					: new java.util.ArrayList<>( Dungeon.level.heaps.valueList() )) heap.destroy();
			com.shatteredpixel.shatteredpixeldungeon.items.Heap chest = Dungeon.level.drop(
					new com.shatteredpixel.shatteredpixeldungeon.items.Gold( 10 ), cell );
			chest.type = type;
			chest.seen = true;
			Dungeon.observe();
			Travel.rules = Travel.RULES;
			if (!notATarget( cell, type, "with no key" )) return 0;
			com.shatteredpixel.shatteredpixeldungeon.items.keys.Key wrong = key
					instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey
					? new com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey( Dungeon.depth )
					: new com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey( Dungeon.depth );
			com.shatteredpixel.shatteredpixeldungeon.journal.Notes.add( wrong );
			boolean wrongClosed = notATarget( cell, type, "holding only a " + wrong.getClass().getSimpleName() );
			com.shatteredpixel.shatteredpixeldungeon.journal.Notes.remove( wrong );
			if (!wrongClosed) return 0;
			com.shatteredpixel.shatteredpixeldungeon.journal.Notes.add( key );
			Dungeon.branch = 1;
			boolean branchClosed = notATarget( cell, type, "holding its key off the main branch" );
			Dungeon.branch = 0;
			if (!branchClosed) return 0;
			Travel.rules = 4;
			if (!notATarget( cell, type, "holding its key under rules 4" )) return 0;
			Travel.rules = Travel.RULES;
			Travel.invalidate();
			int target = Travel.target( Action.TRAVEL_ITEM, false );
			int step = Travel.step( Action.TRAVEL_ITEM, false );
			boolean open = Travel.passThrough( Dungeon.level )[ cell ];
			if (target != cell || step < 0 || !open){
				fail( "holding a " + key.getClass().getSimpleName() + ", the " + type + " at " + cell + " is target " + target
						+ " with step " + step + " and its cell is " + ( open ? "walkable" : "closed" ));
				return 0;
			}
			for (int i = 0; i < 30 && env.running() && chest.type == type; i++){
				env.step( env.actionMask()[ Action.TRAVEL_ITEM.index ] > 0.5f ? Action.TRAVEL_ITEM : Action.WAIT, 0 );
			}
			if (chest.type == type){
				fail( "TRAVEL_ITEM reached nothing: the " + type + " at " + cell + " stayed closed after 30 steps with its key" );
				return 0;
			}
			return 1;
		} finally {
			Dungeon.branch = 0;
			Travel.rules = Travel.RULES;
			Travel.invalidate();
		}
	}

	private static boolean notATarget( int cell, com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type type, String why ){
		Travel.invalidate();
		int target = Travel.target( Action.TRAVEL_ITEM, false );
		boolean closed = !Travel.passThrough( Dungeon.level )[ cell ];
		if (target == cell || !closed){
			fail( why + ", the " + type + " at " + cell + " is target " + target + " and its cell is "
					+ ( closed ? "closed" : "walkable" ));
			return false;
		}
		return true;
	}

	private static void fail( String message ){
		failures.add( message );
	}
}
