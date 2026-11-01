package de.teamlapen.werewolves.mixin.client.modcompat.chatheads;

import de.teamlapen.werewolves.modcompat.chatheads.ChatHeadsHiddenPlayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "dzwdz.chat_heads.ChatHeads")
public abstract class ChatHeadsMixin {
    // A message from a hidden werewolf carries its own PlayerInfo; clearing it removes the sender head.
    @ModifyVariable(method = "handleAddedMessage", at = @At("HEAD"), argsOnly = true, require = 0)
    private static PlayerInfo hideSenderHead(PlayerInfo playerInfo) {
        return ChatHeadsHiddenPlayers.isSenderHeadHidden(playerInfo) ? null : playerInfo;
    }
}
