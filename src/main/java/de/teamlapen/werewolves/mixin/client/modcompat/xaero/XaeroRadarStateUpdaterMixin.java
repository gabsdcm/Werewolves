package de.teamlapen.werewolves.mixin.client.modcompat.xaero;

import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.teamlapen.werewolves.entities.player.werewolf.actions.HideNameAction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "xaero.hud.minimap.radar.state.RadarStateUpdater")
public class XaeroRadarStateUpdaterMixin {

    @ModifyExpressionValue(
            method = "update",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;"
            ),
            require = 0
    )
    private Iterable<Entity> filterHiddenWerewolves(Iterable<Entity> entities) {
        return Iterables.filter(entities, entity ->
                entity == Minecraft.getInstance().player
                        || !(entity instanceof Player player && HideNameAction.isNameHidden(player)));
    }

}
