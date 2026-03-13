package base.client.feature.impl.movement;

import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.CobwebBlock;

public class NoWeb extends Module {
    public static ModeSetting Mode;
    boolean wasclimb = false;
    int ticks = 0;

    public NoWeb() {
        super(
            "NoWeb",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u043e \u0437\u0430\u0431\u0438\u0440\u0430\u0442\u044c\u0441\u044f \u043f\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0430\u043c \u0438 \u043b\u0438\u0430\u043d\u0430\u043c",
            Type.Movement
        );
        Mode = new ModeSetting("Mode", "Matrix", () -> true, "Matrix", "Grim");
        this.addSettings(new Setting[]{Mode});
    }

    @Override
    public void onEnable() {
        this.wasclimb = false;
        this.ticks = 0;
        MoveUtil.lastInWeb = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void Move(EventOnMovePost e) {
        this.setSuffix(Mode.getCurrentMode());
        if (mc.player != null && mc.world != null) {
            String var2 = Mode.getCurrentMode();
            switch (var2) {
                case "Matrix":
                    if (!MoveUtil.lastInWeb) {
                        return;
                    }

                    if (mc.player.isOnGround()) {
                        MoveUtil.setmotY(0.1);
                    } else if (MoveUtil.motYstate() > 0) {
                        MoveUtil.setmotY(1.9);
                        MoveUtil.minsmartstrafe(0.44);
                    } else if (MoveUtil.motYstate() < 0) {
                        MoveUtil.setmotY(-1.9);
                        MoveUtil.minsmartstrafe(0.3);
                    } else {
                        MoveUtil.setmotY(0.0);
                        MoveUtil.minsmartstrafe(0.44);
                    }
                    break;
                case "Grim":
                    if (MoveUtil.lastInWeb && this.ticks > 0) {
                        double yawt = Math.toRadians((double)mc.player.getYaw());
                        yawt = Math.toRadians((double)MoveUtil.getdir());
                        double xt = -Math.sin(yawt);
                        double zt = Math.cos(yawt);
                        if (MoveUtil.getdir() == -1.0F) {
                            xt = 0.0;
                            zt = 0.0;
                        }

                        double grbst = mc.player.isSprinting() && this.ticks > 1 ? 0.4499 : 0.2499;
                        if (mc.player.isOnGround()) {
                            MoveUtil.addmotXZ(xt * grbst, zt * grbst);
                            MoveUtil.setmotY(0.42);
                        } else {
                            if (!(
                                    mc.world
                                        .getBlockState(
                                            new BlockPos(
                                                mc.player.getBlockX(), (int)Math.floor(mc.player.getY() - 0.2), mc.player.getBlockZ()
                                            )
                                        )
                                        .getBlock() instanceof CobwebBlock
                                )
                                && !mc.world
                                    .getBlockState(
                                        new BlockPos(
                                            mc.player.getBlockX(), (int)Math.floor(mc.player.getY() - 0.2), mc.player.getBlockZ()
                                        )
                                    )
                                    .isAir()) {
                                MoveUtil.setmotY(-1.0);
                            } else {
                                MoveUtil.setmotY(0.0);
                            }

                            MoveUtil.addmotXZ(xt * 0.22, zt * 0.22);
                            if (MoveUtil.motYstate() < 0) {
                                MoveUtil.setmotY(-1.0);
                            } else if (MoveUtil.motYstate() > 0) {
                                MoveUtil.setmotY(1.0);
                            }
                        }
                    }

                    this.ticks = MoveUtil.lastInWeb ? this.ticks + 1 : 0;
            }

            MoveUtil.lastInWeb = false;
        }
    }
}
