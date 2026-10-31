package de.teamlapen.werewolves.entities.player.werewolf.actions;

import de.teamlapen.vampirism.api.entity.player.actions.ILastingAction;
import de.teamlapen.werewolves.api.entities.player.IWerewolfPlayer;
import de.teamlapen.werewolves.config.WerewolvesConfig;
import de.teamlapen.werewolves.core.ModActions;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.util.FormHelper;
import de.teamlapen.werewolves.util.Helper;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class HideNameAction extends DefaultWerewolfAction implements ILastingAction<IWerewolfPlayer> {
    private static final String HIDDEN_NAME_TRANSLATION_KEY = "text.werewolves.werewolf";

    public HideNameAction() {
    }

    public static boolean isNameHidden(Player player) {
        if (!Helper.isWerewolf(player)) {
            return false;
        }
        WerewolfPlayer werewolf = WerewolfPlayer.get(player);
        if (!werewolf.getActionHandler().isActionActive(ModActions.HIDE_NAME.get())
                || !FormHelper.isFormActionActive(werewolf)) {
            return false;
        }
        return !WerewolvesConfig.BALANCE.SKILLS.hide_name_only_at_night.get() || Helper.isNight(player.level());
    }

    public static Component getHiddenName() {
        Component name = Component.translatable(HIDDEN_NAME_TRANSLATION_KEY);
        return name.copy().withStyle(style -> style
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, name))
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, ""))
                .withInsertion(""));
    }

    private static void refreshNames(Player player) {
        if (!player.isDeadOrDying()) {
            player.refreshDisplayName();
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.refreshTabListName();
        }
    }

    @Override
    public boolean isEnabled() {
        return WerewolvesConfig.BALANCE.SKILLS.hide_name_enabled.get();
    }

    @Override
    protected boolean activate(IWerewolfPlayer werewolf, ActivationContext context) {
        return true;
    }

    @Override
    public int getDuration(IWerewolfPlayer werewolf) {
        return WerewolvesConfig.BALANCE.SKILLS.hide_name_duration.get();
    }

    @Override
    public void onActivatedClient(IWerewolfPlayer werewolf) {
    }

    @Override
    public void onDeactivated(IWerewolfPlayer werewolf) {
        refreshNames(werewolf.asEntity());
    }

    @Override
    public void onReActivated(IWerewolfPlayer werewolf) {
    }

    @Override
    public boolean onUpdate(@NotNull IWerewolfPlayer werewolf) {
        refreshNames(werewolf.asEntity());
        return !werewolf.getForm().isTransformed();
    }

    @Override
    public int getCooldown(IWerewolfPlayer werewolf) {
        return WerewolvesConfig.BALANCE.SKILLS.hide_name_cooldown.get() * 20;
    }

    @Override
    public boolean canBeUsedBy(@NotNull IWerewolfPlayer werewolf) {
        return werewolf.getForm().isTransformed();
    }

    @Override
    public boolean showHudCooldown(Player player) {
        return true;
    }

    @Override
    public boolean showHudDuration(Player player) {
        return true;
    }
}
