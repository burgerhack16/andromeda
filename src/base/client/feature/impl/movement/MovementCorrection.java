package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.feature.settings.Setting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;

public class MovementCorrection extends Module {
    private final KillAuraNew killAura;

    public MovementCorrection(KillAuraNew killAura) {
        super(
            "MovementCorrection",
            "\u0418\u0441\u043f\u0440\u0430\u0432\u043b\u044f\u0435\u0442 \u0442\u0432\u043e\u0435 \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0435 \u0447\u0442\u043e\u0431\u044b \u0430\u043d\u0442\u0438\u0447\u0438\u0442\u044b \u043d\u0435 \u0444\u043b\u0430\u0433\u0430\u043b\u0438",
            Type.Movement
        );
        this.addSettings(new Setting[0]);
        this.killAura = killAura;
    }

    @EventTarget
    public void onMoveFix(EventMoveInput e) {
        PacketHelper.Values pc = Client.instance.packet;
        float closestDiff = Float.MAX_VALUE;
        float fmf = e.getfor();
        float fms = e.getstrafe();
        if (fmf != 0.0F || fms != 0.0F) {
            float playerDirection = this.getNeedDirection(fmf, fms);

            for (float movementForward = -1.0F; movementForward <= 1.0F; movementForward++) {
                for (float movementSideways = -1.0F; movementSideways <= 1.0F; movementSideways++) {
                    if (movementForward != 0.0F || movementSideways != 0.0F) {
                        float predictDirection = MoveUtil.getDirection(pc.LastYaw, movementForward, movementSideways);
                        float diff = Math.abs(playerDirection - predictDirection);
                        if (diff < closestDiff) {
                            closestDiff = diff;
                            fmf = movementForward;
                            fms = movementSideways;
                        }
                    }
                }
            }

            if (fmf <= 0.0F) {
                mc.player.setSprinting(false);
            }

            e.forward = fmf > 0.0F;
            e.backward = fmf < 0.0F;
            e.left = fms < 0.0F;
            e.right = fms > 0.0F;
        }
    }

    private float getNeedDirection(float movementForward, float movementSideways) {
        TargetStrafe targetStrafe = (TargetStrafe)Client.instance.featureManager.getModuleByClass(TargetStrafe.class);
        return this.killAura.getState() && this.killAura.getTarget() != null && targetStrafe.getState()
            ? RotationUtils.getRotationToEntity(this.killAura.getTarget()).getX()
            : MoveUtil.getDirection(mc.player.getYaw(), movementForward, movementSideways);
    }
}
