package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.watabou.utils.PathFinder;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

final class Shopping {

	private static final int RATIONS_WANTED = 2;

	private final Set< Heap > tried = Collections.newSetFromMap( new IdentityHashMap<>() );

	void reset(){
		tried.clear();
	}

	private static int rank( Item item, Hero hero ){
		if (item instanceof Food){
			int rations = 0;
			for (Item held : hero.belongings.backpack.items) if (held instanceof Food) rations += held.quantity();
			return rations < RATIONS_WANTED ? 0 : -1;
		}
		if (item instanceof PotionOfHealing) return 1;
		if (item instanceof PotionOfInvisibility) return 2;
		if (item instanceof PotionOfHaste) return 3;
		if (item instanceof PotionOfShielding) return 4;
		if (item instanceof PotionOfEarthenArmor) return 5;
		if (item instanceof ScrollOfTeleportation) return 6;
		if (item instanceof ScrollOfMirrorImage) return 7;
		if (item instanceof ScrollOfTerror) return 8;
		if (item instanceof ScrollOfPsionicBlast) return 9;
		if (item instanceof ScrollOfUpgrade) return 10;
		if (item instanceof Armor) return DescentBot.betterArmor( (Armor) item, hero ) ? 11 : -1;
		if (item instanceof MeleeWeapon) return DescentBot.betterWeapon( (MeleeWeapon) item, hero ) ? 12 : -1;
		return -1;
	}

	Action step( float[] mask ){
		Level level = Dungeon.level;
		Hero hero = Dungeon.hero;
		Heap best = null;
		int bestRank = Integer.MAX_VALUE;
		for (Heap heap : level.heaps.valueList()){
			if (heap.type != Heap.Type.FOR_SALE || !level.visited[ heap.pos ] || heap.peek() == null || tried.contains( heap )) continue;
			int rank = rank( heap.peek(), hero );
			if (rank < 0 || rank >= bestRank || Shopkeeper.sellPrice( heap.peek() ) > Dungeon.gold) continue;
			best = heap;
			bestRank = rank;
		}
		if (best == null) return null;
		boolean[] walk = Travel.passThrough( level );
		for (Heap heap : level.heaps.valueList()) if (heap.type == Heap.Type.FOR_SALE && heap != best) walk[ heap.pos ] = false;
		int step = PathFinder.getStep( hero.pos, best.pos, walk );
		if (step == best.pos) tried.add( best );
		return DescentBot.toward( mask, hero.pos, step );
	}
}
