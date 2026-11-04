package de.teamlapen.werewolves.client.gui;

import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgrade;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen space bounds of the upgrade cards drawn above the skill nodes in the current frame.
 * Filled while the skill tree is drawn, read by the skills screen mixin for hover and click.
 */
public final class SkillUpgradeCards {

    private static final List<Card> CARDS = new ArrayList<>();

    private SkillUpgradeCards() {
    }

    public static void clear() {
        CARDS.clear();
    }

    public static void add(SkillUpgrade upgrade, float x, float y, float size) {
        CARDS.add(new Card(upgrade, x, y, size));
    }

    @Nullable
    public static SkillUpgrade findAt(double mouseX, double mouseY) {
        for (Card card : CARDS) {
            if (mouseX >= card.x && mouseX < card.x + card.size && mouseY >= card.y && mouseY < card.y + card.size) {
                return card.upgrade;
            }
        }
        return null;
    }

    private record Card(SkillUpgrade upgrade, float x, float y, float size) {
    }
}
