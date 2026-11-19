package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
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

	static final int CHECKS = 4;

	private static final String SEED = "TEACHER-A";

	private static Consumer< String > fail;

	private TeacherConductCases(){}

	static void run( Consumer< String > report ){
		fail = report;
		checkAChargelessStaffStaysInHand();
		checkAPassiveExileIsLeftAlone( HeroClass.WARRIOR, 1, 1, "beside the hero" );
		checkAPassiveExileIsLeftAlone( HeroClass.HUNTRESS, 3, 4, "in the line of fire" );
		checkTheShotGoesToTheFoeNotTheExile();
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
