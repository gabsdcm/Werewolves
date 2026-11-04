package de.teamlapen.werewolves.server;

import de.teamlapen.vampirism.api.entity.player.skills.ISkill;
import de.teamlapen.vampirism.entity.player.actions.ActionHandler;
import de.teamlapen.vampirism.util.RegUtil;
import de.teamlapen.werewolves.core.ModActions;
import de.teamlapen.werewolves.entities.player.werewolf.SkillUpgrade;
import de.teamlapen.werewolves.entities.player.werewolf.WerewolfPlayer;
import de.teamlapen.werewolves.network.ServerboundBiteEventPackage;
import de.teamlapen.werewolves.network.ServerboundSimpleInputEventPacket;
import de.teamlapen.werewolves.network.ServerboundUpgradeSkillPacket;
import de.teamlapen.werewolves.network.ServerboundWerewolfAppearancePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ServerPayloadHandler {

    public static void handleSimpleInputEventPacket(ServerboundSimpleInputEventPacket msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (msg.action() == ServerboundSimpleInputEventPacket.Action.LEAP) {
                WerewolfPlayer werewolf = WerewolfPlayer.get(context.player());
                werewolf.getActionHandler().toggleAction(ModActions.LEAP.get(), new ActionHandler.ActivationContext());
            } else if (msg.action() == ServerboundSimpleInputEventPacket.Action.CLAW) {
                WerewolfPlayer werewolf = WerewolfPlayer.get(context.player());
                werewolf.getActionHandler().toggleAction(ModActions.CLAW.get(), new ActionHandler.ActivationContext());
            } else if (msg.action() == ServerboundSimpleInputEventPacket.Action.CLAW_EXIT) {
                WerewolfPlayer werewolf = WerewolfPlayer.get(context.player());
                if (werewolf.getActionHandler().isActionActive(ModActions.CLAW.get())) {
                    werewolf.getActionHandler().toggleAction(ModActions.CLAW.get(), new ActionHandler.ActivationContext());
                }
            }
        });
    }

    public static void handleWerewolfAppearancePacket(ServerboundWerewolfAppearancePacket msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(msg.entityId());
            if (entity instanceof Player target) {
                WerewolfPlayer.get(target).setSkinData(msg.form(), msg.data());
            }
        });
    }

    public static void handleBiteEventPacket(ServerboundBiteEventPackage msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            WerewolfPlayer.get(context.player()).bite(msg.entityId());
        });
    }

    public static void handleUpgradeSkillPacket(ServerboundUpgradeSkillPacket msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            ISkill<?> skill = RegUtil.getSkill(msg.skillId());
            if (skill != null) {
                SkillUpgrade.of(skill).ifPresent(upgrade -> WerewolfPlayer.get(context.player()).upgradeSkill(upgrade));
            }
        });
    }
}
