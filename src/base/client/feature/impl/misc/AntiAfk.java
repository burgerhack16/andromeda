package base.client.feature.impl.misc;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketPost;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.LatePacket;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import java.util.ArrayDeque;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class AntiAfk extends Module {
    ModeSetting AfkCheck = new ModeSetting("AfkCheck", "NoMoving", () -> true, "NoMoving", "MoveAmount");
    ModeSetting Bypass = new ModeSetting("Bypass", "RotatePacket", () -> true, "Jump", "RotatePacket", "AntiGroundPacket");
    NumberSetting Duration = new NumberSetting("Duration", 60.0F, 5.0F, 1200.0F, 1.0F, () -> true);
    NumberSetting PacketAmount = new NumberSetting(
        "PacketAmount/min", 600.0F, 300.0F, 12000.0F, 20.0F, () -> this.AfkCheck.getCurrentMode().equals("MoveAmount")
    );
    BooleanSetting СonsiderGroundPackets = new BooleanSetting("\u0421onsider Ground Packets", false, () -> this.AfkCheck.getCurrentMode().equals("MoveAmount"));
    ArrayDeque<LatePacket> movepackets = new ArrayDeque<>();
    public TimerHelper afkTimer = new TimerHelper();
    public TimerHelper startTimer = new TimerHelper();

    public AntiAfk() {
        super("AntiAfk", "\u0427\u0442\u043e\u0431\u044b \u043d\u0435 \u043a\u0438\u043a\u0430\u043b\u043e \u0437\u0430 \u0430\u0444\u043a", Type.Misc);
        this.addSettings(new Setting[]{this.AfkCheck, this.Bypass, this.Duration, this.PacketAmount, this.СonsiderGroundPackets});
    }

    @Override
    public void onEnable() {
        this.afkTimer.reset();
        this.startTimer.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.setTimerspeed(1.0F);
        super.onDisable();
    }

    @EventTarget
    public void onUpdate(EventPreMotion e) {
        String pcc = this.AfkCheck.getCurrentMode();
        switch (pcc) {
            case "NoMoving":
                if (MoveUtil.ismovingmfms() || MoveUtil.getspeed3() > 1.0E-4) {
                    this.afkTimer.reset();
                }
                break;
            case "MoveAmount":
                while (this.movepackets.size() > 0) {
                    LatePacket lp = this.movepackets.getFirst();
                    if (lp.getRequiredMs() >= System.currentTimeMillis()) {
                        break;
                    }

                    this.movepackets.removeFirst();
                }

                double koef = (double)(this.Duration.getValue() / 60.0F);
                if ((double)this.movepackets.size() / koef > (double)this.PacketAmount.getValue()) {
                    this.afkTimer.reset();
                }
        }

        if (this.afkTimer.hasTimeElapsed((long)(this.Duration.getValue() * 1000.0F), false)) {
            PacketHelper.Values pc = Client.instance.packet;
            String var7 = this.Bypass.getCurrentMode();
            byte var9 = -1;
            switch (var7.hashCode()) {
                case 2320462:
                    if (var7.equals("Jump")) {
                        var9 = 0;
                    }
                default:
                    switch (var9) {
                        case 0:
                            if (pc.LastGround && mc.player.verticalCollision) {
                                e.setYaw(pc.LastYaw + 180.0F);
                                ACUtil.send117DuplPacket(e.getYaw(), (float)((double)pc.LastPitch * 0.01));
                            }
                        default:
                            this.startantiafk();
                            this.afkTimer.reset();
                    }
            }
        }
    }

    @EventTarget
    public void onpost(EventSendPacketPost e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        String var4 = this.AfkCheck.getCurrentMode();
        switch (var4) {
            case "MoveAmount":
                if (packetp instanceof PlayerMoveC2SPacket && (this.СonsiderGroundPackets.isEnabled() || !(packetp instanceof OnGroundOnly))) {
                    this.movepackets.add(new LatePacket(packetp, (long)((float)System.currentTimeMillis() + this.Duration.getValue() * 1000.0F)));
                }
        }
    }

    @EventTarget
    public void onReceivePacketPre(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof GameJoinS2CPacket) {
            this.afkTimer.reset();
            this.startTimer.reset();
            this.movepackets.clear();
        }
    }

    void startantiafk() {
        PacketHelper.Values pc = Client.instance.packet;
        String var2 = this.Bypass.getCurrentMode();
        switch (var2) {
            case "Jump":
                if (pc.LastGround && mc.player.verticalCollision) {
                    mc.player.jump();
                    MoveUtil.strafe(0.1);
                } else {
                    PacketHelper.Values.sendPacket(new OnGroundOnly(false, mc.player.horizontalCollision), 10);
                }
                break;
            case "RotatePacket":
                ACUtil.send117DuplPacket((float)((double)pc.LastYaw + Math.random() * 0.01), (float)((double)pc.LastPitch * 0.01));
                break;
            case "AntiGroundPacket":
                PacketHelper.Values.sendPacket(new OnGroundOnly(!pc.LastGround, mc.player.horizontalCollision), 10);
        }
    }
}
