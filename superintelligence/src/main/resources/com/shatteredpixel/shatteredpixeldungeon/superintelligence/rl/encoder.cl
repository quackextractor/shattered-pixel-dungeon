__kernel void build_concat( __global const float* reducePre, __global const float* extras, __global float* concat,
		const int features, const int extra ){
	int gid = get_global_id( 0 );
	int width = features + extra;
	int n = gid / width;
	int m = gid - n * width;
	concat[ gid ] = m < features ? fmax( reducePre[ n * features + m ], 0.0f ) : extras[ n * extra + m - features ];
}

__kernel void tanh_backward( __global const float* h, __global float* d ){
	int i = get_global_id( 0 );
	float t = h[ i ];
	d[ i ] *= 1.0f - t * t;
}

__kernel void relu_mask( __global const float* pre, __global float* d ){
	int i = get_global_id( 0 );
	if (pre[ i ] <= 0.0f) d[ i ] = 0.0f;
}

__kernel void transpose( __global const float* src, __global float* dst, const int rows, const int cols ){
	int gid = get_global_id( 0 );
	int c = gid / rows;
	int r = gid - c * rows;
	dst[ gid ] = src[ r * cols + c ];
}

__kernel void sum_rows( __global const float* src, __global float* dst, const int rowsPerGroup, const int width ){
	int gid = get_global_id( 0 );
	int g = gid / width;
	int j = gid - g * width;
	__global const float* s = src + (long) g * rowsPerGroup * width + j;
	float sum = 0.0f;
	for (int r = 0; r < rowsPerGroup; r++) sum += s[ (long) r * width ];
	dst[ gid ] = sum;
}

#define TS 64
#define TK 16

__kernel __attribute__(( reqd_work_group_size( 256, 1, 1 ) ))
void gemm( __global const float* A, __global const float* B, __global float* C,
		const int M, const int N, const int K, const int sAi, const int sAk, const int sBk, const int sBj,
		const int sCi, const int kSlice, const int tilesM, const int tilesN, const int sliceStride,
		const int aOff, const int bOff, const int cOff ){
	__local float As[ TK ][ TS ];
	__local float Bs[ TK ][ TS ];
	int lid = get_local_id( 0 );
	int tx = lid & 15, ty = lid >> 4;
	int g = get_group_id( 0 );
	int tn = g % tilesN;
	int tm = ( g / tilesN ) % tilesM;
	int slice = g / ( tilesN * tilesM );
	int i0 = tm * TS, j0 = tn * TS;
	int kFrom = slice * kSlice, kTo = min( K, kFrom + kSlice );
	A += aOff;
	B += bOff;
	float acc[ 4 ][ 4 ];
	for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) acc[ a ][ b ] = 0.0f;
	for (int k0 = kFrom; k0 < kTo; k0 += TK){
		for (int q = 0; q < 4; q++){
			int e = lid + 256 * q;
			int i, k;
			if (sAk == 1){ i = e / TK; k = e % TK; } else { i = e % TS; k = e / TS; }
			int gi = i0 + i, gk = k0 + k;
			As[ k ][ i ] = gi < M && gk < kTo ? A[ (long) gi * sAi + (long) gk * sAk ] : 0.0f;
			int j;
			if (sBj == 1){ k = e / TS; j = e % TS; } else { j = e / TK; k = e % TK; }
			int gj = j0 + j;
			gk = k0 + k;
			Bs[ k ][ j ] = gj < N && gk < kTo ? B[ (long) gk * sBk + (long) gj * sBj ] : 0.0f;
		}
		barrier( CLK_LOCAL_MEM_FENCE );
		for (int k = 0; k < TK; k++){
			float av[ 4 ], bv[ 4 ];
			for (int a = 0; a < 4; a++) av[ a ] = As[ k ][ ty + 16 * a ];
			for (int b = 0; b < 4; b++) bv[ b ] = Bs[ k ][ tx + 16 * b ];
			for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) acc[ a ][ b ] += av[ a ] * bv[ b ];
		}
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	__global float* c = C + cOff + (long) slice * sliceStride;
	for (int a = 0; a < 4; a++){
		int gi = i0 + ty + 16 * a;
		if (gi >= M) continue;
		for (int b = 0; b < 4; b++){
			int gj = j0 + tx + 16 * b;
			if (gj < N) c[ (long) gi * sCi + gj ] = acc[ a ][ b ];
		}
	}
}

__kernel __attribute__(( reqd_work_group_size( 256, 1, 1 ) ))
void gemm_small( __global const float* A, __global const float* B, __global float* C,
		const int M, const int N, const int K, const int sAi, const int sAk, const int sBk, const int sBj,
		const int sCi, const int kSlice, const int tilesM, const int tilesN, const int sliceStride,
		const int aOff, const int bOff, const int cOff ){
	__local float As[ 16 ][ 16 ];
	__local float Bs[ 16 ][ 64 ];
	int lid = get_local_id( 0 );
	int g = get_group_id( 0 );
	int tn = g % tilesN;
	int tm = ( g / tilesN ) % tilesM;
	int slice = g / ( tilesN * tilesM );
	int i0 = tm * 16, j0 = tn * 64;
	int kFrom = slice * kSlice, kTo = min( K, kFrom + kSlice );
	A += aOff;
	B += bOff;
	int mi = lid & 15, ki = lid >> 4;
	int row = lid & 15, col = lid >> 4;
	float acc0 = 0.0f, acc1 = 0.0f, acc2 = 0.0f, acc3 = 0.0f;
	for (int k0 = kFrom; k0 < kTo; k0 += 16){
		int gi = i0 + mi, gk = k0 + ki;
		As[ ki ][ mi ] = gi < M && gk < kTo ? A[ (long) gi * sAi + (long) gk * sAk ] : 0.0f;
		for (int q = 0; q < 4; q++){
			int e = lid + 256 * q;
			int n = e & 63, k = e >> 6;
			int gj = j0 + n;
			int kb = k0 + k;
			Bs[ k ][ n ] = gj < N && kb < kTo ? B[ (long) kb * sBk + (long) gj * sBj ] : 0.0f;
		}
		barrier( CLK_LOCAL_MEM_FENCE );
		for (int k = 0; k < 16; k++){
			float av = As[ k ][ row ];
			acc0 += av * Bs[ k ][ col ];
			acc1 += av * Bs[ k ][ col + 16 ];
			acc2 += av * Bs[ k ][ col + 32 ];
			acc3 += av * Bs[ k ][ col + 48 ];
		}
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	__global float* c = C + cOff + (long) slice * sliceStride;
	int gi = i0 + row;
	if (gi >= M) return;
	int gj = j0 + col;
	if (gj < N) c[ (long) gi * sCi + gj ] = acc0;
	if (gj + 16 < N) c[ (long) gi * sCi + gj + 16 ] = acc1;
	if (gj + 32 < N) c[ (long) gi * sCi + gj + 32 ] = acc2;
	if (gj + 48 < N) c[ (long) gi * sCi + gj + 48 ] = acc3;
}

__kernel __attribute__(( reqd_work_group_size( 256, 1, 1 ) ))
void gemm_narrow( __global const float* A, __global const float* B, __global float* C,
		const int M, const int N, const int K, const int sAi, const int sAk, const int sBk, const int sBj,
		const int sCi, const int kSlice, const int tilesM, const int tilesN, const int sliceStride,
		const int aOff, const int bOff, const int cOff ){
	__local float As[ 16 ][ 32 ];
	__local float Bs[ 16 ][ 32 ];
	int lid = get_local_id( 0 );
	int g = get_group_id( 0 );
	int tn = g % tilesN;
	int tm = ( g / tilesN ) % tilesM;
	int slice = g / ( tilesN * tilesM );
	int i0 = tm * 32, j0 = tn * 32;
	int kFrom = slice * kSlice, kTo = min( K, kFrom + kSlice );
	A += aOff;
	B += bOff;
	int tx = lid & 31, ty = lid >> 5;
	float acc0 = 0.0f, acc1 = 0.0f, acc2 = 0.0f, acc3 = 0.0f;
	for (int k0 = kFrom; k0 < kTo; k0 += 16){
		for (int q = 0; q < 2; q++){
			int e = lid + 256 * q;
			int mi = e & 31, ki = e >> 5;
			int gi = i0 + mi, gk = k0 + ki;
			As[ ki ][ mi ] = gi < M && gk < kTo ? A[ (long) gi * sAi + (long) gk * sAk ] : 0.0f;
			int n = e & 31, k = e >> 5;
			int gj = j0 + n, kb = k0 + k;
			Bs[ k ][ n ] = gj < N && kb < kTo ? B[ (long) kb * sBk + (long) gj * sBj ] : 0.0f;
		}
		barrier( CLK_LOCAL_MEM_FENCE );
		for (int k = 0; k < 16; k++){
			float bv = Bs[ k ][ tx ];
			acc0 += As[ k ][ ty ] * bv;
			acc1 += As[ k ][ ty + 8 ] * bv;
			acc2 += As[ k ][ ty + 16 ] * bv;
			acc3 += As[ k ][ ty + 24 ] * bv;
		}
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	__global float* c = C + cOff + (long) slice * sliceStride;
	int gj = j0 + tx;
	if (gj >= N) return;
	for (int a = 0; a < 4; a++){
		int gi = i0 + ty + 8 * a;
		if (gi < M) c[ (long) gi * sCi + gj ] = a == 0 ? acc0 : ( a == 1 ? acc1 : ( a == 2 ? acc2 : acc3 ));
	}
}

__kernel __attribute__(( reqd_work_group_size( 128, 1, 1 ) ))
void gemm_tiny( __global const float* A, __global const float* B, __global float* C,
		const int M, const int N, const int K, const int sAi, const int sAk, const int sBk, const int sBj,
		const int sCi, __global const float* bias, const int addBias, const int tilesM, const int tilesN ){
	__local float As[ 16 ][ 16 ];
	__local float Bs[ 16 ][ 8 ];
	int lid = get_local_id( 0 );
	int g = get_group_id( 0 );
	int tn = g % tilesN;
	int tm = g / tilesN;
	int i0 = tm * 16, j0 = tn * 8;
	int tx = lid & 7, ty = lid >> 3;
	float acc = 0.0f;
	for (int k0 = 0; k0 < K; k0 += 16){
		for (int q = 0; q < 2; q++){
			int e = lid + 128 * q;
			int mi = e & 15, ki = e >> 4;
			int gi = i0 + mi, gk = k0 + ki;
			As[ ki ][ mi ] = gi < M && gk < K ? A[ (long) gi * sAi + (long) gk * sAk ] : 0.0f;
		}
		int n = lid & 7, k = lid >> 3;
		int gj = j0 + n, gk = k0 + k;
		Bs[ k ][ n ] = gj < N && gk < K ? B[ (long) gk * sBk + (long) gj * sBj ] : 0.0f;
		barrier( CLK_LOCAL_MEM_FENCE );
		for (int k = 0; k < 16; k++) acc += As[ k ][ ty ] * Bs[ k ][ tx ];
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	int gi = i0 + ty, gj = j0 + tx;
	if (gi < M && gj < N) C[ (long) gi * sCi + gj ] = acc + ( addBias ? bias[ gj ] : 0.0f );
}

__kernel void slices_bias_tanh( __global const float* partial, __global const float* b, __global float* y,
		const int slices, const int out, const int stride ){
	int gid = get_global_id( 0 );
	float sum = b[ gid % out ];
	for (int s = 0; s < slices; s++) sum += partial[ (long) s * stride + gid ];
	y[ gid ] = tanh( sum );
}

__kernel void slices_bias( __global const float* partial, __global const float* b, __global float* y,
		const int slices, const int out, const int stride, const int total ){
	int gid = get_global_id( 0 );
	if (gid >= total) return;
	float sum = b[ gid % out ];
	for (int s = 0; s < slices; s++) sum += partial[ (long) s * stride + gid ];
	y[ gid ] = sum;
}

__kernel void reduce_slices( __global const float* partial, __global float* y,
		const int slices, const int stride, const int total ){
	int gid = get_global_id( 0 );
	if (gid >= total) return;
	float sum = 0.0f;
	for (int s = 0; s < slices; s++) sum += partial[ (long) s * stride + gid ];
	y[ gid ] = sum;
}

float packed_input( __global const uchar* g, const int at, const int i, const int cell, const float levels ){
	return at >= 0 ? g[ at + cell ] / levels : (float) ( ( g[ i >> 3 ] >> ( i & 7 ) ) & 1 );
}

__kernel void conv_packed_rows( __global const uchar* packed, __global const int* planeLevels, __global const float* W,
		__global const float* b, __global float* pre, const int packedBytes, const int area, const float levels,
		const int inC, const int inW, const int outC, const int k, const int stride, const int outW, const int outH ){
	int gid = get_global_id( 0 );
	int positions = outW * outH;
	int n = gid / positions;
	int p = gid - n * positions;
	int oy = ( p / outW ) * stride;
	int ox = ( p % outW ) * stride;
	int quads = outC >> 2;
	__global const uchar* g = packed + (long) n * packedBytes;
	float4 acc[ 8 ];
	for (int q = 0; q < 8; q++) acc[ q ] = q < quads ? vload4( q, b ) : (float4) 0.0f;
	bool aligned = ( area & 7 ) == 0 && ( inW & 7 ) == 0 && k <= 8;
	for (int ch = 0; ch < inC; ch++){
		int at = planeLevels[ ch ];
		for (int ky = 0; ky < k; ky++){
			int row = ( oy + ky ) * inW + ox;
			if (aligned && at < 0){
				int bit = ch * area + row;
				uint bits = ( ( g[ bit >> 3 ] | ( g[ ( bit >> 3 ) + 1 ] << 8 ) ) >> ( bit & 7 ) ) & ( ( 1u << k ) - 1 );
				while (bits){
					int kx = 31 - (int) clz( bits & ( ~bits + 1 ) );
					bits &= bits - 1;
					__global const float* w = W + ( ( ch * k + ky ) * k + kx ) * outC;
					for (int q = 0; q < 8; q++) if (q < quads) acc[ q ] += vload4( q, w );
				}
				continue;
			}
			for (int kx = 0; kx < k; kx++){
				float v = packed_input( g, at, ch * area + row + kx, row + kx, levels );
				if (v == 0.0f) continue;
				__global const float* w = W + ( ( ch * k + ky ) * k + kx ) * outC;
				for (int q = 0; q < 8; q++) if (q < quads) acc[ q ] += v * vload4( q, w );
			}
		}
	}
	__global float* o = pre + (long) gid * outC;
	for (int q = 0; q < 8; q++) if (q < quads) vstore4( acc[ q ], q, o );
}

__kernel __attribute__(( reqd_work_group_size( 256, 1, 1 ) ))
void conv_packed_rows_local( __global const uchar* packed, __global const int* planeLevels, __global const float* W,
		__global const float* b, __global float* pre, const int packedBytes, const int area, const float levels,
		const int inC, const int inW, const int outC, const int k, const int stride, const int outW, const int outH, const int rows ){
	__local float lw[ 11520 ];
	int lid = get_local_id( 0 );
	int weightCount = inC * k * k * outC;
	for (int i = lid; i < weightCount; i += 256) lw[ i ] = W[ i ];
	barrier( CLK_LOCAL_MEM_FENCE );
	int gid = get_global_id( 0 );
	int positions = outW * outH;
	if (gid >= rows * positions) return;
	int n = gid / positions;
	int p = gid - n * positions;
	int oy = ( p / outW ) * stride;
	int ox = ( p % outW ) * stride;
	int quads = outC >> 2;
	__global const uchar* g = packed + (long) n * packedBytes;
	float4 acc[ 8 ];
	for (int q = 0; q < 8; q++) acc[ q ] = q < quads ? vload4( q, b ) : (float4) 0.0f;
	bool aligned = ( area & 7 ) == 0 && ( inW & 7 ) == 0 && k <= 8;
	for (int ch = 0; ch < inC; ch++){
		int at = planeLevels[ ch ];
		for (int ky = 0; ky < k; ky++){
			int row = ( oy + ky ) * inW + ox;
			if (aligned && at < 0){
				int bit = ch * area + row;
				uint bits = ( ( g[ bit >> 3 ] | ( g[ ( bit >> 3 ) + 1 ] << 8 ) ) >> ( bit & 7 ) ) & ( ( 1u << k ) - 1 );
				while (bits){
					int kx = 31 - (int) clz( bits & ( ~bits + 1 ) );
					bits &= bits - 1;
					__local const float* w = lw + ( ( ch * k + ky ) * k + kx ) * outC;
					for (int q = 0; q < 8; q++) if (q < quads) acc[ q ] += vload4( q, w );
				}
				continue;
			}
			for (int kx = 0; kx < k; kx++){
				float v = packed_input( g, at, ch * area + row + kx, row + kx, levels );
				if (v == 0.0f) continue;
				__local const float* w = lw + ( ( ch * k + ky ) * k + kx ) * outC;
				for (int q = 0; q < 8; q++) if (q < quads) acc[ q ] += v * vload4( q, w );
			}
		}
	}
	__global float* o = pre + (long) gid * outC;
	for (int q = 0; q < 8; q++) if (q < quads) vstore4( acc[ q ], q, o );
}

__kernel __attribute__(( reqd_work_group_size( 256, 1, 1 ) ))
void conv_infer( __global const uchar* packed, __global const int* planeLevels, __global const float* W,
		__global const float* b, __global float* pre, const int packedBytes, const int area, const float levels,
		const int inW, const int outW, const int outH, const int rows ){
	__local float lw[ 11520 ];
	int lid = get_local_id( 0 );
	for (int i = lid; i < 11520; i += 256) lw[ i ] = W[ i ];
	barrier( CLK_LOCAL_MEM_FENCE );
	int gid = get_global_id( 0 );
	int positions = outW * outH;
	if (gid >= rows * positions) return;
	int n = gid / positions;
	int p = gid - n * positions;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	__global const uchar* g = packed + (long) n * packedBytes;
	float4 acc[ 6 ];
	for (int q = 0; q < 6; q++) acc[ q ] = vload4( q, b );
	bool aligned = ( area & 7 ) == 0 && ( inW & 7 ) == 0;
	for (int ch = 0; ch < 30; ch++){
		int at = planeLevels[ ch ];
		int base = ch * area;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * inW + ox;
			if (aligned && at < 0){
				int bit = base + row;
				uint bits = ( ( g[ bit >> 3 ] | ( g[ ( bit >> 3 ) + 1 ] << 8 ) ) >> ( bit & 7 ) ) & 15u;
				while (bits){
					int kx = 31 - (int) clz( bits & ( ~bits + 1 ) );
					bits &= bits - 1;
					__local const float* w = lw + ( ch * 16 + ky * 4 + kx ) * 24;
					for (int q = 0; q < 6; q++) acc[ q ] += vload4( q, w );
				}
				continue;
			}
			for (int kx = 0; kx < 4; kx++){
				int cell = row + kx;
				float v = at >= 0 ? g[ at + cell ] / levels : (float)( ( g[ ( base + cell ) >> 3 ] >> ( ( base + cell ) & 7 )) & 1 );
				if (v == 0.0f) continue;
				__local const float* w = lw + ( ch * 16 + ky * 4 + kx ) * 24;
				for (int q = 0; q < 6; q++) acc[ q ] += v * vload4( q, w );
			}
		}
	}
	__global float* o = pre + (long) gid * 24;
	for (int q = 0; q < 6; q++) vstore4( acc[ q ], q, o );
}

__kernel
void conv_infer_row( __global const uchar* packed, __global const int* planeLevels, __global const float* W,
		__global const float* b, __global float* pre, const int packedBytes, const int area, const float levels,
		const int inW, const int outW, const int outH, const int rows, const int groupsPerRow ){
	__local uchar lg[ 18000 ];
	int group = get_group_id( 0 );
	int n = group / groupsPerRow;
	if (n >= rows) return;
	int chunk = group - n * groupsPerRow;
	int lid = get_local_id( 0 );
	int ls = get_local_size( 0 );
	__global const uchar* g = packed + (long) n * packedBytes;
	for (int i = lid; i < packedBytes; i += ls) lg[ i ] = g[ i ];
	barrier( CLK_LOCAL_MEM_FENCE );
	int p = chunk * ls + lid;
	int positions = outW * outH;
	if (p >= positions) return;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	float4 acc[ 6 ];
	for (int q = 0; q < 6; q++) acc[ q ] = vload4( q, b );
	bool aligned = ( area & 7 ) == 0 && ( inW & 7 ) == 0;
	for (int ch = 0; ch < 30; ch++){
		int at = planeLevels[ ch ];
		int base = ch * area;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * inW + ox;
			if (aligned && at < 0){
				int bit = base + row;
				uint bits = ( ( lg[ bit >> 3 ] | ( lg[ ( bit >> 3 ) + 1 ] << 8 ) ) >> ( bit & 7 ) ) & 15u;
				while (bits){
					int kx = 31 - (int) clz( bits & ( ~bits + 1 ) );
					bits &= bits - 1;
					__global const float* w = W + ( ch * 16 + ky * 4 + kx ) * 24;
					for (int q = 0; q < 6; q++) acc[ q ] += vload4( q, w );
				}
				continue;
			}
			for (int kx = 0; kx < 4; kx++){
				int cell = row + kx;
				float v = at >= 0 ? lg[ at + cell ] / levels : (float)( ( lg[ ( base + cell ) >> 3 ] >> ( ( base + cell ) & 7 )) & 1 );
				if (v == 0.0f) continue;
				__global const float* w = W + ( ch * 16 + ky * 4 + kx ) * 24;
				for (int q = 0; q < 6; q++) acc[ q ] += v * vload4( q, w );
			}
		}
	}
	__global float* o = pre + ((long) n * positions + p) * 24;
	for (int q = 0; q < 6; q++) vstore4( acc[ q ], q, o );
}

__kernel void conv_infer_split( __global const uchar* packed, __global const int* planeLevels, __global const float* W,
		__global const float* b, __global float* pre, const int packedBytes, const int area, const float levels,
		const int inW, const int outW, const int outH, const int rows, const int groupsPerRow ){
	__local uchar lg[ 18000 ];
	int group = get_group_id( 0 );
	int n = group / groupsPerRow;
	if (n >= rows) return;
	int chunk = group - n * groupsPerRow;
	int lid = get_local_id( 0 );
	int ls = get_local_size( 0 );
	int positionsPerGroup = ls / 6;
	__global const uchar* g = packed + (long) n * packedBytes;
	for (int i = lid; i < packedBytes; i += ls) lg[ i ] = g[ i ];
	barrier( CLK_LOCAL_MEM_FENCE );
	if (lid >= positionsPerGroup * 6) return;
	int p = chunk * positionsPerGroup + lid / 6;
	int q = lid % 6;
	int positions = outW * outH;
	if (p >= positions) return;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	float4 acc = vload4( q, b );
	bool aligned = ( area & 7 ) == 0 && ( inW & 7 ) == 0;
	for (int ch = 0; ch < 30; ch++){
		int at = planeLevels[ ch ];
		int base = ch * area;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * inW + ox;
			for (int kx = 0; kx < 4; kx++){
				int cell = row + kx;
				float v = at >= 0 ? lg[ at + cell ] / levels : (float)( ( lg[ ( base + cell ) >> 3 ] >> ( ( base + cell ) & 7 )) & 1 );
				if (v == 0.0f) continue;
				__global const float* w = W + ( ch * 16 + ky * 4 + kx ) * 24 + q * 4;
				acc += v * vload4( 0, w );
			}
		}
	}
	__global float* o = pre + ((long) n * positions + p ) * 24 + q * 4;
	vstore4( acc, 0, o );
}

__kernel __attribute__(( reqd_work_group_size( 128, 1, 1 ) ))
void reduce_infer_row( __global const float* in, __global const float* W, __global const float* b, __global float* out,
		const int rows, const int outW, const int outH, const int groupsPerRow ){
	__local float lin[ 12696 ];
	int group = get_group_id( 0 );
	int n = group / groupsPerRow;
	if (n >= rows) return;
	int chunk = group - n * groupsPerRow;
	int lid = get_local_id( 0 );
	__global const float* base = in + (long) n * 12696;
	for (int i = lid; i < 12696; i += 128) lin[ i ] = base[ i ];
	barrier( CLK_LOCAL_MEM_FENCE );
	int gid = chunk * 128 + lid;
	int positions = outW * outH;
	if (gid >= positions * 8) return;
	int qg = gid & 7;
	int p = gid >> 3;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	float4 acc = vload4( qg, b );
	for (int ch = 0; ch < 24; ch++){
		__local const float* plane = lin + ch * 529;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * 23 + ox;
			for (int kx = 0; kx < 4; kx++){
				float v = fmax( plane[ row + kx ], 0.0f );
				if (v == 0.0f) continue;
				__global const float* w = W + ( ( ch * 4 + ky ) * 4 + kx ) * 32 + qg * 4;
				acc += v * vload4( 0, w );
			}
		}
	}
	__global float* o = out + ((long) n * positions + p) * 32;
	vstore4( acc, qg, o );
}

__kernel __attribute__(( reqd_work_group_size( 128, 1, 1 ) ))
void reduce_infer_slice( __global const float* in, __global const float* W, __global float* partial,
		const int rows, const int inW, const int inH, const int outW, const int outH, const int slices ){
	int gid = get_global_id( 0 );
	int positions = outW * outH;
	long total = (long) rows * positions * 8;
	int slice = (int) ( gid / total );
	if (slice >= slices) return;
	int inside = (int) ( gid - (long) slice * total );
	int qg = inside & 7;
	int rp = inside >> 3;
	int n = rp / positions;
	int p = rp - n * positions;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	int inPos = inW * inH;
	__global const float* src = in + (long) n * 24 * inPos;
	int ch0 = slice * 24 / slices;
	int ch1 = ( slice + 1 ) * 24 / slices;
	float4 acc = (float4) 0.0f;
	for (int ch = ch0; ch < ch1; ch++){
		__global const float* plane = src + (long) ch * inPos;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * inW + ox;
			for (int kx = 0; kx < 4; kx++){
				float v = fmax( plane[ row + kx ], 0.0f );
				if (v == 0.0f) continue;
				__global const float* w = W + ( ( ch * 4 + ky ) * 4 + kx ) * 32 + qg * 4;
				acc += v * vload4( 0, w );
			}
		}
	}
	__global float* o = partial + (long) slice * rows * positions * 32 + (long) rp * 32;
	vstore4( acc, qg, o );
}

__kernel __attribute__(( reqd_work_group_size( 128, 1, 1 ) ))
void reduce_infer( __global const float* in, __global const float* W, __global const float* b, __global float* out,
		const int rows, const int inW, const int inH, const int outW, const int outH ){
	int gid = get_global_id( 0 );
	int positions = outW * outH;
	int total = rows * positions * 8;
	if (gid >= total) return;
	int qg = gid & 7;
	int rp = gid >> 3;
	int n = rp / positions;
	int p = rp - n * positions;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	int inPos = inW * inH;
	__global const float* src = in + (long) n * 24 * inPos;
	float4 acc = vload4( qg, b );
	for (int ch = 0; ch < 24; ch++){
		__global const float* plane = src + (long) ch * inPos;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * inW + ox;
			for (int kx = 0; kx < 4; kx++){
				float v = fmax( plane[ row + kx ], 0.0f );
				if (v == 0.0f) continue;
				__global const float* w = W + ( ( ch * 4 + ky ) * 4 + kx ) * 32 + qg * 4;
				acc += v * vload4( 0, w );
			}
		}
	}
	__global float* o = out + (long) rp * 32;
	vstore4( acc, qg, o );
}

__kernel
void reduce_concat( __global const float* in, __global const float* W, __global const float* b, __global const float* extras,
		__global float* out, const int rows, const int inW, const int inH, const int outW, const int outH,
		const int features, const int extra, const int trunkIn, const int groupsPerRow ){
	__local float lw[ 512 ];
	__local float li[ 529 ];
	int group = get_group_id( 0 );
	int lid = get_local_id( 0 );
	int ls = get_local_size( 0 );
	int n = group / groupsPerRow;
	int chunk = group - n * groupsPerRow;
	int positions = outW * outH;
	int extraQuads = ( extra + 3 ) / 4;
	int perRow = positions * 8 + extraQuads;
	int r = chunk * ls + lid;
	bool valid = r < perRow;
	bool isExtra = valid && r >= positions * 8;
	if (chunk * ls >= positions * 8){
		if (isExtra){
			int e = ( r - positions * 8 ) * 4;
			int base = n * trunkIn + features + e;
			int srcOff = n * extra + e;
			for (int j = 0; j < 4 && e + j < extra; j++) out[ base + j ] = extras[ srcOff + j ];
		}
		return;
	}
	int qg = isExtra ? 0 : ( r & 7 );
	int rp = isExtra ? 0 : ( r >> 3 );
	int p = isExtra ? 0 : rp % positions;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	int inPos = inW * inH;
	__global const float* src = in + (long) n * 24 * inPos;
	float4 acc = isExtra ? (float4) 0.0f : vload4( qg, b );
	for (int ch = 0; ch < 24; ch++){
		for (int i = lid; i < 512; i += ls) lw[ i ] = W[ ch * 512 + i ];
		for (int i = lid; i < 529; i += ls) li[ i ] = src[ (long) ch * inPos + i ];
		barrier( CLK_LOCAL_MEM_FENCE );
		if (valid && !isExtra){
			for (int ky = 0; ky < 4; ky++){
				int row = ( oy + ky ) * inW + ox;
				for (int kx = 0; kx < 4; kx++){
					float v = fmax( li[ row + kx ], 0.0f );
					if (v == 0.0f) continue;
					int woff = ( ky * 4 + kx ) * 32 + qg * 4;
					float4 w4 = (float4)( lw[ woff ], lw[ woff + 1 ], lw[ woff + 2 ], lw[ woff + 3 ]);
					acc += v * w4;
				}
			}
		}
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	if (!valid) return;
	if (isExtra){
		int e = ( r - positions * 8 ) * 4;
		int base = n * trunkIn + features + e;
		int srcOff = n * extra + e;
		for (int j = 0; j < 4 && e + j < extra; j++) out[ base + j ] = extras[ srcOff + j ];
		return;
	}
	acc = (float4)( fmax( acc.x, 0.0f ), fmax( acc.y, 0.0f ), fmax( acc.z, 0.0f ), fmax( acc.w, 0.0f ));
	vstore4( acc, 0, out + (long) n * trunkIn + rp * 32 + qg * 4 );
}

__kernel void reduce_concat_grouped( __global const float* in, __global const float* W, __global const float* b, __global const float* extras,
		__global float* out, const int rows, const int inW, const int inH, const int outW, const int outH,
		const int features, const int extra, const int trunkIn, const int groupsPerRow ){
	__local float lw[ 2048 ];
	__local float li[ 2116 ];
	int group = get_group_id( 0 );
	int lid = get_local_id( 0 );
	int ls = get_local_size( 0 );
	int n = group / groupsPerRow;
	int chunk = group - n * groupsPerRow;
	int positions = outW * outH;
	int extraQuads = ( extra + 3 ) / 4;
	int perRow = positions * 8 + extraQuads;
	int r = chunk * ls + lid;
	bool valid = r < perRow;
	bool isExtra = valid && r >= positions * 8;
	int qg = isExtra ? 0 : ( r & 7 );
	int rp = isExtra ? 0 : ( r >> 3 );
	int p = isExtra ? 0 : rp % positions;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	int inPos = inW * inH;
	__global const float* src = in + (long) n * 24 * inPos;
	float4 acc = isExtra ? (float4) 0.0f : vload4( qg, b );
	for (int base = 0; base < 24; base += 4){
		for (int i = lid; i < 2048; i += ls) lw[ i ] = W[ base * 512 + i ];
		for (int c = 0; c < 4; c++){
			for (int i = lid; i < 529; i += ls) li[ c * 529 + i ] = src[ (long)( base + c ) * inPos + i ];
		}
		barrier( CLK_LOCAL_MEM_FENCE );
		if (valid && !isExtra){
			for (int c = 0; c < 4; c++){
				int ch = base + c;
				__local const float* ws = lw + c * 512;
				__local const float* is = li + c * 529;
				for (int ky = 0; ky < 4; ky++){
					int row = ( oy + ky ) * inW + ox;
					for (int kx = 0; kx < 4; kx++){
						float v = fmax( is[ row + kx ], 0.0f );
						if (v == 0.0f) continue;
						int woff = ( ky * 4 + kx ) * 32 + qg * 4;
						float4 w4 = (float4)( ws[ woff ], ws[ woff + 1 ], ws[ woff + 2 ], ws[ woff + 3 ]);
						acc += v * w4;
					}
				}
			}
		}
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	if (!valid) return;
	if (isExtra){
		int e = ( r - positions * 8 ) * 4;
		int baseOut = n * trunkIn + features + e;
		int srcOff = n * extra + e;
		for (int j = 0; j < 4 && e + j < extra; j++) out[ baseOut + j ] = extras[ srcOff + j ];
		return;
	}
	acc = (float4)( fmax( acc.x, 0.0f ), fmax( acc.y, 0.0f ), fmax( acc.z, 0.0f ), fmax( acc.w, 0.0f ));
	vstore4( acc, 0, out + (long) n * trunkIn + rp * 32 + qg * 4 );
}

__kernel void reduce_concat_direct( __global const float* in, __global const float* W, __global const float* b, __global const float* extras,
		__global float* out, const int rows, const int inW, const int inH, const int outW, const int outH,
		const int features, const int extra, const int trunkIn ){
	int gid = get_global_id( 0 );
	int positions = outW * outH;
	int extraQuads = ( extra + 3 ) / 4;
	int perRow = positions * 8 + extraQuads;
	int n = gid / perRow;
	if (n >= rows) return;
	int r = gid - n * perRow;
	if (r >= positions * 8){
		int e = ( r - positions * 8 ) * 4;
		int base = n * trunkIn + features + e;
		int srcOff = n * extra + e;
		for (int j = 0; j < 4 && e + j < extra; j++) out[ base + j ] = extras[ srcOff + j ];
		return;
	}
	int qg = r & 7;
	int p = r >> 3;
	int oy = ( p / outW ) * 2;
	int ox = ( p % outW ) * 2;
	int inPos = inW * inH;
	__global const float* src = in + (long) n * 24 * inPos;
	float4 acc = vload4( qg, b );
	for (int ch = 0; ch < 24; ch++){
		__global const float* ws = W + ch * 512;
		__global const float* is = src + (long) ch * inPos;
		for (int ky = 0; ky < 4; ky++){
			int row = ( oy + ky ) * inW + ox;
			for (int kx = 0; kx < 4; kx++){
				float v = fmax( is[ row + kx ], 0.0f );
				if (v == 0.0f) continue;
				acc += v * vload4( qg, ws + ( ky * 4 + kx ) * 32 );
			}
		}
	}
	acc = (float4)( fmax( acc.x, 0.0f ), fmax( acc.y, 0.0f ), fmax( acc.z, 0.0f ), fmax( acc.w, 0.0f ));
	vstore4( acc, 0, out + (long) n * trunkIn + p * 32 + qg * 4 );
}

__kernel void conv_packed_weight( __global const uchar* packed, __global const int* planeLevels, __global const float* dPre,
		__global float* partial, const int packedBytes, const int area, const float levels,
		const int inC, const int inW, const int outC, const int k, const int stride, const int outW, const int outH,
		const int rowSlices, const int rows ){
	int gid = get_global_id( 0 );
	int patch = inC * k * k;
	int slice = gid / ( rows * patch );
	int nr = gid - slice * rows * patch;
	int n = nr / patch;
	int r = nr - n * patch;
	int ch = r / ( k * k );
	int ky = ( r / k ) % k;
	int kx = r % k;
	int at = planeLevels[ ch ];
	int per = ( outH + rowSlices - 1 ) / rowSlices;
	int yFrom = slice * per, yTo = min( outH, yFrom + per );
	int quads = outC >> 2;
	__global const uchar* g = packed + (long) n * packedBytes;
	__global const float* d = dPre + (long) n * outW * outH * outC;
	float4 acc[ 8 ];
	for (int q = 0; q < 8; q++) acc[ q ] = (float4) 0.0f;
	bool aligned = at < 0 && ( area & 7 ) == 0 && ( inW & 7 ) == 0 && inW <= 64;
	ulong lanes = 0;
	for (int ox = 0; ox < outW; ox++) lanes |= 1UL << ( ox * stride );
	for (int oy = yFrom; oy < yTo; oy++){
		int rowCell = ( oy * stride + ky ) * inW + kx;
		if (aligned){
			__global const uchar* rb = g + ( ( ch * area + rowCell - kx ) >> 3 );
			ulong row = 0;
			for (int b = 0; b < ( inW >> 3 ); b++) row |= (ulong) rb[ b ] << ( 8 * b );
			ulong m = ( row >> kx ) & lanes;
			while (m){
				int ox = ( 63 - (int) clz( m & ( ~m + 1 ) ) ) / stride;
				m &= m - 1;
				__global const float* dd = d + ( oy * outW + ox ) * outC;
				for (int q = 0; q < 8; q++) if (q < quads) acc[ q ] += vload4( q, dd );
			}
			continue;
		}
		for (int ox = 0; ox < outW; ox++){
			int cell = rowCell + ox * stride;
			float v = packed_input( g, at, ch * area + cell, cell, levels );
			if (v == 0.0f) continue;
			__global const float* dd = d + ( oy * outW + ox ) * outC;
			for (int q = 0; q < 8; q++) if (q < quads) acc[ q ] += v * vload4( q, dd );
		}
	}
	__global float* o = partial + (long) gid * outC;
	for (int q = 0; q < 8; q++) if (q < quads) vstore4( acc[ q ], q, o );
}

__kernel void im2col( __global const float* in, __global float* col, const int inC, const int inW, const int inH,
		const int k, const int stride, const int outW, const int outH, const int reluIn, const int total ){
	int gid = get_global_id( 0 );
	int r = gid / total;
	int row = gid - r * total;
	int positions = outW * outH;
	int n = row / positions;
	int p = row - n * positions;
	int ch = r / ( k * k );
	int ky = ( r / k ) % k;
	int kx = r % k;
	float v = in[ (long) n * inC * inW * inH + ch * inW * inH + ( ( p / outW ) * stride + ky ) * inW + ( p % outW ) * stride + kx ];
	col[ gid ] = reluIn ? fmax( v, 0.0f ) : v;
}

__kernel void col2im( __global const float* col, __global float* dIn, const int inC, const int inW, const int inH,
		const int k, const int stride, const int outW, const int outH, const int total ){
	int gid = get_global_id( 0 );
	int plane = inW * inH;
	int n = gid / ( inC * plane );
	int r = gid - n * inC * plane;
	int ch = r / plane;
	int iy = ( r % plane ) / inW;
	int ix = r % inW;
	__global const float* c = col + (long) n * outW * outH;
	float sum = 0.0f;
	for (int ky = 0; ky < k; ky++){
		int ty = iy - ky;
		if (ty < 0 || ty % stride != 0 || ty / stride >= outH) continue;
		for (int kx = 0; kx < k; kx++){
			int tx = ix - kx;
			if (tx < 0 || tx % stride != 0 || tx / stride >= outW) continue;
			sum += c[ (long) ( ( ch * k + ky ) * k + kx ) * total + ( ty / stride ) * outW + tx / stride ];
		}
	}
	dIn[ gid ] = sum;
}

__kernel void add_bias( __global float* y, __global const float* b, const int out ){
	int gid = get_global_id( 0 );
	y[ gid ] += b[ gid % out ];
}

__kernel void column_sum( __global const float* src, __global float* dst, const int rows, const int width ){
	__local float part[ 256 ];
	int j = get_group_id( 0 );
	int lid = get_local_id( 0 );
	float sum = 0.0f;
	for (int r = lid; r < rows; r += 256) sum += src[ (long) r * width + j ];
	part[ lid ] = sum;
	barrier( CLK_LOCAL_MEM_FENCE );
	for (int k = 128; k > 0; k >>= 1){
		if (lid < k) part[ lid ] += part[ lid + k ];
		barrier( CLK_LOCAL_MEM_FENCE );
	}
	if (lid == 0) dst[ j ] = part[ 0 ];
}
