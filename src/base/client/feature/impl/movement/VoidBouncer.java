package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPost;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.player.NoFall;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;

public class VoidBouncer extends Module {
    boolean wasdamage = false;
    public ModeSetting hmode;
    NumberSetting MotionY = new NumberSetting("MotionY", 8.0F, 1.0F, 10.0F, 0.05F, () -> true);
    BooleanSetting Ver188MM;
    private int ticks = 0;
    int index1 = 0;
    int index2 = 0;
    int index3 = 0;
    int index4 = 0;
    int index5 = 0;
    double indexd1 = 0.0;
    double indexd2 = 0.0;
    int groundstate = 0;

    public VoidBouncer() {
        super(
            "VoidBouncer",
            "\u0412\u044b \u043f\u043e\u0434\u043b\u0435\u0442\u0430\u0435\u0442\u0435, \u0438\u0437\u0431\u0435\u0433\u0430\u044f \u0431\u0435\u0437\u0434\u043d\u0443",
            Type.Movement
        );
        this.hmode = new ModeSetting("VoidBouncer Mode", "Matrix", () -> true, "Matrix", "Vanilla", "Vanilla");
        this.Ver188MM = new BooleanSetting("1.8.8", false, () -> this.hmode.getCurrentMode().equals("Matrix"));
        this.addSettings(new Setting[]{this.hmode, this.MotionY, this.Ver188MM});
    }

    @EventTarget
    public void onEMI(EventMoveInput eventMove) {
        String mode = this.hmode.getCurrentMode();
        if (mode.equals("Matrix") && mc.player.getY() < -10.0) {
        }
    }

    @EventTarget
    public void Move(EventOnMovePost eventMove) {
        PacketHelper.Values pc = Client.instance.packet;
        if (this.ticks > 0) {
            MoveUtil.limit2speed(0.15);
        }
    }

    @EventTarget
    public void Tick(EventTick eventMove) {
        if (this.groundstate == 1) {
            mc.player.setOnGround(false);
            this.groundstate = 0;
        } else if (this.groundstate == 2) {
            mc.player.setOnGround(true);
            this.groundstate = 0;
        }
    }

    @EventTarget
    public void onPreMotion(EventPreMotion event) {
        String mode = this.hmode.getCurrentMode();
        PacketHelper.Values pc = Client.instance.packet;
        if (mode.equalsIgnoreCase("Matrix")) {
            if (mc.player.getY() < -55.0) {
                TimerUtil.setTimerspeed(0.5);
            }

            if (this.ticks == 1) {
                this.groundstate = 1;
                mc.player.setOnGround(false);
                event.setOnGround(false);
                if (this.index1 == 0) {
                    MoveUtil.setmotY((double)this.MotionY.getValue());
                    this.indexd1 = 0.0;
                    this.index4 = 0;
                    TimerUtil.setTimerspeed(0.75);
                    this.index5 = 1;
                }

                if (this.index1 == 1 && this.index4 == 0) {
                    this.indexd1 = mc.player.getVelocity().y;
                }

                if (mc.player.getY() > -35.0) {
                    TimerUtil.reset();
                    this.wasdamage = false;
                    this.ticks = 0;
                    this.index1 = 0;
                    this.index1 = 0;
                    this.index2 = 0;
                    this.index3 = 0;
                    this.index4 = 0;
                    this.index5 = 0;
                    this.indexd1 = 0.0;
                    this.indexd2 = 0.0;
                }

                this.index4++;
                this.index1++;
            } else {
                this.index1 = 0;
                this.index2 = 0;
                this.index3 = 0;
                this.index4 = 0;
                this.index5 = 0;
                this.indexd1 = 0.0;
                this.indexd2 = 0.0;
            }
        }
    }

    @EventTarget
    public void onReceivePacketPost(EventReceivePacketPost event) {
        String mode = this.hmode.getOptions();
        PacketHelper.Values pc = Client.instance.packet;
        if (mode.equalsIgnoreCase("Vanilla")) {
            boolean iss12 = event.getPacket() instanceof ExplosionS2CPacket
                || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
            if (mc.player.getY() < -60.0 && iss12 && this.wasdamage) {
                this.wasdamage = false;
                MoveUtil.setmotY((double)this.MotionY.getValue());
            }
        }
    }

    @EventTarget
    public void onReceivePacketPre(EventReceivePacketPre event) {
        String mode = this.hmode.getOptions();
        PacketHelper.Values pc = Client.instance.packet;
        if (event.getPacket() instanceof HealthUpdateS2CPacket) {
            this.wasdamage = true;
        }

        if (mode.equalsIgnoreCase("Matrix")) {
            boolean iss12 = event.getPacket() instanceof ExplosionS2CPacket
                || event.getPacket() instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)event.getPacket()).getEntityId() == mc.player.getId();
            if (iss12 && mc.player.getY() < 10.0) {
                event.setCancelled(true);
            }

            if (mc.player.getY() < -60.0 && iss12 && this.wasdamage) {
                this.ticks = 1;
            }

            if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                PlayerPositionLookS2CPacket p = (PlayerPositionLookS2CPacket)event.getPacket();
                if (this.ticks == 1) {
                    event.setCancelled(true);
                    mc.player.setPosition(p.change().position().x, p.change().position().y, p.change().position().z);
                    if (this.Ver188MM.isEnabled()) {
                        PacketHelper.Values.sendPacket(
                            new PositionAndOnGround(
                                p.change().position().x, p.change().position().y, p.change().position().z, false, false
                            ),
                            10,
                            true
                        );
                    } else {
                        pc.LastTpNum++;
                        PacketHelper.Values.sendPacket(new TeleportConfirmC2SPacket(p.teleportId()));
                    }

                    if (this.indexd1 != 0.0) {
                        MoveUtil.setmotY(this.indexd1);
                    }

                    if (Client.instance.featureManager.getModuleByClass(NoFall.class).getState()) {
                        PacketHelper.Values.sendPacket(new OnGroundOnly(false, mc.player.horizontalCollision), 10);
                    }

                    MoveUtil.strafe(0.1);
                    MoveUtil.smartstrafe();
                    this.index5 = 0;
                    this.groundstate = 1;
                    mc.player.setOnGround(false);
                    this.index4 = 0;
                    this.index3++;
                }

                if (this.index3 >= 2) {
                    TimerUtil.reset();
                    this.wasdamage = false;
                    this.ticks = 0;
                    this.index1 = 0;
                    this.index1 = 0;
                    this.index2 = 0;
                    this.index3 = 0;
                    this.index4 = 0;
                    this.index5 = 0;
                    this.indexd1 = 0.0;
                    this.indexd2 = 0.0;
                }
            }
        }
    }

    @Override
    public void onEnable() {
        this.ticks = 0;
        this.index1 = 0;
        this.index1 = 0;
        this.index2 = 0;
        this.index3 = 0;
        this.index4 = 0;
        this.index5 = 0;
        this.indexd1 = 0.0;
        this.indexd2 = 0.0;
        this.wasdamage = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        TimerUtil.reset();
        super.onDisable();
    }
}
