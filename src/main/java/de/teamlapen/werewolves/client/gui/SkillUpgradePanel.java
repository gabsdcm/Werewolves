package de.teamlapen.werewolves.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgrade;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws one upgrade level with the layout of the Vampirism skill tooltip (green title bar, node icon, gray description,
 * level box). Shared by the card tooltip and the {@link SkillUpgradeScreen}.
 */
public final class SkillUpgradePanel {

    private static final ResourceLocation NODE_SPRITE = ResourceLocation.fromNamespaceAndPath("vampirism", "skills_screen/node");
    private static final ResourceLocation TITLE_SPRITE = ResourceLocation.fromNamespaceAndPath("vampirism", "skills_screen/title_green");
    private static final ResourceLocation DESCRIPTION_SPRITE = ResourceLocation.fromNamespaceAndPath("vampirism", "skills_screen/description");
    private static final int NODE_SIZE = 26;
    private static final int NODE_OFFSET_X = 5;
    private static final int ICON_SIZE = 16;
    private static final int ICON_INSET = 5;
    private static final int TITLE_OFFSET_Y = 3;
    private static final int TITLE_BAR_HEIGHT = 20;
    private static final int TITLE_TEXT_Y = 9;
    private static final int TITLE_TEXT_X_WITH_COST = 45;
    private static final int TITLE_TEXT_X = 36;
    private static final int COST_BADGE_X = 29;
    private static final int COST_BADGE_PADDING_WIDTH = 5;
    private static final int COST_BADGE_PADDING_HEIGHT = 4;
    private static final int COST_TEXT_INSET = 3;
    private static final int DESCRIPTION_BASE_HEIGHT = 30;
    private static final int DESCRIPTION_TEXT_Y = 27;
    private static final int TEXT_X = 7;
    private static final int TEXT_RIGHT_MARGIN = 16;
    private static final int LINE_HEIGHT = 9;
    private static final int LEVEL_BOX_PADDING = 4;
    private static final int DESCRIPTION_COLOR = 0xAAAAAA;
    private static final int MIN_WIDTH = 120;

    private final Font font;
    private final SkillUpgrade upgrade;
    private final int level;
    private final int width;
    private final List<FormattedCharSequence> lines = new ArrayList<>();

    public SkillUpgradePanel(Font font, SkillUpgrade upgrade, int level, int width) {
        this.font = font;
        this.upgrade = upgrade;
        this.level = level;
        this.width = width;
        int textWidth = width - TEXT_RIGHT_MARGIN;
        this.lines.addAll(font.split(upgrade.getLevelEffect(level).copy().withColor(DESCRIPTION_COLOR), textWidth));
        this.lines.addAll(font.split(getFormDisclaimer(upgrade), textWidth));
    }

    /**
     * Narrowest width that fits the level title next to the node icon and cost badge, like the Vampirism tooltip.
     */
    public static int getTooltipWidth(Font font, SkillUpgrade upgrade, int level) {
        return Math.max(MIN_WIDTH, TITLE_TEXT_X_WITH_COST + 2 * ICON_INSET + font.width(upgrade.getLevelTitle(level)));
    }

    /**
     * Draws the dark cost seal Vampirism shows next to the node icon.
     */
    public static void drawCostBadge(GuiGraphics graphics, Font font, int cost, int x, int y) {
        String text = String.valueOf(cost);
        graphics.blitSprite(DESCRIPTION_SPRITE, x, y, font.width(text) + COST_BADGE_PADDING_WIDTH, font.lineHeight + COST_BADGE_PADDING_HEIGHT);
        graphics.drawString(font, text, x + COST_TEXT_INSET, y + COST_BADGE_PADDING_HEIGHT / 2, -1, true);
    }

    public static int getCostBadgeWidth(Font font, int cost) {
        return font.width(String.valueOf(cost)) + COST_BADGE_PADDING_WIDTH;
    }

    public int getHeight() {
        return TITLE_OFFSET_Y + DESCRIPTION_BASE_HEIGHT + this.lines.size() * LINE_HEIGHT + 2 * LEVEL_BOX_PADDING + LINE_HEIGHT;
    }

    public void draw(GuiGraphics graphics, int x, int y, boolean showCost) {
        int descriptionHeight = DESCRIPTION_BASE_HEIGHT + this.lines.size() * LINE_HEIGHT;
        graphics.blitSprite(DESCRIPTION_SPRITE, x, y + TITLE_OFFSET_Y, this.width, descriptionHeight);
        graphics.blitSprite(TITLE_SPRITE, x, y + TITLE_OFFSET_Y, this.width, TITLE_BAR_HEIGHT);

        int nodeX = x + NODE_OFFSET_X;
        graphics.blitSprite(NODE_SPRITE, nodeX, y, NODE_SIZE, NODE_SIZE);
        ResourceLocation icon = this.upgrade.getLevelIcon(this.level);
        if (icon != null) {
            RenderSystem.enableBlend();
            graphics.blit(icon, nodeX + ICON_INSET, y + ICON_INSET, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        }
        if (showCost) {
            drawCostBadge(graphics, this.font, this.upgrade.getPointCostPerLevel(), x + COST_BADGE_X, y + (NODE_SIZE - this.font.lineHeight) / 2 - 1);
        }
        graphics.drawString(this.font, this.upgrade.getLevelTitle(this.level), x + (showCost ? TITLE_TEXT_X_WITH_COST : TITLE_TEXT_X),
                y + TITLE_TEXT_Y, -1, true);

        int textY = y + TITLE_OFFSET_Y + DESCRIPTION_TEXT_Y;
        for (FormattedCharSequence line : this.lines) {
            graphics.drawString(this.font, line, x + TEXT_X, textY, -1, true);
            textY += LINE_HEIGHT;
        }

        int boxY = y + TITLE_OFFSET_Y + descriptionHeight;
        graphics.blitSprite(DESCRIPTION_SPRITE, x, boxY, this.width, 2 * LEVEL_BOX_PADDING + LINE_HEIGHT);
        graphics.drawString(this.font, Component.translatable("text.werewolves.skills.upgrade.level_change", this.level - 1, this.level),
                x + TEXT_X, boxY + LEVEL_BOX_PADDING, -1, true);
    }

    /**
     * The form requirement line of the skill description, which follows the first newline of the description.
     */
    private static Component getFormDisclaimer(SkillUpgrade upgrade) {
        Component description = upgrade.getSkill().getDescription();
        MutableComponent disclaimer = Component.empty();
        if (description != null) {
            description.getSiblings().stream().skip(1).forEach(disclaimer::append);
        }
        return disclaimer;
    }
}
