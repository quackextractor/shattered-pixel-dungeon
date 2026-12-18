package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessServices;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;

import java.util.ArrayList;
import java.util.List;

public final class BotTrace {

	private BotTrace(){}

	public static void main( String[] args ){
		String seed = args[ 0 ];
		HeroClass hero = args.length > 1 ? HeroClass.valueOf( args[ 1 ] ) : HeroClass.WARRIOR;
		HeadlessServices.install( Scratch.dir( "bottrace" ));
		HeadlessServices.disableSaving( true );
		EnvConfig config = new EnvConfig();
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		env.reset( seed, hero );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		int lastDepth = Dungeon.depth;
		int lastHp = Dungeon.hero.HP;
		List<String> log = new ArrayList<>();
		int steps = 0;
		while (env.running()){
			Hero h = Dungeon.hero;
			String before = String.format( "d%d hp=%d/%d pos=%d mobs=%d", Dungeon.depth, h.HP, h.HT, h.pos,
					Dungeon.level.mobs.size() );
			Action a = bot.act( env, secondary );
			int sec = secondary[ 0 ];
			env.step( a, sec );
			String line = String.format( "%5d %-18s sec=%-3d %s -> hp=%d/%d pos=%d mobs=%d", steps, a, sec, before,
					Dungeon.hero.HP, Dungeon.hero.HT, Dungeon.hero.pos, Dungeon.level.mobs.size() );
			log.add( line );
			if (log.size() > 80) log.remove( 0 );
			if (Dungeon.depth != lastDepth || Dungeon.hero.HP < lastHp - 5){
				System.out.println( line );
			}
			lastDepth = Dungeon.depth;
			lastHp = Dungeon.hero.HP;
			steps++;
		}
		System.out.println( "END " + env.endReason() + " depth=" + Dungeon.depth + " turns=" + env.turnsTotal()
				+ " hp=" + Dungeon.hero.HP + "/" + Dungeon.hero.HT + " steps=" + steps );
		System.out.println( "gear: weapon=" + Dungeon.hero.belongings.weapon() + " armor=" + Dungeon.hero.belongings.armor()
				+ " str=" + Dungeon.hero.STR + " lvl=" + Dungeon.hero.lvl + " exp=" + Dungeon.hero.exp );
		StringBuilder inv = new StringBuilder();
		for (Item item : Dungeon.hero.belongings.backpack.items){
			inv.append( item.getClass().getSimpleName() ).append( item.isIdentified() ? "" : "?" ).append( ' ' );
		}
		System.out.println( "inv: " + inv );
		StringBuilder mobs = new StringBuilder();
		for (Mob mob : Dungeon.level.mobs){
			mobs.append( mob.getClass().getSimpleName() ).append( mob.state ).append( ' ' ).append( mob.HP )
					.append( '/' ).append( mob.HT ).append( " d=" ).append( Dungeon.level.distance( mob.pos,
					Dungeon.hero.pos )).append( " fov=" ).append( Dungeon.level.heroFOV[ mob.pos ] ).append( "; " );
		}
		System.out.println( "mobs: " + mobs );
		System.out.println( "last actions:" );
		for (String l : log) System.out.println( l );
	}
}
