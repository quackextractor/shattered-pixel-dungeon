package com.shatteredpixel.shatteredpixeldungeon.superintelligence.policy;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.env.SPDEnv;

import java.util.ArrayList;
import java.util.List;

final class TalentChoice {

	private static final int[] POSITION_ORDER = { 3, 2, 0, 1 };

	private TalentChoice(){}

	static int pick( SPDEnv env ){
		List< Talent > choices = env.mapper().talentChoices();
		float[] mask = env.slotMask();
		int best = 0, bestRank = Integer.MAX_VALUE;
		for (int i = 0; i < choices.size() && i < mask.length; i++){
			int rank = mask[ i ] > 0.5f ? rank( choices.get( i )) : Integer.MAX_VALUE;
			if (rank < bestRank){
				bestRank = rank;
				best = i;
			}
		}
		return best;
	}

	private static int rank( Talent talent ){
		for (int tier = 0; tier < Dungeon.hero.talents.size(); tier++){
			int position = new ArrayList<>( Dungeon.hero.talents.get( tier ).keySet() ).indexOf( talent );
			if (position < 0) continue;
			for (int r = 0; r < POSITION_ORDER.length; r++) if (POSITION_ORDER[ r ] == position) return tier * 10 + r;
			return tier * 10 + POSITION_ORDER.length;
		}
		return Integer.MAX_VALUE - 1;
	}
}
