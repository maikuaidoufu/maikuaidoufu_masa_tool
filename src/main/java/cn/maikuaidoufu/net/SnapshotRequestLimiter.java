package cn.maikuaidoufu.net;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-player token bucket for full-snapshot requests. A player may burst two
 * requests (enough for the join retry and opening the GUI), then gains one
 * request per second. All methods are synchronized so the limiter can be
 * driven from network callbacks or tests without races.
 */
final class SnapshotRequestLimiter
{
    static final double CAPACITY = 2.0;
    static final double REFILL_PER_SECOND = 1.0;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private final Map<UUID, Bucket> buckets = new HashMap<>();

    synchronized boolean tryAcquire(UUID playerId, long nowNanos)
    {
        Bucket bucket = this.buckets.computeIfAbsent(playerId, id -> new Bucket(nowNanos));

        if (nowNanos > bucket.lastRefillNanos)
        {
            double elapsedSeconds = (nowNanos - bucket.lastRefillNanos) / NANOS_PER_SECOND;
            bucket.tokens = Math.min(CAPACITY, bucket.tokens + elapsedSeconds * REFILL_PER_SECOND);
            bucket.lastRefillNanos = nowNanos;
        }

        if (bucket.tokens >= 1.0)
        {
            bucket.tokens -= 1.0;
            return true;
        }

        return false;
    }

    synchronized void remove(UUID playerId)
    {
        this.buckets.remove(playerId);
    }

    synchronized void clear()
    {
        this.buckets.clear();
    }

    synchronized int trackedPlayers()
    {
        return this.buckets.size();
    }

    private static final class Bucket
    {
        private double tokens = CAPACITY;
        private long lastRefillNanos;

        private Bucket(long nowNanos)
        {
            this.lastRefillNanos = nowNanos;
        }
    }
}
