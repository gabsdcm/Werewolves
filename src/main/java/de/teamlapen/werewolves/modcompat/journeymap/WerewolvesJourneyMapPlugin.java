package de.teamlapen.werewolves.modcompat.journeymap;

import de.teamlapen.werewolves.entities.player.werewolf.actions.HideNameAction;
import de.teamlapen.werewolves.util.REFERENCE;
import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.event.EntityRadarUpdateEvent;
import journeymap.api.v2.common.JourneyMapPlugin;
import journeymap.api.v2.common.event.ClientEventRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@JourneyMapPlugin(apiVersion = "2.0.0")
public class WerewolvesJourneyMapPlugin implements IClientPlugin {

    @Override
    public void initialize(IClientAPI jmClientApi) {
        ClientEventRegistry.ENTITY_RADAR_UPDATE_EVENT.subscribe(REFERENCE.MODID, this::hideNameHiddenPlayers);
    }

    @Override
    public String getModId() {
        return REFERENCE.MODID;
    }

    private void hideNameHiddenPlayers(EntityRadarUpdateEvent event) {
        Entity entity = event.getWrappedEntity().getEntityRef().get();
        if (entity instanceof Player player
                && player != Minecraft.getInstance().player
                && HideNameAction.isNameHidden(player)) {
            event.cancel();
        }
    }
}
