package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.Cli;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.CliOptions;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;

import java.util.ArrayList;
import java.util.List;

public final class EpisodeTrace {

	private EpisodeTrace(){}

	public static void main( String[] args ){
		String seed = args[ 0 ];
		HeroClass hero = args.length > 1 ? HeroClass.valueOf( args[ 1 ].toUpperCase() ) : HeroClass.WARRIOR;
		CliOptions options = CliOptions.parse( java.util.Arrays.copyOfRange( args, 2, args.length ));
		Cli.boot( options );
		EnvConfig config = Cli.configFor( options );
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		env.reset( seed, hero );
		DescentBot bot = new DescentBot();
		int[] secondary = new int[ 1 ];
		List<String> modes = new ArrayList<>();
		int steps = 0;
		while (env.running()){
			Action action = bot.act( env, secondary );
			int slot = secondary[ 0 ];
			EnvMode beforeMode = env.mode();
			String label = null;
			if (beforeMode == EnvMode.WORLD){
				Hero h = Dungeon.hero;
				List<String> foes = new ArrayList<>();
				for (Mob m : Dungeon.level.mobs){
					if (m.isAlive() && h.visibleEnemies() > 0 && Dungeon.level.distance( h.pos, m.pos ) <= 5){
						String mark = "";
						boolean visible = false;
						int count = h.visibleEnemies();
						for (int i = 0; i < count; i++) if (h.visibleEnemy( i ) == m) visible = true;
						if (visible) foes.add( m.getClass().getSimpleName() + "@" + m.pos + ":" + m.HP + "/" + m.HT + ":" + m.state );
					}
				}
				java.util.Collections.sort( foes );
				String extra = "";
				if (action == Action.USE || action == Action.TALENT || action == Action.ITEM){
					Item it = slot >= 0 && slot < env.mapper().slots().size() ? env.mapper().slot( slot ) : null;
					extra = " slot=" + ( it == null ? "-" : it.getClass().getSimpleName() );
				}
				System.out.printf( "t=%d d=%d/%d hp=%d/%d pos=%d now=%.2f act=%s%s foes=%s%n",
						env.turnsTotal(), env.depth(), Dungeon.branch, h.HP, h.HT, h.pos, com.shatteredpixel.shatteredpixeldungeon.actors.Actor.now(),
						action, extra, String.join( ",", foes ));
			} else {
				Item it = slot >= 0 && slot < env.mapper().slots().size() ? env.mapper().slot( slot ) : null;
				modes.add( beforeMode + ":" + action + ":" + (it == null ? "-" : it.getClass().getSimpleName()) );
			}
			double reward = env.step( action, slot );
			if (env.mode() == EnvMode.WORLD && !modes.isEmpty()) modes.clear();
			steps++;
			if (steps > 100000) break;
		}
		System.out.printf( "END seed=%s hero=%s depth=%d turns=%d reason=%s steps=%d%n",
				seed, hero, env.depth(), env.turnsTotal(), env.endReason(), steps );
	}
}
