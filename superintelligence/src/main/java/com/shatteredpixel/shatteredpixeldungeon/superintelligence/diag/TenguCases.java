package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TenguDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl.Policy;

import java.util.function.Consumer;

final class TenguCases {

	static final int CHECKS = 1;

	private TenguCases(){}

	static void run( Consumer< String > fail ){
		checkTheWalkInSkipsTenguDartTraps( fail );
	}

	private static void checkTheWalkInSkipsTenguDartTraps( Consumer< String > fail ){
		SPDEnv env = TeacherConductCases.fresh( HeroClass.WARRIOR );
		Dungeon.hero.belongings.backpack.items.removeIf( i -> i instanceof MissileWeapon );
		int cell = TeacherConductCases.cellInLine( 3, 3 );
		if (cell < 0){
			fail.accept( "no open cell three away in the line of fire, so the walk past Tengu's traps could not be tested" );
			return;
		}
		TeacherConductCases.place( new DM100(), cell, true );
		env.step( Action.WAIT, 0 );
		int hero = Dungeon.hero.pos;
		DescentBot bot = new DescentBot();
		bot.label( env, Policy.HEAD_ACTION );
		Action open = bot.primitive( Action.TACTIC );
		if (open == null || !open.directional()){
			fail.accept( "with a DM-100 three cells off the teacher's step was " + open + ", so the walk past Tengu's traps could not be tested" );
			return;
		}
		int trapCell = hero + open.dx + open.dy * Dungeon.level.width();
		Level.set( trapCell, Terrain.SECRET_TRAP );
		Dungeon.level.setTrap( new TenguDartTrap().hide(), trapCell );
		bot.label( env, Policy.HEAD_ACTION );
		Action step = bot.primitive( Action.TACTIC );
		int onto = step == null || !step.directional() ? -1 : hero + step.dx + step.dy * Dungeon.level.width();
		if (onto < 0 || onto == trapCell) fail.accept( "with a hidden Tengu dart trap on the way in, the teacher's step is " + step
				+ ( onto == trapCell ? ", onto the trap" : "" ) + ": the patch is shown for two seconds and always leaves a clear path, and walking"
				+ " over it cost 5017 of 25000 damage in 120 Tengu fights" );
	}
}
