package com.shatteredpixel.shatteredpixeldungeon.superintelligence.env;

import com.watabou.utils.PRandom;
import com.watabou.utils.Random;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

final class RandomState {

	private final List<byte[]> generators;
	private final byte[] presentation;

	private RandomState( List<byte[]> generators, byte[] presentation ){
		this.generators = generators;
		this.presentation = presentation;
	}

	static RandomState capture(){
		List<byte[]> stack = new ArrayList<>();
		synchronized (Random.class){
			ArrayDeque<java.util.Random> generators = generators();
			for (java.util.Random generator : generators){
				stack.add( serialize( generator ));
			}
		}
		byte[] presentation;
		synchronized (PRandom.class){
			presentation = serialize( presentationGenerator() );
		}
		return new RandomState( stack, presentation );
	}

	void restore(){
		synchronized (Random.class){
			ArrayDeque<java.util.Random> restored = new ArrayDeque<>();
			for (int i = this.generators.size() - 1; i >= 0; i--){
				restored.push( (java.util.Random) deserialize( this.generators.get( i )));
			}
			set( Random.class, "generators", restored );
		}
		synchronized (PRandom.class){
			set( PRandom.class, "generator", deserialize( presentation ));
		}
	}

	static String fingerprint(){
		StringBuilder out = new StringBuilder();
		synchronized (Random.class){
			for (java.util.Random generator : generators()){
				out.append( java.util.Arrays.hashCode( serialize( generator ))).append( ',' );
			}
		}
		return out.toString();
	}

	@SuppressWarnings("unchecked")
	private static ArrayDeque<java.util.Random> generators(){
		try {
			Field field = Random.class.getDeclaredField( "generators" );
			field.setAccessible( true );
			return (ArrayDeque<java.util.Random>) field.get( null );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static java.util.Random presentationGenerator(){
		try {
			Field field = PRandom.class.getDeclaredField( "generator" );
			field.setAccessible( true );
			return (java.util.Random) field.get( null );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static void set( Class<?> type, String name, Object value ){
		try {
			Field field = type.getDeclaredField( name );
			field.setAccessible( true );
			field.set( null, value );
		} catch (ReflectiveOperationException e){
			throw new IllegalStateException( e );
		}
	}

	private static byte[] serialize( Object value ){
		try {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			try (ObjectOutputStream out = new ObjectOutputStream( bytes )){
				out.writeObject( value );
			}
			return bytes.toByteArray();
		} catch (IOException e){
			throw new IllegalStateException( e );
		}
	}

	private static Object deserialize( byte[] bytes ){
		try (ObjectInputStream in = new ObjectInputStream( new ByteArrayInputStream( bytes ))){
			return in.readObject();
		} catch (IOException | ClassNotFoundException e){
			throw new IllegalStateException( e );
		}
	}
}
