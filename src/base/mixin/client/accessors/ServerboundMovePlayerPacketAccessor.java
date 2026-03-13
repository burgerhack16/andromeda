package base.mixin.client.accessors;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({PlayerMoveC2SPacket.class})
public interface ServerboundMovePlayerPacketAccessor {
    @Accessor("x")
    void setX(double var1);

    @Accessor("y")
    void setY(double var1);

    @Accessor("z")
    void setZ(double var1);

    @Accessor("yaw")
    void setYaw(float var1);

    @Accessor("pitch")
    void setPitch(float var1);

    @Accessor("onGround")
    void setOnGround(boolean var1);

    @Accessor("horizontalCollision")
    void setHorizontalCollision(boolean var1);

    @Accessor("changePosition")
    void setChangePosition(boolean var1);

    @Accessor("changeLook")
    void setChangeLook(boolean var1);
}
