package com.shatteredpixel.shatteredpixeldungeon.superintelligence.rl;

import com.shatteredpixel.shatteredpixeldungeon.superintelligence.obs.InventoryEncoder;
import com.shatteredpixel.shatteredpixeldungeon.superintelligence.shared.InferenceBroker;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

public final class BatchedInference implements InferenceBroker.Server, AutoCloseable {

	public static int engineCount = 4;

	private static final long QUIET_NANOS = 100_000L, GATHER_NANOS = 100_000L;

	private static final int TARGET_ROWS = 8;

	private static final ThreadLocal< Request > REQUEST = ThreadLocal.withInitial( Request::new );

	private final Network weights;
	private final int stateSize, heroAt;
	private final List< Engine > engines = new ArrayList<>();
	private final List< float[] > states = new CopyOnWriteArrayList<>();
	private final ConcurrentLinkedQueue< Request > queue = new ConcurrentLinkedQueue<>();
	private final AtomicInteger pending = new AtomicInteger();
	private volatile boolean running = true;
	private volatile int open;
	private volatile long lastArrival;

	private static final class Request {
		int slot;
		byte[] grid;
		float[] inventory, hero, out;
		Thread waiter;
		volatile boolean done;
		RuntimeException failure;
	}

	private static final class Slowest {
		long nanos;
		int rows;
		String stage = "";
	}

	private final class Engine {
		final ClDevice cl = new ClDevice( "encoder.cl", "recurrent.cl", "params.cl" );
		final Network local = new Network( weights.config, new Random( 1L ));
		final ClParameters params = new ClParameters( cl, local );
		final EncoderStage[] pipelines = { new EncoderStage() };
		final ArrayDeque< EncoderStage > inflight = new ArrayDeque<>();
		final Thread thread = new Thread( this::dispatch, "inference" );
		final Slowest slow = new Slowest();
		volatile long started;
		volatile int rows;
		volatile String stage = "idle";

		final class EncoderStage {
			final ClEncoder encoder = new ClEncoder( cl, local, params );
			final ClRecurrent recurrent = new ClRecurrent( cl, local, params );
			final float[] extrasRow = new float[ encoder.extra ];
			final List< Request > batch = new ArrayList<>();
			float[] state0 = new float[ 0 ], next = new float[ 0 ];
			long started;
			boolean busy;

			void close(){
				recurrent.close();
				encoder.close();
			}
		}

		void load(){
			synchronized (this){
				local.copyParametersFrom( weights );
				params.uploadParameters();
			}
		}

		void dispatch(){
			while (running){
				int waiting = pending.get();
				if (waiting == 0 && inflight.isEmpty()){
					LockSupport.park( this );
					continue;
				}
				if (waiting > 0 && inflight.size() < pipelines.length){
					long start = System.nanoTime();
					int target = Math.min( open, TARGET_ROWS );
					for (long now = start; pending.get() < target && now - start < GATHER_NANOS && now - lastArrival < QUIET_NANOS; now = System.nanoTime()){
						Thread.onSpinWait();
					}
					EncoderStage p = null;
					for (EncoderStage candidate : pipelines){
						if (!candidate.busy){
							p = candidate;
							break;
						}
					}
					if (p == null) continue;
					p.busy = true;
					p.batch.clear();
					for (Request r; ( r = queue.poll() ) != null; ) p.batch.add( r );
					if (p.batch.isEmpty()){
						p.busy = false;
						continue;
					}
					pending.addAndGet( -p.batch.size() );
					try {
						synchronized (this){
							enqueue( p );
						}
						inflight.addLast( p );
					} catch (Throwable t){
						fail( p, t );
						p.busy = false;
					}
					continue;
				}
				if (!inflight.isEmpty() && (inflight.size() >= pipelines.length || pending.get() == 0)){
					EncoderStage p = inflight.removeFirst();
					try {
						synchronized (this){
							finish( p );
						}
					} catch (Throwable t){
						fail( p, t );
					}
					p.busy = false;
					continue;
				}
			}
		}

		void enqueue( EncoderStage p ){
			int count = p.batch.size();
			rows = count;
			stage = "pipeline";
			p.started = System.nanoTime();
			started = p.started;
			ByteBuffer packed = p.encoder.packedStage( count );
			FloatBuffer extras = p.encoder.extrasStage( count );
			if (p.state0.length < count * stateSize){
				p.state0 = new float[ count * stateSize ];
				p.next = new float[ count * stateSize ];
			}
			for (int i = 0; i < count; i++){
				Request r = p.batch.get( i );
				packed.put( r.grid );
				Arrays.fill( p.extrasRow, 0f );
				System.arraycopy( r.inventory, 0, p.extrasRow, 0, r.inventory.length );
				System.arraycopy( r.hero, 0, p.extrasRow, heroAt, r.hero.length );
				extras.put( p.extrasRow );
				System.arraycopy( states.get( r.slot ), 0, p.state0, i * stateSize, stateSize );
			}
			p.encoder.forwardInference( count );
			p.recurrent.enqueueInference( count, p.state0, p.encoder.hiddenOut, p.next, p.encoder );
		}

		void finish( EncoderStage p ){
			int count = p.batch.size();
			FloatBuffer logits = p.recurrent.awaitInference();
			int K = p.recurrent.K;
			for (int i = 0; i < count; i++){
				Request r = p.batch.get( i );
				for (int j = 0; j < K; j++) r.out[ j ] = logits.get( i * K + j );
				System.arraycopy( p.next, i * stateSize, states.get( r.slot ), 0, stateSize );
			}
			wake( p, null );
			long nanos = System.nanoTime() - p.started;
			started = 0L;
			stage = "idle";
			synchronized (slow){
				if (nanos > slow.nanos){
					slow.nanos = nanos;
					slow.rows = count;
					slow.stage = "pipeline";
				}
			}
		}

		void fail( EncoderStage p, Throwable t ){
			RuntimeException failure = t instanceof RuntimeException ? (RuntimeException) t : new IllegalStateException( "batched inference failed", t );
			wake( p, failure );
			started = 0L;
			stage = "idle";
		}

		void wake( EncoderStage p, RuntimeException failure ){
			for (Request r : p.batch){
				r.failure = failure;
				r.done = true;
				LockSupport.unpark( r.waiter );
			}
		}

		void close(){
			synchronized (this){
				for (EncoderStage p : pipelines) p.close();
				params.close();
				cl.close();
			}
		}
	}

	public BatchedInference( Network source ){
		weights = new Network( source.config, new Random( 1L ));
		weights.copyParametersFrom( source );
		stateSize = weights.stateSize();
		heroAt = weights.config.maxSlots * InventoryEncoder.FEATURES_PER_SLOT;
		for (int i = 0; i < Math.max( 1, engineCount ); i++){
			Engine engine = new Engine();
			engine.load();
			engine.thread.setDaemon( true );
			engines.add( engine );
		}
		for (Engine engine : engines){
			engine.thread.setPriority( Thread.MAX_PRIORITY );
			engine.thread.start();
		}
	}

	public int slots(){
		return open;
	}

	public String takeSlowest( long atLeastMs ){
		Engine worst = null;
		long worstNanos = 0;
		int rows = 0;
		String stage = "";
		for (Engine engine : engines){
			synchronized (engine.slow){
				if (engine.slow.nanos >= worstNanos && engine.slow.nanos > 0){
					worst = engine;
					worstNanos = engine.slow.nanos;
					rows = engine.slow.rows;
					stage = engine.slow.stage;
				}
				engine.slow.nanos = 0;
			}
		}
		if (worst == null || worstNanos / 1_000_000 < atLeastMs) return null;
		return String.format( "%.0f ms, %d rows, in %s", worstNanos / 1e6, rows, stage );
	}

	public String health(){
		StringBuilder out = new StringBuilder( "inference: " + pending.get() + " waiting, " + queue.size() + " queued, " + open + " slots" );
		for (int i = 0; i < engines.size(); i++){
			Engine engine = engines.get( i );
			long started = engine.started;
			out.append( "\n  engine " ).append( i ).append( ' ' );
			if (started == 0L) out.append( "idle" );
			else out.append( engine.stage ).append( ", " ).append( engine.rows ).append( " rows, " )
					.append( ( System.nanoTime() - started ) / 1_000_000 ).append( " ms" );
		}
		return out.toString();
	}

	public String deviceName(){
		return engines.get( 0 ).cl.name + ", " + engines.size() + " pipelines";
	}

	public synchronized void load( NetworkWeights source ){
		weights.copyParametersFrom( source );
		for (Engine engine : engines) engine.load();
	}

	@Override
	public synchronized int open(){
		states.add( new float[ stateSize ]);
		open = states.size();
		return open - 1;
	}

	@Override public void reset( int slot ){ Arrays.fill( states.get( slot ), 0f ); }
	@Override public void save( int slot, float[] into ){ System.arraycopy( states.get( slot ), 0, into, 0, Math.min( into.length, stateSize )); }
	@Override public void load( int slot, float[] from ){ System.arraycopy( from, 0, states.get( slot ), 0, Math.min( from.length, stateSize )); }

	@Override
	public void forward( int slot, byte[] packedGrid, float[] inventory, float[] hero, float[] out ){
		Request r = REQUEST.get();
		r.done = false;
		r.failure = null;
		r.slot = slot;
		r.grid = packedGrid;
		r.inventory = inventory;
		r.hero = hero;
		r.out = out;
		r.waiter = Thread.currentThread();
		queue.add( r );
		lastArrival = System.nanoTime();
		if (pending.incrementAndGet() == 1){
			for (Engine engine : engines) LockSupport.unpark( engine.thread );
		}
		while (!r.done) LockSupport.park( this );
		if (r.failure != null) throw r.failure;
	}

	@Override
	public void close(){
		running = false;
		for (Engine engine : engines) LockSupport.unpark( engine.thread );
		for (Engine engine : engines){
			try {
				engine.thread.join( 2000L );
			} catch (InterruptedException e){
				Thread.currentThread().interrupt();
			}
			engine.close();
		}
	}
}
