package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import net.minecraft.block.AirBlock;

public class AirJump extends Module {
    int index1 = 0;
    int groundstate = 0;
    ModeSetting Mode = new ModeSetting("Mode", "Matrix", () -> true, "NoGround", "OnGround", "Matrix");
    public NumberSetting jumpdelay = new NumberSetting("Jump Delay", 0.0F, 0.0F, 10.0F, 1.0F, () -> !this.Mode.getCurrentMode().equals("Matrix"));

    public AirJump() {
        super(
            "AirJump",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u043f\u0440\u044b\u0433\u0430\u0442\u044c \u043f\u043e \u0432\u043e\u0437\u0434\u0443\u0445\u0443",
            Type.Movement
        );
        this.addSettings(new Setting[]{this.Mode, this.jumpdelay});
    }

    @Override
    public void onEnable() {
        this.index1 = 0;
        this.groundstate = 0;
        super.onEnable();
    }

    @EventTarget
    public void onJump(EventOnJump event) {
        if (this.Mode.getCurrentMode().equals("OnGround") && (!mc.player.verticalCollision || !mc.player.isOnGround()) && this.index1 != 0) {
            event.setCancelled(true);
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        if (this.groundstate == 1) {
            mc.player.setOnGround(false);
            this.groundstate = 0;
        } else if (this.groundstate == 2) {
            mc.player.setOnGround(true);
            this.groundstate = 0;
        }
    }

    @EventTarget
    public void onPreUpdate(EventPreMotion event) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.Mode.getCurrentMode().equals("OnGround")) {
            if (mc.options.jumpKey.isPressed() && (float)this.index1 > this.jumpdelay.getValue()) {
                event.setOnGround(true);
                mc.player.setOnGround(true);
                this.groundstate = 2;
                this.index1 = 0;
                mc.player.jump();
            }
        } else if (this.Mode.getCurrentMode().equals("NoGround")) {
            if (mc.options.jumpKey.isPressed() && (float)this.index1 > this.jumpdelay.getValue()) {
                this.index1 = 0;
                mc.player.jump();
            }
        } else if (ACUtil.ismatrixonground()
            && mc.options.jumpKey.isPressed()
            && mc.world.getBlockState(mc.player.getBlockPos().up().up()).getBlock() instanceof AirBlock
            && (MoveUtil.getspeed2() > 0.1 || !pc.LastGround)) {
            event.setOnGround(true);
            mc.player.setOnGround(true);
            this.groundstate = 2;
            CombatUtil.fallDistance = 0.0F;
            this.index1 = 0;
        }

        this.index1++;
    }
}
