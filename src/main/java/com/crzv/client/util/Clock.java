package com.crzv.client.util;

/** Accumulating animation clock. Safe to tick several times per frame. */
public class Clock {
    private long last = System.nanoTime();
    private float t;

    public float tick(float speed) {
        long n = System.nanoTime();
        float dt = Math.min((n - last) / 1.0e9f, 0.1f);
        last = n;
        t += dt * speed;
        return t;
    }
}
