package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketBlink;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.event.events.impl.render.EventCameraPosUpdate;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.FlagHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import java.util.ArrayDeque;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;

public class AntiVoid extends Module {
    int index1 = 0;
    int index2 = 0;
    int index4 = 0;
    int index8 = 0;
    int index5 = 0;
    int groundstate = 0;
    Vec3d startpos;
    Vec3d startposcamera;
    double lastMotX = 0.0;
    double lastMotY = 0.0;
    double lastMotZ = 0.0;
    float prevYaw;
    float prevPitch;
    ArrayDeque<Packet> LatePacketss = new ArrayDeque<>();
    public static TimerHelper timerfromlastflaglong = new TimerHelper();
    int OldFlagskip = 0;
    boolean blinkpackets = false;
    public ModeSetting Mode = new ModeSetting("Mode", "Matrix1", () -> true, "Matrix1", "Matrix2");
    public NumberSetting MaxFallDist = new NumberSetting("Max Fall Dist", 5.0F, 1.0F, 10.0F, 0.1F, () -> true);

    public AntiVoid() {
        super(
            "AntiVoid",
            "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0438\u0437\u0431\u0435\u0433\u0430\u0442\u044c \u043f\u0430\u0434\u0435\u043d\u0438\u044f \u0432 \u0431\u0435\u0437\u0434\u043d\u0443",
            Type.Movement
        );
        this.addSettings(new Setting[]{this.Mode, this.MaxFallDist});
    }

    @EventTarget
    public void onEMI(EventMoveInput e) {
        String var2 = this.Mode.getCurrentMode();
        byte var3 = -1;
        switch (var2.hashCode()) {
            case -1997372447:
                if (var2.equals("Matrix")) {
                    var3 = 0;
                }
            default:
                switch (var3) {
                    case 0:
                }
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
    public void onReceivePacket(EventReceivePacketPre event) {
        PacketHelper.Values pc = Client.instance.packet;
    }

    @EventTarget
    public void onPreUpdate(EventPreMotion event) {
        String longMode = this.Mode.getOptions();
        this.setSuffix(longMode);
    }

    @EventTarget
    public void onPrePacket(EventSendPacketCancel e) {
        Packet<?> packetp = e.getPacket();
        PacketHelper.Values pc = Client.instance.packet;
    }

    @EventTarget
    public void onPrePacket(EventSendPacketBlink e) {
        Packet<?> packetp = e.getPacket();
        PacketHelper.Values pc = Client.instance.packet;
    }

    @EventTarget
    public void onMove(EventOnMovePost event) {
        PacketHelper.Values pc = Client.instance.packet;
        double yawt = Math.toRadians((double)MinecraftClient.getInstance().player.getYaw());
        if (MoveUtil.getdir() != -1.0F) {
            yawt = Math.toRadians((double)MoveUtil.getdir());
        }

        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        double mult = 0.06249;
        String var11 = this.Mode.getCurrentMode();
        switch (var11) {
            case "Matrix1":
                if (CombatUtil.fallDistance > this.MaxFallDist.getValue() && ACUtil.matrixisvoidcheck() && mc.player.getY() > 0.0) {
                    CombatUtil.resetfd();
                    PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                    PacketHelper.Values.sendPacket(new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision), 10);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, pc.LastPosY - 30000.0 + 1000.0 * Math.random(), pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision),
                        10
                    );
                    PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10);
                    PacketHelper.Values.sendPacket(
                        new PositionAndOnGround(pc.LastPosX, pc.LastPosY - 30000.0 + 1000.0 * Math.random(), pc.LastPosZ, false, mc.player.horizontalCollision), 10
                    );
                    PacketHelper.Values.sendPacket(new PositionAndOnGround(pc.LastPosX, pc.LastPosY, pc.LastPosZ, false, mc.player.horizontalCollision), 10);
                    PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, pc.LastPosY - 30000.0 + 1000.0 * Math.random(), pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision),
                        10
                    );
                    PacketHelper.Values.sendPacket(new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision), 10);
                    PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                }
                break;
            case "Matrix2":
                if (CombatUtil.fallDistance > this.MaxFallDist.getValue() && ACUtil.matrixisvoidcheck() && mc.player.getY() > 0.0) {
                    CombatUtil.resetfd();
                    PacketHelper.Values.sendPacket(new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision), 10);
                    PacketHelper.Values.sendPacket(ACUtil.matrixflagpacket(), 10, true);
                    PacketHelper.Values.sendPacket(VehicleMoveC2SPacket.fromVehicle(mc.player), 10, true);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, pc.LastPosY - 30000.0, pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision), 10
                    );
                    PacketHelper.Values.sendPacket(new Full(pc.LastPosX, pc.LastPosY, pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision), 10);
                    PacketHelper.Values.sendPacket(
                        new Full(pc.LastPosX, pc.LastPosY + 30000.0, pc.LastPosZ, 0.0F, 0.0F, false, mc.player.horizontalCollision), 10
                    );
                    Client.instance.flagsch.getFlags().addFirst(new FlagHelper.SkippedFlag(pc.LastPosX, pc.LastPosY, pc.LastPosZ, pc.LastTpNum, false, false));
                    pc.LastTpNum++;
                    PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                    MoveUtil.setmotY(0.0);
                }
        }
    }

    @EventTarget
    public void camerada(EventCameraPosUpdate e) {
        PacketHelper.Values pc = Client.instance.packet;
    }

    public void pushPackets() {
        PacketHelper.Values pc = Client.instance.packet;
        int j = 0;
        int sizee = this.LatePacketss.size() > 45 ? 15 : 10;

        for (Packet pp : this.LatePacketss) {
            if (j >= sizee) {
                break;
            }

            PacketHelper.Values.sendPacket(pp, 10, true);
            j++;
        }

        for (int i = 0; i < sizee && this.LatePacketss.size() > 0; i++) {
            this.LatePacketss.removeFirst();
        }
    }

    @Override
    public void onEnable() {
        this.blinkpackets = false;
        this.groundstate = 0;
        this.LatePacketss.clear();
        this.index4 = 0;
        this.index8 = 0;
        this.index1 = 0;
        this.index2 = 0;
        this.index5 = 0;
        this.OldFlagskip = 0;
        if (mc.player != null) {
            this.startpos = mc.player.getPos();
            this.lastMotX = mc.player.getVelocity().x;
            this.lastMotY = mc.player.getVelocity().y;
            this.lastMotZ = mc.player.getVelocity().z;
        }

        if (mc.gameRenderer.getCamera() != null) {
            this.startposcamera = mc.gameRenderer.getCamera().getPos();
        }

        TimerUtil.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        this.pushPackets();
        super.onDisable();
    }
}
