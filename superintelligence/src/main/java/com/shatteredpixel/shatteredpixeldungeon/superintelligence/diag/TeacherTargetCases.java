package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;
import com.watabou.utils.PathFinder;

import java.util.function.Consumer;

final class TeacherTargetCases {

	static final int CHECKS = 6;

	private TeacherTargetCases(){}

	static void run( Consumer< String > fail ){
		necromancerBeforeSkeleton( fail );
		mageSwapsToAWeaponAgainstABoss( fail );
		focusFire( fail );
		focusFireTies( fail );
		guardedSkeletonIsAttackedWhenWalledOff( fail );
		mageKeepsTheStaffOutsideABossFight( fail );
	}

	private static void focusFire( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int fullCell = TeacherConductCases.cellInLine( 1, 1 );
		if (fullCell < 0){
			fail.accept( "no open cell beside the hero, so two rats could not be placed" );
			return;
		}
		Mob full = TeacherConductCases.place( new Rat(), fullCell, true );
		full.state = full.PASSIVE;
		full.HP = full.HT;
		int weakCell = TeacherConductCases.cellInLine( 1, 1 );
		if (weakCell < 0){
			fail.accept( "no second open cell beside the hero, so the one-hit rat could not be placed" );
			return;
		}
		Mob weak = TeacherConductCases.place( new Rat(), weakCell, true );
		weak.state = weak.PASSIVE;
		weak.HP = 1;
		if (full.HP <= weak.HP){
			fail.accept( "the two rats did not land as a full one and a one-hit one beside the hero" );
			return;
		}
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		int width = Dungeon.level.width();
		int landed = step != null && step.directional()
				? Dungeon.hero.pos + step.dx + step.dy * width : Dungeon.hero.pos;
		if (label != Action.TACTIC.index || landed != weak.pos){
			fail.accept( "beside two rats, one at 1 of " + weak.HT + " health and one at " + full.HP + " of " + full.HT
					+ ", the teacher labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() )
					+ " and its step lands at " + landed + " instead of the one-hit rat at " + weak.pos );
		}
	}

	private static void focusFireTies( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int first = TeacherConductCases.cellInLine( 1, 1 );
		if (first < 0){
			fail.accept( "no open cell beside the hero, so a tie between two rats could not be tested" );
			return;
		}
		Mob placeholder = TeacherConductCases.place( new Rat(), first, false );
		int second = TeacherConductCases.cellInLine( 1, 1 );
		Actor.remove( placeholder );
		Dungeon.level.mobs.remove( placeholder );
		if (second < 0){
			fail.accept( "no second open cell beside the hero, so a tie between two rats could not be tested" );
			return;
		}
		int low = Math.min( first, second ), high = Math.max( first, second );
		Mob higher = TeacherConductCases.place( new Rat(), high, true );
		higher.state = higher.PASSIVE;
		higher.HP = higher.HT;
		Mob lower = TeacherConductCases.place( new Rat(), low, true );
		lower.state = lower.PASSIVE;
		lower.HP = lower.HT;
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		int width = Dungeon.level.width();
		int landed = step != null && step.directional()
				? Dungeon.hero.pos + step.dx + step.dy * width : Dungeon.hero.pos;
		if (label != Action.TACTIC.index || landed != low){
			fail.accept( "beside two rats at equal health the teacher labels "
					+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and its step lands at " + landed
					+ " instead of the lower cell " + low + " (the other is " + high + ")" );
		}
	}

	private static void necromancerBeforeSkeleton( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int skeletonCell = TeacherConductCases.cellInLine( 1, 1 );
		int necroCell = TeacherConductCases.cellInLine( 2, 2 );
		if (skeletonCell < 0 || necroCell < 0){
			fail.accept( "no open cell beside the hero and another two cells off in line of sight, so a necromancer"
					+ " and its skeleton could not be placed" );
			return;
		}
		Mob skeleton = TeacherConductCases.place( new Necromancer.NecroSkeleton(), skeletonCell, true );
		skeleton.state = skeleton.PASSIVE;
		Mob necromancer = TeacherConductCases.place( new Necromancer(), necroCell, true );
		necromancer.state = necromancer.PASSIVE;
		necromancer.HP = necromancer.HT = 100;
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		int width = Dungeon.level.width();
		int necroCell0 = necromancer.pos;
		int landed = step != null && step.directional()
				? Dungeon.hero.pos + step.dx + step.dy * width : Dungeon.hero.pos;
		if (label != Action.TACTIC.index || step == null || !step.directional()
				|| landed == skeleton.pos
				|| Dungeon.level.distance( landed, necroCell0 ) >= Dungeon.level.distance( Dungeon.hero.pos, necroCell0 )){
			fail.accept( "beside a necromancer's skeleton with the necromancer two cells off, the teacher labels "
					+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and TACTIC resolves to " + step
					+ ": it hit the skeleton, which the necromancer raises again, instead of the necromancer" );
			return;
		}
		int[] secondary = new int[ 1 ];
		int skeletonHp = skeleton.HP;
		for (int i = 0; i < 20 && env.running() && necromancer.HP == necromancer.HT; i++){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
		}
		if (necromancer.HP == necromancer.HT || skeleton.HP < skeletonHp){
			fail.accept( "with the necromancer two cells off the teacher reached it but left the necromancer at "
					+ necromancer.HP + " of " + necromancer.HT + " and the skeleton at " + skeleton.HP + " of " + skeleton.HT
					+ " after 20 steps" );
			return;
		}
		adjacentNecromancerIsHitFirst( fail );
	}

	private static void adjacentNecromancerIsHitFirst( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int skeletonCell = TeacherConductCases.cellInLine( 1, 1 );
		if (skeletonCell < 0){
			fail.accept( "no open cell beside the hero, so the adjacent necromancer could not be tested" );
			return;
		}
		Mob skeleton = TeacherConductCases.place( new Necromancer.NecroSkeleton(), skeletonCell, true );
		skeleton.state = skeleton.PASSIVE;
		int necroCell = TeacherConductCases.cellInLine( 1, 1 );
		if (necroCell < 0){
			fail.accept( "no second open cell beside the hero, so the adjacent necromancer could not be tested" );
			return;
		}
		Mob necromancer = TeacherConductCases.place( new Necromancer(), necroCell, true );
		necromancer.state = necromancer.PASSIVE;
		necromancer.HP = necromancer.HT = 100;
		int ratCell = TeacherConductCases.cellInLine( 1, 1 );
		if (ratCell < 0){
			fail.accept( "no third open cell beside the hero, so the lower-health foe could not be placed" );
			return;
		}
		Mob rat = TeacherConductCases.place( new Rat(), ratCell, true );
		rat.state = rat.PASSIVE;
		rat.HP = 1;
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		int width = Dungeon.level.width();
		int landed = step != null && step.directional()
				? Dungeon.hero.pos + step.dx + step.dy * width : Dungeon.hero.pos;
		if (label != Action.TACTIC.index || landed != necromancer.pos){
			fail.accept( "beside an adjacent necromancer and a rat at 1 of " + rat.HT + " health, the teacher labels "
					+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and its step lands at " + landed
					+ " instead of the necromancer at " + necromancer.pos );
		}
	}

	private static void mageSwapsToAWeaponAgainstABoss( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.MAGE );
		Hero hero = Dungeon.hero;
		hero.STR = 13;
		Shortsword sword = new Shortsword();
		sword.identify();
		sword.collect();
		int cell = TeacherConductCases.cellInLine( 1, 1 );
		if (cell < 0 || !(hero.belongings.weapon() instanceof MagesStaff)){
			fail.accept( "a fresh Mage holds " + hero.belongings.weapon() + " with open cell " + cell
					+ ", so the boss weapon swap could not be tested" );
			return;
		}
		TeacherConductCases.place( new Goo(), cell, true );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 8 && env.running() && hero.belongings.weapon() != sword; i++){
			env.step( bot.act( env, secondary ), secondary[ 0 ] );
		}
		if (hero.belongings.weapon() != sword){
			fail.accept( "beside a hunting Goo, carrying a tier-2 shortsword the Mage has the strength for, the teacher"
					+ " kept " + hero.belongings.weapon() + " for 8 steps: the staff's melee is tier-1 and Goo is not a"
					+ " foe to swing it at" );
		}
	}

	private static void mageKeepsTheStaffOutsideABossFight( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.MAGE );
		Hero hero = Dungeon.hero;
		hero.STR = 13;
		if (!(hero.belongings.weapon() instanceof MagesStaff)){
			fail.accept( "a fresh Mage holds " + hero.belongings.weapon() + ", so the staff could not be tested" );
			return;
		}
		MagesStaff staff = (MagesStaff) hero.belongings.weapon();
		staff.wand().curCharges = 0;
		staff.wand().partialCharge = 0f;
		hero.belongings.backpack.items.clear();
		Shortsword sword = new Shortsword();
		sword.identify();
		sword.collect();
		new PotionOfHealing().collect();
		int cell = TeacherConductCases.cellInLine( 1, 1 );
		if (cell < 0){
			fail.accept( "no open cell beside the hero, so the rat could not be placed" );
			return;
		}
		TeacherConductCases.place( new Rat(), cell, true );
		env.step( Action.WAIT, 0 );
		env.step( Action.OPEN_INVENTORY, 0 );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		Action action = bot.act( env, secondary );
		if (action == Action.USE) env.step( action, secondary[ 0 ] );
		if (hero.belongings.weapon() != staff){
			fail.accept( "a Mage beside a rat with no boss hunting equipped " + hero.belongings.weapon()
					+ " in place of the staff" );
		}
	}

	private static void guardedSkeletonIsAttackedWhenWalledOff( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int hero = Dungeon.hero.pos;
		int skeletonCell = -1, necroCell = -1;
		for (int d : PathFinder.NEIGHBOURS8){
			int near = hero + d, far = hero + 2 * d;
			if (near < 0 || near >= Dungeon.level.length() || far < 0 || far >= Dungeon.level.length()) continue;
			if (!Dungeon.level.passable[ near ] || !Dungeon.level.passable[ far ]) continue;
			if (Dungeon.level.avoid[ near ] || Dungeon.level.avoid[ far ]) continue;
			if (!Dungeon.level.heroFOV[ near ] || !Dungeon.level.heroFOV[ far ]) continue;
			if (Actor.findChar( near ) != null || Actor.findChar( far ) != null) continue;
			if (Dungeon.level.heaps.get( near ) != null || Dungeon.level.heaps.get( far ) != null) continue;
			if (Dungeon.level.distance( hero, far ) != 2) continue;
			skeletonCell = near;
			necroCell = far;
			break;
		}
		if (skeletonCell < 0 || necroCell < 0){
			fail.accept( "no passable cell two cells off in line with an adjacent cell, so the necromancer could not be"
					+ " walled off" );
			return;
		}
		Mob skeleton = TeacherConductCases.place( new Necromancer.NecroSkeleton(), skeletonCell, true );
		skeleton.state = skeleton.PASSIVE;
		Mob necromancer = TeacherConductCases.place( new Necromancer(), necroCell, true );
		necromancer.state = necromancer.PASSIVE;
		necromancer.HP = necromancer.HT = 100;
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = necroCell + d;
			if (cell < 0 || cell >= Dungeon.level.length() || cell == skeletonCell || cell == hero) continue;
			if (Dungeon.level.passable[ cell ]) Level.set( cell, Terrain.WALL );
		}
		Dungeon.observe();
		env.step( Action.WAIT, 0 );
		if (!Dungeon.hero.getVisibleEnemies().contains( necromancer )){
			fail.accept( "the necromancer at " + necroCell + " was not visible after walling it in, so the guardian"
					+ " preference could not be tested" );
			return;
		}
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		int width = Dungeon.level.width();
		boolean attacked = false;
		for (int i = 0; i < 3 && env.running() && !attacked; i++){
			Action step = bot.act( env, secondary );
			attacked = step != null && step.directional()
					&& Dungeon.hero.pos + step.dx + step.dy * width == skeleton.pos;
			if (!attacked) env.step( step, secondary[ 0 ] );
		}
		if (!attacked){
			fail.accept( "a skeleton beside the hero with its necromancer walled off at " + necroCell + " was never"
					+ " attacked in 3 steps: the teacher waited instead" );
		}
	}
}
