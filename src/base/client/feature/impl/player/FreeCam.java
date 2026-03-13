package base.client.feature.impl.player;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventCollideEntity;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.motion.EventPushOutOfBlocks;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

public class FreeCam extends Module {
    public NumberSetting verspeed = new NumberSetting("Vertical Speed", 0.5F, 0.01F, 5.0F, 0.01F, () -> true);
    public NumberSetting horspeed = new NumberSetting("Horizontal Speed", 0.5F, 0.01F, 5.0F, 0.01F, () -> true);
    public BooleanSetting AntiAction = new BooleanSetting("AntiAction", true, () -> true);
    public BooleanSetting AntiTp = new BooleanSetting("AntiTp", true, () -> true);
    public BooleanSetting autoDamageDisable = new BooleanSetting("Auto Damage Disable", false, () -> true);
    public BooleanSetting SaveMotion = new BooleanSetting("Save Motion", true, () -> true);
    private float old;
    private double oldX;
    private double oldY;
    private double oldZ;
    double motX;
    double motY;
    double motZ;

    public FreeCam() {
        super(
            "FreeCam",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u043b\u0435\u0442\u0430\u0442\u044c \u0432 \u0441\u0432\u043e\u0431\u043e\u0434\u043d\u043e\u0439 \u043a\u0430\u043c\u0435\u0440\u0435",
            Type.Player
        );
        this.addSettings(new Setting[]{this.horspeed, this.verspeed, this.SaveMotion, this.AntiAction, this.AntiTp, this.autoDamageDisable});
    }

    @Override
    public void onDisable() {
        MoveUtil.NoCliping = false;
        if (this.SaveMotion.isEnabled()) {
            MoveUtil.setmotXYZ(this.motX, this.motY, this.motZ);
        }

        mc.player.setPosition(this.oldX, this.oldY, this.oldZ);
        super.onDisable();
    }

    @Override
    public void onEnable() {
        this.motX = mc.player.getVelocity().getX();
        this.motY = mc.player.getVelocity().getY();
        this.motZ = mc.player.getVelocity().getZ();
        UUID uuid = UUID.nameUUIDFromBytes(("FakePlayer_" + mc.player.getBlockPos().toString()).getBytes());
        GameProfile profile = new GameProfile(uuid, mc.getGameProfile().getName());
        profile.getProperties().putAll(mc.player.getGameProfile().getProperties());
        this.oldX = mc.player.getX();
        this.oldY = mc.player.getY();
        this.oldZ = mc.player.getZ();
        super.onEnable();
    }

    @EventTarget
    public void onCollide(EventCollideEntity event) {
        event.cancel();
    }

    @EventTarget
    public void onPush(EventPushOutOfBlocks event) {
        event.cancel();
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        if (MoveUtil.motYstate() != 0) {
            MoveUtil.setmotY(MoveUtil.motYstate() > 0 ? (double)this.verspeed.getValue() : (double)(-this.verspeed.getValue()));
        } else {
            MoveUtil.setmotY(0.0);
        }

        MoveUtil.ssmartstrafe((double)this.horspeed.getValue());
    }

    @EventTarget
    public void ontick(EventTick event) {
        if (this.autoDamageDisable.isEnabled() && mc.player.hurtTime > 0 && Client.instance.featureManager.getModuleByClass(FreeCam.class).getState()) {
            MoveUtil.NoCliping = false;
            this.toggle();
        }

        mc.player.noClip = true;
        MoveUtil.NoCliping = true;
    }

    @EventTarget
    public void onUpdate(EventPreMotion event) {
        mc.player.noClip = true;
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        if (this.AntiTp.isEnabled() && mc.player != null && event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            event.setCancelled(true);
        }
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel event) {
        if (event.getPacket() instanceof PlayerMoveC2SPacket) {
            event.setCancelled(true);
        }

        if (this.AntiAction.isEnabled() && event.getPacket() instanceof ClientCommandC2SPacket) {
            event.setCancelled(true);
        }
    }
}
