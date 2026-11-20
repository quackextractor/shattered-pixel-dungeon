package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;

import java.util.function.Consumer;

final class TeacherTargetCases {

	static final int CHECKS = 3;

	private TeacherTargetCases(){}

	static void run( Consumer< String > fail ){
		necromancerBeforeSkeleton( fail );
		mageSwapsToAWeaponAgainstABoss( fail );
		focusFire( fail );
	}

	private static void focusFire( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int fullCell = TeacherConductCases.cellInLine( 1, 1 );
		if (fullCell < 0){
			fail.accept( "no open cell beside the hero, so two rats could not be placed" );
			return;
		}
		Mob full = TeacherConductCases.place( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat(), fullCell, true );
		full.state = full.PASSIVE;
		full.HP = full.HT;
		int weakCell = TeacherConductCases.cellInLine( 1, 1 );
		if (weakCell < 0){
			fail.accept( "no second open cell beside the hero, so the one-hit rat could not be placed" );
			return;
		}
		Mob weak = TeacherConductCases.place( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat(), weakCell, true );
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
}
