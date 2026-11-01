package de.teamlapen.werewolves.modcompat.chatheads;

import de.teamlapen.werewolves.config.WerewolvesConfig;
import de.teamlapen.werewolves.entities.player.werewolf.actions.HideNameAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public final class ChatHeadsHiddenPlayers {
    private ChatHeadsHiddenPlayers() {
    }

    // The sender head belongs to a typed chat message, so the chat option decides whether it is hidden.
    public static boolean isSenderHeadHidden(@Nullable PlayerInfo playerInfo) {
        return WerewolvesConfig.BALANCE.SKILLS.hide_name_in_chat_messages.get() && isHidden(playerInfo);
    }

    public static boolean isHidden(@Nullable PlayerInfo playerInfo) {
        if (playerInfo == null) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return false;
        }
        Player player = minecraft.level.getPlayerByUUID(playerInfo.getProfile().getId());
        return player != null && HideNameAction.isNameHidden(player);
    }
}
