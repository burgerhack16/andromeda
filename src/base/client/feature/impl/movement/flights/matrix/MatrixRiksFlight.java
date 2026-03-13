package base.client.feature.impl.movement.flights.matrix;

import base.client.Client;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.impl.movement.Flight;
import base.client.helpers.Helper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;

public class MatrixRiksFlight {
    static boolean spoofingvanillahardflightcheck;

    public MatrixRiksFlight() {
    }

    public static void onenable() {
        spoofingvanillahardflightcheck = false;
    }

    public static EventPreMotion onEventPreMotion(EventPreMotion e) {
        if (MoveUtil.motYstate() > 0) {
            spoofingvanillahardflightcheck = false;
            Helper.mc.player.setOnGround(true);
            MoveUtil.setmotY(0.4234);
            MoveUtil.minsmartstrafe(0.4);
            e.setOnGround(true);
            Flight.groundstate = 2;
        }

        return e;
    }

    public static void onEventOnMovePost(EventOnMovePost e, double xt, double zt) {
        List<Entity> targets = StreamSupport.<Entity>stream(Helper.mc.world.getEntities().spliterator(), false)
            .filter(LivingEntity.class::isInstance)
            .collect(Collectors.toList());
        targets = targets.stream()
            .filter(
                entity -> entity != null
                        && entity != Helper.mc.player
                        && entity instanceof PlayerEntity
                        && entity.isAlive()
                        && Helper.mc.player.distanceTo(entity) < 5.0F
            )
            .collect(Collectors.toList());
        if (Helper.mc.player.isOnGround() && Helper.mc.player.verticalCollision) {
            MoveUtil.setmotY(0.42);
            spoofingvanillahardflightcheck = false;
        } else {
            PacketHelper.Values pc = Client.instance.packet;
            if (Flight.MRVNOKICK.isEnabled() && pc.airpackets > 50) {
                double posy = ACUtil.findnearestgroundY10();
                if (posy != -1.0) {
                    if (Helper.mc.player.getVelocity().y > -0.999) {
                        MoveUtil.setmotY(-0.999);
                        MoveUtil.limit2speed(0.06);
                    }

                    spoofingvanillahardflightcheck = true;
                }
            }

            if (MoveUtil.motYstate() >= 0
                && !spoofingvanillahardflightcheck
                && !Helper.mc.player.isOnGround()
                && Helper.mc.player.getVelocity().y < 0.0) {
                if (Flight.index5 == 1) {
                    MoveUtil.ssmartstrafe((double)Flight.RFHorSpeed.getValue());
                    if (targets.isEmpty()) {
                        MoveUtil.ssmartstrafe((double)Flight.RFHorSpeedBoost.getValue());
                    }

                    TimerUtil.reset();
                }

                if (MoveUtil.motYstate() >= 0
                    || !(
                        Helper.mc
                            .world
                            .getBlockState(
                                new BlockPos(
                                    (int)Helper.mc.player.getX(),
                                    (int)Math.round(Helper.mc.player.getY() - 0.5),
                                    (int)Helper.mc.player.getZ()
                                )
                            )
                            .getBlock() instanceof AirBlock
                    )) {
                    MoveUtil.setmotY(-1.0E-8);
                }

                Flight.index5 = 1;
                Flight.index4 = 1;
            }
        }

        if (Helper.mc.player.isOnGround()) {
            Flight.index3 = 1;
        } else {
            Flight.index3 = 0;
        }
    }
}
