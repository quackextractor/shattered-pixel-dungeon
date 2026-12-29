package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.Cli;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.cli.CliOptions;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvConfig;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.headless.HeadlessGame;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.CombatLookahead;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class RetryDiag {

	private RetryDiag(){}

	public static void main( String[] args ){
		int attempts = Integer.parseInt( args[ 0 ] );
		HeroClass hero = HeroClass.valueOf( args[ 1 ].toUpperCase() );
		String seed = args[ 2 ];
		float epsilon = args.length > 3 ? Float.parseFloat( args[ 3 ] ) : 0.02f;
		CombatLookahead.enabled = "1".equals( System.getenv( "SPD_RETRY_LOOKAHEAD" ));
		CliOptions options = CliOptions.parse( Arrays.copyOfRange( args, 4, args.length ));
		Cli.boot( options );
		EnvConfig config = Cli.configFor( options );
		SPDEnv env = new SPDEnv( config, HeadlessGame.install() );
		run( env, hero, seed, attempts, epsilon );
	}

	private static final class Entry {
		final StateSnapshot snap;
		final int score;
		final int depth;
		final int hp;
		final int turns;

		Entry( StateSnapshot snap, int score, int depth, int hp, int turns ){
			this.snap = snap;
			this.score = score;
			this.depth = depth;
			this.hp = hp;
			this.turns = turns;
		}
	}

	private static final int BEAM = 60;

	private static void run( SPDEnv env, HeroClass hero, String seed, int attempts, float epsilon ){
		long start = System.nanoTime();
		env.reset( seed, hero );
		List<Entry> beam = new ArrayList<>();
		consider( beam, env, 0 );
		int maxDepth = 1;
		int bestScore = 0;
		int trace21Used = -1;
		int trace22Used = -1;
		int trace24Used = -1;
		int trace25Used = -1;
		int trace24HighUsed = -1;
		boolean dkTraced = false;
		boolean mapPrinted = false;
		for (int used = 0; used < attempts; used++){
			if (beam.isEmpty()) break;
			beam.sort( (a,b) -> Integer.compare( b.score, a.score ));
			Random chooser = new Random( 0x9E3779B97F4A7C15L * ( used + 1 ) ^ seed.hashCode() );
			int index = (int)( -Math.log( 1 - chooser.nextDouble()) * 2.0 );
			if (chooser.nextFloat() < 0.25f) index = chooser.nextInt( beam.size());
			String pick = System.getenv( "SPD_RETRY_PICK" );
			if (pick != null){
				boolean exact = pick.startsWith( "=" );
				int want = Integer.parseInt( exact ? pick.substring( 1 ) : pick );
				boolean found = false;
				for (int i = 0; i < beam.size(); i++){
					if (exact ? beam.get( i ).depth == want : beam.get( i ).depth >= want){
						index = i;
						found = true;
						break;
					}
				}
				if (!found) index = 0;
			}
			if (index >= beam.size()) index = beam.size() - 1;
			Entry base = beam.get( index );
			base.snap.restore( env );
			int previousDepth = Dungeon.depth;
			int lastTurn = env.turnsTotal();
			String traceUsed = System.getenv( "SPD_RETRY_TRACE" );
			boolean trace = traceUsed != null && (traceUsed.equals( "last" ) ? used == attempts - 1
					: traceUsed.equals( "best" ) ? (index == 0 && base.depth >= 20 && used >= attempts - 10)
					: traceUsed.equals( "dk20" ) ? (base.depth == 20 && base.hp >= 80 && !dkTraced)
					: traceUsed.equals( "depth21" ) ? used == trace21Used
					: traceUsed.equals( "depth22" ) ? used == trace22Used
					: traceUsed.equals( "depth24" ) ? used == trace24Used
					: traceUsed.equals( "depth25" ) ? used == trace25Used
					: traceUsed.equals( "depth24high" ) ? used == trace24HighUsed
					: traceUsed.equals( Integer.toString( used )));
			if (trace && traceUsed != null && traceUsed.equals( "dk20" )) dkTraced = true;
			DescentBot bot = new DescentBot();
			Random rnd = new Random( 0x9E3779B97F4A7C15L * ( used + 1 ) + seed.hashCode() );
			boolean gearDone = false;
			boolean healed24 = false;
		boolean healed25 = false;
			while (env.running()){
				int turns = env.turnsTotal();
				if (Dungeon.hero != null && Dungeon.hero.isAlive()
						&& (Dungeon.depth != previousDepth
						|| (turns != lastTurn && turns % (Dungeon.depth >= 24 ? 2 : Dungeon.depth >= 20 ? 10 : 50) == 0))){
					previousDepth = Dungeon.depth;
					lastTurn = turns;
					Entry added = consider( beam, env, bestScore );
					if (added != null && added.score > bestScore){
						bestScore = added.score;
						maxDepth = Math.max( maxDepth, added.depth );
						System.out.printf( "  checkpoint depth=%d turns=%d hp=%d/%d pos=%d score=%d%n",
								added.depth, added.turns, added.hp, Dungeon.hero.HT, Dungeon.hero.pos, added.score );
						System.out.flush();
					}
				}
				if (!healed24 && Dungeon.depth == 24 && "true".equals( System.getenv( "SPD_RETRY_HEAL24" ) )
						&& Dungeon.hero != null){ Dungeon.hero.HP = Dungeon.hero.HT; healed24 = true; }
				if (!healed25 && Dungeon.depth == 25 && "true".equals( System.getenv( "SPD_RETRY_HEAL25" ) )
						&& Dungeon.hero != null){ Dungeon.hero.HP = Dungeon.hero.HT; healed25 = true; }
				if (Dungeon.depth == 24 && !Dungeon.bossLevel() && "true".equals( System.getenv( "SPD_REVEAL24" ) )
						&& Dungeon.level.mapped != null){
					java.util.Arrays.fill( Dungeon.level.visited, true );
					java.util.Arrays.fill( Dungeon.level.mapped, true );
				}
				if (traceUsed != null && traceUsed.equals( "depth21" ) && trace21Used < 0 && Dungeon.depth >= 21) trace21Used = used;
				if (traceUsed != null && traceUsed.equals( "depth22" ) && trace22Used < 0 && Dungeon.depth >= 22) trace22Used = used;
				if (traceUsed != null && traceUsed.equals( "depth24" ) && trace24Used < 0 && Dungeon.depth >= 24) trace24Used = used;
				if (traceUsed != null && traceUsed.equals( "depth25" ) && trace25Used < 0 && Dungeon.depth >= 25) trace25Used = used;
				if (traceUsed != null && traceUsed.equals( "depth24high" ) && trace24HighUsed < 0 && Dungeon.depth == 24 && Dungeon.hero.HP >= 25) trace24HighUsed = used;
				int[] secondary = new int[ 1 ];
				Action action = bot.act( env, secondary );
				if ((trace || (traceUsed != null && traceUsed.equals( "depth21" ) && used == trace21Used) || (traceUsed != null && traceUsed.equals( "depth22" ) && used == trace22Used) || (traceUsed != null && traceUsed.equals( "depth24" ) && used == trace24Used) || (traceUsed != null && traceUsed.equals( "depth25" ) && used == trace25Used) || (traceUsed != null && traceUsed.equals( "depth24high" ) && used == trace24HighUsed)) && Dungeon.depth >= 15 && Dungeon.hero != null){
					if (turns == 5164 && "true".equals( System.getenv( "SPD_DEBUG_MAP" ) )){
						for (int y = 12; y < 40; y++){
							StringBuilder row = new StringBuilder();
							for (int x = 0; x < Dungeon.level.width(); x++){
								int c = x + y * Dungeon.level.width();
								Char ch = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c );
								char tile = !Dungeon.level.passable[ c ] ? '#' : Dungeon.level.solid[ c ] ? 'S' : Dungeon.level.water[ c ] ? '~' : '.';
								if (ch == Dungeon.hero) tile = '@';
								else if (ch instanceof DM300) tile = 'D';
								else if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon) tile = 'P';
								row.append( tile );
							}
							System.out.println( "MAP " + y + " " + row );
						}
						System.out.flush();
					}
					if (!gearDone){
						gearDone = true;
						Hero h = Dungeon.hero;
						if (Dungeon.depth >= 24){
							StringBuilder ex = new StringBuilder( "EXITS exit=" + Dungeon.level.exit() + " entrance=" + Dungeon.level.entrance() + " known=" + Travel.known( Dungeon.level, Dungeon.level.exit()));
							for (com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition tr : Dungeon.level.transitions){
								ex.append( ' ' ).append( tr.type ).append( '@' ).append( tr.cell()).append( ':' ).append( Travel.known( Dungeon.level, tr.cell()));
							}
							System.out.println( ex );
							if ("true".equals( System.getenv( "SPD_RETRY_MAP24" ) )){
								int exit = Dungeon.level.exit();
								int ent = Dungeon.level.entrance();
								int hpos = Dungeon.hero.pos;
								for (int y = 0; y < Dungeon.level.height(); y++){
									StringBuilder row = new StringBuilder();
									for (int x = 0; x < Dungeon.level.width(); x++){
										int c = x + y * Dungeon.level.width();
										char t;
										if (c == hpos) t = '@';
										else if (c == exit) t = '>';
										else if (c == ent) t = '<';
										else if (Dungeon.level.water[ c ]) t = '~';
										else if (Dungeon.level.pit[ c ]) t = '_';
										else if (!Dungeon.level.passable[ c ]) t = '#';
										else if (!Travel.known( Dungeon.level, c )) t = '?';
										else t = '.';
										row.append( t );
									}
									System.out.println( "M " + row );
								}
							}
							StringBuilder near = new StringBuilder( "NEAR" );
							for (int d : PathFinder.NEIGHBOURS8){
								int c = h.pos + d;
								if (c < 0 || c >= Dungeon.level.length()) continue;
								near.append( ' ' ).append( c ).append( ':' ).append( Dungeon.level.map[ c ] );
								if (Dungeon.level.traps.get( c ) != null) near.append( 'T' ).append( Dungeon.level.traps.get( c ).getClass().getSimpleName());
								if (Dungeon.level.plants.get( c ) != null) near.append( 'P' ).append( Dungeon.level.plants.get( c ).getClass().getSimpleName());
								Char oc = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c );
								if (oc != null) near.append( 'C' ).append( oc.getClass().getSimpleName());
							}
							System.out.println( near );
							StringBuilder mo = new StringBuilder( "MOBS" );
							for (Mob m : Dungeon.level.mobs) if (m.isAlive()) mo.append( ' ' ).append( m.getClass().getSimpleName()).append( '@').append( m.pos ).append( ':' ).append( m.HP ).append( '/' ).append( m.HT ).append( ':' ).append( m.state );
							System.out.println( mo );
							System.out.flush();
						}
						StringBuilder g = new StringBuilder();
						com.shatteredpixel.shatteredpixeldungeon.items.Item[] worn = new com.shatteredpixel.shatteredpixeldungeon.items.Item[]{ h.belongings.weapon(), h.belongings.armor(), h.belongings.ring(), h.belongings.misc(), h.belongings.artifact() };
						for (com.shatteredpixel.shatteredpixeldungeon.items.Item w : worn) if (w != null) g.append( w.getClass().getSimpleName()).append( '+').append( w.level()).append( ' ' );
						System.out.println( "GEAR " + g + "str=" + h.STR + "atk=" + h.attackSkill( null ) + "def=" + h.defenseSkill( null ));
					}
					StringBuilder sb = new StringBuilder();
					for (Mob m : Dungeon.level.mobs){
						if (m instanceof DM300 || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon
								|| m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing
								|| m.getClass().getSimpleName().startsWith( "DK" )){
							sb.append( m.getClass().getSimpleName()).append( '@').append( m.pos ).append( ':' )
									.append( m.HP ).append( '/' ).append( m.HT ).append( ':' ).append( m.state );
							if (m instanceof DM300) sb.append( ((DM300) m).isSupercharged() ? ":SC" : "" );
							if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing)
								sb.append( ":sh=" ).append( m.shielding());
							sb.append( ' ' );
						}
					}
					String slotInfo = "";
					if (action == Action.USE){
						com.shatteredpixel.shatteredpixeldungeon.items.Item it = env.mapper().slot( secondary[ 0 ] );
						slotInfo = " slot=" + secondary[ 0 ] + " item=" + (it == null ? "null" : it.getClass().getSimpleName() + "+" + it.level());
					}
					if (env.mode() == EnvMode.TARGETING){
						int tc = env.mapper().targetCell( secondary[ 0 ] );
						Mob tm = Dungeon.level.findMob( tc );
						slotInfo += " targetCell=" + tc + " targetMob=" + (tm == null ? "null" : tm.getClass().getSimpleName() + "@" + tm.pos + ":" + tm.alignment + ":" + tm.state.getClass().getSimpleName());
					}
					if (Dungeon.depth == 24 && !mapPrinted){
						mapPrinted = true;
						int w = Dungeon.level.width();
						for (int y = 0; y < Dungeon.level.height(); y++){
							StringBuilder row = new StringBuilder();
							for (int x = 0; x < w; x++){
								int c = x + y * w;
								Char oc = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c );
								char tile;
								if (oc == Dungeon.hero) tile = '@';
								else if (oc != null && oc.alignment == Char.Alignment.ENEMY) tile = 'm';
								else if (c == Dungeon.level.exit()) tile = 'E';
								else if (c == Dungeon.level.entrance()) tile = 'I';
								else if (!Dungeon.level.passable[ c ]) tile = '#';
								else if (!com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel.known( Dungeon.level, c )) tile = '?';
								else if (Dungeon.level.water[ c ]) tile = '~';
								else tile = '.';
								row.append( tile );
							}
							System.out.println( "MAP24 " + y + " " + row );
						}
						System.out.flush();
					}
					if (Dungeon.depth >= 24){
						StringBuilder d25 = new StringBuilder( "D" + Dungeon.depth + " mobs" );
						for (Mob m : Dungeon.level.mobs) if (m.isAlive()) d25.append( ' ' ).append( m.getClass().getSimpleName()).append( '@').append( m.pos ).append( ':' ).append( m.HP ).append( '/' ).append( m.HT ).append( ':' ).append( m.state );
						d25.append( " vis=" ).append( Dungeon.hero.visibleEnemies()).append( " root=" ).append( Dungeon.hero.rooted).append( " para=" ).append( Dungeon.hero.paralysed);
						System.out.println( d25 );
					}
					System.out.printf( "T%d used=%d mode=%s turn=%d hp=%d/%d pos=%d gold=%d act=%s%s %s%n", 0, used, env.mode(), turns,
							Dungeon.hero.HP, Dungeon.hero.HT, Dungeon.hero.pos, Dungeon.gold, action, slotInfo, sb );
					StringBuilder inv = new StringBuilder();
					float[] sm = new float[ 64 ];
					env.mapper().slotMask( sm );
					for (int s = 0; s < sm.length; s++){
						if (sm[ s ] < 0.5f) continue;
						com.shatteredpixel.shatteredpixeldungeon.items.Item it = env.mapper().slot( s );
						if (it != null) inv.append( it instanceof com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed
								? it.getClass().getEnclosingClass().getSimpleName() + "Seed"
								: it.getClass().getSimpleName()).append( ' ' );
					}
					System.out.println( "INV " + inv );
					if (Dungeon.hero.belongings.getItem( Waterskin.class ) != null) System.out.println( "WATER " + Dungeon.hero.belongings.getItem( Waterskin.class ).volume() );
					System.out.flush();
				}
				float chance = Dungeon.depth >= 20 ? Math.max( epsilon, 0.12f ) : epsilon;
				if (env.mode() == EnvMode.WORLD && Dungeon.hero != null
						&& rnd.nextFloat() < chance){
					Action random = Dungeon.hero.visibleEnemies() == 0
							? randomWorld( env, rnd )
							: randomCombat( env, rnd );
					if (random != null){
						action = random;
						secondary[ 0 ] = 0;
					}
				}
				env.step( action, secondary[ 0 ] );
			}
			boolean win = env.endReason() == RewardModel.TerminateReason.VICTORY;
			maxDepth = Math.max( maxDepth, Statistics.deepestFloor );
			if (win){
				System.out.printf( "[OK] retry %s %s won on attempt %d depth=%d in %.1f s%n",
						hero, seed, used + 1, Statistics.deepestFloor, ( System.nanoTime() - start ) / 1e9 );
				return;
			}
			if (attempts <= 30 || ( used + 1 ) % 200 == 0){
				System.out.printf( "  attempt %d depth=%d turns=%d reason=%s hp=%s/%s pos=%s beam=%d%n",
						used + 1, Statistics.deepestFloor, env.turnsTotal(), env.endReason(),
						Dungeon.hero == null ? "?" : Dungeon.hero.HP,
						Dungeon.hero == null ? "?" : Dungeon.hero.HT,
						Dungeon.hero == null ? "?" : Dungeon.hero.pos, beam.size());
				System.out.flush();
			}
		}
		System.out.printf( "[WARN] retry %s %s failed %d attempts maxDepth=%d in %.1f s%n",
				hero, seed, attempts, maxDepth, ( System.nanoTime() - start ) / 1e9 );
	}

	private static Entry consider( List<Entry> beam, SPDEnv env, int bestScore ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || Dungeon.level == null) return null;
		boolean poisoned = hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class ) != null
				|| hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding.class ) != null
				|| hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze.class ) != null;
		if (Dungeon.depth < 20 && (hero.HP * 5 <= hero.HT || (hero.HP * 2 <= hero.HT && (poisoned || hero.isStarving())))){
			boolean rescue = false;
			for (Item it : hero.belongings.backpack.items){
				if (it instanceof PotionOfHealing) rescue = true;
			}
			if (!rescue) return null;
		}
		int boss = 0;
		int shieldProgress = 0;
		for (Mob mob : Dungeon.level.mobs){
			if (mob.isAlive() && mob.hasProperty( Char.Property.BOSS )){
				boss = Math.max( boss, (mob.HT - mob.HP) * 1000 / Math.max( 1, mob.HT ));
			}
			if (mob.isAlive() && mob instanceof DwarfKing && mob.shielding() > 0){
				shieldProgress = Math.max( shieldProgress, (300 - mob.shielding()) * 1000 );
			}
		}
		int visited = 0;
		if (Dungeon.level.visited != null){
			for (boolean cell : Dungeon.level.visited) if (cell) visited++;
		}
		int resources = 0;
		boolean purity = false;
		boolean para = false;
		for (Item it : hero.belongings.backpack.items){
			if (it instanceof PotionOfPurity) purity = true;
			if (it instanceof PotionOfParalyticGas) para = true;
		}
		for (Item it : hero.belongings.backpack.items){
			if (it instanceof PotionOfHealing) resources += 150000;
			else if (it instanceof ScrollOfUpgrade) resources += 100000;
			else if (it instanceof StoneOfBlink) resources += 100000;
			else if (it instanceof PotionOfInvisibility) resources += 70000;
			else if (it instanceof PotionOfHaste) resources += 70000;
			else if (it instanceof PotionOfPurity) resources += purity && para ? 250000 : 30000;
			else if (it instanceof PotionOfParalyticGas) resources += purity && para ? 250000 : 30000;
			else if (it instanceof PotionOfShielding) resources += 50000;
			else if (it instanceof PotionOfEarthenArmor) resources += 50000;
			else if (it instanceof Sungrass.Seed) resources += Dungeon.depth >= 20 ? 300000 : 10000;
			else if (it instanceof Food) resources += Dungeon.depth >= 20 ? 100000 : 15000;
			else if (it instanceof Wand) resources += 10000 + Math.max( 0, ((Wand) it).curCharges ) * 5000;
			else if (it instanceof Potion || it instanceof Scroll) resources += 5000;
		}
		if (hero.belongings.weapon() != null){
			resources += hero.belongings.weapon().level() * 30000;
			if (hero.belongings.weapon() instanceof MeleeWeapon) resources += ((MeleeWeapon) hero.belongings.weapon()).tier * 60000;
		}
		if (hero.belongings.armor() != null){
			resources += hero.belongings.armor().level() * 30000;
			resources += hero.belongings.armor().tier * 40000;
		}
		if (hero.belongings.ring() != null) resources += 20000 + hero.belongings.ring().level() * 10000;
		if (hero.belongings.misc() != null) resources += 20000 + hero.belongings.misc().level() * 10000;
		if (hero.belongings.artifact() != null) resources += 30000 + hero.belongings.artifact().level() * 10000;
		resources += hero.lvl * 30000 + hero.HT * 500;
		int score = Dungeon.depth * 10000000 + hero.HP * 10000 / Math.max( 1, hero.HT ) * 10
				+ boss * 100 + shieldProgress + Math.min( visited, 2000 ) * 5
				+ (Dungeon.depth >= 24 ? resources * 5 : resources);
		if (Dungeon.depth >= 24) score += hero.HP * 50000;
		else if (Dungeon.depth >= 20) score += hero.HP * 5000;
		Entry candidate = new Entry( StateSnapshot.capture( env ), score, Dungeon.depth, hero.HP, env.turnsTotal());
		Entry worstSame = null;
		int same = 0;
		for (Entry e : beam){
			if (e.depth == candidate.depth && (worstSame == null || e.score < worstSame.score)) worstSame = e;
			if (e.depth == candidate.depth) same++;
		}
		if (same >= (Dungeon.depth >= 24 ? 36 : Dungeon.depth >= 20 ? 24 : 12)){
			if (score > worstSame.score){
				beam.remove( worstSame );
				beam.add( candidate );
				return candidate;
			}
			return null;
		}
		if (beam.size() < BEAM){
			beam.add( candidate );
			return candidate;
		}
		Entry worst = beam.get( 0 );
		for (Entry e : beam) if (e.score < worst.score) worst = e;
		if (score > worst.score){
			beam.remove( worst );
			beam.add( candidate );
			return candidate;
		}
		return null;
	}

	private static Action randomCombat( SPDEnv env, Random rnd ){
		float[] mask = env.actionMask();
		boolean[] hazards = Travel.hazards( Dungeon.level );
		int w = Dungeon.level.width();
		List<Action> choices = new ArrayList<>();
		for (Action a : Action.values()){
			if (!a.directional() || a.index >= mask.length || mask[ a.index ] < 0.5f) continue;
			int cell = Dungeon.hero.pos + a.dy * w + a.dx;
			if (cell < 0 || cell >= Dungeon.level.length()) continue;
			boolean attack = Dungeon.level.findMob( cell ) != null;
			if (!attack && (!Dungeon.level.passable[ cell ] || hazards[ cell ])) continue;
			choices.add( a );
		}
		if (choices.isEmpty()) return null;
		return choices.get( rnd.nextInt( choices.size() ));
	}

	private static Action randomWorld( SPDEnv env, Random rnd ){
		float[] mask = env.actionMask();
		List<Action> choices = new ArrayList<>();
		for (Action a : Action.values()){
			if (a.index >= mask.length || mask[ a.index ] < 0.5f) continue;
			if (a.directional() || a == Action.WAIT || a == Action.SEARCH || a == Action.REST
					|| a == Action.TRAVEL_STAIRS || a == Action.TRAVEL_EXPLORE || a == Action.TRAVEL_ITEM){
				choices.add( a );
			}
		}
		return choices.isEmpty() ? null : choices.get( rnd.nextInt( choices.size() ));
	}
}
