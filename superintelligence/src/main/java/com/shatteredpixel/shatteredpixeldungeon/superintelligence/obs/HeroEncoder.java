package com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatshield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;


public class HeroEncoder {

	public static final int BASE_FEATURES = 23;

	public static final int FEATURES = BASE_FEATURES + LocalView.SIZE;

	public static final int F_HP_FRACTION     = 0;
	public static final int F_HP_ABSOLUTE     = 1;
	public static final int F_MAX_HP_FRACTION = 2;
	public static final int F_DEPTH           = 3;
	public static final int F_DEPTH_BRANCH    = 4;
	public static final int F_LEVEL           = 5;
	public static final int F_EXP_FRACTION    = 6;
	public static final int F_STRENGTH        = 7;
	public static final int F_DEFENSE         = 8;
	public static final int F_GOLD_LOG        = 9;
	public static final int F_FLOOR_EXPLORED  = 10;
	public static final int F_HUNGER          = 11;
	public static final int F_STARVING        = 12;
	public static final int F_BLEEDING        = 13;
	public static final int F_POISON          = 14;
	public static final int F_BURNING         = 15;
	public static final int F_COLD            = 16;
	public static final int F_ROOTED          = 17;
	public static final int F_BLINDED         = 18;
	public static final int F_PARALYSED       = 19;
	public static final int F_DOOM            = 20;
	public static final int F_ARMOR_TIER      = 21;
	public static final int F_WEAPON_TIER     = 22;


	private static final float MAX_LEVEL = 30f;


	private static final float HUNGER_SCALE = 600f;

	private HeroEncoder() {}


	private static int defenseCeiling( Hero hero, Buff[] buffs ){
		int dr = 0;
		for (Buff b : buffs){
			if (b instanceof Barkskin){
				dr = Math.max( dr, ((Barkskin) b).level() );
			}
		}

		Armor armor = hero.belongings.armor();
		if (armor != null){
			dr += armor.levelKnown ? armor.DRMax() : armor.DRMax( 0 );
			int strReq = armor.levelKnown ? armor.STRReq() : armor.STRReq( 0 );
			int str = hero.STR();
			if (str < strReq){
				dr -= 2 * (strReq - str);
			}
		}

		if (hero.belongings.weapon() instanceof Weapon
				&& !fightingUnarmed( hero, buffs )){
			Weapon weapon = (Weapon) hero.belongings.weapon();
			dr += weaponDefense( weapon, hero );
			int strReq = weapon.levelKnown ? weapon.STRReq() : weapon.STRReq( 0 );
			int str = hero.STR();
			if (str < strReq){
				dr -= 2 * (strReq - str);
			}
		}

		return Math.max( 0, dr );
	}

	private static boolean fightingUnarmed( Hero hero, Buff[] buffs ){
		RingOfForce.BrawlersStance stance = findExact( buffs, RingOfForce.BrawlersStance.class );
		if (stance == null || !stance.active || findExact( buffs, RingOfForce.Force.class ) != null) return RingOfForce.fightingUnarmed( hero );
		return hero.belongings.attackingWeapon() == null || findExact( buffs, MonkEnergy.MonkAbility.UnarmedAbilityTracker.class ) != null;
	}

	private static <T extends Buff> T findExact( Buff[] buffs, Class<T> type ){
		for (Buff b : buffs){
			if (b.getClass() == type) return type.cast( b );
		}
		return null;
	}

	private static int weaponDefense( Weapon weapon, Hero hero ){
		if (weapon.levelKnown) return weapon.defenseFactor( hero );
		if (weapon instanceof Greatshield) return ((Greatshield) weapon).DRMax( 0 );
		if (weapon instanceof RoundShield) return ((RoundShield) weapon).DRMax( 0 );
		return weapon.defenseFactor( hero );
	}

	public static void encode( Hero hero, float[] out ){
		encode( hero, out, Dungeon.level != null
				? com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.explored( Dungeon.level )
				: 0f );
	}

	public static void encode( Hero hero, float[] out, float floorExplored ){
		for (int i = 0; i < FEATURES; i++) out[ i ] = 0f;
		Buff[] buffs = hero.buffsView();

		out[ F_HP_FRACTION ]     = hero.HT > 0 ? (float) hero.HP / hero.HT : 0f;
		out[ F_HP_ABSOLUTE ]     = hero.HT > 0 ? (float) hero.HP / 40f : 0f;
		out[ F_MAX_HP_FRACTION ] = hero.HT > 0 ? (float) hero.HT / 60f : 0f;
		out[ F_DEPTH ]           = (Dungeon.depth - 1) / 25f;
		out[ F_DEPTH_BRANCH ]    = Dungeon.branch;
		out[ F_LEVEL ]           = (hero.lvl - 1) / MAX_LEVEL;
		out[ F_EXP_FRACTION ]    = hero.lvl < MAX_LEVEL
				? (float) hero.exp / Hero.maxExp( hero.lvl ) : 1f;

		out[ F_STRENGTH ] = (hero.STR() - 3) / 40f;
		out[ F_DEFENSE ]  = defenseCeiling( hero, buffs ) / 60f;

		out[ F_GOLD_LOG ] = (float) (Math.log( 1 + Dungeon.gold ) / Math.log( 1000 ) );

		out[ F_FLOOR_EXPLORED ] = floorExplored;

		Hunger hunger = findExact( buffs, Hunger.class );
		if (hunger != null){
			out[ F_HUNGER ] = Math.min( 1f, hunger.hunger() / HUNGER_SCALE );
			out[ F_STARVING ] = hero.isStarving() ? 1f : 0f;
		}

		out[ F_BLEEDING ]  = buffRemaining( buffs, Bleeding.class, 600f );
		out[ F_POISON ]    = buffRemaining( buffs, Poison.class, 400f );
		out[ F_BURNING ]   = buffRemaining( buffs, Burning.class, 240f );
		out[ F_COLD ]      = buffRemaining( buffs, Chill.class, 300f );
		out[ F_ROOTED ]    = hero.rooted ? 1f : 0f;
		out[ F_BLINDED ]   = findExact( buffs, Blindness.class ) != null ? 1f : 0f;
		out[ F_PARALYSED ] = Math.min( 1f, hero.paralysed / 20f );
		out[ F_DOOM ]      = buffRemaining( buffs, Doom.class, 30f );

		Armor armor = hero.belongings.armor();
		out[ F_ARMOR_TIER ] = armor != null ? armor.tier / 6f : 0f;
		Object weapon = hero.belongings.weapon();
		out[ F_WEAPON_TIER ] = weapon instanceof MeleeWeapon ? ((MeleeWeapon) weapon).tier / 6f : 0f;
	}


	private static float buffRemaining( Buff[] buffs, Class<? extends Buff> type, float scale ){
		Buff buff = findExact( buffs, type );
		if (buff == null) return 0f;
		return Math.min( 1f, Math.max( 0f, buff.cooldown() ) / scale );
	}
}