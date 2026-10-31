package de.teamlapen.werewolves.modcompat.jade;

import de.teamlapen.werewolves.entities.player.werewolf.actions.HideNameAction;
import net.minecraft.world.entity.player.Player;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class WerewolvesJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addRayTraceCallback((hitResult, accessor, originalAccessor) -> {
            if (accessor instanceof EntityAccessor entityAccessor
                    && entityAccessor.getEntity() instanceof Player target
                    && target != accessor.getPlayer()
                    && HideNameAction.isNameHidden(target)) {
                return null;
            }
            return accessor;
        });
    }
}
