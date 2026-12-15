// Java 21 | ReactionDelay.java | local singleplayer target-acquisition pacing
package dev.cipher.triggerbot;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;

/**
 * Adds a brief, variable pause after a target is first acquired or switched.
 * This is for natural-feeling pacing in a local world, not anti-cheat evasion.
 */
public final class ReactionDelay {
    private static final int MIN_DELAY_TICKS = 2;
    private static final int MAX_DELAY_TICKS = 4;

    private final IntSupplier delay_ticks;
    private long ready_at_tick = Long.MIN_VALUE;
    private boolean pending;

    public ReactionDelay() {
        this(() -> ThreadLocalRandom.current().nextInt(MIN_DELAY_TICKS, MAX_DELAY_TICKS + 1));
    }

    ReactionDelay(IntSupplier delay_ticks) {
        this.delay_ticks = delay_ticks;
    }

    public void observe(TargetManager.Change change, long world_tick) {
        if (change == TargetManager.Change.LOST) {
            reset();
            return;
        }
        if (change == TargetManager.Change.ACQUIRED || change == TargetManager.Change.SWITCHED) {
            int delay = Math.max(MIN_DELAY_TICKS, Math.min(MAX_DELAY_TICKS, delay_ticks.getAsInt()));
            ready_at_tick = world_tick + delay;
            pending = true;
        }
    }

    public boolean waiting(long world_tick) {
        if (pending && world_tick >= ready_at_tick) pending = false;
        return pending;
    }

    public boolean ready(long world_tick) {
        return !waiting(world_tick);
    }

    public void reset() {
        ready_at_tick = Long.MIN_VALUE;
        pending = false;
    }
}
