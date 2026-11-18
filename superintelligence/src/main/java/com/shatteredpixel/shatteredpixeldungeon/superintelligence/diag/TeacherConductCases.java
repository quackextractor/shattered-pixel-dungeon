package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;

import java.util.function.Consumer;

final class TeacherConductCases {

	static final int CHECKS = 1;

	private static final String SEED = "TEACHER-A";

	private static Consumer< String > fail;

	private TeacherConductCases(){}

	static void run( Consumer< String > report ){
		fail = report;
		checkAChargelessStaffStaysInHand();
	}

	private static SPDEnv fresh( HeroClass heroClass ){
		SPDEnv env = new SPDEnv( new EnvConfig(), HeadlessGame.install() );
		env.reset( SEED, heroClass );
		Dungeon.hero.HP = Dungeon.hero.HT = 1000;
		return env;
	}

	private static int cellInLine( int least, int most ){
		Hero hero = Dungeon.hero;
		for (int c = 0; c < Dungeon.level.length(); c++){
			int distance = Dungeon.level.distance( hero.pos, c );
			if (distance < least || distance > most || !Dungeon.level.heroFOV[ c ] || !Dungeon.level.passable[ c ]) continue;
			if (Dungeon.level.avoid[ c ] || Actor.findChar( c ) != null || Dungeon.level.heaps.get( c ) != null) continue;
			if (new Ballistica( hero.pos, c, Ballistica.PROJECTILE ).collisionPos == c) return c;
		}
		return -1;
	}

	private static Mob place( Mob mob, int cell, boolean hunting ){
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
