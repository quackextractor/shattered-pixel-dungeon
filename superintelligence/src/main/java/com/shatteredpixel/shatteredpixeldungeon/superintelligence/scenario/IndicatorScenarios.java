package com.shatteredpixel.shatteredpixeldungeon.superintelligence.scenario;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.DuelistArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.WarriorArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;

import java.util.ArrayList;
import java.util.List;

final class IndicatorScenarios {

	private IndicatorScenarios(){}

	static List< Scenario > all(){
		List< Scenario > all = new ArrayList<>();
		all.add( shieldOfLight() );
		all.add( ratmogrify() );
		all.add( feint() );
		all.add( pastyPride() );
		return all;
	}

	private static Scenario shieldOfLight(){
		return new Scenario( "guard.shield-of-light", "guard the shield of light against no indicator", HeroClass.WARRIOR,
				( world, kit ) -> {
					world.clearMobs();
					kit.sturdy();
					Dungeon.hero.talents.get( 0 ).put( Talent.SHIELD_OF_LIGHT, 1 );
					TargetHealthIndicator.forgetInstance();
					Rat rat = world.hunting( new Rat(), world.adjacentFree() );
					rat.HP = rat.HT = 50;
				},
				d -> {
					int hp = Dungeon.hero.HP;
					d.until( () -> Dungeon.hero.HP < hp, 20, () -> d.act( Action.WAIT ) );
					d.expect( Dungeon.hero.HP < hp, "the rat never hit the hero, so the shield of light branch"
							+ " was never reached" );
				});
	}

	private static Scenario ratmogrify(){
		return new Scenario( "guard.ratmogrify", "guard Ratmogrify against no indicator", HeroClass.WARRIOR,
				( world, kit ) -> {
					world.clearMobs();
					kit.sturdy();
					kit.strength( 18 );
					WarriorArmor armor = new WarriorArmor();
					armor.charge = 100;
					kit.hero().belongings.armor = armor;
					kit.ability( new Ratmogrify() );
					kit.talent( Talent.RATLOMACY, 1 );
					TargetHealthIndicator.forgetInstance();
					Skeleton skeleton = world.hunting( new Skeleton(), world.adjacentFree() );
					skeleton.HP = skeleton.HT = 100;
				},
				d -> {
					Skeleton skeleton = d.world().find( Skeleton.class );
					d.use( WarriorArmor.class );
					d.require( d.env().mode() == EnvMode.TARGETING, "Ratmogrify opened " + d.env().mode() );
					d.step( Action.USE, d.direction( skeleton.pos ) );
					d.expect( AbilityUseScenarios.count( Ratmogrify.TransmogRat.class ) > 0,
							"Ratmogrify spawned no TransmogRat" );
				});
	}

	private static Scenario feint(){
		return new Scenario( "guard.feint", "guard Feint against no indicator", HeroClass.DUELIST,
				( world, kit ) -> {
					world.clearMobs();
					kit.sturdy();
					kit.strength( 18 );
					DuelistArmor armor = new DuelistArmor();
					armor.charge = 100;
					kit.hero().belongings.armor = armor;
					kit.ability( new Feint() );
					TargetHealthIndicator.forgetInstance();
					Rat rat = world.hunting( new Rat(), world.adjacentFree() );
					rat.HP = rat.HT = 100;
				},
				d -> {
					Rat rat = d.world().find( Rat.class );
					int cell = d.world().adjacentFree();
					d.use( DuelistArmor.class );
					d.require( d.env().mode() == EnvMode.TARGETING, "Feint opened " + d.env().mode() );
					d.step( Action.USE, d.direction( cell ) );
					d.expect( Dungeon.hero.pos == cell, "Feint left the hero at " + Dungeon.hero.pos + " from " + cell );
					d.expect( rat.buff( Feint.AfterImage.FeintConfusion.class ) != null,
							"no mob was drawn onto Feint's AfterImage" );
				});
	}

	private static Scenario pastyPride(){
		return new Scenario( "guard.pasty-pride", "guard the pride pasty against no indicator", HeroClass.WARRIOR,
				( world, kit ) -> {
					world.clearMobs();
					kit.sturdy();
					Holiday.pin( Holiday.PRIDE );
					TargetHealthIndicator.forgetInstance();
					kit.give( new Pasty() );
					Rat rat = world.hunting( new Rat(), world.adjacentFree() );
					rat.HP = rat.HT = 100;
					Rat other = world.hunting( new Rat(), world.adjacentFree() );
					other.HP = other.HT = 100;
				},
				d -> {
					try {
						d.use( Pasty.class );
						boolean charmed = false;
						for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs){
							if (mob.buff( Charm.class ) != null) charmed = true;
						}
						d.expect( charmed, "the pride pasty charmed no adjacent foe" );
					} finally {
						Holiday.clearCachedHoliday();
					}
				});
	}
}
