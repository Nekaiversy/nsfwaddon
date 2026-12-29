package io.github.nekaiversy.installation;

import java.util.concurrent.atomic.AtomicInteger;

public final class LandingProbe {
    public static final AtomicInteger calls=new AtomicInteger();
    public static final AtomicInteger steps=new AtomicInteger(),draws=new AtomicInteger(),packets=new AtomicInteger(),bytes=new AtomicInteger();
    public static final java.util.concurrent.atomic.AtomicLong physicsNs=new java.util.concurrent.atomic.AtomicLong(),submitNs=new java.util.concurrent.atomic.AtomicLong();
    public static volatile boolean measure;
    public static volatile double phase=-1;
}
