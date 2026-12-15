package ru.course.graphapp.service;
public class PerformanceTimer {
    private long startNanos;
    private long endNanos;
    public void start() {
        startNanos = System.nanoTime();
    }
    public void stop() {
        endNanos = System.nanoTime();
    }
    public double getElapsedMillis() {
        return (endNanos - startNanos) / 1_000_000.0;
    }
    public long getElapsedNanos() {
        return endNanos - startNanos;
    }
}