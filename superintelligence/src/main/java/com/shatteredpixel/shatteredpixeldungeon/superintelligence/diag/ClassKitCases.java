package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;

import java.util.function.Consumer;

final class ClassKitCases {

	static final int CHECKS = 4;

	private ClassKitCases(){}

	static void run( Consumer< String > fail ){
		checkAClericCastsGuidingLight( fail );
		checkADuelistLunges( fail );
		checkAMageZapsTheFoeBesideHer( fail );
		checkARogueCloaksBeforeTheFoeArrives( fail );
	}

	private static void checkARogueCloaksBeforeTheFoeArrives( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.ROGUE );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int cell = TeacherConductCases.cellInLine( 2, 2 );
		if (Dungeon.hero.belongings.getItem( CloakOfShadows.class ) == null || cell < 0){
			fail.accept( "a fresh Rogue with open cell " + cell + " and cloak " + Dungeon.hero.belongings.getItem( CloakOfShadows.class )
					+ ": the cloak could not be tested" );
			return;
		}
		Mob rat = TeacherConductCases.place( new Rat(), cell, true );
		Buff.affect( rat, Paralysis.class, 3f );
		env.step( Action.WAIT, 0 );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 3 && env.running() && Dungeon.hero.invisible == 0; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (label != Action.ITEM.index || Dungeon.hero.invisible == 0) fail.accept( "a Rogue with a charged cloak and a hunting rat two cells off:"
				+ " the teacher labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + " and the hero is "
				+ ( Dungeon.hero.invisible == 0 ? "visible" : "invisible" ) + ". Cloaking for the sneak attack took the Rogue from 4.86 to 5.14 on EVAL-0..499" );
	}

	private static void checkAMageZapsTheFoeBesideHer( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.MAGE );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int cell = TeacherConductCases.cellInLine( 1, 1 );
		if (!(Dungeon.hero.belongings.weapon() instanceof MagesStaff) || cell < 0){
			fail.accept( "a fresh Mage holding " + Dungeon.hero.belongings.weapon() + " with open cell " + cell + ": the zap could not be tested" );
			return;
		}
		Wand wand = ((MagesStaff) Dungeon.hero.belongings.weapon()).wand();
		Mob rat = TeacherConductCases.place( new Rat(), cell, true );
		rat.HP = rat.HT = 100;
		env.step( Action.WAIT, 0 );
		int charges = wand.curCharges;
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 4 && env.running() && rat.HP == rat.HT; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (label != Action.ITEM.index || wand.curCharges >= charges || rat.HP == rat.HT) fail.accept( "a Mage with " + charges + " staff charges"
				+ " and a rat beside her: the teacher labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + ", the staff holds "
				+ wand.curCharges + " and the rat " + rat.HP + "/" + rat.HT + ". Zapping instead of swinging took the Mage from 4.70 to 5.21 mean depth"
				+ " on EVAL-0..499" );
	}

	private static void checkADuelistLunges( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.DUELIST );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int cell = TeacherConductCases.cellInLine( 2, 2 );
		if (!(Dungeon.hero.belongings.weapon() instanceof Rapier) || cell < 0){
			fail.accept( "a fresh Duelist holding " + Dungeon.hero.belongings.weapon() + " with open cell " + cell + ": the lunge could not be tested" );
			return;
		}
		Mob rat = TeacherConductCases.place( new Rat(), cell, true );
		rat.HP = rat.HT = 100;
		Buff.affect( rat, Paralysis.class, 10f );
		env.step( Action.WAIT, 0 );
		int home = Dungeon.hero.pos;
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 4 && env.running() && rat.HP == rat.HT; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (label != Action.ITEM.index || Dungeon.hero.pos == home || rat.HP == rat.HT) fail.accept( "a Duelist with a rat two cells off: the teacher"
				+ " labels " + ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + ", the hero " + ( Dungeon.hero.pos == home ? "stayed" : "moved" )
				+ " and the rat holds " + rat.HP + "/" + rat.HT + ". The lunge took the Duelist from 4.95 to 5.55 mean depth on EVAL-0..499" );
	}

	private static void checkAClericCastsGuidingLight( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.CLERIC );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		HolyTome tome = Dungeon.hero.belongings.getItem( HolyTome.class );
		int cell = TeacherConductCases.cellInLine( 3, 4 );
		if (tome == null || cell < 0){
			fail.accept( "a fresh Cleric with " + tome + " and open cell " + cell + ": Guiding Light could not be tested" );
			return;
		}
		Mob rat = TeacherConductCases.place( new Rat(), cell, true );
		rat.HP = rat.HT = 100;
		env.step( Action.WAIT, 0 );
		int charge = charge( tome );
		DescentBot bot = new DescentBot();
		int label = bot.label( env, Policy.HEAD_ACTION );
		int[] secondary = new int[ 1 ];
		for (int i = 0; i < 6 && env.running() && rat.HP == rat.HT; i++) env.step( bot.act( env, secondary ), secondary[ 0 ] );
		if (label != Action.ITEM.index || charge( tome ) >= charge || rat.HP == rat.HT) fail.accept( "a Cleric with " + charge
				+ " tome charges and a rat " + Dungeon.level.distance( Dungeon.hero.pos, cell ) + " cells off in the line of fire: the teacher labels "
				+ ( label < 0 ? "nothing" : Action.values()[ label ].name() ) + ", the tome holds " + charge( tome ) + " and the rat " + rat.HP + "/"
				+ rat.HT + ". Guiding Light took the Cleric from 4.64 to 5.70 mean depth on EVAL-0..499" );
	}

	private static int charge( HolyTome tome ){
		return Integer.parseInt( tome.status().split( "/" )[ 0 ] );
	}
}
