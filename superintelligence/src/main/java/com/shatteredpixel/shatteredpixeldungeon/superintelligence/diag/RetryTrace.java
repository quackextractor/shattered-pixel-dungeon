package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Travel;
import com.watabou.utils.PathFinder;

import java.util.List;
import java.util.Random;

final class RetryTrace {

	static final class Pick {
		final int index;
		final boolean missing;
		final boolean auto;

		Pick( int index, boolean missing, boolean auto ){
			this.index = index;
			this.missing = missing;
			this.auto = auto;
		}
	}

	private final boolean compact;
	private boolean mapPrinted;
	private boolean gearDone;

	RetryTrace( boolean compact ){
		this.compact = compact;
	}

	void startAttempt(){
		gearDone = false;
	}

	static Pick select( List<RetryDiag.Entry> beam, String pick, String seed, int used ){
		Random chooser = new Random( 0x9E3779B97F4A7C15L * ( used + 1 ) ^ seed.hashCode() );
		int index = (int)( -Math.log( 1 - chooser.nextDouble()) * 2.0 );
		if (chooser.nextFloat() < 0.25f) index = chooser.nextInt( beam.size());
		boolean pickMissing = false;
		boolean autoPick = false;
		if ("high25".equals( pick )){
			boolean found = false;
			for (int i = 0; i < beam.size(); i++){
				if (beam.get( i ).depth >= 25 && beam.get( i ).hp >= 90){
					index = i;
					found = true;
					break;
				}
			}
			if (!found) pickMissing = true;
		} else if (pick != null && pick.startsWith( "hp" )){
			boolean found = false;
			boolean low = pick.startsWith( "hp15" );
			int wantHp = Integer.parseInt( pick.substring( low ? 4 : 2 ));
			for (int i = 0; i < beam.size(); i++){
				if (beam.get( i ).depth >= (low ? 15 : 25) && beam.get( i ).hp == wantHp){
					index = i;
					found = true;
					break;
				}
			}
			if (!found) pickMissing = true;
		} else if (pick != null && (pick.startsWith( "pos" ) || pick.startsWith( "turn" ))){
			boolean found = false;
			boolean byPos = pick.startsWith( "pos" );
			int want = Integer.parseInt( pick.substring( byPos ? 3 : 4 ));
			for (int i = 0; i < beam.size(); i++){
				RetryDiag.Entry e = beam.get( i );
				if (e.depth >= 25 && (byPos ? e.pos : e.turns) == want){
					index = i;
					found = true;
					break;
				}
			}
			if (!found) pickMissing = true;
		} else if (pick != null){
			boolean auto = pick.startsWith( "auto" );
			autoPick = auto;
			String raw = auto ? pick.substring( 4 ) : pick;
			boolean exact = raw.startsWith( "=" );
			int want = Integer.parseInt( exact ? raw.substring( 1 ) : raw );
			boolean found = false;
			for (int i = 0; i < beam.size(); i++){
				if (exact ? beam.get( i ).depth == want : beam.get( i ).depth >= want){
					index = i;
					found = true;
					break;
				}
			}
			if (!found && !auto) index = 0;
			if (!found) pickMissing = true;
		}
		return new Pick( index, pickMissing, autoPick );
	}

	void print( SPDEnv env, Action action, int[] secondary, int used, int turns, boolean perturbed ){
		if (!compact && turns == 5164 && "true".equals( System.getenv( "SPD_DEBUG_MAP" ) )){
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
				if (!compact && "true".equals( System.getenv( "SPD_RETRY_MAP24" ) )){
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
				if (!compact){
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
			}
			if (!compact){
				StringBuilder g = new StringBuilder();
				com.shatteredpixel.shatteredpixeldungeon.items.Item[] worn = new com.shatteredpixel.shatteredpixeldungeon.items.Item[]{ h.belongings.weapon(), h.belongings.armor(), h.belongings.ring(), h.belongings.misc(), h.belongings.artifact() };
				for (com.shatteredpixel.shatteredpixeldungeon.items.Item w : worn) if (w != null) g.append( w.getClass().getSimpleName()).append( '+').append( w.level()).append( ' ' );
				System.out.println( "GEAR " + g + "str=" + h.STR + "atk=" + h.attackSkill( null ) + "def=" + h.defenseSkill( null ));
			}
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
			Item it = env.mapper().slot( secondary[ 0 ] );
			slotInfo = " slot=" + secondary[ 0 ] + " item=" + (it == null ? "null" : it.getClass().getSimpleName() + "+" + it.level());
		}
		if (env.mode() == EnvMode.TARGETING){
			int tc = env.mapper().targetCell( secondary[ 0 ] );
			Mob tm = Dungeon.level.findMob( tc );
			slotInfo += " targetCell=" + tc + " targetMob=" + (tm == null ? "null" : tm.getClass().getSimpleName() + "@" + tm.pos + ":" + tm.alignment + ":" + tm.state.getClass().getSimpleName());
		}
		if (!compact && Dungeon.depth == 24 && !mapPrinted){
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
		if (!compact && Dungeon.depth >= 24){
			StringBuilder d25 = new StringBuilder( "D" + Dungeon.depth + " mobs" );
			for (Mob m : Dungeon.level.mobs) if (m.isAlive()) d25.append( ' ' ).append( m.getClass().getSimpleName()).append( '@').append( m.pos ).append( ':' ).append( m.HP ).append( '/' ).append( m.HT ).append( ':' ).append( m.state );
			for (Char c : com.shatteredpixel.shatteredpixeldungeon.actors.Actor.chars()){
				if (c instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist) d25.append( " FISTCHAR@").append( c.pos ).append( ':' ).append( c.HP );
				if (c instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa) d25.append( " YOGPHASE=").append( ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa) c).phase());
			}
			d25.append( " vis=" ).append( Dungeon.hero.visibleEnemies()).append( " root=" ).append( Dungeon.hero.rooted).append( " para=" ).append( Dungeon.hero.paralysed);
			System.out.println( d25 );
		}
		System.out.printf( "T%d used=%d mode=%s turn=%d hp=%d/%d pos=%d gold=%d act=%s%s%s %s%n", 0, used, env.mode(), turns,
				Dungeon.hero.HP, Dungeon.hero.HT, Dungeon.hero.pos, Dungeon.gold, action, slotInfo,
				perturbed ? " perturbed=1" : "", sb );
		if (!compact){
			StringBuilder inv = new StringBuilder();
			float[] sm = new float[ 64 ];
			env.mapper().slotMask( sm );
			for (int s = 0; s < sm.length; s++){
				if (sm[ s ] < 0.5f) continue;
				Item it = env.mapper().slot( s );
				if (it != null) inv.append( it instanceof com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed
						? it.getClass().getEnclosingClass().getSimpleName() + "Seed"
						: it.getClass().getSimpleName()).append( ' ' );
			}
			System.out.println( "INV " + inv );
			if (Dungeon.hero.belongings.getItem( Waterskin.class ) != null) System.out.println( "WATER " + Dungeon.hero.belongings.getItem( Waterskin.class ).volume() );
			if (Dungeon.depth == 18){
				StringBuilder mo = new StringBuilder( "M18" );
				for (Mob m : Dungeon.level.mobs){
					if (!m.isAlive() || Dungeon.level.distance( m.pos, Dungeon.hero.pos ) > 6) continue;
					mo.append( ' ' ).append( m.getClass().getSimpleName()).append( '@').append( m.pos ).append( ':' )
							.append( m.HP ).append( '/' ).append( m.HT ).append( ':' ).append( m.alignment ).append( ':' ).append( m.state.getClass().getSimpleName());
				}
				System.out.println( mo );
				Hero hh = Dungeon.hero;
				StringBuilder bf = new StringBuilder();
				for (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff b : hh.buffs()) bf.append( b.getClass().getSimpleName()).append( ' ' );
				StringBuilder nb = new StringBuilder();
				for (int d : PathFinder.NEIGHBOURS8){
					int c = hh.pos + d;
					if (c < 0 || c >= Dungeon.level.length()) continue;
					Char oc = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c );
					nb.append( ' ' ).append( c ).append( ':' ).append( Dungeon.level.map[ c ] );
					if (oc != null) nb.append( 'C' ).append( oc.getClass().getSimpleName());
				}
				System.out.println( "H18 pos=" + hh.pos + " rooted=" + hh.rooted + " para=" + hh.paralysed + " ready=" + hh.ready
						+ " cur=" + hh.curAction + " buffs=" + bf + " near=" + nb );
			}
		}
		System.out.flush();
	}
}
