package de.teamlapen.werewolves.network;

import de.teamlapen.werewolves.api.WResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ServerboundUpgradeSkillPacket(ResourceLocation skillId) implements CustomPacketPayload {

    public static final Type<ServerboundUpgradeSkillPacket> TYPE = new Type<>(WResourceLocation.mod("upgrade_skill"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundUpgradeSkillPacket> CODEC = StreamCodec.composite(ResourceLocation.STREAM_CODEC, ServerboundUpgradeSkillPacket::skillId, ServerboundUpgradeSkillPacket::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
