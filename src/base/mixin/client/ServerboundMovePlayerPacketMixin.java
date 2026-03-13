package base.mixin.client;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({PlayerMoveC2SPacket.class})
public abstract class ServerboundMovePlayerPacketMixin {
    public ServerboundMovePlayerPacketMixin() {
    }
}