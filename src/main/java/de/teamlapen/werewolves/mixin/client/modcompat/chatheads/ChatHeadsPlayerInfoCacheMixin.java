package de.teamlapen.werewolves.mixin.client.modcompat.chatheads;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.teamlapen.werewolves.modcompat.chatheads.ChatHeadsHiddenPlayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.stream.Stream;

@Pseudo
@Mixin(targets = "dzwdz.chat_heads.ChatHeads$PlayerInfoCache")
public abstract class ChatHeadsPlayerInfoCacheMixin {
    @ModifyReturnValue(method = "getRealOnlinePlayers", at = @At("RETURN"), require = 0)
    private Stream<PlayerInfo> filterHiddenPlayers(Stream<PlayerInfo> players) {
        return players.filter(playerInfo -> !ChatHeadsHiddenPlayers.isHidden(playerInfo));
    }

    // Display names are matched against message text, so a hidden player's tab name must not enter the pool.
    @Inject(method = {"add", "addProfileName", "addDisplayName"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void skipHiddenPlayer(PlayerInfo playerInfo, CallbackInfo ci) {
        if (ChatHeadsHiddenPlayers.isHidden(playerInfo)) {
            ci.cancel();
        }
    }
}
