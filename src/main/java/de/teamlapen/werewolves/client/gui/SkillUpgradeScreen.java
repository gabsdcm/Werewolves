package de.teamlapen.werewolves.client.gui;

import de.teamlapen.vampirism.util.RegUtil;
import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgrade;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.network.ServerboundUpgradeSkillPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

/**
 * Confirmation screen for one skill upgrade level. Opened from the skill tree, the upgrade itself is confirmed by holding
 * the left mouse button; the server stays authoritative and revalidates the packet.
 */
public class SkillUpgradeScreen extends Screen {

    private static final int PANEL_WIDTH = 200;
    private static final int PANEL_PADDING = 8;
    private static final int BORDER = 1;
    private static final int BUTTON_WIDTH = 90;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 8;
    private static final int SPACING = 6;
    private static final int PANEL_FILL_COLOR = 0xFF1A1A1A;
    private static final int BORDER_COLOR = 0xFF606060;
    private static final int DIM_COLOR = 0xA0000000;
    private static final int HOLD_BAR_COLOR = 0xFF3A9A3A;
    private static final int HOLD_BACKGROUND_COLOR = 0xFF202020;
    private static final int COST_COLOR = 0xFFFFFFFF;
    private static final int COST_UNAFFORDABLE_COLOR = 0xFFFF5555;

    private final Screen parent;
    private final SkillUpgrade upgrade;
    private final int nextLevel;
    private final boolean affordable;
    private final SkillUpgradeHold hold = new SkillUpgradeHold();
    private SkillUpgradePanel infoPanel;
    private Button upgradeButton;
    private boolean confirming;
    private int panelTop;
    private int panelHeight;
    private int costBadgeY;

    public SkillUpgradeScreen(Screen parent, SkillUpgrade upgrade) {
        super(upgrade.getLevelTitle(getNextLevel(upgrade)));
        this.parent = parent;
        this.upgrade = upgrade;
        this.nextLevel = getNextLevel(upgrade);
        WerewolfPlayer werewolf = WerewolfPlayer.get(Minecraft.getInstance().player);
        this.affordable = werewolf.getSkillUpgrades().canUpgrade(upgrade, werewolf.getSkillHandler());
    }

    public static int getNextLevel(SkillUpgrade upgrade) {
        return WerewolfPlayer.get(Minecraft.getInstance().player).getSkillUpgrades().getLevel(upgrade) + 1;
    }

    @Override
    protected void init() {
        this.parent.init(this.minecraft, this.width, this.height);
        this.infoPanel = new SkillUpgradePanel(this.font, this.upgrade, this.nextLevel, PANEL_WIDTH);
        this.costBadgeY = PANEL_PADDING + this.infoPanel.getHeight() + SPACING;
        this.panelHeight = this.costBadgeY + this.font.lineHeight + 4 + this.font.lineHeight + SPACING + BUTTON_HEIGHT + PANEL_PADDING;
        this.panelTop = (this.height - this.panelHeight) / 2;
        this.costBadgeY += this.panelTop;
        int buttonY = this.panelTop + this.panelHeight - PANEL_PADDING - BUTTON_HEIGHT;
        int centerX = this.width / 2;

        this.upgradeButton = this.addRenderableWidget(Button.builder(Component.translatable("text.werewolves.skills.upgrade.confirm"), button -> this.startConfirming())
                .bounds(centerX - BUTTON_WIDTH - BUTTON_GAP / 2, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        this.upgradeButton.active = this.affordable;
        this.upgradeButton.visible = !this.confirming;
        this.addRenderableWidget(Button.builder(Component.translatable("text.werewolves.skills.upgrade.cancel"), button -> this.onClose())
                .bounds(centerX + BUTTON_GAP / 2, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Neither the parent nor super.render is drawn: both would add the blurred background, and only one blur is allowed per frame.
        graphics.fill(0, 0, this.width, this.height, DIM_COLOR);

        int centerX = this.width / 2;
        int left = centerX - PANEL_WIDTH / 2;
        graphics.fill(left - BORDER, this.panelTop - BORDER, left + PANEL_WIDTH + BORDER, this.panelTop + this.panelHeight + BORDER, BORDER_COLOR);
        graphics.fill(left, this.panelTop, left + PANEL_WIDTH, this.panelTop + this.panelHeight, PANEL_FILL_COLOR);

        this.infoPanel.draw(graphics, left, this.panelTop + PANEL_PADDING, false);

        int cost = this.upgrade.getPointCostPerLevel();
        SkillUpgradePanel.drawCostBadge(graphics, this.font, cost, centerX - SkillUpgradePanel.getCostBadgeWidth(this.font, cost) / 2, this.costBadgeY);
        graphics.drawCenteredString(this.font, Component.translatable("text.werewolves.skills.upgrade.cost", cost),
                centerX, this.costBadgeY + this.font.lineHeight + 4, this.affordable ? COST_COLOR : COST_UNAFFORDABLE_COLOR);

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
        if (this.confirming) {
            this.renderHoldButton(graphics, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.confirming && button == 0 && this.isOverHoldButton(mouseX, mouseY)) {
            this.hold.start();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.hold.reset();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void startConfirming() {
        this.confirming = true;
        this.upgradeButton.visible = false;
    }

    private boolean isOverHoldButton(double mouseX, double mouseY) {
        return mouseX >= this.upgradeButton.getX() && mouseX < this.upgradeButton.getX() + BUTTON_WIDTH
                && mouseY >= this.upgradeButton.getY() && mouseY < this.upgradeButton.getY() + BUTTON_HEIGHT;
    }

    private void renderHoldButton(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.hold.isHolding() && !this.isOverHoldButton(mouseX, mouseY)) {
            this.hold.reset();
        }
        int x = this.upgradeButton.getX();
        int y = this.upgradeButton.getY();
        graphics.fill(x - 1, y - 1, x + BUTTON_WIDTH + 1, y + BUTTON_HEIGHT + 1, BORDER_COLOR);
        graphics.fill(x, y, x + BUTTON_WIDTH, y + BUTTON_HEIGHT, HOLD_BACKGROUND_COLOR);
        graphics.fill(x, y, x + (int) (BUTTON_WIDTH * this.hold.getProgress()), y + BUTTON_HEIGHT, HOLD_BAR_COLOR);
        graphics.drawCenteredString(this.font, Component.translatable("text.werewolves.skills.upgrade.hold"),
                x + BUTTON_WIDTH / 2, y + (BUTTON_HEIGHT - this.font.lineHeight) / 2, -1);

        if (this.hold.getProgress() >= 1f) {
            PacketDistributor.sendToServer(new ServerboundUpgradeSkillPacket(RegUtil.id(this.upgrade.getSkill())));
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.0F));
            this.onClose();
        }
    }
}
