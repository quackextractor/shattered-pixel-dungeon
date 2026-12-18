package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

final class EnvState {

	private final EnvConfig config;
	private final List<Entry> entries;
	private final com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.ObservationEncoder.Snapshot encoder;
	private final com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel.State reward;

	private static final class Entry {
		final Object target;
		final Field field;
		final Object value;

		Entry( Object target, Field field, Object value ){
			this.target = target;
			this.field = field;
			this.value = value;
		}
	}

	private EnvState( EnvConfig config, List<Entry> entries,
			com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.ObservationEncoder.Snapshot encoder,
			com.shatteredpixel.shatteredpixeldungeon.superintelligence.reward.RewardModel.State reward ){
		this.config = config;
		this.entries = entries;
		this.encoder = encoder;
		this.reward = reward;
	}

	static EnvState capture( SPDEnv env ){
		List<Entry> entries = new ArrayList<>();
		captureScalars( env, env.getClass(), entries );
		captureScalars( env.mapper(), env.mapper().getClass(), entries );
		return new EnvState( env.config(), entries, env.snapshotEncoder(), env.rewardModel().snapshotState() );
	}

	void restore( SPDEnv env ){
		if (env.config() != config){
			throw new IllegalStateException( "env state belongs to a different configuration" );
		}
		for (Entry entry : entries){
			write( entry.target, entry.field, copy( entry.value ));
		}
		env.rewardModel().restoreState( reward );
		env.restoreEncoder( encoder );
		env.mapper().refreshSlots();
		env.refresh();
	}

	private static void captureScalars( Object target, Class<?> type, List<Entry> entries ){
		for (Field field : type.getDeclaredFields()){
			if (Modifier.isStatic( field.getModifiers() ) || Modifier.isFinal( field.getModifiers() )) continue;
			Class<?> kind = field.getType();
			boolean scalar = kind.isPrimitive() || kind.isEnum() || kind == String.class;
			boolean primitiveArray = kind.isArray() && kind.getComponentType().isPrimitive();
			boolean map = kind == java.util.HashMap.class
					&& (target instanceof SPDEnv) && field.getName().equals( "turnsByFloor" );
			if (!scalar && !primitiveArray && !map) continue;
			try {
				field.setAccessible( true );
				entries.add( new Entry( target, field, copy( field.get( target ))));
			} catch (ReflectiveOperationException e){
				throw new IllegalStateException( e );
			}
		}
	}

	private static Object copy( Object value ){
		if (value == null) return null;
		if (value instanceof float[]) return ((float[]) value).clone();
		if (value instanceof int[]) return ((int[]) value).clone();
		if (value instanceof boolean[]) return ((boolean[]) value).clone();
		if (value instanceof byte[]) return ((byte[]) value).clone();
		if (value instanceof HashMap) return new HashMap<>( (HashMap<?, ?>) value );
		return value;
	}

	private static void write( Object target, Field field, Object value ){
		try {
			field.set( target, value );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

}
