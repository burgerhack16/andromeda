package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.player.NoFall;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import java.util.ArrayDeque;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;

public class AirStuck extends Module {
    float yaw111;
    float pitch111;
    double motX;
    double motY;
    double motZ;
    int index1;
    int index3;
    double index2;
    int flagcount = 0;
    public BooleanSetting OnGround = new BooleanSetting("OnGround", true, () -> true);
    public BooleanSetting SaveMotion = new BooleanSetting("Save Motion", false, () -> true);
    public BooleanSetting NoMove = new BooleanSetting("No Move", false, () -> true);
    public BooleanSetting NoC03 = new BooleanSetting("NoC03", false, () -> true);
    public ModeSetting RotMode = new ModeSetting("Rotation Bypass", "1.17 Packet", () -> true, "None", "No Rotate", "1.17 Packet", "Flag");
    ArrayDeque<Packet> LatePacketss = new ArrayDeque<>();

    public AirStuck() {
        super(
            "AirStuck", "\u0412\u044b \u0437\u0430\u0432\u0438\u0441\u0430\u0435\u0442\u0435 \u0432 \u0432\u043e\u0437\u0434\u0443\u0445\u0435", Type.Movement
        );
        this.addSettings(new Setting[]{this.RotMode, this.OnGround, this.SaveMotion, this.NoMove, this.NoC03});
    }

    @Override
    public void onEnable() {
        this.LatePacketss.clear();
        this.motX = mc.player.getVelocity().getX();
        this.motY = mc.player.getVelocity().getY();
        this.motZ = mc.player.getVelocity().getZ();
        this.yaw111 = mc.player.getYaw();
        this.pitch111 = mc.player.getPitch();
        this.index2 = 0.0;
        this.index1 = 0;
        this.index3 = 0;
        this.flagcount = 0;
        if (this.NoMove.isEnabled()) {
            MoveUtil.stop3();
        }

        super.onEnable();
    }

    @Override
    public void onDisable() {
        this.pushPackets();
        this.index2 = 0.0;
        if (this.SaveMotion.isEnabled()) {
            MoveUtil.setmotXYZ(this.motX, this.motY, this.motZ);
        }

        TimerUtil.reset();
        super.onDisable();
    }

    @EventTarget
    public void onTick(EventTick eventMotion) {
        if (this.OnGround.isEnabled()) {
            mc.player.setOnGround(true);
        }
    }

    @EventTarget
    public void onPreMotion(EventPreMotion eventMotion) {
        MoveUtil.setmotY(0.0);
        if (!this.OnGround.isEnabled()) {
            eventMotion.setOnGround(false);
        }

        this.index3++;
        if (this.OnGround.isEnabled()) {
            mc.player.fallDistance = 0.0;
            eventMotion.setOnGround(true);
        }
    }

    @EventTarget
    public void onReceivePacket(EventReceivePacketPre event) {
        Packet packetp = event.getPacket();
        if (!event.isCancelled()) {
            if (packetp instanceof PlayerPositionLookS2CPacket p) {
                double x = p.change().position().x - mc.player.getX();
                double y = p.change().position().y - mc.player.getY();
                double z = p.change().position().z - mc.player.getZ();
                double diff = Math.sqrt(x * x + y * y + z * z);
                if (diff < 100.0 && this.flagcount > 0) {
                    event.setCancelled(true);
                    this.flagcount--;
                }
            }

            if (packetp instanceof EntityVelocityUpdateS2CPacket px && px.getEntityId() == mc.player.getId()) {
            }
        }
    }

    @EventTarget
    public void onSendPacket(EventSendPacketCancel e) {
        Packet packetp = e.getPacket();
        if (!e.isCancelled() && e.getPermissionidstate() < 5) {
            PacketHelper.Values pc = Client.instance.packet;
            String var4 = this.RotMode.getCurrentMode();
            switch (var4) {
                case "1.17 Packet":
                    if (packetp instanceof LookAndOnGround c05) {
                        this.index1 = 0;
                        pc.LastYaw = c05.getYaw(pc.LastYaw);
                        pc.LastPitch = c05.getPitch(pc.LastPitch);
                        if (!Client.instance.featureManager.getModuleByClass(NoFall.class).getState() && (double)CombatUtil.fallDistance < 1.0E-6) {
                            ACUtil.send117DuplPacket();
                        }

                        e.setCancelled(true);
                    }
                    break;
                case "No Rotate":
                    if (packetp instanceof Full c06 && e.permissionidstate < 6) {
                        PlayerMoveC2SPacket duplc04 = new PositionAndOnGround(
                            c06.getX(pc.LastPosX),
                            c06.getY(pc.LastPosY),
                            c06.getZ(pc.LastPosZ),
                            c06.isOnGround(),
                            mc.player.horizontalCollision
                        );
                        PacketHelper.Values.sendPacket(duplc04, 10);
                        e.setCancelled(true);
                    }

                    if (packetp instanceof LookAndOnGround) {
                        e.setCancelled(true);
                    }
                    break;
                case "Flag":
                    if (!e.isCancelled() && packetp instanceof PlayerMoveC2SPacket && e.getPermissionidstate() < 5) {
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(
                                pc.LastPosX + 114.0 + Math.random() * 10.0,
                                pc.LastPosY,
                                pc.LastPosZ + 114.0 + Math.random() * 10.0,
                                true,
                                mc.player.horizontalCollision
                            ),
                            10,
                            true
                        );
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(pc.LastTpNum), 10, true);
                        this.flagcount++;
                        this.index1 = 0;
                        PacketHelper.Values.sendPacket(e.getPacket(), 10, true);
                    }
            }
        }

        if (this.NoC03.isEnabled() && packetp instanceof PlayerMoveC2SPacket c03 && e.permissionidstate < 6) {
            e.setCancelled(true);
        }
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        if (this.NoMove.isEnabled()) {
            MoveUtil.stop3();
        }
    }

    public void pushPackets() {
        PacketHelper.Values pc = Client.instance.packet;

        while (this.LatePacketss.size() > 0 && this.LatePacketss.getFirst() != null) {
            PacketHelper.Values.sendPacket(this.LatePacketss.pollFirst(), false);
        }

        this.LatePacketss.clear();
    }
}
