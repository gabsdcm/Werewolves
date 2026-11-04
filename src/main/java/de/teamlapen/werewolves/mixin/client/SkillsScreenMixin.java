package de.teamlapen.werewolves.mixin.client;

import de.teamlapen.vampirism.client.gui.screens.skills.SkillsScreen;
import de.teamlapen.vampirism.client.gui.screens.skills.SkillsTabScreen;
import de.teamlapen.werewolves.client.gui.SkillUpgradeCards;
import de.teamlapen.werewolves.client.gui.SkillUpgradePanel;
import de.teamlapen.werewolves.client.gui.SkillUpgradeScreen;
import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgrade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shows a tooltip on the upgrade cards of the skill tree and opens the {@link SkillUpgradeScreen} when one is clicked.
 */
@Mixin(value = SkillsScreen.class, remap = false)
public abstract class SkillsScreenMixin {

    private static final int CONTENT_OFFSET_X = 9;
    private static final int CONTENT_OFFSET_Y = 18;
    private static final int TOOLTIP_OFFSET = 12;
    private static final float TOOLTIP_Z = 400;

    @Shadow
    private int guiLeft;
    @Shadow
    private int guiTop;

    @Inject(method = "render", at = @At("HEAD"))
    private void werewolves$resetUpgradeCards(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        SkillUpgradeCards.clear();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void werewolves$drawUpgradeCardTooltip(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        SkillUpgrade upgrade = this.werewolves$getUpgradeCardAt(mouseX, mouseY);
        if (upgrade != null) {
            int nextLevel = SkillUpgradeScreen.getNextLevel(upgrade);
            Font font = Minecraft.getInstance().font;
            SkillUpgradePanel panel = new SkillUpgradePanel(font, upgrade, nextLevel, SkillUpgradePanel.getTooltipWidth(font, upgrade, nextLevel));
            int x = Math.min(mouseX + TOOLTIP_OFFSET, graphics.guiWidth() - SkillUpgradePanel.getTooltipWidth(font, upgrade, nextLevel));
            int y = Math.min(mouseY - TOOLTIP_OFFSET, graphics.guiHeight() - panel.getHeight());
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, TOOLTIP_Z);
            panel.draw(graphics, x, y, true);
            graphics.pose().popPose();
        }
    }

    /**
     * Only the upgrade card opens the upgrade screen. The skill node itself keeps the normal unlock behaviour.
     */
    @Inject(method = "unlockSkill", at = @At("HEAD"), cancellable = true)
    private void werewolves$openUpgradeScreen(double mouseX, double mouseY, CallbackInfo ci) {
        SkillUpgrade upgrade = this.werewolves$getUpgradeCardAt(mouseX, mouseY);
        if (upgrade != null) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            minecraft.setScreen(new SkillUpgradeScreen((Screen) (Object) this, upgrade));
            ci.cancel();
        }
    }

    private SkillUpgrade werewolves$getUpgradeCardAt(double mouseX, double mouseY) {
        boolean overContent = mouseX >= this.guiLeft + CONTENT_OFFSET_X && mouseX < this.guiLeft + CONTENT_OFFSET_X + SkillsTabScreen.SCREEN_WIDTH
                && mouseY >= this.guiTop + CONTENT_OFFSET_Y && mouseY < this.guiTop + CONTENT_OFFSET_Y + SkillsTabScreen.SCREEN_HEIGHT;
        return overContent ? SkillUpgradeCards.findAt(mouseX, mouseY) : null;
    }
}
