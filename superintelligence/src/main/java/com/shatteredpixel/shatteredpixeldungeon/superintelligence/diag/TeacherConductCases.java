package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StatueRoom;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.scenario.RoomForcing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.EpisodeCollector;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;

import java.util.function.Consumer;

final class TeacherConductCases {

	static final int CHECKS = 30;

	private static final String SEED = "TEACHER-A";

	private static Consumer< String > fail;

	private TeacherConductCases(){}

	static void run( Consumer< String > report ){
		fail = report;
		checkAChargelessStaffStaysInHand();
		checkAPassiveExileIsLeftAlone( HeroClass.WARRIOR, 1, 1, "beside the hero" );
		checkAPassiveExileIsLeftAlone( HeroClass.HUNTRESS, 3, 4, "in the line of fire" );
		checkTheShotGoesToTheFoeNotTheExile();
		checkABetterWeaponIsEquipped();
		checkAnUnknownPotionIsDrunkOnlyInWater( true );
		checkAnUnknownPotionIsDrunkOnlyInWater( false );
		checkTheWayOutOfGasIsTheTactic();
		checkAnUpgradeUnlocksTheNextTier( true );
		checkAnUpgradeUnlocksTheNextTier( false );
		checkTheTeacherHealsEarlierAgainstABoss();
		checkAPiranhaIsLeftInItsWater();
		checkAKnownIdentifyScrollGoesToAnUnknownPotion();
		checkAKnownIdentifyScrollGoesToUnknownArmor();
		checkDewdropIsCollectedIntoAnEmptyWaterskin();
		checkATenguBombIsAvoided();
		checkTheGambleNeedsAFoeBeside();
		checkTheTeacherBuysFoodAndHealingFirst();
		checkABurningHeroGoesToWater();
		checkCalmChoicesAreTheHuntMacro();
		checkAnAttackIsTheTactic();
		checkTheActivePylonIsStruckWhileDm300IsSupercharged();
		checkACharmedHeroWaits();
		checkALockedRoomIsOpenedAndItsStatueLeftAlone();
		checkARangedFoeIsCharged( new DM100() );
		checkARangedFoeIsCharged( new Tengu() );
		checkTalentPointsAreSpent();
		checkTheTeacherPicksTheTalentItOpened();
		checkABossFloorIsExploredAtFullHealth();
		checkSearchWallsAreCardinalNeighbours();
	}

	private static void checkSearchWallsAreCardinalNeighbours(){
		fresh( HeroClass.WARRIOR );
		Level level = Dungeon.level;
		boolean observed = false;
		for (int c = 0; c < level.length() && !observed; c++){
			if (!level.passable[ c ]) continue;
			int wall = -1;
			for (int d : PathFinder.NEIGHBOURS4){
				int n = c + d;
				if (n >= 0 && n < level.length() && !level.passable[ n ]){ wall = n; break; }
			}
			if (wall >= 0) continue;
			for (int d : PathFinder.NEIGHBOURS8){
				if (Math.abs( d ) == 1 || Math.abs( d ) == level.width()) continue;
				int w = c + d;
				if (w >= 0 && w < level.length() && !level.passable[ w ]){
					level.visited[ w ] = true;
					level.mapped[ w ] = true;
					for (int d4 : PathFinder.NEIGHBOURS4){
						int n = c + d4;
						if (n >= 0 && n < level.length()){
							level.visited[ n ] = false;
							level.mapped[ n ] = false;
						}
					}
					observed = true;
					if (DescentBot.spot( level, c, new java.util.BitSet(), false )) fail.accept(
							"a wall diagonal to the search spot was marked searched; searching only checks field of view, so a hidden door there stays hidden" );
					break;
				}
			}
		}
		if (!observed) fail.accept( "no passable cell with a diagonal wall was found for the search check" );
	}

	private static void checkABossFloorIsExploredAtFullHealth(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Dungeon.hero.HP = Dungeon.hero.HT - 1;
		Dungeon.depth = 5;
		DescentBot bot = new DescentBot();
		bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.HUNT );
		Dungeon.depth = 1;
		if (step != Action.REST) fail.accept( "calm on a boss floor one HP short of full, the teacher's calm step is " + step
				+ ": it walked into Goo hurt, and lost Goo fights started at 36 of 43 HP against 43 of 45 in won ones" );
	}

	private static void checkTheTeacherPicksTheTalentItOpened(){
		boolean talent = EpisodeCollector.teacherPicksNext( Action.TACTIC, Action.TALENT );
		boolean item = EpisodeCollector.teacherPicksNext( Action.ITEM, Action.USE );
		boolean blow = EpisodeCollector.teacherPicksNext( Action.TACTIC, Action.MOVE_N );
		boolean own = EpisodeCollector.teacherPicksNext( Action.TALENT, Action.TALENT );
		if (!talent || !item || blow || own) fail.accept( "after a macro the teacher must pick the slot only when it opened an item or the"
				+ " talent menu: TACTIC->TALENT " + talent + ", ITEM->USE " + item + ", TACTIC->MOVE_N " + blow + ", the policy's own TALENT " + own
				+ ". With its own talent picks the policy read 5.065 against 5.188 on EVAL-0..1499" );
	}

	private static void checkTalentPointsAreSpent(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		hero.lvl = 3;
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && hero.pointsInTalent( Talent.IRON_WILL ) < 2; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (label != Action.TACTIC.index || hero.pointsInTalent( Talent.IRON_WILL ) != 2) fail.accept( "a level-3 Warrior with two talent points"
				+ " unspent: the teacher labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and after 6 steps Iron Will holds "
				+ hero.pointsInTalent( Talent.IRON_WILL ) + " of them: 88% of dead heroes had points unspent" );
	}

	private static void checkARangedFoeIsCharged( Mob foe ){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int cell = cellInLine( 3, 3 );
		if (cell < 0){
			fail.accept( "no open cell three away in the line of fire, so no " + foe.getClass().getSimpleName() + " could be placed" );
			return;
		}
		Mob dm = place( foe, cell, true );
		if (foe instanceof Tengu) Buff.affect( foe, Paralysis.class, 5f );
		env.step( Action.WAIT, 0 );
		int before = Dungeon.level.distance( Dungeon.hero.pos, dm.pos );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		int after = step != null && step.directional()
				? Dungeon.level.distance( Dungeon.hero.pos + step.dx + step.dy * Dungeon.level.width(), dm.pos ) : before;
		if (before > 1 && ( label != Action.TACTIC.index || after >= before )) fail.accept( "with a " + foe.getClass().getSimpleName() + " shooting from "
				+ before + " cells and nothing to shoot back with the teacher labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() )
				+ ": it waited for a foe that never closes (DM-100: 61 of 500 deaths; Tengu hits at accuracy 20 from range, 10 beside)" );
	}

	private static void checkAnAttackIsTheTactic(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		int cell = cellInLine( 1, 1 );
		if (cell < 0){
			fail.accept( "no open cell beside the hero, so no crab could be placed" );
			return;
		}
		Mob crab = place( new Crab(), cell, true );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		boolean strikes = step != null && step.directional()
				&& Dungeon.hero.pos + step.dx + step.dy * Dungeon.level.width() == crab.pos;
		if (label != Action.TACTIC.index || !strikes) fail.accept( "beside a hunting crab the teacher labels "
				+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and TACTIC resolves to " + step + ": with two foes beside it the"
				+ " trained policy struck a different one than the teacher 13% of the time, 26% in the last 10 steps before a death" );
	}

	private static void checkTheActivePylonIsStruckWhileDm300IsSupercharged(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		env.step( Action.WAIT, 0 );
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		int first = -1, second = -1;
		for (int c = 0; c < level.length(); c++){
			if (level.distance( hero.pos, c ) != 1 || !level.passable[ c ] || Actor.findChar( c ) != null
					|| level.heaps.get( c ) != null) continue;
			if (first < 0) first = c;
			else {
				second = c;
				break;
			}
		}
		if (first < 0 || second < 0){
			fail.accept( "no two open cells beside the hero, so DM-300 and its pylon could not be placed" );
			return;
		}
		DM300 dm = new DM300();
		dm.supercharged = true;
		place( dm, first, true );
		Pylon pylon = new Pylon();
		pylon.alignment = com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY;
		pylon.state = pylon.HUNTING;
		place( pylon, second, false );
		Buff.affect( hero, Invisibility.class, 5f );
		Dungeon.observe();
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		boolean strikesPylon = step != null && step.directional()
				&& hero.pos + step.dx + step.dy * level.width() == pylon.pos;
		if (label != Action.TACTIC.index || !strikesPylon) fail.accept( "beside supercharged DM-300 and an active pylon the teacher labels "
				+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and TACTIC resolves to " + step
				+ ": attacking the invulnerable DM-300 while its pylon drains health loses the fight" );
	}

	private static void checkACharmedHeroWaits(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		int cell = cellInLine( 1, 1 );
		if (cell < 0){
			fail.accept( "no open cell beside the hero, so no charmer could be placed" );
			return;
		}
		Mob crab = place( new Crab(), cell, true );
		Buff.affect( Dungeon.hero, Charm.class, 10f ).object = crab.id();
		env.step( Action.WAIT, 0 );
		Action action = new DescentBot().act( env, new int[ 1 ] );
		if (action != Action.WAIT) fail.accept( "charmed by the crab beside it the teacher chose " + action + ": a travel step into a foe it may"
				+ " not strike spends no time, and the episode stalls" );
	}

	private static void checkALockedRoomIsOpenedAndItsStatueLeftAlone(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		RoomForcing.special( StatueRoom.class ).run();
		if (RewardFixtures.descend( env )) env.step( Action.WAIT, 0 );
		Level level = Dungeon.level;
		StatueRoom room = null;
		if (Dungeon.depth == 2 && level instanceof RegularLevel){
			for (Room r : ((RegularLevel) level).rooms()) if (r instanceof StatueRoom) room = (StatueRoom) r;
		}
		int door = room == null ? -1 : level.pointToCell( room.entrance() ), outside = -1;
		for (int d : PathFinder.NEIGHBOURS4){
			if (door >= 0 && !room.inside( level.cellToPoint( door + d )) && level.passable[ door + d ]) outside = door + d;
		}
		Statue statue = null;
		for (Mob mob : new ArrayList<>( level.mobs )){
			if (mob instanceof Statue) statue = (Statue) mob;
			else if (!(mob instanceof NPC)){
				Actor.remove( mob );
				level.mobs.remove( mob );
			}
		}
		if (outside < 0 || statue == null || level.map[ door ] != Terrain.LOCKED_DOOR){
			fail.accept( "no locked statue room on depth 2 of " + SEED + ", so opening one could not be tested" );
			return;
		}
		for (Heap heap : new ArrayList<>( level.heaps.valueList() )) heap.destroy();
		for (int c = 0; c < level.length(); c++) level.visited[ c ] = !room.inside( level.cellToPoint( c ));
		Notes.add( new IronKey( Dungeon.depth ));
		ScrollOfTeleportation.appear( Dungeon.hero, outside );
		Dungeon.observe();
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && level.map[ door ] == Terrain.LOCKED_DOOR; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (level.map[ door ] == Terrain.LOCKED_DOOR){
			fail.accept( "holding its key beside a locked door for 6 steps the teacher left it shut: locked rooms hold the laboratory's"
					+ " strength potion and the library's scroll, and it reached floor 6 at 11.8 strength with 3.2 upgrades" );
			return;
		}
		for (int i = 0; i < 40 && env.running() && statue.state == statue.PASSIVE; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (statue.state != statue.PASSIVE || statue.HP < statue.HT) fail.accept( "inside the room it opened the teacher woke the statue (HP "
				+ statue.HP + " of " + statue.HT + "): it stands still until struck, and killed 27 of 500 heroes that struck it" );
	}

	private static void checkCalmChoicesAreTheHuntMacro(){
		for (int percent : new int[]{ 40, 100 }){
			SPDEnv env = fresh( HeroClass.WARRIOR );
			Dungeon.hero.HP = Dungeon.hero.HT * percent / 100;
			env.step( Action.WAIT, 0 );
			DescentBot bot = new DescentBot();
			int label = bot.label( env, Policy.HEAD_ACTION );
			Action step = bot.primitive( Action.HUNT );
			boolean right = percent == 40 ? step == Action.REST : step == Action.TRAVEL_ITEM || step == Action.TRAVEL_EXPLORE;
			if (label != Action.HUNT.index || !right) fail.accept( "calm at " + percent + "% health the teacher labels "
					+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and HUNT resolves to " + step + ": resting and travelling"
					+ " are where the policy leaves the teacher (88-92% agreement against 99% on a macro), so they are offered as HUNT" );
		}
	}

	private static void checkABurningHeroGoesToWater(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		int pool = cellInLine( 3, 3 );
		if (pool < 0){
			fail.accept( "no open cell three away from the hero, so no water could be placed for a burning hero" );
			return;
		}
		Level.set( pool, Terrain.WATER );
		Buff.affect( hero, Burning.class ).reignite( hero );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 4 && env.running() && !Dungeon.level.water[ hero.pos ]; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (label != Action.TACTIC.index || !Dungeon.level.water[ hero.pos ]) fail.accept( "burning, with water three cells off, the teacher labelled "
				+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and after 4 steps stands " + Dungeon.level.distance( hero.pos, pool )
				+ " from the water: 38 of 40 burning deaths died with the fire still on them" );
	}

	private static int held( Class< ? extends Item > type ){
		int count = 0;
		for (Item item : Dungeon.hero.belongings.backpack.items) if (type.isInstance( item )) count += item.quantity();
		return count;
	}

	private static void checkAKnownIdentifyScrollGoesToAnUnknownPotion(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		PotionOfHaste potion = new PotionOfHaste();
		potion.collect();
		ScrollOfIdentify scroll = new ScrollOfIdentify();
		scroll.identify();
		scroll.collect();
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && !potion.isKnown(); i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (!potion.isKnown() || held( PotionOfHaste.class ) != 1) fail.accept( "holding a known scroll of identify and an unknown potion for 6"
				+ " steps the teacher left the potion " + ( potion.isKnown() ? "known but gone" : "unknown" ) + " (" + held( ScrollOfIdentify.class )
				+ " scroll left): it meets its potions by drinking them when dying" );
	}

	private static void checkAKnownIdentifyScrollGoesToUnknownArmor(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		LeatherArmor armor = new LeatherArmor();
		armor.collect();
		ScrollOfIdentify scroll = new ScrollOfIdentify();
		scroll.identify();
		scroll.collect();
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && !armor.isIdentified(); i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (!armor.isIdentified() || held( LeatherArmor.class ) != 1) fail.accept( "holding a known scroll of identify and unknown armor for 6"
				+ " steps the teacher left the armor " + ( armor.isIdentified() ? "known but gone" : "unknown" ) + " (" + held( ScrollOfIdentify.class )
				+ " scroll left): it equips its gear before identifying it" );
	}

	private static void checkDewdropIsCollectedIntoAnEmptyWaterskin(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		Waterskin skin = hero.belongings.getItem( Waterskin.class );
		if (skin == null){
			fail.accept( "a fresh Warrior has no waterskin, so dew collection could not be tested" );
			return;
		}
		for (Mob mob : new ArrayList<>( Dungeon.level.mobs )){
			Actor.remove( mob );
			Dungeon.level.mobs.remove( mob );
		}
		Level level = Dungeon.level;
		int cell = -1;
		for (int c = 0; c < level.length(); c++){
			if (level.distance( hero.pos, c ) == 1 && level.passable[ c ] && !level.water[ c ]
					&& Actor.findChar( c ) == null && level.heaps.get( c ) == null){
				cell = c;
				break;
			}
		}
		if (cell < 0){
			fail.accept( "no open cell beside the hero, so dew could not be placed" );
			return;
		}
		Heap heap = new Heap();
		heap.pos = cell;
		heap.type = Heap.Type.HEAP;
		heap.items.add( new Dewdrop() );
		level.heaps.put( cell, heap );
		Dungeon.depth = 20;
		Dungeon.observe();
		int before = skin.volume();
		if (skin.isFull()){
			fail.accept( "a fresh Warrior's waterskin is already full, so dew collection could not be tested" );
			return;
		}
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && skin.volume() <= before; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (skin.volume() <= before) fail.accept( "a dewdrop beside the hero with an empty waterskin stayed on the floor: the teacher"
				+ " never picks dew, and its healing potions ran out before the deep floors" );
	}

	private static void checkATenguBombIsAvoided(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		env.step( Action.WAIT, 0 );
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		int far = -1, bombCell = -1;
		for (int c = 0; c < level.length(); c++){
			if (!level.passable[ c ] || Actor.findChar( c ) != null) continue;
			int d = level.distance( hero.pos, c );
			if (d == 3 && far < 0) far = c;
			if (d == 2 && bombCell < 0) bombCell = c;
		}
		if (far < 0 || bombCell < 0){
			fail.accept( "no open cells two or three away from the hero, so no Tengu bomb could be placed" );
			return;
		}
		Tengu tengu = new Tengu();
		place( tengu, far, true );
		Buff.affect( tengu, Tengu.BombAbility.class ).bombPos = bombCell;
		Dungeon.observe();
		Action action = new DescentBot().act( env, new int[ 1 ] );
		if (action == null || !action.directional()){
			fail.accept( "a Tengu bomb about to land beside the hero, the teacher chose " + action + " instead of moving clear" );
			return;
		}
		PathFinder.buildDistanceMap( bombCell, BArray.not( level.solid, null ), 2 );
		int dest = hero.pos + action.dx + action.dy * level.width();
		if (dest < 0 || dest >= level.length() || PathFinder.distance[ dest ] < Integer.MAX_VALUE){
			fail.accept( "a Tengu bomb about to land beside the hero, the teacher moved to " + dest + " inside its blast" );
		}
	}

	private static Action dyingNearARat( int least, int most ){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon || i instanceof PotionOfHealing );
		new PotionOfHaste().collect();
		hero.HP = hero.HT / 5;
		int cell = cellInLine( least, most );
		if (cell < 0) return null;
		place( new Rat(), cell, true );
		env.step( Action.WAIT, 0 );
		return new DescentBot().act( env, new int[ 1 ] );
	}

	private static void checkTheGambleNeedsAFoeBeside(){
		Action beside = dyingNearARat( 1, 1 ), far = dyingNearARat( 4, 5 );
		if (beside == null || far == null){
			fail.accept( "no open cell for a rat beside and four away from the hero, so the potion gamble could not be tested" );
			return;
		}
		if (beside != Action.USE) fail.accept( "at a fifth of its health with a rat beside it and only an unknown potion the teacher chose "
				+ beside + ": the gamble finds healing more often than it kills" );
		if (far == Action.USE) fail.accept( "at a fifth of its health with a rat four cells off the teacher drank an unknown potion:"
				+ " 24 of 41 burning deaths were that drink" );
	}

	private static void checkTheTeacherBuysFoodAndHealingFirst(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		Dungeon.level.activateTransition( hero, new LevelTransition( Dungeon.level, hero.pos, LevelTransition.Type.REGULAR_EXIT, 6, 0,
				LevelTransition.Type.REGULAR_ENTRANCE ));
		env.step( Action.WAIT, 0 );
		Level level = Dungeon.level;
		ShopRoom shop = null;
		if (Dungeon.depth == 6 && level instanceof RegularLevel){
			for (Room room : ((RegularLevel) level).rooms()) if (room instanceof ShopRoom) shop = (ShopRoom) room;
		}
		int price = 0, rations = 0, potions = 0;
		for (Heap heap : level.heaps.valueList()){
			if (heap.type != Heap.Type.FOR_SALE || !(heap.peek() instanceof SmallRation || heap.peek() instanceof PotionOfHealing)) continue;
			price += Shopkeeper.sellPrice( heap.peek() );
			if (heap.peek() instanceof SmallRation) rations++;
			else potions++;
		}
		if (shop == null || rations == 0 || potions == 0){
			fail.accept( "depth 6 of " + SEED + " has no shop selling rations and a healing potion, so buying could not be tested" );
			return;
		}
		for (Mob mob : new ArrayList<>( level.mobs )){
			if (mob instanceof NPC) continue;
			Actor.remove( mob );
			level.mobs.remove( mob );
		}
		hero.belongings.backpack.items.removeIf( i -> i instanceof Food );
		Dungeon.gold = price;
		int door = level.pointToCell( shop.entrance() ), inside = -1;
		for (int d : PathFinder.NEIGHBOURS4) if (shop.inside( level.cellToPoint( door + d ))) inside = door + d;
		ScrollOfTeleportation.appear( hero, inside );
		Dungeon.observe();
		env.step( Action.WAIT, 0 );
		int healing = held( PotionOfHealing.class );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		if (label != Action.TACTIC.index) fail.accept( "the teacher's first step toward a shop item is labelled "
				+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + ", not TACTIC: a plain move is a label the policy has to learn"
				+ " cell by cell, and it takes TACTIC whenever it is offered" );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 80 && env.running() && Dungeon.gold > 0; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (held( SmallRation.class ) < rations || held( PotionOfHealing.class ) < healing + potions){
			fail.accept( "in a shop with exactly the gold for its " + rations + " rations and " + potions + " healing potion, and no food, the"
					+ " teacher holds " + held( SmallRation.class ) + " rations, " + ( held( PotionOfHealing.class ) - healing )
					+ " more healing and " + Dungeon.gold + " of " + price + " gold after 80 steps: it buys whatever its path crosses" );
		}
	}

	private static void checkAPiranhaIsLeftInItsWater(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		int cell = cellInLine( 1, 1 );
		if (cell < 0){
			fail.accept( "no open cell beside the hero, so a piranha could not be placed" );
			return;
		}
		Level.set( cell, Terrain.WATER );
		Mob piranha = place( new Piranha(), cell, true );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 3 && env.running() && Dungeon.level.adjacent( Dungeon.hero.pos, piranha.pos ); i++){
			Action action = bot.act( env, secondary );
			if (action.directional() && Dungeon.hero.pos + action.dx + action.dy * Dungeon.level.width() == piranha.pos){
				fail.accept( "beside a piranha in its water the teacher's step " + ( i + 1 ) + " struck it: it cannot follow onto land,"
						+ " and it out-bites every hero on these floors" );
				return;
			}
			env.step( action, secondary[ 0 ] );
		}
		if (Dungeon.level.adjacent( Dungeon.hero.pos, piranha.pos )) fail.accept( "after 3 teacher steps the hero still stands beside a piranha's water" );
	}

	private static void checkAnUpgradeUnlocksTheNextTier( boolean withArmour ){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		hero.STR = 11;
		Shortsword sword = new Shortsword();
		sword.identify();
		sword.collect();
		LeatherArmor leather = new LeatherArmor();
		leather.identify();
		if (withArmour) leather.collect();
		new ScrollOfUpgrade().collect();
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		Item wanted = withArmour ? leather : sword;
		for (int i = 0; i < 16 && env.running() && hero.belongings.armor() != wanted && hero.belongings.weapon() != wanted; i++){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
		}
		if (hero.belongings.armor() != wanted && hero.belongings.weapon() != wanted){
			fail.accept( "at 11 strength, carrying " + ( withArmour ? "leather armour and a shortsword" : "a shortsword" ) + " that need 12 and"
					+ " one upgrade scroll, the teacher did not spend the scroll to unlock the " + wanted.getClass().getSimpleName()
					+ ": it wears " + hero.belongings.armor().getClass().getSimpleName() + " +" + hero.belongings.armor().level() + " and holds "
					+ hero.belongings.weapon().getClass().getSimpleName() + " +" + hero.belongings.weapon().level() );
		}
	}

	private static Action besideHurt( Mob mob ){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Dungeon.hero.HP = Dungeon.hero.HT * 45 / 100;
		new PotionOfHealing().collect();
		int cell = cellInLine( 1, 1 );
		if (cell < 0) return null;
		place( mob, cell, true );
		env.step( Action.WAIT, 0 );
		return new DescentBot().act( env, new int[ 1 ] );
	}

	private static void checkTheTeacherHealsEarlierAgainstABoss(){
		Action boss = besideHurt( new Goo() ), rat = besideHurt( new Rat() );
		if (boss == null || rat == null){
			fail.accept( "no open cell beside the hero, so healing against a boss could not be tested" );
			return;
		}
		if (boss != Action.USE) fail.accept( "at 45% health beside a hunting Goo, holding a healing potion, the teacher chose " + boss
				+ ": Goo's charged hit takes more than the third of health it waits for" );
		if (rat == Action.USE) fail.accept( "at 45% health beside a rat the teacher drank its healing potion" );
	}

	private static void checkTheWayOutOfGasIsTheTactic(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		GameScene.add( Blob.seed( Dungeon.hero.pos, 200, ToxicGas.class ));
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		if (label != Action.TACTIC.index || step == null || !step.directional()) fail.accept( "standing in toxic gas with no foe in view the"
				+ " teacher labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and TACTIC resolves to " + step
				+ ": the step out of the gas must be the tactic, because the policy sees no gas to pick a direction by" );
	}

	private static void checkABetterWeaponIsEquipped(){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		hero.STR = 12;
		Shortsword sword = new Shortsword();
		sword.identify();
		sword.collect();
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 12 && env.running() && hero.belongings.weapon() != sword; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (hero.belongings.weapon() != sword) fail.accept( "a tier-2 shortsword the Warrior has the strength for stayed in the pack for 12"
				+ " teacher steps; it still holds " + hero.belongings.weapon() );
	}

	private static void checkAnUnknownPotionIsDrunkOnlyInWater( boolean water ){
		SPDEnv env = fresh( HeroClass.WARRIOR );
		Hero hero = Dungeon.hero;
		PotionOfHaste potion = new PotionOfHaste();
		if (potion.isKnown()){
			fail.accept( "a fresh Warrior already knows the potion of haste, so identifying by drinking could not be tested" );
			return;
		}
		potion.collect();
		if (water) Level.set( hero.pos, Terrain.WATER );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running(); i++){
			boolean wet = Dungeon.level.water[ hero.pos ];
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
			if (hero.belongings.getItem( PotionOfHaste.class ) != null) continue;
			if (!wet) fail.accept( "the teacher drank an unknown potion on dry ground on step " + ( i + 1 )
					+ ": only water puts out the fire one of them starts" );
			return;
		}
		if (water) fail.accept( "calm, at full health and standing in water, the teacher kept an unknown potion for 6 steps;"
				+ " it then meets it for the first time when dying" );
	}

	private static int provokedAt( SPDEnv env, GnollExile exile, int steps ){
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 1; i <= steps && env.running(); i++){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
			if (exile.state != exile.PASSIVE || exile.HP < exile.HT) return i;
		}
		return -1;
	}

	private static void checkAPassiveExileIsLeftAlone( HeroClass heroClass, int least, int most, String where ){
		SPDEnv env = fresh( heroClass );
		int cell = cellInLine( least, most );
		if (cell < 0){
			fail.accept( "no open cell " + where + ", so a Gnoll Exile could not be placed" );
			return;
		}
		GnollExile exile = (GnollExile) place( new GnollExile(), cell, false );
		env.step( Action.WAIT, 0 );
		int at = provokedAt( env, exile, 40 );
		if (at >= 0) fail.accept( "a passive Gnoll Exile " + where + " was provoked by the " + heroClass + " teacher's step " + at
				+ " (state " + ( exile.state == exile.PASSIVE ? "passive" : "hostile" ) + ", HP " + exile.HP + " of " + exile.HT
				+ "): it fights only once attacked" );
	}

	private static void checkTheShotGoesToTheFoeNotTheExile(){
		SPDEnv env = fresh( HeroClass.HUNTRESS );
		int near = cellInLine( 2, 2 );
		if (near < 0){
			fail.accept( "no open cell two away in the line of fire, so a Gnoll Exile could not be placed" );
			return;
		}
		GnollExile exile = (GnollExile) place( new GnollExile(), near, false );
		int far = cellInLine( 4, 5 );
		if (far < 0){
			fail.accept( "no open cell four away in the line of fire, so no foe could be placed behind the Gnoll Exile" );
			return;
		}
		Mob rat = place( new Rat(), far, true );
		env.step( Action.WAIT, 0 );
		int at = provokedAt( env, exile, 8 );
		if (at >= 0) fail.accept( "with a hunting rat further off, the teacher's step " + at + " hit the passive Gnoll Exile nearer by:"
				+ " the aim went to the nearest foe, not the one it chose to shoot" );
		else if (rat.isAlive() && rat.HP == rat.HT) fail.accept( "the rat behind the Gnoll Exile was never hurt, so the aim was not tested" );
	}

	static SPDEnv fresh( HeroClass heroClass ){
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( SEED, heroClass );
		Dungeon.hero.HP = Dungeon.hero.HT = 1000;
		return env;
	}

	static int cellInLine( int least, int most ){
		Hero hero = Dungeon.hero;
		for (int c = 0; c < Dungeon.level.length(); c++){
			int distance = Dungeon.level.distance( hero.pos, c );
			if (distance < least || distance > most || !Dungeon.level.heroFOV[ c ] || !Dungeon.level.passable[ c ]) continue;
			if (Dungeon.level.avoid[ c ] || Actor.findChar( c ) != null || Dungeon.level.heaps.get( c ) != null) continue;
			if (new Ballistica( hero.pos, c, Ballistica.PROJECTILE ).collisionPos == c) return c;
		}
		return -1;
	}

	static Mob place( Mob mob, int cell, boolean hunting ){
		mob.pos = cell;
		GameScene.add( mob );
		if (hunting){
			mob.aggro( Dungeon.hero );
			mob.state = mob.HUNTING;
		}
		Dungeon.observe();
		return mob;
	}

	private static void checkAChargelessStaffStaysInHand(){
		SPDEnv env = fresh( HeroClass.MAGE );
		if (!(Dungeon.hero.belongings.weapon() instanceof MagesStaff)){
			fail.accept( "a fresh Mage holds " + Dungeon.hero.belongings.weapon() + ", so the staff could not be tested" );
			return;
		}
		MagesStaff staff = (MagesStaff) Dungeon.hero.belongings.weapon();
		staff.wand().curCharges = 0;
		staff.wand().partialCharge = 0f;
		int cell = cellInLine( 3, 4 );
		if (cell < 0){
			fail.accept( "no open cell three away in the line of fire, so the staff could not be tested" );
			return;
		}
		place( new Rat(), cell, true );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running(); i++){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
			if (Dungeon.hero.belongings.weapon() != staff){
				fail.accept( "with no charge left and a rat in the line of fire the teacher's step " + ( i + 1 ) + " took the staff out of"
						+ " the Mage's hand: a zap is not offered without charge, so USE falls through to unequip" );
				return;
			}
		}
	}
}
