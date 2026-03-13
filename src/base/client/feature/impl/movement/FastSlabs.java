package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.block.AirBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.MinecraftClient;

public class FastSlabs extends Module {
    public ModeSetting fastslabsMode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix", "Polar");
    boolean lastboost = false;
    double airticks = 0.0;

    public FastSlabs() {
        super(
            "FastSlabs",
            "\u0423\u0441\u043a\u043e\u0440\u044f\u0435\u0442 \u043d\u0430 \u043f\u043e\u043b\u0443\u0431\u043b\u043e\u043a\u0430\u0445",
            Type.Movement
        );
        this.addSettings(new Setting[]{this.fastslabsMode});
    }

    @Override
    public void onEnable() {
        this.airticks = 0.0;
        this.lastboost = false;
        super.onEnable();
    }

    @EventTarget
    public void onJump(EventOnJump e) {
        if (this.lastboost) {
            e.setCancelled(true);
            this.airticks = 1.0;
        }
    }

    @EventTarget
    public void MovePost(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)MinecraftClient.getInstance().player.getYaw());
        if (MoveUtil.getdir() != -1.0F) {
            yawt = Math.toRadians((double)MoveUtil.getdir());
        }

        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        String var9 = this.fastslabsMode.getCurrentMode();
        switch (var9) {
            case "Polar":
                this.lastboost = false;
                if (!mc.player.isSneaking()
                    && MoveUtil.motYstate() < 1
                    && (MoveUtil.getmf() != 0.0F || MoveUtil.getms() != 0.0F)
                    && (mc.player.verticalCollision || ACUtil.isground() && this.airticks == 1.0)
                    && !(mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof AirBlock)
                    && !(mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof FluidBlock)) {
                    this.lastboost = true;
                    if (this.airticks % 2.0 == 0.0) {
                        MoveUtil.setmotY(1.0E-6);
                        MoveUtil.minsmartstrafe(0.319);
                    } else {
                        MoveUtil.minsmartstrafe(0.248);
                        MoveUtil.setmotY(-0.001);
                    }

                    this.airticks++;
                } else {
                    this.airticks = 0.0;
                }
                break;
            case "Matrix":
                this.lastboost = false;
                if (this.airticks > 0.0) {
                    MoveUtil.setmotY(0.42);
                }

                if (this.airticks == 0.0
                    && !mc.player.isSneaking()
                    && mc.player.getY() != (double)((int)mc.player.getY())
                    && MoveUtil.motYstate() < 1
                    && (MoveUtil.getmf() != 0.0F || MoveUtil.getms() != 0.0F)
                    && mc.player.isOnGround()
                    && mc.player.verticalCollision
                    && (
                        mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof SlabBlock
                            || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof StairsBlock
                    )) {
                    MoveUtil.addmotX(xt * 0.199);
                    MoveUtil.addmotZ(zt * 0.199);
                    MoveUtil.smartstrafe();
                    this.lastboost = true;
                }

                if (this.airticks > 0.0) {
                    this.airticks = 0.0;
                }
        }
    }
}
