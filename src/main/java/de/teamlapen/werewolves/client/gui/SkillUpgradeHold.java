package de.teamlapen.werewolves.client.gui;

import net.minecraft.Util;

/**
 * Tracks how long the left mouse button has been held on the confirm area of the {@link SkillUpgradeScreen}.
 */
final class SkillUpgradeHold {

    /** Same duration as the unlock hold of Vampirism 26.1.2 (8 ticks), measured in time so it is frame rate independent. */
    private static final long HOLD_MILLIS = 8 * 50L;

    private long startMillis;
    private boolean holding;

    void start() {
        this.holding = true;
        this.startMillis = Util.getMillis();
    }

    void reset() {
        this.holding = false;
    }

    boolean isHolding() {
        return this.holding;
    }

    float getProgress() {
        return this.holding ? Math.min(1f, (Util.getMillis() - this.startMillis) / (float) HOLD_MILLIS) : 0;
    }
}
