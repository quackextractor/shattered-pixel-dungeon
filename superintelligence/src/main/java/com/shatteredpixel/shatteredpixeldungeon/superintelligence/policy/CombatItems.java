package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Firebomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.FrostBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.HolyBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;

import java.util.ArrayList;

final class CombatItems {

	static final class Throw {
		final int slot;
		final Mob target;
		final boolean gas;

		Throw( int slot, Mob target, boolean gas ){
			this.slot = slot;
			this.target = target;
			this.gas = gas;
		}
	}

	private CombatItems(){}

	static Throw throwSlot( SPDEnv env ){
		return throwSlot( env, false );
	}

	static Throw throwSlot( SPDEnv env, boolean gasOnly ){
		Hero hero = Dungeon.hero;
		float[] mask = env.slotMask();
		ArrayList< Item > slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		Throw best = null;
		double bestScore = 0;
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			boolean gas = item instanceof PotionOfParalyticGas || item instanceof PotionOfToxicGas;
			boolean shock = item instanceof StoneOfShock;
			if (gasOnly && !gas) continue;
			if (shock && (Dungeon.depth < 21 || (hero.HP * 2 > hero.HT && hero.visibleEnemies() < 2))) continue;
			int radius = explosion( item );
			if (radius < 0 && !gas && !shock) continue;
			boolean known = !(item instanceof Potion) || ((Potion) item).isKnown();
			if (gas && hero.buff( BlobImmunity.class ) == null) continue;
			Mob target = throwTarget( hero, item, shock ? 2 : gas ? 0 : radius );
			if (target == null) continue;
			if (!known && !(item instanceof PotionOfParalyticGas && target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300
					&& !((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300) target).isSupercharged()
					&& hero.buff( BlobImmunity.class ) != null)) continue;
			double score = throwScore( hero, item, target );
			if (score > bestScore){
				bestScore = score;
				best = new Throw( i, target, gas );
			}
		}
		return best;
	}

	static Throw earlySlot( SPDEnv env ){
		Hero hero = Dungeon.hero;
		if (Dungeon.depth < 24) return null;
		float[] mask = env.slotMask();
		ArrayList< Item > slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || !(item instanceof StoneOfShock)) continue;
			Mob target = earlyTarget( hero, 3, 5 );
			if (target != null) return new Throw( i, target, false );
		}
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || !(item instanceof StoneOfFlock)) continue;
			Mob target = flockTarget( hero );
			if (target != null) return new Throw( i, target, false );
		}
		if (Dungeon.depth == 25 && Dungeon.bossLevel() && !adjacentHostile( hero )){
			for (int i = 0; i < n; i++){
				Item item = slots.get( i );
				if (mask[ i ] < 0.5f || !(item instanceof PotionOfFrost) || !((Potion) item).isKnown()) continue;
				Mob target = frostTarget( hero );
				if (target != null) return new Throw( i, target, false );
			}
		}
		return null;
	}

	private static boolean adjacentHostile( Hero hero ){
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (hostile( mob ) && Dungeon.level.distance( hero.pos, mob.pos ) <= 1) return true;
		}
		return false;
	}

	private static Mob frostTarget( Hero hero ){
		Mob best = null;
		double bestScore = 0;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!hostile( mob ) || mob instanceof YogDzewa || mob instanceof YogFist.BurningFist) continue;
			if (Dungeon.level.distance( hero.pos, mob.pos ) < 2 || chebyshev( hero.pos, mob.pos ) < 2) continue;
			if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
			double score = 1 + groupSize( hero, mob ) * 0.5;
			if (score > bestScore){
				bestScore = score;
				best = mob;
			}
		}
		return best;
	}

	private static Mob earlyTarget( Hero hero, int minDist, int maxDist ){
		Mob best = null;
		int bestDist = Integer.MAX_VALUE;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!hostile( mob )) continue;
			int dist = Dungeon.level.distance( hero.pos, mob.pos );
			if (dist < minDist || dist > maxDist) continue;
			if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
			if (dist < bestDist){
				bestDist = dist;
				best = mob;
			}
		}
		return best;
	}

	private static Mob flockTarget( Hero hero ){
		Mob best = null;
		int bestDist = Integer.MAX_VALUE;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!hostile( mob )) continue;
			int dist = Dungeon.level.distance( hero.pos, mob.pos );
			if (dist < 1 || dist > 8) continue;
			if (dist < bestDist){
				bestDist = dist;
				best = mob;
			}
		}
		return best;
	}

	private static int explosion( Item item ){
		if (item instanceof Firebomb || item instanceof FrostBomb || item instanceof HolyBomb) return 2;
		if (item.getClass() == Bomb.class) return 1;
		if (item instanceof PotionOfLiquidFlame) return 1;
		if (item instanceof PotionOfFrost) return 1;
		return -1;
	}

	private static double throwScore( Hero hero, Item item, Mob target ){
		int group = 0;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (hostile( mob ) && Dungeon.level.distance( mob.pos, target.pos ) <= 2) group++;
		}
		double score = 1 + group * 0.5;
		if (target.state == target.HUNTING) score += 0.5;
		if (target.HP > target.HT / 2) score += 0.25;
		return score;
	}

	private static Mob throwTarget( Hero hero, Item item, int radius ){
		Mob best = null;
		double bestScore = 0;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (!hostile( mob)) continue;
			if (item instanceof PotionOfFrost && (mob instanceof YogDzewa || mob instanceof YogFist.BurningFist)) continue;
			if (!safePair( hero, mob, item, radius)) continue;
			if (new Ballistica( hero.pos, mob.pos, Ballistica.PROJECTILE ).collisionPos != mob.pos) continue;
			double score = 1 + groupSize( hero, mob) * 0.5;
			if (score > bestScore){
				bestScore = score;
				best = mob;
			}
		}
		return best;
	}

	private static int groupSize( Hero hero, Mob target ){
		int group = 0;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (hostile( mob) && mob != target && Dungeon.level.distance( mob.pos, target.pos ) <= 2) group++;
		}
		return group;
	}

	private static boolean safePair( Hero hero, Mob mob, Item item, int radius ){
		int distance = Dungeon.level.distance( hero.pos, mob.pos );
		if (item instanceof PotionOfParalyticGas || item instanceof PotionOfToxicGas){
			return hero.buff( BlobImmunity.class ) != null && distance >= 1;
		}
		if (item instanceof StoneOfShock){
			return distance >= 3;
		}
		if (item instanceof StoneOfFlock){
			return distance >= 1;
		}
		if (item instanceof PotionOfLiquidFlame){
			return distance >= 3 && chebyshev( hero.pos, mob.pos ) >= 2;
		}
		if (item instanceof PotionOfFrost){
			return distance >= 2 && chebyshev( hero.pos, mob.pos ) >= 2;
		}
		if (item instanceof Bomb && radius == 1){
			return distance == 2;
		}
		return distance == radius + 1;
	}

	private static boolean superchargedBoss( Hero hero ){
		for (Mob mob : Dungeon.level.mobs){
			if (mob instanceof DM300 && ((DM300) mob).isSupercharged() && mob.isAlive()) return true;
		}
		return false;
	}

	private static int chebyshev( int a, int b ){
		int w = Dungeon.level.width();
		int ax = a % w, ay = a / w;
		int bx = b % w, by = b / w;
		return Math.max( Math.abs( ax - bx ), Math.abs( ay - by ) );
	}

	private static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300 dm300(){
		if (Dungeon.level == null) return null;
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300) return (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300) mob;
		}
		return null;
	}

	private static boolean dm300OnField(){
		return dm300() != null;
	}

	private static boolean dm300GasReady(){
		Hero hero = Dungeon.hero;
		if (hero == null) return false;
		DM300 dm = null;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && mob instanceof DM300){
				dm = (DM300) mob;
				break;
			}
		}
		if (dm == null || dm.isSupercharged()) return false;
		boolean purity = false, para = false;
		for (Item it : hero.belongings.backpack.items){
			if (it instanceof PotionOfPurity) purity = true;
			if (it instanceof PotionOfParalyticGas) para = true;
		}
		return purity && para;
	}

	static int defensiveSlot( SPDEnv env ){
		Hero hero = Dungeon.hero;
		int threats = threats( hero );
		int adjacent = adjacentThreats( hero );
		boolean hurt = hero.HP * 2 <= hero.HT;
		boolean critical = hero.HP * 3 <= hero.HT;
		boolean boss = bossHunting( hero );
		float[] mask = env.slotMask();
		ArrayList< Item > slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		boolean gas = false;
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof PotionOfParalyticGas || item instanceof PotionOfToxicGas){
				if (((Potion) item).isKnown() || (item instanceof PotionOfParalyticGas && dm300GasReady())) gas = true;
			}
		}
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof RemainsItem && (Dungeon.depth >= 20 || (Dungeon.depth == 15 && Dungeon.bossLevel() && hurt))
					&& hero.buff( Barrier.class ) == null
					&& (boss || critical || (hurt && adjacent > 0))) return i;
			if (!(item instanceof Scroll) || !((Scroll) item).isKnown()) continue;
			if (item instanceof ScrollOfTeleportation){
				if (!Dungeon.bossLevel() && ((crush( hero) && adjacent > 0) || (critical && threats >= 2))) return i;
			} else if (item instanceof ScrollOfMirrorImage){
				if ((hurt && threats >= 2 && adjacent > 0) || (boss && adjacent > 0 && !hasMirrorImage())) return i;
			} else if (item instanceof ScrollOfTerror){
				if ((threats >= 2 && adjacent > 0) || (critical && threats > 0)) return i;
			} else if (item instanceof ScrollOfLullaby){
				if (threats >= 2 && adjacent == 0) return i;
			} else if (item instanceof ScrollOfRage){
				if (threats >= 2 && adjacent > 0 && hero.HP * 2 <= hero.HT) return i;
			} else if (item instanceof ScrollOfPsionicBlast){
				double self = hero.HT * 0.5 * Math.pow( 0.9, threats );
				if (hero.HP > self + 1 && ((threats >= 2 && adjacent > 0) || (critical && threats > 0)
						|| (boss && threats > 0 && hero.HP * 2 <= hero.HT))) return i;
			}
		}
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null || !(item instanceof Potion)) continue;
			boolean known = ((Potion) item).isKnown();
			boolean dmGas = item instanceof PotionOfPurity && dm300GasReady();
			if (!known && !dmGas) continue;
			if (item instanceof PotionOfPurity){
				if (gas && hero.buff( BlobImmunity.class ) == null
						&& (dmGas || (boss && threats > 0) || (threats >= 2 && adjacent == 0) || (threats >= 2 && hero.HP * 2 > hero.HT))) return i;
			} else if (item instanceof PotionOfHaste){
				if (hero.buff( Haste.class ) == null && (boss || (threats >= 2 && adjacent > 0) || (critical && threats > 0))) return i;
			} else if (item instanceof PotionOfInvisibility){
				if (hero.buff( Invisibility.class ) == null
						&& ((critical && threats > 0) || (boss && superchargedBoss( hero )))) return i;
			} else if (item instanceof PotionOfShielding){
				if (hero.buff( Barrier.class ) == null && ((boss && hurt) || (hurt && adjacent > 0) || (critical && threats > 0))) return i;
			} else if (item instanceof PotionOfEarthenArmor){
				if (hero.buff( Barkskin.class ) == null && (boss || (hurt && adjacent > 0))) return i;
			} else if (item instanceof PotionOfCleansing){
				if (hasDebuff( hero ) && (critical || (boss && hurt) || (threats >= 2 && adjacent > 0))) return i;
			} else if (item instanceof PotionOfMindVision){
				if (boss && hero.buff( MindVision.class ) == null
						&& (dm300ChargingSoon( hero ) || Dungeon.depth == 25)) return i;
			}
		}
		return -1;
	}

	static int improveSlot( SPDEnv env ){
		Hero hero = Dungeon.hero;
		float[] mask = env.slotMask();
		ArrayList< Item > slots = env.mapper().slots();
		int n = Math.min( mask.length, slots.size() );
		for (int i = 0; i < n; i++){
			Item item = slots.get( i );
			if (mask[ i ] < 0.5f || item == null) continue;
			if (item instanceof RemainsItem && Dungeon.depth >= 20) return i;
			if (item instanceof PotionOfExperience && ((Potion) item).isKnown()) return i;
			if (item instanceof ScrollOfMagicMapping && ((Scroll) item).isKnown()) return i;
		}
		return -1;
	}

	private static boolean hasMirrorImage(){
		for (Mob mob : Dungeon.level.mobs) if (mob instanceof MirrorImage && mob.isAlive()) return true;
		return false;
	}

	private static boolean dm300ChargingSoon( Hero hero ){
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob instanceof DM300 && mob.isAlive()){
				DM300 dm = (DM300) mob;
				return dm.isSupercharged();
			}
		}
		return false;
	}

	private static boolean hasDebuff( Hero hero ){
		for (Buff b : hero.buffs()) if (b.type == Buff.buffType.NEGATIVE) return true;
		return false;
	}

	private static boolean crush( Hero hero ){
		return hero.HP * 4 <= hero.HT;
	}

	private static boolean bossHunting( Hero hero ){
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (mob.isAlive() && mob.state == mob.HUNTING && mob.hasProperty( Char.Property.BOSS )) return true;
			if (mob.isAlive() && mob instanceof DM300 && mob.state != mob.SLEEPING) return true;
		}
		return false;
	}

	private static int threats( Hero hero ){
		int threats = 0;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++) if (hostile( hero.visibleEnemy( i ))) threats++;
		return threats;
	}

	private static int adjacentThreats( Hero hero ){
		int adjacent = 0;
		int count = hero.visibleEnemies();
		for (int i = 0; i < count; i++){
			Mob mob = hero.visibleEnemy( i );
			if (hostile( mob) && Dungeon.level.adjacent( mob.pos, hero.pos )) adjacent++;
		}
		return adjacent;
	}

	private static boolean hostile( Mob mob ){
		return mob.isAlive() && mob.state == mob.HUNTING && !Tactics.leftAlone( mob) && !Tactics.invulnerable( mob)
				&& !(mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300
				&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300) mob).isSupercharged());
	}
}
