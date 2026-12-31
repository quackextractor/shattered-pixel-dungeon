package com.shatteredpixel.shatteredpixeldungeon.superintelligence.diag;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.Action;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.EnvMode;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.StateSnapshot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.DescentBot;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

final class EndgameBeam {

	private static final class Node {
		final StateSnapshot snap;
		final double score;
		final String key;
		final int turn;

		Node( StateSnapshot snap, double score, String key, int turn ){
			this.snap = snap;
			this.score = score;
			this.key = key;
			this.turn = turn;
		}
	}

	private EndgameBeam(){}

	static double evaluation( SPDEnv env ){
		if (!env.running()) return env.endReason() == RewardModel.TerminateReason.VICTORY ? 1e12 : -1e9;
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || hero.HP <= 0) return -1e9;
		int yogHp = 1000, phase = 5, fistDamage = 0, fists = 0;
		boolean invulnFist = false;
		int fistAuraProgress = 0;
		int targeted = 0;
		boolean yogSeen = false;
		Mob vulnerableFist = null;
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive()) continue;
			if (mob instanceof YogDzewa){
				yogSeen = true;
				yogHp = mob.HP;
				phase = ((YogDzewa) mob).phase();
				targeted = ((YogDzewa) mob).targetingAt( hero.pos );
			} else if (mob instanceof YogFist){
				fists++;
				int done = Math.max( 0, mob.HT - mob.HP );
				com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity.DeferedDamage defer
						= mob.buff( com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity.DeferedDamage.class );
				if (defer != null) done += defer.totalIncomingDMG();
				fistDamage += done;
				if (mob.isInvulnerable( null )){
					invulnFist = true;
					fistAuraProgress = Math.max( fistAuraProgress, Math.min( 6, Dungeon.level.distance( mob.pos, 400 )));
				} else if (vulnerableFist == null
						|| Dungeon.level.distance( hero.pos, mob.pos ) < Dungeon.level.distance( hero.pos, vulnerableFist.pos )){
					vulnerableFist = mob;
				}
			}
		}
		double score = hero.HP * 1200.0 + (1000 - yogHp) * 800.0 + phase * 2000000.0
				+ fistDamage * (phase == 4 ? 2500.0 : 160.0) - fists * 15000.0;
		if (fists == 0 && phase > 0 && phase < 5){
			score += 500000.0;
			score -= Dungeon.level.distance( hero.pos, 400 ) * 200.0;
		}
		if (invulnFist){
			score += Math.min( 6, Dungeon.level.distance( hero.pos, 400 )) * 3000.0;
			if (Dungeon.level.distance( hero.pos, 400 ) >= 6) score += 100000.0;
			score += fistAuraProgress * 40000.0;
		}
		if (vulnerableFist != null){
			score -= Dungeon.level.distance( hero.pos, vulnerableFist.pos ) * 250.0;
		}
		if (phase == 5 && fists == 0){
			score += (1000 - yogHp) * 100000.0;
			score -= Dungeon.level.distance( hero.pos, 400 ) * 500.0;
			score -= targeted * 35000.0;
		}
		if (!yogSeen){
			score += 100000000.0;
			if (Dungeon.depth > 25) score += 500000000.0;
			int target = Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel
					? com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel.AMULET_POS : Dungeon.level.exit();
			score -= Dungeon.level.distance( hero.pos, target ) * 5000.0;
		}
		if (hero.isStarving()) score -= 25000.0;
		return score;
	}

	private static String key(){
		Hero hero = Dungeon.hero;
		if (hero == null) return "dead";
		int yogHp = -1, phase = -1, fists = 0, fistHp = 0;
		for (Mob mob : Dungeon.level.mobs){
			if (!mob.isAlive()) continue;
			if (mob instanceof YogDzewa){
				yogHp = mob.HP;
				phase = ((YogDzewa) mob).phase();
			} else if (mob instanceof YogFist){
				fists++;
				fistHp += mob.HP;
			}
		}
		return Dungeon.depth + ":" + hero.pos + ":" + hero.HP + ":" + phase + ":" + yogHp + ":" + fists + ":" + fistHp;
	}

	private static void finish( SPDEnv env, DescentBot bot, int[] secondary ){
		int guard = 0;
		while (env.running() && env.mode() != EnvMode.WORLD && guard++ < 40){
			Action action;
			try{
				action = bot.act( env, secondary );
			} catch (RuntimeException e){
				break;
			}
			try{
				env.step( action, secondary[ 0 ] );
			} catch (RuntimeException e){
				break;
			}
		}
	}

	private static final class Choice {
		final Action action;
		final int secondary;
		Choice( Action action, int secondary ){
			this.action = action;
			this.secondary = secondary;
		}
	}

	private static List<Choice> candidates( SPDEnv env, Random rnd ){
		float[] mask = env.actionMask();
		List<Action> moves = new ArrayList<>();
		for (Action a : Action.values()){
			if (a.index >= mask.length || mask[ a.index ] < 0.5f) continue;
			if (a.directional() || a == Action.WAIT || a == Action.REST || a == Action.SEARCH
					|| a == Action.TRAVEL_STAIRS || a == Action.TRAVEL_EXPLORE || a == Action.TRAVEL_ITEM){
				moves.add( a );
			}
		}
		List<Choice> picked = new ArrayList<>();
		int want = Math.min( 4, moves.size());
		while (picked.size() < want && !moves.isEmpty()){
			Action a = moves.remove( rnd.nextInt( moves.size()));
			boolean dup = false;
			for (Choice c : picked) if (c.action == a) dup = true;
			if (!dup) picked.add( new Choice( a, 0 ));
		}
		if (mask.length > Action.USE.index && mask[ Action.USE.index ] > 0.5f){
			float[] sm = env.slotMask();
			List<Integer> slots = new ArrayList<>();
			for (int s = 0; s < sm.length && s < env.mapper().slots().size(); s++){
				if (sm[ s ] > 0.5f && env.mapper().slot( s ) != null) slots.add( s );
			}
			int uses = Math.min( 2, slots.size());
			for (int k = 0; k < uses; k++){
				int s = slots.remove( rnd.nextInt( slots.size()));
				picked.add( new Choice( Action.USE, s ));
			}
		}
		return picked;
	}

	static boolean search( SPDEnv env, StateSnapshot start, int width, int turns ){
		DescentBot.endgameRush = true;
		Random rnd = new Random( 0x5EEDL );
		List<Node> beam = new ArrayList<>();
		start.restore( env );
		if ("1".equals( System.getenv( "SPD_ENDGAME_DEBUG" ))){
			Hero h = Dungeon.hero;
			StringBuilder inv = new StringBuilder();
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item it : h.belongings.backpack.items){
				inv.append( it.getClass().getSimpleName()).append( ' ' );
			}
			System.out.println( "  endgame items " + inv );
			StringBuilder all = new StringBuilder();
			for (int s = 0; s < 64; s++){
				com.shatteredpixel.shatteredpixeldungeon.items.Item it = env.mapper().slot( s );
				if (it != null) all.append( s ).append( ':' ).append( it.getClass().getSimpleName());
				if (it instanceof com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed){
					all.append( '(' ).append( it.getClass().getEnclosingClass().getSimpleName()).append( 'x' ).append( it.quantity() ).append( ')' );
				}
				if (it != null) all.append( " st=" ).append( it.status() ).append( ' ' );
			}
			System.out.println( "  endgame slots " + all );
			System.out.println( "  endgame armor " + h.belongings.armor() + " weapon " + h.belongings.weapon() + " ability "
					+ h.armorAbility + " charge " + (h.belongings.armor() instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor
					? ((com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor) h.belongings.armor()).charge : -1));
		}
		beam.add( new Node( start, evaluation( env ), key(), 0 ));
		int[] secondary = new int[ 1 ];
		for (int turn = 1; turn <= turns; turn++){
			List<Node> next = new ArrayList<>();
			Set<String> seen = new HashSet<>();
			for (Node node : beam){
				node.snap.restore( env );
				if (!env.running()) continue;
				List<Choice> alts = candidates( env, rnd );
				for (Choice alt : alts){
					node.snap.restore( env );
					try{
						env.step( alt.action, alt.secondary );
					} catch (RuntimeException e){
						continue;
					}
					if (env.running() && env.mode() != EnvMode.WORLD) finish( env, new DescentBot(), secondary );
					double score = evaluation( env );
					if (score > 1e11){
						System.out.printf( "[OK] endgame win turn=%d%n", turn );
						System.out.flush();
						return true;
					}
					if (env.running() && Dungeon.hero != null && Dungeon.hero.isAlive()){
						StateSnapshot snap = StateSnapshot.capture( env );
						String k = key();
						if (!k.equals( node.key ) && seen.add( k )) next.add( new Node( snap, score, k, turn ));
					}
				}
				node.snap.restore( env );
				DescentBot bot = new DescentBot();
				try{
					Action action = bot.act( env, secondary );
					if ("1".equals( System.getenv( "SPD_ENDGAME_DEBUG" )) && turn >= 118 && turn <= 128 && node.turn == turn - 1){
						Hero h = Dungeon.hero;
						System.out.printf( "      teacher turn=%d pos=%d hp=%d act=%s sec=%d%n", turn, h.pos, h.HP, action, secondary[ 0 ] );
					}
					env.step( action, secondary[ 0 ] );
					finish( env, bot, secondary );
				} catch (RuntimeException e){
					continue;
				}
				if (env.running() && env.endReason() == RewardModel.TerminateReason.VICTORY){
					System.out.printf( "[OK] endgame win turn=%d%n", turn );
					System.out.flush();
					return true;
				}
				double score = evaluation( env );
				if (env.running() && Dungeon.hero != null && Dungeon.hero.isAlive()){
					StateSnapshot snap = StateSnapshot.capture( env );
					String k = key();
					if (!k.equals( node.key ) && seen.add( k )) next.add( new Node( snap, score, k, turn ));
				}
			}
			if (next.isEmpty()) break;
			next.sort( (a,b) -> Double.compare( b.score, a.score ));
			while (next.size() > width) next.remove( next.size() - 1 );
			beam = next;
			Node top = beam.get( 0 );
			System.out.printf( "  endgame turn=%d best=%.0f key=%s beam=%d%n", turn, top.score, top.key, beam.size());
			if ("1".equals( System.getenv( "SPD_ENDGAME_DEBUG" )) && turn >= 117 && turn <= 129){
				top.snap.restore( env );
				Hero h = Dungeon.hero;
				if (h != null){
					System.out.printf( "    hero hp=%d/%d pos=%d root=%s blind=%s starve=%s vis=%d%n", h.HP, h.HT, h.pos, h.rooted,
							h.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness.class ) != null,
							h.isStarving(), h.visibleEnemies());
				}
				for (com.shatteredpixel.shatteredpixeldungeon.actors.Char c : com.shatteredpixel.shatteredpixeldungeon.actors.Actor.chars()){
					if (c instanceof Mob && ((Mob)c).alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY){
						System.out.printf( "    mob %s pos=%d hp=%d/%d alive=%s inv=%s state=%s%n", c.getClass().getSimpleName(), c.pos, c.HP, c.HT,
								c.isAlive(), ((Mob)c).isInvulnerable( null ), ((Mob)c).state == null ? "?" : ((Mob)c).state.getClass().getSimpleName());
					}
				}
			}
			System.out.flush();
		}
		return false;
	}
}
