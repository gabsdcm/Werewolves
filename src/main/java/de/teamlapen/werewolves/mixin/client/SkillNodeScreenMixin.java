package de.teamlapen.werewolves.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import de.teamlapen.vampirism.api.entity.player.skills.ISkill;
import de.teamlapen.vampirism.client.gui.screens.skills.SkillNodeScreen;
import de.teamlapen.vampirism.entity.player.skills.SkillTreeConfiguration;
import de.teamlapen.werewolves.client.gui.SkillUpgradeCards;
import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgrade;
import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgradeHandler;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds the upgrade level to the tooltip of upgradable werewolf skills, draws the upgrade card above them and swaps
 * the node icon to the icon of the reached upgrade level.
 */
@Mixin(value = SkillNodeScreen.class, remap = false)
public abstract class SkillNodeScreenMixin {

    private static final ResourceLocation WEREWOLVES$DESCRIPTION_SPRITE = ResourceLocation.fromNamespaceAndPath("vampirism", "skills_screen/description");
    private static final ResourceLocation WEREWOLVES$NODE_SPRITE = ResourceLocation.fromNamespaceAndPath("vampirism", "skills_screen/node");
    private static final ResourceLocation WEREWOLVES$ARROWS = ResourceLocation.fromNamespaceAndPath("werewolves", "textures/gui/skill_upgrade_arrows.png");
    private static final int SKILL_SIZE = 26;
    private static final int SKILL_SPACING = 10;
    private static final int TITLE_BAR_HEIGHT = 20;
    private static final int DESCRIPTION_BASE_HEIGHT = 30;
    private static final int LINE_HEIGHT = 9;
    private static final int CARD_SIZE = 22;
    private static final int CARD_ICON_SIZE = 14;
    private static final int CARD_GAP = 3;
    private static final int CARD_ARROWS_SIZE = 12;
    private static final int CARD_ARROWS_GAP = 1;
    private static final float CARD_ALPHA = 0.65f;
    private static final float CARD_BOB_PIXELS = 2.5f;
    private static final double CARD_BOB_PERIOD_MILLIS = 600;
    private static final float CARD_Z = 50;

    @Shadow
    private Minecraft minecraft;
    @Shadow
    private SkillTreeConfiguration.SkillTreeNodeConfiguration skillNode;
    @Shadow
    private int x;
    @Shadow
    private int y;
    @Shadow
    private int[] width;
    @Shadow
    private List<FormattedCharSequence>[] descriptions;

    @Shadow
    public abstract boolean isMouseOverSkill(int index, double mouseX, double mouseY, int guiLeft, int guiTop);

    @Inject(method = "drawHover", at = @At("TAIL"))
    private void werewolves$drawUpgradeInfo(GuiGraphics graphics, double mouseX, double mouseY, float fade, int scrollX, int scrollY, CallbackInfo ci) {
        // scrollX already contains the node centering offset, like in drawHover itself
        for (int index = 0; index < this.skillNode.elementCount(); index++) {
            if (this.isMouseOverSkill(index, mouseX, mouseY, scrollX, scrollY)) {
                ISkill<?> skill = this.skillNode.elements().get(index).value();
                int skillX = scrollX + this.x + (SKILL_SIZE + SKILL_SPACING) * index;
                int boxWidth = this.width[index];
                int descriptionLines = this.descriptions[index].size();
                SkillUpgrade.of(skill).ifPresent(upgrade -> this.werewolves$drawUpgrade(graphics, upgrade, skillX, scrollY, boxWidth, descriptionLines));
                return;
            }
        }
    }

    @Inject(method = "draw", at = @At("TAIL"))
    private void werewolves$drawUpgradeCards(GuiGraphics graphics, int i, int j, CallbackInfo ci) {
        WerewolfPlayer werewolf = WerewolfPlayer.get(this.minecraft.player);
        int nodeWidth = SKILL_SIZE * this.skillNode.elementCount() + (this.skillNode.elementCount() - 1) * SKILL_SPACING;
        for (int index = 0; index < this.skillNode.elementCount(); index++) {
            SkillUpgrade upgrade = SkillUpgrade.of(this.skillNode.elements().get(index).value()).orElse(null);
            if (upgrade == null || !werewolf.getSkillHandler().isSkillEnabled(upgrade.getSkill())) {
                continue;
            }
            int level = werewolf.getSkillUpgrades().getLevel(upgrade);
            ResourceLocation icon = upgrade.getLevelIcon(level + 1);
            if (level >= upgrade.getMaxLevel() || icon == null) {
                continue;
            }
            float cardX = i + this.x - nodeWidth / 2f + (SKILL_SIZE + SKILL_SPACING) * index + (SKILL_SIZE - CARD_SIZE) / 2f;
            float cardY = j + this.y - CARD_SIZE - CARD_GAP;
            this.werewolves$drawCard(graphics, icon, cardX, cardY);
            Matrix4f pose = graphics.pose().last().pose();
            Vector3f screenPos = pose.transformPosition(cardX, cardY, 0, new Vector3f());
            SkillUpgradeCards.add(upgrade, screenPos.x, screenPos.y, CARD_SIZE * pose.m00());
        }
    }

    /**
     * Replaces the icon of an upgraded skill with the icon of its current upgrade level.
     */
    @Inject(method = "getSkillIconLocation", at = @At("HEAD"), cancellable = true)
    private void werewolves$useUpgradedIcon(ISkill<?> skill, CallbackInfoReturnable<ResourceLocation> cir) {
        SkillUpgrade.of(skill).ifPresent(upgrade -> {
            ResourceLocation icon = upgrade.getLevelIcon(WerewolfPlayer.get(this.minecraft.player).getSkillUpgrades().getLevel(upgrade));
            if (icon != null) {
                cir.setReturnValue(icon);
            }
        });
    }

    private void werewolves$drawCard(GuiGraphics graphics, ResourceLocation icon, float cardX, float cardY) {
        float bob = (float) Math.sin(Util.getMillis() / CARD_BOB_PERIOD_MILLIS * 2 * Math.PI) * CARD_BOB_PIXELS;
        graphics.pose().pushPose();
        graphics.pose().translate(cardX, cardY + bob, CARD_Z);
        graphics.setColor(1, 1, 1, CARD_ALPHA);
        RenderSystem.enableBlend();
        graphics.blitSprite(WEREWOLVES$NODE_SPRITE, 0, 0, CARD_SIZE, CARD_SIZE);
        int iconInset = (CARD_SIZE - CARD_ICON_SIZE) / 2;
        graphics.blit(icon, iconInset, iconInset, CARD_ICON_SIZE, CARD_ICON_SIZE, 0, 0, 16, 16, 16, 16);
        graphics.setColor(1, 1, 1, 1);
        graphics.blit(WEREWOLVES$ARROWS, CARD_SIZE + CARD_ARROWS_GAP, (CARD_SIZE - CARD_ARROWS_SIZE) / 2,
                CARD_ARROWS_SIZE, CARD_ARROWS_SIZE, 0, 0, 16, 16, 16, 16);
        graphics.pose().popPose();
    }

    private void werewolves$drawUpgrade(GuiGraphics graphics, SkillUpgrade upgrade, int skillX, int scrollY, int boxWidth, int descriptionLines) {
        WerewolfPlayer werewolf = WerewolfPlayer.get(this.minecraft.player);
        if (!werewolf.getSkillHandler().isSkillEnabled(upgrade.getSkill())) {
            return;
        }
        SkillUpgradeHandler upgrades = werewolf.getSkillUpgrades();
        int level = upgrades.getLevel(upgrade);

        List<FormattedCharSequence> lines = new ArrayList<>();
        int textWidth = boxWidth - 12;
        lines.addAll(this.minecraft.font.split(Component.translatable("text.werewolves.skills.upgrade.level", level, upgrade.getMaxLevel()).withStyle(ChatFormatting.WHITE), textWidth));
        if (level >= upgrade.getMaxLevel()) {
            lines.addAll(this.minecraft.font.split(Component.translatable("text.werewolves.skills.upgrade.max").withStyle(ChatFormatting.GRAY), textWidth));
        }

        int boxY = scrollY + this.y + 3 + (descriptionLines == 0 ? TITLE_BAR_HEIGHT : DESCRIPTION_BASE_HEIGHT + descriptionLines * LINE_HEIGHT);
        graphics.blitSprite(WEREWOLVES$DESCRIPTION_SPRITE, skillX - 5, boxY, boxWidth, 8 + lines.size() * LINE_HEIGHT);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(this.minecraft.font, lines.get(i), skillX + 2, boxY + 4 + i * LINE_HEIGHT, -1, true);
        }
    }
}
