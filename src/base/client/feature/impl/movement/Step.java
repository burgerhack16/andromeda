package base.client.feature.impl.movement;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMovePost;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.motion.EventStep;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;

public class Step extends Module {
    static boolean instep = false;
    public static float stepHeight = 0.6F;
    public static TimerHelper time = new TimerHelper();
    public static NumberSetting delay;
    public static NumberSetting heightStep;
    public static NumberSetting timer;
    public static ModeSetting stepMode;
    public BooleanSetting reverseStep;
    public boolean jump;
    boolean resetTimer;
    int index1 = 0;
    int index2 = 0;
    int index3 = 0;
    int index4 = 0;
    int groundstate = 0;
    double prevposY = 0.0;
    double prevposX = 0.0;
    double prevposZ = 0.0;

    public Step() {
        super(
            "Step",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0432\u0437\u0431\u0438\u0440\u0430\u0435\u0442\u0441\u044f \u043d\u0430 \u0431\u043b\u043e\u043a\u0438",
            Type.Movement
        );
        stepMode = new ModeSetting("Mode", "MatrixMotion", () -> true, "Motion", "Vanilla", "MatrixGround", "MatrixMotion");
        timer = new NumberSetting("Timer", 1.0F, 1.0F, 10.0F, 0.1F, () -> stepMode.getCurrentMode().equals("MatrixMotion"));
        delay = new NumberSetting("Delay", 0.0F, 0.0F, 1.0F, 0.1F, () -> !stepMode.getCurrentMode().equals("MatrixGround"));
        heightStep = new NumberSetting("Height", 1.0F, 1.0F, 10.0F, 0.5F, () -> !stepMode.getCurrentMode().equals("MatrixGround"));
        this.reverseStep = new BooleanSetting("Reverse", false, () -> true);
        this.addSettings(new Setting[]{stepMode, timer, heightStep, delay, this.reverseStep});
    }

    @Override
    public void onEnable() {
        this.index1 = 0;
        this.index2 = 0;
        this.index3 = 0;
        this.index4 = 0;
        this.prevposY = 0.0;
        this.prevposX = 0.0;
        this.prevposZ = 0.0;
        stepHeight = 0.6F;
        instep = false;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        instep = false;
        stepHeight = 0.6F;
        TimerUtil.reset();
        super.onDisable();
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

    public static EventOnJump onEventOnJump(EventOnJump e) {
        if (isstepping()) {
            e.cancel();
        }

        return e;
    }

    @EventTarget
    public void onStep(EventStep step) {
        String mode = stepMode.getCurrentMode();
        float delayValue = delay.getValue() * 1000.0F;
        float stepValue = heightStep.getValue();
        double height = mc.player.getBoundingBox().minY - mc.player.getY();
        boolean canStep = height >= 0.625;
        if (canStep) {
            time.reset();
        }

        if (this.resetTimer) {
            this.resetTimer = false;
            TimerUtil.reset();
        }

        if (mode.equalsIgnoreCase("Motion")) {
            if (mc.player.verticalCollision && !mc.options.jumpKey.isPressed() && time.hasReached(delayValue)) {
                stepHeight = stepValue;
            }

            if (canStep) {
                TimerUtil.setTimerspeed(height > 1.0 ? 0.12F : 0.4F);
                this.resetTimer = true;
                this.ncpStep(height);
            }
        } else if (mode.equalsIgnoreCase("Vanilla")) {
            stepHeight = heightStep.getValue();
        }
    }

    private void ncpStep(double height) {
        PacketHelper.Values pc = Client.instance.packet;
        double[] offset = new double[]{0.42, 0.333, 0.248, 0.083, -0.078};
        double posX = mc.player.getX();
        double posZ = mc.player.getZ();
        double y = mc.player.getY();
        if (height < 1.1) {
            double first = 0.42;
            double second = 0.75;
            PacketHelper.Values.sendPacket(new PositionAndOnGround(posX, y + first, posZ, false, mc.player.horizontalCollision));
            if (y + second < y + height) {
                PacketHelper.Values.sendPacket(new PositionAndOnGround(posX, y + second, posZ, true, mc.player.horizontalCollision));
            }
        } else if (height < 1.6) {
            for (double off : offset) {
                y += off;
                PacketHelper.Values.sendPacket(new PositionAndOnGround(posX, y, posZ, true, mc.player.horizontalCollision));
            }
        } else if (height < 2.1) {
            double[] heights = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869};

            for (double off : heights) {
                PacketHelper.Values.sendPacket(new PositionAndOnGround(posX, y + off, posZ, true, mc.player.horizontalCollision));
            }
        } else {
            double[] heights = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.907};

            for (double off : heights) {
                PacketHelper.Values.sendPacket(new PositionAndOnGround(posX, y + off, posZ, true, mc.player.horizontalCollision));
            }
        }
    }

    @EventTarget
    public void eom(EventOnMovePost e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (stepMode.getCurrentMode().equals("MatrixMotion")) {
            if (this.index2 == 1) {
                if (this.index1 == 1) {
                    MoveUtil.setmotY(0.334);
                }

                if (this.index1 == 2) {
                    MoveUtil.setmotY(0.246);
                }

                if (this.index1 == 3) {
                    MoveUtil.setmotY(0.0);
                    MoveUtil.limit2speed(0.08);
                    TimerUtil.setTimerspeed(1.0F);
                }

                if (this.index1 == 4) {
                    MoveUtil.ssmartstrafe(mc.player.isUsingItem() ? 0.1 : 0.198);
                }

                if (this.index1 == 5) {
                    instep = false;
                    this.index2 = 0;
                }

                this.index1++;
            }

            if (mc.player.verticalCollision && mc.player.isOnGround() && (this.index1 > 3 || this.index2 == 0) && MoveUtil.getdir() != -1.0F) {
                float startfloat = mc.player.getYaw();
                if (MoveUtil.getdir() != -1.0F) {
                    startfloat = MoveUtil.getdir();
                }

                double yawt = Math.toRadians((double)startfloat);
                double xt = -Math.sin(yawt);
                double zt = Math.cos(yawt);
                double mot = 0.4;
                if (mc.world
                        .getBlockState(new BlockPos(mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()))
                        .isAir()
                    && this.checki(mc.player.getX(), (double)mc.player.getBlockY(), mc.player.getZ())
                    && mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)(mc.player.getY() + 1.4),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()
                    && mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)(mc.player.getY() + 2.1),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()) {
                    this.index2 = 1;
                    this.index1 = 1;
                    MoveUtil.setmotY(0.42);
                    MoveUtil.limit2speed(0.2);
                    TimerUtil.setTimerspeed(timer.getValue());
                    instep = true;
                }
            }
        }
    }

    @EventTarget
    public void onPreMotion(EventPreMotion event) {
        String mode = stepMode.getCurrentMode();
        this.setSuffix(mode);
        if (mc.player.getVelocity().y > 0.0) {
            this.jump = true;
        } else if (mc.player.isOnGround() || this.groundstate == 2) {
            this.jump = false;
        }

        if (stepMode.getCurrentMode().equals("MatrixGround")) {
            if (this.reverseStep.isEnabled()
                && !mc.options.jumpKey.isPressed()
                && !mc.player.isOnGround()
                && mc.player.getVelocity().y < 0.0
                && mc.player.fallDistance < 1.0
                && !this.jump) {
                MoveUtil.setmotY(-0.999);
            }

            float startfloat = mc.player.getYaw();
            if (MoveUtil.getdir() != -1.0F) {
                startfloat = MoveUtil.getdir();
            }

            double yawt = Math.toRadians((double)startfloat);
            double xt = -Math.sin(yawt);
            double zt = Math.cos(yawt);
            if (MoveUtil.getdir() == -1.0F) {
                xt = 0.0;
                zt = 0.0;
            }

            double mot = 0.4;
            if (mc.player.verticalCollision && mc.player.isOnGround() && (double)CombatUtil.fallDistance >= -0.01 && MoveUtil.getdir() != -1.0F) {
                if (mc.world
                        .getBlockState(new BlockPos(mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()))
                        .isAir()
                    && this.checki(mc.player.getX(), (double)mc.player.getBlockY(), mc.player.getZ())
                    && mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)(mc.player.getY() + 1.4),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()
                    && mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)(mc.player.getY() + 2.1),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()) {
                    this.index2 = 0;
                    this.index1 = 1;
                    this.prevposY = mc.player.getY() + 1.0;
                    this.prevposX = mc.player.getX() + xt * mot;
                    this.prevposZ = mc.player.getZ() + zt * mot;
                    if (!mc.options.jumpKey.isPressed()) {
                        mc.player.jump();
                    }

                    if (!mc.player.isSprinting()) {
                        mc.player.setSprinting(true);
                    }

                    this.index4 = 0;
                } else if (mc.world
                        .getBlockState(new BlockPos(mc.player.getBlockX(), (int)Math.floor(mc.player.getY()), mc.player.getBlockZ()))
                        .isAir()
                    && !mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)Math.floor(mc.player.getY() + 1.4),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()
                    && mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)Math.floor(mc.player.getY() + 2.1),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()
                    && mc.world
                        .getBlockState(
                            new BlockPos(
                                (int)Math.floor(mc.player.getX() + xt * mot),
                                (int)Math.floor(mc.player.getY() + 3.1),
                                (int)Math.floor(mc.player.getZ() + zt * mot)
                            )
                        )
                        .isAir()) {
                    this.index2 = 1;
                    this.index1 = 1;
                    this.prevposY = mc.player.getY() + 2.0;
                    this.prevposX = mc.player.getX() + xt * mot;
                    this.prevposZ = mc.player.getZ() + zt * mot;
                    if (!mc.options.jumpKey.isPressed()) {
                        mc.player.jump();
                    }

                    if (!mc.player.isSprinting()) {
                        mc.player.setSprinting(true);
                    }

                    this.index4 = 0;
                }
            } else if (this.index1 > 0) {
                instep = true;
                if (this.index2 == 0) {
                    if (!mc.player.isOnGround() && this.index1 == 1 && ACUtil.ismatrixonground()) {
                        event.setOnGround(true);
                        MoveUtil.setmotY(0.42);
                        this.groundstate = 2;
                    }

                    this.index1++;
                } else if (this.index2 == 1) {
                    if (this.index1 == 2 && ACUtil.ismatrixonground()) {
                        event.setOnGround(true);
                        MoveUtil.setmotY(0.42);
                        this.groundstate = 2;
                    }

                    this.index1++;
                }
            }

            if ((mc.player.getY() >= this.prevposY || this.index1 >= 15 || mc.player.verticalCollision && this.index1 > 1) && this.index4 == 0) {
                this.index1 = 0;
                instep = false;
                TimerUtil.reset();
                MoveUtil.minssmartstrafe(0.15);
                this.index4 = 1;
            }
        }
    }

    boolean checki(double x, double y, double z) {
        float startfloat = mc.player.getYaw();
        if (MoveUtil.getdir() != -1.0F) {
            startfloat = MoveUtil.getdir();
        }

        double yawt = Math.toRadians((double)startfloat);
        double xt = -Math.sin(yawt);
        double zt = Math.cos(yawt);
        double mot = 0.4;
        BlockPos bp = new BlockPos((int)Math.floor(x + xt * mot), (int)Math.floor(y), (int)Math.floor(z + zt * mot));
        BlockState bs = mc.world.getBlockState(bp);
        Block bl = bs.getBlock();
        return !bs.isAir() && bs.isFullCube(MinecraftClient.getInstance().world, new BlockPos(bp));
    }

    public static boolean isstepping() {
        return instep;
    }
}
