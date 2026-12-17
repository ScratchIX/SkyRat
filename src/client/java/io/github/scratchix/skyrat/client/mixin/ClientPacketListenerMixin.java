package io.github.scratchix.skyrat.client.mixin;

import io.github.scratchix.skyrat.client.core.skyblock.SkyblockDungeonData;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Inject(
            method = "handleSetPlayerTeamPacket",
            at = @At("TAIL")
    )
    private void skyrat$handleDungeonTeamPacket(
            ClientboundSetPlayerTeamPacket packet,
            CallbackInfo ci
    ) {
        SkyblockDungeonData.handleTeamPacket(packet);
    }

    @Inject(
            method = "handleRespawn",
            at = @At("HEAD")
    )
    private void skyrat$clearDungeonFloorOnRespawn(
            ClientboundRespawnPacket packet,
            CallbackInfo ci
    ) {
        SkyblockDungeonData.clear();
    }
}
