package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.WindowBridge;
import com.watabou.utils.PathFinder;

final class ClassKit {

	static final int GUIDING_LIGHT_OPTION = 1;

	private ClassKit(){}

	static boolean castsGuidingLight( Item item, Hero hero ){
		return item instanceof HolyTome && ((HolyTome) item).canCast( hero, GuidingLight.INSTANCE );
	}

	static boolean spellMenu(){
		return WindowBridge.describe().startsWith( "WndClericSpells(" );
	}

	static Mob staffBlowTarget( Hero hero ){
		if (!(hero.belongings.weapon() instanceof MagesStaff)) return null;
		Wand wand = ((MagesStaff) hero.belongings.weapon()).wand();
		if (wand == null || wand.curCharges <= 0) return null;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && Dungeon.level.adjacent( mob.pos, hero.pos ) && !Tactics.leftAlone( mob )) return mob;
		}
		return null;
	}

	static boolean cloakReady( Hero hero ){
		CloakOfShadows cloak = hero.belongings.getItem( CloakOfShadows.class );
		if (cloak == null || !cloak.isEquipped( hero ) || hero.invisible > 0
				|| hero.buff( CloakOfShadows.cloakStealth.class ) != null) return false;
		String status = cloak.status();
		return status != null && status.contains( "/" ) && Integer.parseInt( status.split( "/" )[ 0 ] ) > 0;
	}

	static boolean lunges( Item item, Hero hero, Mob target ){
		if (hero.heroClass != HeroClass.DUELIST || !(item instanceof Rapier) || item != hero.belongings.weapon()
				|| target == null || hero.rooted || Dungeon.level.distance( hero.pos, target.pos ) != 2) return false;
		Rapier rapier = (Rapier) item;
		MeleeWeapon.Charger charger = hero.buff( MeleeWeapon.Charger.class );
		if (rapier.STRReq() > hero.STR() || charger == null || charger.charges + charger.partialCharge < rapier.abilityChargeUse( hero, target )) return false;
		for (int d : PathFinder.NEIGHBOURS8){
			int cell = hero.pos + d;
			if (Dungeon.level.distance( cell, target.pos ) <= rapier.reachFactor( hero ) && Actor.findChar( cell ) == null
					&& Dungeon.level.passable[ cell ] && !Dungeon.level.avoid[ cell ]) return true;
		}
		return false;
	}
}
