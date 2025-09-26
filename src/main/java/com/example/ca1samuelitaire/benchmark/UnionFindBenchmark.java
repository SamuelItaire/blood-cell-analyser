package com.example.ca1samuelitaire.benchmark;

import com.example.ca1samuelitaire.UnionFind;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class UnionFindBenchmark {

    private UnionFind smallUnionFind;
    private UnionFind mediumUnionFind;
    private UnionFind largeUnionFind;
    private int[] smallIndices;
    private int[] mediumIndices;
    private int[] largeIndices;
    private Random random;

    @Setup
    public void setup() {
        // Initialize UnionFind instances of different sizes
        smallUnionFind = new UnionFind(100);
        mediumUnionFind = new UnionFind(1000);
        largeUnionFind = new UnionFind(10000);

        // Create random indices for benchmarking
        random = new Random(42); // Fixed seed for reproducibility
        smallIndices = generateRandomIndices(100);
        mediumIndices = generateRandomIndices(1000);
        largeIndices = generateRandomIndices(10000);

        // Perform some unions to create a non-trivial structure
        for (int i = 0; i < 50; i++) {
            int a = random.nextInt(100);
            int b = random.nextInt(100);
            smallUnionFind.union(a, b);
        }

        for (int i = 0; i < 500; i++) {
            int a = random.nextInt(1000);
            int b = random.nextInt(1000);
            mediumUnionFind.union(a, b);
        }

        for (int i = 0; i < 5000; i++) {
            int a = random.nextInt(10000);
            int b = random.nextInt(10000);
            largeUnionFind.union(a, b);
        }
    }

    private int[] generateRandomIndices(int size) {
        int[] indices = new int[size];
        for (int i = 0; i < size; i++) {
            indices[i] = random.nextInt(size);
        }
        return indices;
    }

    @Benchmark
    public void benchmarkSmallFind() {
        for (int i : smallIndices) {
            smallUnionFind.find(i);
        }
    }

    @Benchmark
    public void benchmarkMediumFind() {
        for (int i : mediumIndices) {
            mediumUnionFind.find(i);
        }
    }

    @Benchmark
    public void benchmarkLargeFind() {
        for (int i : largeIndices) {
            largeUnionFind.find(i);
        }
    }

    @Benchmark
    public void benchmarkSmallUnion() {
        UnionFind uf = new UnionFind(100);
        for (int i = 0; i < 50; i++) {
            int a = random.nextInt(100);
            int b = random.nextInt(100);
            uf.union(a, b);
        }
    }

    @Benchmark
    public void benchmarkMediumUnion() {
        UnionFind uf = new UnionFind(1000);
        for (int i = 0; i < 500; i++) {
            int a = random.nextInt(1000);
            int b = random.nextInt(1000);
            uf.union(a, b);
        }
    }

    @Benchmark
    public void benchmarkLargeUnion() {
        UnionFind uf = new UnionFind(10000);
        for (int i = 0; i < 5000; i++) {
            int a = random.nextInt(10000);
            int b = random.nextInt(10000);
            uf.union(a, b);
        }
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(UnionFindBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}