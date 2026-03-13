package base.client.feature.impl.player;

import base.client.event.EventTarget;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;

public class Eagle extends Module {
    public BooleanSetting Predict = new BooleanSetting("Predict", false, () -> true);

    public Eagle() {
        super(
            "Eagle",
            "\u041d\u0430\u0436\u0438\u043c\u0430\u0435\u0442 \u0448\u0438\u0444\u0442 \u043a\u043e\u0433\u0434\u0430 \u0441\u0442\u0440\u043e\u0438\u0448\u044c\u0441\u044f",
            Type.Player
        );
        this.addSettings(new Setting[]{this.Predict});
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventMoveInput e) {
        BlockPos pos = new BlockPos(
            (int)Math.floor(mc.player.getX()), (int)(mc.player.getY() - 1.0), (int)Math.floor(mc.player.getZ())
        );
        if (this.Predict.isEnabled()) {
            double yawt = Math.toRadians((double)MinecraftClient.getInstance().player.getYaw());
            yawt = Math.toRadians((double)MoveUtil.getdir());
            double xt = -Math.sin(yawt);
            double zt = Math.cos(yawt);
            if (MoveUtil.getdir() == -1.0F) {
                xt = 0.0;
                zt = 0.0;
            }

            pos = new BlockPos(
                (int)Math.floor(mc.player.getX() - xt * 0.3),
                (int)(mc.player.getY() - 1.0),
                (int)Math.floor(mc.player.getZ() - zt * 0.3)
            );
        }

        if (!e.sneak) {
            e.setSneak(mc.world.getBlockState(pos).isAir());
        }
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
    }
}
