package cn.maikuaidoufu.net;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SnapshotRequestLimiterTest
{
    @Test
    void allowsTwoRequestBurstThenRefillsOnePerSecond()
    {
        SnapshotRequestLimiter limiter = new SnapshotRequestLimiter();
        UUID player = UUID.randomUUID();
        long start = 10_000_000_000L;

        assertTrue(limiter.tryAcquire(player, start));
        assertTrue(limiter.tryAcquire(player, start));
        assertFalse(limiter.tryAcquire(player, start), "third immediate request must be throttled");
        assertFalse(limiter.tryAcquire(player, start + 500_000_000L), "only half a token is available");
        assertTrue(limiter.tryAcquire(player, start + 1_000_000_000L));
        assertFalse(limiter.tryAcquire(player, start + 1_000_000_000L));
        assertTrue(limiter.tryAcquire(player, start + 2_000_000_000L));
    }

    @Test
    void bucketsAreIndependentPerPlayer()
    {
        SnapshotRequestLimiter limiter = new SnapshotRequestLimiter();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        long now = 42L;

        assertTrue(limiter.tryAcquire(first, now));
        assertTrue(limiter.tryAcquire(first, now));
        assertFalse(limiter.tryAcquire(first, now));
        assertTrue(limiter.tryAcquire(second, now));
        assertEqualsTracked(limiter, 2);
    }

    @Test
    void disconnectRemovesBucketAndRestoresFullBurst()
    {
        SnapshotRequestLimiter limiter = new SnapshotRequestLimiter();
        UUID player = UUID.randomUUID();
        long now = 100L;

        assertTrue(limiter.tryAcquire(player, now));
        assertTrue(limiter.tryAcquire(player, now));
        assertFalse(limiter.tryAcquire(player, now));
        limiter.remove(player);
        assertEqualsTracked(limiter, 0);
        assertTrue(limiter.tryAcquire(player, now));
        assertTrue(limiter.tryAcquire(player, now));
        assertFalse(limiter.tryAcquire(player, now));
    }

    @Test
    void backwardsClockDoesNotRefillTokens()
    {
        SnapshotRequestLimiter limiter = new SnapshotRequestLimiter();
        UUID player = UUID.randomUUID();
        long now = 1_000L;

        assertTrue(limiter.tryAcquire(player, now));
        assertTrue(limiter.tryAcquire(player, now));
        assertFalse(limiter.tryAcquire(player, now - 5_000L));
        assertTrue(limiter.tryAcquire(player, now + 1_000_000_000L));
    }

    private static void assertEqualsTracked(SnapshotRequestLimiter limiter, int expected)
    {
        org.junit.jupiter.api.Assertions.assertEquals(expected, limiter.trackedPlayers());
    }
}
