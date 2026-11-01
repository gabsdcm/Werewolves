package de.teamlapen.werewolves.entities.player.werewolf.actions;

import de.teamlapen.vampirism.api.entity.player.actions.ILastingAction;
import de.teamlapen.werewolves.api.entities.player.IWerewolfPlayer;
import de.teamlapen.werewolves.config.WerewolvesConfig;
import de.teamlapen.werewolves.core.ModActions;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.util.FormHelper;
import de.teamlapen.werewolves.util.Helper;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class HideNameAction extends DefaultWerewolfAction implements ILastingAction<IWerewolfPlayer> {
    private static final String HIDDEN_NAME_TRANSLATION_KEY = "text.werewolves.werewolf";
    // Invisible suffix prevents name-based chat-head detection while preserving the rendered name.
    private static final String CHAT_HEADS_NAME_SUFFIX = "\u200C";

    public HideNameAction() {
    }

    // Thread-local so the integrated server's chat call never leaks into the render thread.
    private static final ThreadLocal<Boolean> SHOWING_CHAT_SENDER_NAME = ThreadLocal.withInitial(() -> false);

    public static boolean isNameHidden(Player player) {
        if (!Helper.isWerewolf(player) || SHOWING_CHAT_SENDER_NAME.get()) {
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
        return Component.translatable(HIDDEN_NAME_TRANSLATION_KEY)
                .append(Component.literal(CHAT_HEADS_NAME_SUFFIX));
    }

    public static ChatType.Bound bindChatSenderName(Entity sender, Supplier<ChatType.Bound> bind) {
        if (!(sender instanceof Player player)
                || WerewolvesConfig.BALANCE.SKILLS.hide_name_in_chat_messages.get()
                || !isNameHidden(player)) {
            return bind.get();
        }
        SHOWING_CHAT_SENDER_NAME.set(true);
        try {
            player.refreshDisplayName();
            return bind.get();
        } finally {
            SHOWING_CHAT_SENDER_NAME.set(false);
            player.refreshDisplayName();
        }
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
