package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;


public class EnvConfig {


	public int maxSlots = 96;


	public int gridWidth = 48;
	public int gridHeight = 48;


	public int spatialChannels(){
		return com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.GridChannel.spatialCount();
	}


	public int turnLimitPerFloor = 1800;


	public int turnLimitTotal = 40000;


	public int actorStepLimit = 20000;


	public int travelRules = Travel.RULES;


	public int stallLimit = 120;


	public int freeStepBudget = 250;






	public boolean allowEquipping = true;



	public boolean allowAlchemy = true;


	public boolean subModeProgressOnly = true;


	public boolean recordRngFingerprint = true;


	public float craftReward = 25f;


	public float craftMeatPieReward = 100f;



	public float identifiedReward = 0.5f;


	public float curseEquippedPenalty = -5f;


	public float curseRemovedReward = 1.5f;


	public float equipTooStrongPenalty = -2f;


	public float curedDebuffReward = 1.5f;


	public float eatenEarlyPenalty = -1f;


	public float menuNoopPenalty = -1f;


	public float levelUpReward = 2f;


	public float strengthGainReward = 1f;


	public float goldLostFactor = 2f;


	public float itemValueBag = 3f;


	public float itemValueEquipBase = 1f;


	public float itemValueEquipLevel = 0.5f;


	public float itemValueOther = 0.5f;

	public float pickupFood = 200f;

	public float pickupPower = 300f;

	public float pickupConsumable = 75f;

	public float pickupGear = 100f;


	public float bossSlainFactor = 2f;


	public float maxHpGainCap = 10f;


	public int curriculumFadeStartDepth = 3;


	public int curriculumFadeEndDepth = 10;


	public float turnCost = 1f;


	public float depthReward = 1800f;


	public float exploreReward = 0.05f;

	public float bossDamageReward = 30f;

	public float floorExploredReward = 600f;


	public float visitReward = 1.5f;


	public float maxHpReward = 0.5f;


	public float talentReward = 400f;

	public float stairPotentialWeight = 2f;

	public float shapingGamma = 0.99f;


	public float goldReward = 0.05f;


	public float damagePenalty = 40f;


	public float killReward = 150f;


	public float sneakAttackReward = 300f;


	public float freeStepCostFactor = 0.5f;


	public float deathPenalty = 2500f;


	public float stallPenalty = 4500f;


	public float turnLimitPenalty = 2000f;


	public float victoryReward = 60000f;


	public com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardProfile rewardProfile
			= com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardProfile.DEFAULT;



	public float dialogAgeSeconds = 0.25f;


	public void writeTo( DataOutputStream out ) throws IOException {
		out.writeInt( maxSlots );
		out.writeInt( gridWidth );
		out.writeInt( gridHeight );
		out.writeInt( turnLimitPerFloor );
		out.writeInt( turnLimitTotal );
		out.writeInt( actorStepLimit );
		out.writeInt( travelRules );
		out.writeInt( stallLimit );
		out.writeInt( freeStepBudget );
		out.writeFloat( turnCost );
		out.writeFloat( depthReward );
		out.writeFloat( exploreReward );
		out.writeFloat( bossDamageReward );
		out.writeFloat( floorExploredReward );
		out.writeFloat( visitReward );
		out.writeFloat( stairPotentialWeight );
		out.writeFloat( shapingGamma );
		out.writeFloat( maxHpReward );
		out.writeFloat( talentReward );
		out.writeFloat( goldReward );
		out.writeFloat( damagePenalty );
		out.writeFloat( killReward );
		out.writeFloat( sneakAttackReward );
		out.writeFloat( freeStepCostFactor );
		out.writeFloat( deathPenalty );
		out.writeFloat( stallPenalty );
		out.writeFloat( turnLimitPenalty );
		out.writeFloat( victoryReward );
		out.writeFloat( dialogAgeSeconds );
		out.writeFloat( identifiedReward );
		out.writeFloat( curseEquippedPenalty );
		out.writeFloat( curseRemovedReward );
		out.writeFloat( equipTooStrongPenalty );
		out.writeFloat( curedDebuffReward );
		out.writeFloat( eatenEarlyPenalty );
		out.writeFloat( menuNoopPenalty );
		out.writeFloat( levelUpReward );
		out.writeFloat( strengthGainReward );
		out.writeFloat( goldLostFactor );
		out.writeFloat( itemValueBag );
		out.writeFloat( itemValueEquipBase );
		out.writeFloat( itemValueEquipLevel );
		out.writeFloat( itemValueOther );
		out.writeFloat( pickupFood );
		out.writeFloat( pickupPower );
		out.writeFloat( pickupConsumable );
		out.writeFloat( pickupGear );
		out.writeFloat( bossSlainFactor );
		out.writeFloat( maxHpGainCap );
		out.writeInt( curriculumFadeStartDepth );
		out.writeInt( curriculumFadeEndDepth );
		out.writeBoolean( allowEquipping );
		out.writeBoolean( allowAlchemy );
		out.writeBoolean( subModeProgressOnly );
		out.writeBoolean( recordRngFingerprint );
		out.writeFloat( craftReward );
		out.writeFloat( craftMeatPieReward );

		out.writeUTF( rewardProfile.key() );
	}


	public void readFrom( DataInputStream in ) throws IOException {
		maxSlots = in.readInt();
		gridWidth = in.readInt();
		gridHeight = in.readInt();
		turnLimitPerFloor = in.readInt();
		turnLimitTotal = in.readInt();
		actorStepLimit = in.readInt();
		travelRules = in.readInt();
		stallLimit = in.readInt();
		freeStepBudget = in.readInt();
		turnCost = in.readFloat();
		depthReward = in.readFloat();
		exploreReward = in.readFloat();
		bossDamageReward = in.readFloat();
		floorExploredReward = in.readFloat();
		visitReward = in.readFloat();
		stairPotentialWeight = in.readFloat();
		shapingGamma = in.readFloat();
		maxHpReward = in.readFloat();
		talentReward = in.readFloat();
		goldReward = in.readFloat();
		damagePenalty = in.readFloat();
		killReward = in.readFloat();
		sneakAttackReward = in.readFloat();
		freeStepCostFactor = in.readFloat();
		deathPenalty = in.readFloat();
		stallPenalty = in.readFloat();
		turnLimitPenalty = in.readFloat();
		victoryReward = in.readFloat();
		dialogAgeSeconds = in.readFloat();
		identifiedReward = in.readFloat();
		curseEquippedPenalty = in.readFloat();
		curseRemovedReward = in.readFloat();
		equipTooStrongPenalty = in.readFloat();
		curedDebuffReward = in.readFloat();
		eatenEarlyPenalty = in.readFloat();
		menuNoopPenalty = in.readFloat();
		levelUpReward = in.readFloat();
		strengthGainReward = in.readFloat();
		goldLostFactor = in.readFloat();
		itemValueBag = in.readFloat();
		itemValueEquipBase = in.readFloat();
		itemValueEquipLevel = in.readFloat();
		itemValueOther = in.readFloat();
		pickupFood = in.readFloat();
		pickupPower = in.readFloat();
		pickupConsumable = in.readFloat();
		pickupGear = in.readFloat();
		bossSlainFactor = in.readFloat();
		maxHpGainCap = in.readFloat();
		curriculumFadeStartDepth = in.readInt();
		curriculumFadeEndDepth = in.readInt();
		allowEquipping = in.readBoolean();
		allowAlchemy = in.readBoolean();
		subModeProgressOnly = in.readBoolean();
		recordRngFingerprint = in.readBoolean();
		craftReward = in.readFloat();
		craftMeatPieReward = in.readFloat();
		rewardProfile = com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardProfile
				.parse( in.readUTF() );
	}

	public EnvConfig copy(){
		EnvConfig c = new EnvConfig();
		c.maxSlots = maxSlots;
		c.gridWidth = gridWidth;
		c.gridHeight = gridHeight;
		c.turnLimitPerFloor = turnLimitPerFloor;
		c.turnLimitTotal = turnLimitTotal;
		c.actorStepLimit = actorStepLimit;
		c.travelRules = travelRules;
		c.stallLimit = stallLimit;
		c.freeStepBudget = freeStepBudget;
		c.allowEquipping = allowEquipping;
		c.allowAlchemy = allowAlchemy;
		c.subModeProgressOnly = subModeProgressOnly;
		c.recordRngFingerprint = recordRngFingerprint;
		c.craftReward = craftReward;
		c.craftMeatPieReward = craftMeatPieReward;
		c.turnCost = turnCost;
		c.depthReward = depthReward;
		c.exploreReward = exploreReward;
		c.bossDamageReward = bossDamageReward;
		c.floorExploredReward = floorExploredReward;
		c.visitReward = visitReward;
		c.stairPotentialWeight = stairPotentialWeight;
		c.shapingGamma = shapingGamma;
		c.maxHpReward = maxHpReward;
		c.talentReward = talentReward;
		c.goldReward = goldReward;
		c.damagePenalty = damagePenalty;
		c.killReward = killReward;
		c.sneakAttackReward = sneakAttackReward;
		c.freeStepCostFactor = freeStepCostFactor;
		c.deathPenalty = deathPenalty;
		c.stallPenalty = stallPenalty;
		c.turnLimitPenalty = turnLimitPenalty;
		c.victoryReward = victoryReward;
		c.dialogAgeSeconds = dialogAgeSeconds;
		c.rewardProfile = rewardProfile;
		c.identifiedReward = identifiedReward;
		c.curseEquippedPenalty = curseEquippedPenalty;
		c.curseRemovedReward = curseRemovedReward;
		c.equipTooStrongPenalty = equipTooStrongPenalty;
		c.curedDebuffReward = curedDebuffReward;
		c.eatenEarlyPenalty = eatenEarlyPenalty;
		c.menuNoopPenalty = menuNoopPenalty;
		c.levelUpReward = levelUpReward;
		c.strengthGainReward = strengthGainReward;
		c.goldLostFactor = goldLostFactor;
		c.itemValueBag = itemValueBag;
		c.itemValueEquipBase = itemValueEquipBase;
		c.itemValueEquipLevel = itemValueEquipLevel;
		c.itemValueOther = itemValueOther;
		c.pickupFood = pickupFood;
		c.pickupPower = pickupPower;
		c.pickupConsumable = pickupConsumable;
		c.pickupGear = pickupGear;
		c.bossSlainFactor = bossSlainFactor;
		c.maxHpGainCap = maxHpGainCap;
		c.curriculumFadeStartDepth = curriculumFadeStartDepth;
		c.curriculumFadeEndDepth = curriculumFadeEndDepth;
		return c;
	}
}
