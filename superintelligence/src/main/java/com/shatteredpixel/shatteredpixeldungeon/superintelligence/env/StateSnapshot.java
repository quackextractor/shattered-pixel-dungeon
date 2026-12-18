package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

public final class StateSnapshot {

	private final EngineSnapshot engine;
	private final EnvState env;

	private StateSnapshot( EngineSnapshot engine, EnvState env ){
		this.engine = engine;
		this.env = env;
	}

	public static StateSnapshot capture( SPDEnv env ){
		return new StateSnapshot( EngineSnapshot.capture( env.pipeline().game() ), EnvState.capture( env ));
	}

	public static String randomFingerprint(){
		return RandomState.fingerprint();
	}

	public void restore( SPDEnv environment ){
		engine.restore( environment.pipeline().game() );
		environment.pipeline().attachSprites();
		env.restore( environment );
	}
}
