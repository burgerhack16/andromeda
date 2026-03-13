package base.client.feature.impl.combat;

import base.client.Client;
import base.client.event.EventTarget;
import base.client.event.events.impl.game.EventLook;
import base.client.event.events.impl.game.EventRunGameLoop;
import base.client.event.events.impl.game.EventTick;
import base.client.event.events.impl.input.EventMoveInput;
import base.client.event.events.impl.motion.EventOnJump;
import base.client.event.events.impl.motion.EventOnMove;
import base.client.event.events.impl.motion.EventPreMotion;
import base.client.event.events.impl.packet.EventReceivePacketPre;
import base.client.event.events.impl.packet.EventSendPacketCancel;
import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.client.CombatTargets;
import base.client.feature.impl.movement.MoveFix;
import base.client.feature.impl.movement.TargetStrafe;
import base.client.feature.settings.Setting;
import base.client.feature.settings.impl.BooleanSetting;
import base.client.feature.settings.impl.ModeSetting;
import base.client.feature.settings.impl.NumberSetting;
import base.client.helpers.impl.math.DeltaRotation;
import base.client.helpers.impl.math.MathematicHelper;
import base.client.helpers.impl.packet.PacketHelper;
import base.client.helpers.impl.rotation.Rotation;
import base.client.helpers.utils.ACUtil;
import base.client.helpers.utils.CombatUtil;
import base.client.helpers.utils.EntityUtil;
import base.client.helpers.utils.MoveUtil;
import base.client.helpers.utils.RotationUtils;
import base.client.helpers.utils.TimerHelper;
import base.client.helpers.utils.TimerUtil;
import base.client.helpers.utils.TraceUtil;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;

public class KillAuraNew extends Module {
    public TimerHelper lastattacktimer = new TimerHelper();
    public TimerHelper rottimer = new TimerHelper();
    public static Entity lasttarget = null;
    float nextcps = 0.0F;
    boolean lastyawfocus = false;
    boolean lastaccepted = false;
    float lastyawdiff = 0.0F;
    float lastpitchdiff = 0.0F;
    int ticksfromlasttargetupdate = 0;
    int attackattempts = 0;
    int index2 = 0;
    int startcircles = 0;
    boolean nextC04 = false;
    boolean cpsup = false;
    int completeclicks = 0;
    boolean isautoblocking = false;
    boolean wasblocking = false;
    int blockingticks = 0;
    List<Float> cpsarray = new LinkedList<>();
    List<Rotation> Rotations = new LinkedList<>();
    public static NumberSetting range = new NumberSetting("AttackRange", 3.0F, 2.0F, 6.0F, 0.001F, () -> true);
    BooleanSetting PerfectHit = new BooleanSetting(
        "PerfectHit",
        "\u0411\u044c\u0451\u0442 \u0432 \u0437\u043e\u043d\u0435 AttackRange, \u0438\u0433\u043d\u043e\u0440\u0438\u0440\u0443\u044f ClickRange",
        false,
        () -> true
    );
    NumberSetting Clickrange = new NumberSetting("ClickRange", 1.0F, 0.0F, 4.0F, 0.001F, () -> !this.PerfectHit.isEnabled());
    NumberSetting Prerange = new NumberSetting("PreRange", 2.0F, 0.0F, 4.0F, 0.001F, () -> true);
    ModeSetting swingMode = new ModeSetting("Swing Mode", "Default", () -> true, "Default", "None", "Packet");
    ModeSetting AInteractionHand = new ModeSetting("InteractionHand", "Right", () -> this.swingMode.getCurrentMode() != "None", "Right", "Left");
    ModeSetting Mode = new ModeSetting("Mode", "Switch", () -> true, "Switch", "Fickle", "None");
    NumberSetting TicksToChangeTarget = new NumberSetting("Ticks To Change Target", 3.0F, 0.0F, 10.0F, 1.0F, () -> !this.Mode.getCurrentMode().equals("Multi"));
    ModeSetting Raycast = new ModeSetting("Raycast", "Old", () -> true, "Old", "New", "Minecraft", "None");
    BooleanSetting mfix = new BooleanSetting(
        "MoveFix",
        "\u0422\u0430\u043a\u0436\u0435 \u0442\u0440\u0435\u0431\u0443\u0435\u0442\u0441\u044f \u0432\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u043c\u043e\u0434\u0443\u043b\u044c MoveFix",
        true,
        () -> true
    );
    ModeSetting autoblock = new ModeSetting("AutoBlock", "None", () -> true, "Shield", "Sword", "RightClick", "None");
    NumberSetting abrange = new NumberSetting(
        "AutoBlock Range",
        "\u041d\u0435 \u0443\u0447\u0438\u0442\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0430\u0442\u0430\u043a\u0438",
        5.0F,
        2.0F,
        8.0F,
        0.001F,
        () -> !this.autoblock.getCurrentMode().equals("None")
    );
    ModeSetting abmode = new ModeSetting("AutoBlock Mode", "ReBlock", () -> this.autoblock.getCurrentMode().equals("Sword"), "ReBlock", "Vanilla");
    ModeSetting asmode = new ModeSetting(
        "AutoShield Mode", "ReBlock", () -> this.autoblock.getCurrentMode().equals("Shield"), "ReBlock", "Vanilla", "MLUnbreak1"
    );
    ModeSetting ClickType = new ModeSetting("ClickType", "OnCooldown", () -> true, "OnCooldown", "Clicking", "Auto");
    ModeSetting CPSMode = new ModeSetting(
        "CPS Mode",
        "Random",
        () -> this.ClickType.getCurrentMode().equals("Clicking") || this.ClickType.getCurrentMode().equals("Auto"),
        "Random",
        "Smooth",
        "UpDown"
    );
    NumberSetting MaxClicksPerTick = new NumberSetting(
        "Max Clicks Per Tick",
        2.0F,
        1.0F,
        20.0F,
        1.0F,
        () -> this.ClickType.getCurrentMode().equals("Clicking") || this.ClickType.getCurrentMode().equals("Auto")
    );
    NumberSetting CpsMin = new NumberSetting(
        "Min Cps", 12.0F, 1.0F, 40.0F, 1.0F, () -> this.ClickType.getCurrentMode().equals("Clicking") || this.ClickType.getCurrentMode().equals("Auto")
    );
    NumberSetting CpsMax = new NumberSetting(
        "Max Cps", 15.0F, 1.0F, 40.0F, 1.0F, () -> this.ClickType.getCurrentMode().equals("Clicking") || this.ClickType.getCurrentMode().equals("Auto")
    );
    BooleanSetting DoubleClicking = new BooleanSetting(
        "DoubleClicking", false, () -> this.ClickType.getCurrentMode().equals("Clicking") || this.ClickType.getCurrentMode().equals("Auto")
    );
    NumberSetting DoubleClickChance = new NumberSetting(
        "DoubleClick Chance",
        60.0F,
        0.0F,
        100.0F,
        1.0F,
        () -> (this.ClickType.getCurrentMode().equals("Clicking") || this.ClickType.getCurrentMode().equals("Auto"))
                && this.DoubleClicking.isVisible()
                && this.DoubleClicking.isEnabled()
    );
    BooleanSetting ResetHurtTime = new BooleanSetting("ResetHurtTime", false, () -> true);
    NumberSetting NewHurtTime = new NumberSetting("New HurtTime", 10.0F, 0.0F, 10.0F, 1.0F, () -> this.ResetHurtTime.isEnabled());
    NumberSetting MaxHurtTime = new NumberSetting("Max HurtTime", 10.0F, 0.0F, 10.0F, 1.0F, () -> true);
    NumberSetting HitChance = new NumberSetting("Hit Chance", 100.0F, 0.0F, 100.0F, 1.0F, () -> true);
    ModeSetting Sort = new ModeSetting("Sort", "Distance", () -> true, "Distance", "Health", "Angle", "HurtTime", "None");
    ModeSetting RotMode = new ModeSetting(
        "Rotation Mode", "Polar", () -> true, "Polar", "Matrix1", "NewMatrix", "GrimPacket", "GrimSnap", "Grim", "Intave", "Intave2", "NoRot"
    );
    NumberSetting FOV = new NumberSetting("FOV", 180.0F, 1.0F, 180.0F, 0.1F, () -> true);
    ModeSetting LockMode = new ModeSetting("Lock Mode", "None", () -> !this.Mode.getCurrentMode().equals("Multi"), "None", "Post", "Always", "Silent");
    ModeSetting GroundCondition = new ModeSetting("Ground Condition", "Always", () -> true, "Only Ground", "Only Air", "Smart", "Always");
    BooleanSetting GCDFix = new BooleanSetting("GCD Fix", true, () -> this.RotMode.isVisible() && this.RotMode.getCurrentMode().equals("Custom"));
    BooleanSetting RotLimitFix = new BooleanSetting("RotLimit Fix", true, () -> this.RotMode.isVisible() && this.RotMode.getCurrentMode().equals("Custom"));
    BooleanSetting OnlyCrit = new BooleanSetting("Only Crit", false, () -> true);
    ModeSetting AutoOnlyCrit = new ModeSetting(
        "Auto Only Crit",
        "\u041e\u043d\u043b\u0438\u041a\u0440\u0438\u0442 \u0432\u043a\u043b/\u0432\u044b\u043a\u043b \u0432 \u0437\u0430\u0432\u0438\u0441\u0438\u043c\u043e\u0441\u0442\u0438 \u043e\u0442 \u0441\u0438\u0441\u0442\u0435\u043c\u044b \u043a\u043b\u0438\u043a\u043e\u0432",
        "Always",
        () -> this.OnlyCrit.isEnabled(),
        "Always",
        "Only 1.9+",
        "Only 1.8-"
    );
    ModeSetting OnlyCritSR = new ModeSetting(
        "OnlyCrit Sprint Reset",
        "\u0415\u0441\u043b\u0438 \u043d\u0435 None, \u0442\u043e \u043f\u043e\u043f\u044b\u0442\u0430\u0435\u0442\u0441\u044f \u0432\u044b\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u0441\u043f\u0440\u0438\u043d\u0442 \u0447\u0442\u043e\u0431\u044b \u0434\u0430\u0442\u044c \u043a\u0440\u0438\u0442",
        "None",
        () -> this.OnlyCrit.isEnabled(),
        "None",
        "SimplePacket",
        "Legit"
    );
    BooleanSetting walls = new BooleanSetting(
        "Walls",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0441\u043a\u0432\u043e\u0437\u044c \u0441\u0442\u0435\u043d\u044b",
        true,
        () -> true
    );
    ModeSetting usingItemCheck = new ModeSetting(
        "Using Item",
        "\u041d\u0435 \u0431\u044c\u0435\u0442 \u0435\u0441\u043b\u0438 \u0432\u044b \u0438\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442\u0435 \u043c\u0435\u0447, \u0435\u0434\u0443 \u0438 \u0442.\u0434",
        "Always",
        () -> true,
        "Only Consumable",
        "Always",
        "None"
    );
    BooleanSetting openInventoryCheck = new BooleanSetting(
        "Opened Inventory",
        "\u041d\u0435 \u043a\u0440\u0443\u0442\u0438\u0442\u044c\u0441\u044f \u043a\u043e\u0433\u0434\u0430 \u043e\u0442\u043a\u0440\u044b\u0442 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c",
        true,
        () -> true
    );
    BooleanSetting weaponOnly = new BooleanSetting(
        "Weapon Only",
        "\u041f\u043e\u0437\u0432\u043e\u043b\u044f\u0435\u0442 \u0431\u0438\u0442\u044c \u0442\u043e\u043b\u044c\u043a\u043e \u0441 \u043e\u0440\u0443\u0436\u0438\u0435\u043c \u0432 \u0440\u0443\u043a\u0430\u0445",
        false,
        () -> true
    );
    BooleanSetting autoDisable = new BooleanSetting(
        "Auto Disable",
        "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0432\u044b\u043a\u043b\u044e\u0447\u0430\u0435\u0442 \u043a\u0438\u043b\u043b\u0430\u0443\u0440\u0430 \u043f\u0440\u0438 \u0441\u043c\u0435\u0440\u0442\u0438 \u0438 \u0442.\u0434",
        true,
        () -> true
    );
    BooleanSetting ShowSwingNoHit = new BooleanSetting(
        "ShowSwingNoHit",
        "\u041f\u043e\u043a\u0430\u0436\u0435\u0442 \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u044e \u0432\u0437\u043c\u0430\u0445\u0430, \u0434\u0430\u0436\u0435 \u0435\u0441\u043b\u0438 \u0443\u0434\u0430\u0440\u0430 \u043d\u0435 \u0431\u044b\u043b\u043e",
        true,
        () -> !this.PerfectHit.isEnabled()
    );

    public KillAuraNew() {
        super(
            "Aura",
            "\u0410\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0431\u044c\u0435\u0442 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0435\u0439 \u0432\u043e\u043a\u0440\u0443\u0433 \u0442\u0435\u0431\u044f",
            Type.Combat
        );
        this.addSettings(
            new Setting[]{
                range,
                this.PerfectHit,
                this.Clickrange,
                this.Prerange,
                this.Mode,
                this.TicksToChangeTarget,
                this.Sort,
                this.FOV,
                this.LockMode,
                this.Raycast,
                this.mfix,
                this.autoblock,
                this.abrange,
                this.abmode,
                this.asmode,
                this.swingMode,
                this.AInteractionHand,
                this.RotMode,
                this.GCDFix,
                this.RotLimitFix,
                this.OnlyCrit,
                this.AutoOnlyCrit,
                this.OnlyCritSR,
                this.ClickType,
                this.CPSMode,
                this.MaxClicksPerTick,
                this.CpsMin,
                this.CpsMax,
                this.DoubleClicking,
                this.DoubleClickChance,
                this.ResetHurtTime,
                this.NewHurtTime,
                this.MaxHurtTime,
                this.HitChance,
                this.GroundCondition,
                this.ShowSwingNoHit,
                this.walls,
                this.openInventoryCheck,
                this.weaponOnly,
                this.usingItemCheck,
                this.autoDisable
            }
        );
    }

    @Override
    public void onEnable() {
        this.nextC04 = false;
        lasttarget = null;
        this.lastyawfocus = false;
        this.lastaccepted = false;
        this.ticksfromlasttargetupdate = 0;
        this.lastyawdiff = 0.0F;
        this.cpsup = false;
        this.lastpitchdiff = 0.0F;
        this.lastattacktimer.reset();
        this.index2 = 0;
        this.completeclicks = 0;
        this.isautoblocking = false;
        this.wasblocking = false;
        this.blockingticks = 0;
        if (mc.player != null) {
            RotationUtils.lastyaw = mc.player.getYaw();
            RotationUtils.lastpitch = mc.player.getPitch();
            this.startcircles = (int)(mc.player.getYaw() / 360.0F);
        }

        this.Rotations.clear();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        lasttarget = null;
        if (mc.player != null) {
            if (this.mfix.isEnabled()) {
                MoveFix.needspoofyaw = false;
            }

            if (this.lastaccepted && !this.LockMode.getCurrentMode().equals("None")) {
                mc.player.setYaw(RotationUtils.lastyaw);
                mc.player.setPitch(RotationUtils.lastpitch);
                this.lastaccepted = false;
            }
        }

        RotationUtils.lockedrots = false;
        if (this.wasblocking) {
            mc.options.useKey.setPressed(false);
        }

        TargetStrafe.updatets(lasttarget);
        super.onDisable();
    }

    @EventTarget
    public void onReceivePacketPre(EventReceivePacketPre e) {
        PacketHelper.Values pc = Client.instance.packet;
        if (e.getPacket() instanceof EntityStatusS2CPacket) {
            EntityStatusS2CPacket var3 = (EntityStatusS2CPacket)e.getPacket();
        }
    }

    @EventTarget
    public void onTick(EventTick e) {
        boolean invcheck = !this.openInventoryCheck.isEnabled() || mc.currentScreen == null || !(mc.currentScreen instanceof GenericContainerScreen);
        PacketHelper.Values pc = Client.instance.packet;
        List<Entity> targets = this.getTargets();
        if (!targets.isEmpty()) {
            Entity prevlasttarget = lasttarget;
            if (lasttarget == null || !lasttarget.isAlive() || !targets.contains(lasttarget)) {
                lasttarget = null;
                this.nextcps = this.CpsMin.getValue();
            }

            Entity target = null;
            target = targets.get(0);
            boolean wasnull = lasttarget == null;
            if (wasnull) {
                this.attackattempts = 0;
                lasttarget = target;
            }

            if (this.Mode.getCurrentMode().equals("None")) {
                lasttarget = target;
            } else if (this.Mode.getCurrentMode().equals("Fickle") && !wasnull && (this.attackattempts >= 1 || !this.canAttack((LivingEntity)lasttarget))
                || EntityUtil.getMinDistanceToEntity(lasttarget, mc.player) > (double)range.getValue()) {
                for (int qqi = 0; qqi < targets.size(); qqi++) {
                    if (lasttarget.getId() != targets.get(qqi).getId()) {
                        this.attackattempts = 0;
                        lasttarget = targets.get(qqi);
                        break;
                    }
                }
            }

            if (prevlasttarget != lasttarget) {
                this.attackattempts = 0;
                this.ticksfromlasttargetupdate = (int)this.TicksToChangeTarget.getValue();
            }

            target = lasttarget;
        } else {
            lasttarget = null;
        }

        int currcps = 0;
        if (this.isClicking(mc.player.getMainHandStack())) {
            currcps = (int)Math.min((float)this.completeclicks, this.MaxClicksPerTick.getValue());
            this.completeclicks -= currcps;
        } else {
            currcps = CombatUtil.passcooldown() ? 1 : 0;
            this.completeclicks = currcps;
        }

        RotationUtils.lockedrots = lasttarget != null
            && !this.RotMode.getCurrentMode().equals("NoRot")
            && !this.RotMode.getCurrentMode().toLowerCase().contains("packet");
        float newyaw = mc.player.getYaw();
        float newpitch = mc.player.getPitch();
        if (lasttarget != null && invcheck) {
            float yaw1 = this.getPerfectRot(lasttarget)[0];
            float pitch1 = this.getPerfectRot(lasttarget)[1];
            double diffyaw = (double)RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1);
            double diffpitch = (double)RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1);
            float yaw2 = yaw1;
            float pitch2 = pitch1;
            newyaw = yaw1;
            newpitch = pitch1;
            double keyCodec = 0.0;
            double elementCodec = 0.0;
            String var20 = this.RotMode.getCurrentMode();
            switch (var20) {
                case "Polar":
                    if (RotationUtils.pitchdiff(mc.player.getPitch(), RotationUtils.lastpitch) > 0.0F) {
                    }

                    yaw1 = this.getFtRot(lasttarget)[0];
                    pitch1 = this.getFtRot(lasttarget)[1];
                    float pitch4 = this.getPerfectRot(lasttarget)[1];
                    yaw1 = (float)((double)(this.getPerfectRot(lasttarget)[0] - 1.0F) + Math.random() * 2.0);
                    double diffpitchft4 = (double)RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1);
                    double inetiakoefy = 0.0;
                    double inetiakoefp = 0.1;
                    double diffyawft = (double)RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1);
                    double diffpitchft = (double)RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1);
                    double baseval = TraceUtil.KillauraTraceFind(7.0, RotationUtils.lastyaw, RotationUtils.lastpitch, lasttarget, 0.0, 10) ? 0.0 : 0.0;
                    double speedyaw = Math.pow(diffyawft, 1.0 + Math.random() * 0.1);
                    double diffy = Math.min(Math.random() * 5.0 + 55.0, speedyaw);
                    double diffp = 7.0 + Math.random() * 2.0;
                    if (MoveUtil.getspeed2() > 0.281) {
                        diffy /= 6.0;
                        diffp /= 6.0;
                    }

                    if (diffpitchft4 > 5.0) {
                    }

                    float noise = ((float)Math.sin(diffp) * 0.5F + 0.5F) * 2.0F - 1.0F;
                    double minkoefy = 0.0;
                    double minkoefyl = 0.0;
                    double minkoefp = 0.0;
                    double minkoefpl = 0.0;
                    if (diffy < minkoefy) {
                        diffy = 0.0;
                    }

                    if (diffp < minkoefp) {
                        diffp = 0.0;
                    }

                    this.lastyawdiff = (float)((double)this.lastyawdiff * inetiakoefy);
                    this.lastpitchdiff = (float)((double)this.lastpitchdiff * inetiakoefp);
                    yaw2 = yaw1 + (float)keyCodec;
                    pitch2 = pitch1 + (float)elementCodec;
                    pitch2 = pitch1 + (float)elementCodec;
                    yaw2 = RotationUtils.addyaw(RotationUtils.lastyaw, yaw1, (float)(diffy + keyCodec), false, true) + (float)keyCodec;
                    pitch2 = RotationUtils.addpitch(RotationUtils.lastpitch, pitch2, (float)diffp, false) + (float)elementCodec;
                    if ((double)this.lastyawdiff < minkoefyl) {
                        this.lastyawdiff = 0.0F;
                    }

                    if ((double)this.lastpitchdiff < minkoefpl) {
                        this.lastpitchdiff = 0.0F;
                    }

                    yaw2 += this.lastyawdiff;
                    pitch2 += this.lastpitchdiff;
                    if (this.lastpitchdiff == 0.0F && diffp == 0.0) {
                        noise = 0.0F;
                    }

                    if (this.GCDFix.isEnabled()) {
                        newyaw = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[0];
                        newpitch = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[1];
                    }

                    this.lastyawdiff = RotationUtils.yawdiff(RotationUtils.lastyaw, newyaw);
                    if ((double)Math.abs(RotationUtils.yawdiff(RotationUtils.addyaw(RotationUtils.lastyaw, this.lastyawdiff), newyaw)) > 0.001) {
                        this.lastyawdiff *= -1.0F;
                    }

                    this.lastpitchdiff = RotationUtils.pitchdiff(RotationUtils.lastpitch, newpitch);
                    if ((double)Math.abs(RotationUtils.pitchdiff(RotationUtils.lastpitch + this.lastpitchdiff, newpitch)) > 0.001) {
                        this.lastpitchdiff *= -1.0F;
                    }

                    if (RotationUtils.pitchdiff(newpitch, RotationUtils.lastpitch) > 0.0F) {
                    }

                    int h = 0;
                    boolean findfrt = false;
                    this.Rotations.add(new Rotation(newyaw, newpitch));
                    if (h > 2) {
                        for (int i = this.Rotations.size() - 1; i >= 0; i--) {
                            if (--h == 0) {
                                RotationUtils.lastpitch = this.Rotations.get(i).getY();
                                findfrt = true;
                                break;
                            }
                        }
                    }

                    if (!findfrt) {
                    }

                    RotationUtils.lastyaw = newyaw;
                    RotationUtils.lastpitch = newpitch;
                    break;
                case "Intave":
                    Box ioriginBB = lasttarget.getBoundingBox();
                    Box ibox = new Box(
                        ioriginBB.minX + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB.minY + (double)lasttarget.getHeight() * 0.6,
                        ioriginBB.minZ + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB.minX + (double)lasttarget.getWidth() * 0.6,
                        ioriginBB.minY + (double)lasttarget.getHeight() * 0.8,
                        ioriginBB.minZ + (double)lasttarget.getWidth() * 0.6
                    );
                    Rotation iLastRot = new Rotation(RotationUtils.lastyaw, RotationUtils.lastpitch);
                    Vec3d ineedPoint = RotationUtils.getNearestVec(ibox, iLastRot);
                    float ddy = 1.0F;
                    float ddp = 1.0F;
                    if (mc.player.hurtTime > 7 || mc.player.isOnGround() && MoveUtil.getspeed2() > 0.25) {
                        ddy /= 3.0F;
                        ddp /= 3.0F;
                    }

                    DeltaRotation idelta = new DeltaRotation(iLastRot, RotationUtils.getRotation(ineedPoint))
                        .multi(0.7F - (float)(Math.random() * 0.1), 0.1F + (float)(Math.random() * 0.1))
                        .multi(ddy, ddp)
                        .limit((float)(41.0 - Math.random() * 0.5), (float)(21.0 - Math.random() * 0.5))
                        .fix();
                    if (Math.hypot((double)idelta.getX(), (double)idelta.getY()) == 0.0) {
                        this.rottimer.reset();
                    }

                    if (!this.rottimer.hasTimeElapsed(110L, false)) {
                        idelta.setX(0.0F);
                        idelta.setY(0.0F);
                    }

                    iLastRot = iLastRot.plusRotation(idelta, true);
                    RotationUtils.lastyaw = iLastRot.getX();
                    RotationUtils.lastpitch = iLastRot.getY();
                    break;
                case "GrimSnap":
                    if (currcps == 0
                        || !invcheck
                        || !this.needhit((LivingEntity)lasttarget)
                        || EntityUtil.getMinDistanceToEntity(lasttarget, mc.player) > (double)(range.getValue() + this.Prerange.getValue())) {
                        yaw1 = mc.player.getYaw();
                        pitch1 = mc.player.getPitch();
                        yaw2 = mc.player.getYaw();
                        pitch2 = mc.player.getPitch();
                    }

                    float diffygs = RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1);
                    float diffpgs = RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1);
                    yaw2 = RotationUtils.addyaw(RotationUtils.lastyaw, yaw2, diffygs, true, true);
                    pitch2 = RotationUtils.addpitch(RotationUtils.lastpitch, pitch2, diffpgs, true);
                    if (this.GCDFix.isEnabled()) {
                        newyaw = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[0];
                        newpitch = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[1];
                    }

                    newpitch = Math.clamp(newpitch, -90.0F, 90.0F);
                    RotationUtils.lastyaw = newyaw;
                    RotationUtils.lastpitch = newpitch;
                    break;
                case "Grim":
                    float diffyg = RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1);
                    float diffpg = RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1);
                    yaw2 = RotationUtils.addyaw(RotationUtils.lastyaw, yaw1, diffyg, true, true);
                    pitch2 = RotationUtils.addpitch(RotationUtils.lastpitch, pitch1, diffpg, true);
                    if (this.GCDFix.isEnabled()) {
                        newyaw = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[0];
                        newpitch = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[1];
                    }

                    newpitch = Math.clamp(newpitch, -90.0F, 90.0F);
                    RotationUtils.lastyaw = newyaw;
                    RotationUtils.lastpitch = newpitch;
                    break;
                case "GrimPacket":
                    float diffygp = RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1);
                    float diffpgp = RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1);
                    yaw2 = RotationUtils.addyaw(RotationUtils.lastyaw, yaw1, diffygp, true, true);
                    pitch2 = RotationUtils.addpitch(RotationUtils.lastpitch, pitch1, diffpgp, true);
                    if (this.GCDFix.isEnabled()) {
                        newyaw = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[0];
                        newpitch = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw2, pitch2)[1];
                    }

                    newpitch = Math.clamp(newpitch, -90.0F, 90.0F);
                    RotationUtils.lastyaw = mc.player.getYaw();
                    RotationUtils.lastpitch = mc.player.getPitch();
                    break;
                case "NewMatrix":
                    double diffym = (double)RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1) * 0.9;
                    double diffpm = (double)RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1) * 0.75;
                    diffym = Math.min(diffym, 90.0 * (1.0 / Math.sqrt((double)TimerUtil.getTimerspeed())));
                    diffpm = Math.min(diffpm, 18.0 * (1.0 / Math.sqrt((double)TimerUtil.getTimerspeed())));
                    yaw2 = RotationUtils.addyaw(RotationUtils.lastyaw, yaw1, (float)diffym, true, false);
                    pitch2 = RotationUtils.addpitch(RotationUtils.lastpitch, pitch1, (float)diffpm, true);
                    Box ioriginBB3 = lasttarget.getBoundingBox();
                    Box ibox3 = new Box(
                        ioriginBB3.minX + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB3.minY + (double)lasttarget.getHeight() * 0.7,
                        ioriginBB3.minZ + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB3.minX + (double)lasttarget.getWidth() * 0.6,
                        ioriginBB3.minY + (double)lasttarget.getHeight() * 0.9,
                        ioriginBB3.minZ + (double)lasttarget.getWidth() * 0.6
                    );
                    Rotation iLastRot3 = new Rotation(RotationUtils.lastyaw, (float)((double)RotationUtils.lastpitch + Math.random()));
                    Vec3d ineedPoint3 = RotationUtils.getNearestVec(ibox3, iLastRot3);
                    DeltaRotation idelta3 = new DeltaRotation(iLastRot3, RotationUtils.getRotation(ineedPoint3))
                        .multi(0.75F - (float)(Math.random() * 0.5), 0.5F - (float)(Math.random() * 0.5))
                        .limit(
                            (float)((double)(80.0F * (1.0F / TimerUtil.getTimerspeed())) - Math.random() * 0.5),
                            (float)((double)(15.0F * (1.0F / TimerUtil.getTimerspeed())) - Math.random() * 0.5)
                        )
                        .fix();
                    if (Math.hypot((double)idelta3.getX(), (double)idelta3.getY()) == 0.0) {
                        this.rottimer.reset();
                    }

                    iLastRot3 = iLastRot3.plusRotation(idelta3, true);
                    float[] rots = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw1, iLastRot3.getY());
                    if (this.GCDFix.isEnabled()) {
                        newyaw = rots[0];
                        newpitch = rots[1];
                    }

                    RotationUtils.lastyaw = newyaw;
                    RotationUtils.lastpitch = newpitch;
                    break;
                case "Intave2":
                    double diffym2 = (double)RotationUtils.yawdiff(RotationUtils.lastyaw, yaw1) * 0.9;
                    double diffpm2 = (double)RotationUtils.pitchdiff(RotationUtils.lastpitch, pitch1) * 0.75;
                    diffym2 = Math.min(diffym2, 90.0 * (1.0 / Math.sqrt((double)TimerUtil.getTimerspeed())));
                    diffpm2 = Math.min(diffpm2, 18.0 * (1.0 / Math.sqrt((double)TimerUtil.getTimerspeed())));
                    yaw2 = RotationUtils.addyaw(RotationUtils.lastyaw, yaw1, (float)diffym2, true, false);
                    pitch2 = RotationUtils.addpitch(RotationUtils.lastpitch, pitch1, (float)diffpm2, true);
                    if (this.GCDFix.isEnabled()) {
                        newyaw = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw1, pitch1)[0];
                        newpitch = ACUtil.GCDFix(RotationUtils.lastyaw, RotationUtils.lastpitch, yaw1, pitch1)[1];
                    }

                    RotationUtils.lastyaw = newyaw;
                    Box ioriginBB4 = lasttarget.getBoundingBox();
                    Box ibox4 = new Box(
                        ioriginBB4.minX + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB4.minY + (double)lasttarget.getHeight() * 0.7,
                        ioriginBB4.minZ + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB4.minX + (double)lasttarget.getWidth() * 0.6,
                        ioriginBB4.minY + (double)lasttarget.getHeight() * 0.9,
                        ioriginBB4.minZ + (double)lasttarget.getWidth() * 0.6
                    );
                    Rotation iLastRot4 = new Rotation(RotationUtils.lastyaw, RotationUtils.lastpitch);
                    Vec3d ineedPoint4 = RotationUtils.getNearestVec(ibox4, iLastRot4);
                    DeltaRotation idelta4 = new DeltaRotation(iLastRot4, RotationUtils.getRotation(ineedPoint4))
                        .multi(0.75F - (float)(Math.random() * 0.5), 0.5F - (float)(Math.random() * 0.5))
                        .limit(
                            (float)((double)(60.0F * (1.0F / TimerUtil.getTimerspeed())) - Math.random() * 0.5),
                            (float)((double)(22.0F * (1.0F / TimerUtil.getTimerspeed())) - Math.random() * 0.5)
                        )
                        .fix();
                    if (Math.hypot((double)idelta4.getX(), (double)idelta4.getY()) == 0.0) {
                        this.rottimer.reset();
                    }

                    if (!this.rottimer.hasTimeElapsed(55L, false)) {
                        idelta4.setX(0.0F);
                        idelta4.setY(0.0F);
                    }

                    iLastRot4 = iLastRot4.plusRotation(idelta4, true);
                    RotationUtils.lastpitch = iLastRot4.getY();
                    break;
                case "Matrix1":
                    Box ioriginBB2 = lasttarget.getBoundingBox();
                    Box ibox2 = new Box(
                        ioriginBB2.minX + (double)lasttarget.getWidth() * 0.45,
                        ioriginBB2.minY + (double)lasttarget.getHeight() * 0.7,
                        ioriginBB2.minZ + (double)lasttarget.getWidth() * 0.4,
                        ioriginBB2.minX + (double)lasttarget.getWidth() * 0.55,
                        ioriginBB2.minY + (double)lasttarget.getHeight() * 0.9,
                        ioriginBB2.minZ + (double)lasttarget.getWidth() * 0.55
                    );
                    Rotation iLastRot2 = new Rotation(RotationUtils.lastyaw, RotationUtils.lastpitch);
                    Vec3d ineedPoint2 = RotationUtils.getNearestVec(ibox2, iLastRot2);
                    DeltaRotation idelta2 = new DeltaRotation(iLastRot2, RotationUtils.getRotation(ineedPoint2))
                        .multi(0.75F - (float)(Math.random() * 0.5), 0.5F - (float)(Math.random() * 0.5))
                        .limit(
                            (float)(80.0 * (1.0 / Math.sqrt((double)TimerUtil.getTimerspeed())) - Math.random() * 0.5),
                            (float)(21.0 * (1.0 / Math.sqrt((double)TimerUtil.getTimerspeed())) - Math.random() * 0.5)
                        )
                        .fix();
                    if (Math.hypot((double)idelta2.getX(), (double)idelta2.getY()) == 0.0) {
                        this.rottimer.reset();
                    }

                    if (!this.rottimer.hasTimeElapsed(55L, false)) {
                    }

                    iLastRot2 = iLastRot2.plusRotation(idelta2, false);
                    RotationUtils.lastyaw = iLastRot2.getX();
                    RotationUtils.lastpitch = iLastRot2.getY();
            }

            if (mc.player.getYaw() != RotationUtils.lastyaw || mc.player.getPitch() != RotationUtils.lastpitch) {
                this.lastaccepted = true;
            }

            if (this.lastaccepted && (this.LockMode.getCurrentMode().equals("Always") || this.LockMode.getCurrentMode().equals("Silent"))) {
                mc.player.setYaw(RotationUtils.lastyaw);
                mc.player.setPitch(RotationUtils.lastpitch);
            }

            if (this.mfix.isEnabled()) {
                MoveFix.needspoofyaw = true;
                MoveFix.RealYaw = RotationUtils.lastyaw;
            }
        } else if (lasttarget == null) {
            this.Rotations.clear();
            if (this.lastaccepted && !this.LockMode.getCurrentMode().equals("None")) {
                mc.player.setYaw(RotationUtils.lastyaw);
                mc.player.setPitch(RotationUtils.lastpitch);
                this.lastaccepted = false;
            }

            if (this.mfix.isEnabled()) {
                MoveFix.needspoofyaw = false;
                MoveFix.RealYaw = RotationUtils.lastyaw;
            }
        }

        TargetStrafe.updatets(lasttarget);
        if (lasttarget != null && invcheck) {
            if (EntityUtil.getMinDistanceToEntity(mc.player, lasttarget) < (double)this.abrange.getValue()
                && EntityUtil.canBlock(!this.autoblock.getCurrentMode().equals("Shield"), !this.autoblock.getCurrentMode().equals("Sword"))) {
                this.isautoblocking = true;
                pc.ticknotusingitem = 0;
            } else {
                this.isautoblocking = false;
                this.blockingticks = 0;
            }

            String var98 = this.autoblock.getCurrentMode();
            label348:
            switch (var98) {
                case "Shield":
                    String var104 = this.autoblock.getCurrentMode();
                    byte var106 = -1;
                    switch (var104.hashCode()) {
                        case -1578285574:
                            if (var104.equals("ReBlock")) {
                                var106 = 0;
                            }
                        default:
                            switch (var106) {
                                case 0:
                                default:
                                    break label348;
                            }
                    }
                case "Sword":
                    String var103 = this.autoblock.getCurrentMode();
                    byte prevLastPitch = -1;
                    switch (var103.hashCode()) {
                        case -1578285574:
                            if (var103.equals("ReBlock")) {
                                prevLastPitch = 0;
                            }
                        default:
                            switch (prevLastPitch) {
                                case 0:
                            }
                    }
            }

            if (!this.needhit((LivingEntity)lasttarget)) {
                return;
            }

            boolean wasswing = false;
            boolean wasattack = false;
            float prevLastYaw = mc.player.getYaw();
            float prevLastPitch = mc.player.getPitch();
            String var108 = this.RotMode.getCurrentMode();
            byte dummyByte = -1;
            int resaveclicks = 0; // Заодно инициализируем, чтобы не было ошибок дальше
            switch (var108.hashCode()) {
                case 1984145623:
                    if (var108.equals("GrimPacket")) {
                        dummyByte = 0;
                    }
                default:
                    switch (dummyByte) {
                        case 0:
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX, pc.LastPosY, pc.LastPosZ, newyaw, newpitch, pc.LastGround, MinecraftClient.getInstance().player.horizontalCollision
                                ),
                                10
                            );
                            pc.LastYaw = newyaw;
                            pc.LastPitch = newpitch;
                        default:
                            resaveclicks = 0;
                    }
            }

            while (currcps > 0) {
                currcps--;
                boolean ispassraycast = this.Raycast.getCurrentMode().equals("New")
                        && TraceUtil.isLookingAtEntity(pc.LastYaw, pc.LastPitch, 0.0F, 0.0F, 0.0F, lasttarget, (double)range.getValue())
                    || this.Raycast.getCurrentMode().equals("Old")
                        && TraceUtil.KillauraTraceFind((double)range.getValue(), pc.LastYaw, pc.LastPitch, lasttarget, 0.0, 20)
                    || this.Raycast.getCurrentMode().equals("Minecraft") && mc.targetedEntity != null && mc.targetedEntity.getId() == lasttarget.getId()
                    || this.Raycast.getCurrentMode().equals("None");
                if (ispassraycast && Math.random() * 100.0 < (double)this.HitChance.getValue()) {
                    if (EntityUtil.getMinDistanceToEntity(mc.player, lasttarget) < (double)this.abrange.getValue() && EntityUtil.canBlock()) {
                        this.isautoblocking = true;
                    } else {
                        this.isautoblocking = false;
                        this.blockingticks = 0;
                    }

                    String var121 = this.autoblock.getCurrentMode();
                    label327:
                    switch (var121) {
                        case "Shield":
                            String var139 = this.asmode.getCurrentMode();
                            byte var142 = -1;
                            switch (var139.hashCode()) {
                                case -1578285574:
                                    if (var139.equals("ReBlock")) {
                                        var142 = 0;
                                    }
                                default:
                                    switch (var142) {
                                        case 0:
                                            if (this.isautoblocking) {
                                                this.blockingticks = -1;
                                                PacketHelper.Values.sendPacket(
                                                    new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN), 5, true
                                                );
                                            }
                                        default:
                                            break label327;
                                    }
                            }
                        case "Sword":
                            String var138 = this.autoblock.getCurrentMode();
                            byte var17 = -1;
                            switch (var138.hashCode()) {
                                case -1578285574:
                                    if (var138.equals("ReBlock")) {
                                        var17 = 0;
                                    }
                                default:
                                    switch (var17) {
                                        case 0:
                                            if (this.isautoblocking) {
                                                this.blockingticks = -1;
                                                PacketHelper.Values.sendPacket(
                                                    new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN), 5, true
                                                );
                                            }
                                    }
                            }
                    }

                    var121 = this.OnlyCritSR.getCurrentMode();
                    byte var135 = -1;
                    switch (var121.hashCode()) {
                        case -1317457670:
                            if (var121.equals("SimplePacket")) {
                                var135 = 0;
                            }
                        default:
                            switch (var135) {
                                case 0:
                                    if (mc.player.isSprinting()) {
                                        PacketHelper.Values.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                                        mc.player.setSprinting(false);
                                    }
                                default:
                                    this.attackattempts++;
                                    mc.interactionManager.attackEntity(mc.player, lasttarget);
                                    if (this.ResetHurtTime.isEnabled()) {
                                        ((LivingEntity)lasttarget).hurtTime = (int)this.NewHurtTime.getValue();
                                    }

                                    pc.attackticks = 0;
                                    wasattack = true;
                            }
                    }
                }

                if (EntityUtil.getMinDistanceToEntity(lasttarget, mc.player) < (double)(this.Clickrange.getValue() + range.getValue())
                        && !this.PerfectHit.isEnabled()
                    || wasattack) {
                    this.proccesswing(wasattack);
                    wasswing = true;
                }

                if (!wasswing && !wasattack) {
                    resaveclicks++;
                }
            }

            this.completeclicks += resaveclicks;
            this.completeclicks = (int)Math.min((float)this.completeclicks, this.MaxClicksPerTick.getValue());
            String var111 = this.RotMode.getCurrentMode();
            byte var123 = -1;
            switch (var111.hashCode()) {
                case 1984145623:
                    if (var111.equals("GrimPacket")) {
                        var123 = 0;
                    }
                default:
                    switch (var123) {
                        case 0:
                            PacketHelper.Values.sendPacket(
                                new Full(
                                    pc.LastPosX,
                                    pc.LastPosY,
                                    pc.LastPosZ,
                                    prevLastYaw,
                                    prevLastPitch,
                                    pc.LastGround,
                                    MinecraftClient.getInstance().player.horizontalCollision
                                ),
                                10
                            );
                            pc.LastYaw = prevLastYaw;
                            pc.LastPitch = prevLastPitch;
                    }

                    if (EntityUtil.getMinDistanceToEntity(mc.player, lasttarget) < (double)this.abrange.getValue() && EntityUtil.canBlock()) {
                        this.isautoblocking = true;
                    } else {
                        this.isautoblocking = false;
                        this.blockingticks = 0;
                    }

                    String var112 = this.autoblock.getCurrentMode();
                    switch (var112) {
                        case "Shield":
                            String var137 = this.asmode.getCurrentMode();
                            switch (var137) {
                                case "ReBlock":
                                case "Vanilla":
                                    if (this.blockingticks <= 0) {
                                        PacketHelper.Values.sendPacket(
                                            new PlayerInteractItemC2SPacket(
                                                Hand.MAIN_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch
                                            ),
                                            5
                                        );
                                        PacketHelper.Values.sendPacket(
                                            new PlayerInteractItemC2SPacket(
                                                Hand.OFF_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch
                                            ),
                                            5
                                        );
                                    }

                                    return;
                                case "MLUnbreak1":
                                    if (this.blockingticks <= 0) {
                                        PacketHelper.Values.sendPacket(
                                            new PlayerInteractItemC2SPacket(
                                                Hand.MAIN_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch
                                            ),
                                            5
                                        );
                                        PacketHelper.Values.sendPacket(
                                            new PlayerInteractItemC2SPacket(
                                                Hand.OFF_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch
                                            ),
                                            5
                                        );
                                    }

                                    return;
                                default:
                                    return;
                            }
                        case "Sword":
                            String var136 = this.autoblock.getCurrentMode();
                            switch (var136) {
                                case "ReBlock":
                                case "Vanilla":
                                    if (this.blockingticks <= 0) {
                                        PacketHelper.Values.sendPacket(
                                            new PlayerInteractItemC2SPacket(
                                                Hand.MAIN_HAND, mc.world.getPendingUpdateManager().incrementSequence().getSequence(), pc.LastYaw, pc.LastPitch
                                            ),
                                            5
                                        );
                                    }
                            }
                    }
            }
        } else {
            this.isautoblocking = false;
            this.blockingticks = 0;
        }
    }

    @EventTarget
    public void onMoveFix(EventOnMove e) {
    }

    @EventTarget
    public void onJump(EventOnJump e) {
    }

    @EventTarget
    public void onMotion(EventPreMotion e) {
        if (!this.autoDisable.isEnabled() || mc.player != null && mc.player.isAlive()) {
            if (RotationUtils.lockedRots()) {
                e.setYaw(RotationUtils.lastyaw);
                e.setPitch(RotationUtils.lastpitch);
            }

            String var2 = this.autoblock.getCurrentMode();
            label102:
            switch (var2) {
                case "RightClick":
                    if (EntityUtil.canBlock(true, true) && this.isautoblocking) {
                        mc.options.useKey.setPressed(true);
                    } else if (this.wasblocking) {
                        mc.options.useKey.setPressed(false);
                    }
                    break;
                case "Shield":
                    String var6 = this.asmode.getCurrentMode();
                    switch (var6) {
                        case "ReBlock":
                            if (EntityUtil.canBlock(false, true) && this.isautoblocking) {
                                mc.options.useKey.setPressed(true);
                            } else if (this.wasblocking) {
                                mc.options.useKey.setPressed(false);
                            }
                            break label102;
                        case "MLUnbreak1":
                        case "Vanilla":
                            if (EntityUtil.canBlock(true, true) && this.isautoblocking) {
                                mc.options.useKey.setPressed(true);
                            } else if (this.wasblocking) {
                                mc.options.useKey.setPressed(false);
                            }
                        default:
                            break label102;
                    }
                case "Sword":
                    String var4 = this.autoblock.getCurrentMode();
                    switch (var4) {
                        case "ReBlock":
                        case "Vanilla":
                            if (EntityUtil.canBlock(true, false) && this.isautoblocking) {
                                mc.options.useKey.setPressed(true);
                            } else if (this.wasblocking) {
                                mc.options.useKey.setPressed(false);
                            }
                    }
            }

            if (this.ticksfromlasttargetupdate > 0) {
                this.ticksfromlasttargetupdate--;
            }

            if (this.isautoblocking) {
                this.blockingticks++;
            }

            this.wasblocking = this.isautoblocking;
            this.index2++;
        } else {
            this.toggle();
        }
    }

    @EventTarget
    public void oncancel(EventSendPacketCancel e) {
        PacketHelper.Values pc = Client.instance.packet;
        Packet<?> packetp = e.getPacket();
        if (e.getPacket() instanceof PlayerActionC2SPacket) {
            PlayerActionC2SPacket c07 = (PlayerActionC2SPacket)packetp;
            String var5 = this.autoblock.getCurrentMode();
            label123:
            switch (var5) {
                case "Shield":
                    String var12 = this.asmode.getCurrentMode();
                    switch (var12) {
                        case "ReBlock":
                        case "Vanilla":
                        case "MLUnbreak1":
                            if ((this.isautoblocking || this.wasblocking) && c07.getAction().equals(Action.RELEASE_USE_ITEM) && e.permissionidstate < 5) {
                                e.cancel();
                            }
                        default:
                            break label123;
                    }
                case "Sword":
                    String var7 = this.autoblock.getCurrentMode();
                    switch (var7) {
                        case "ReBlock":
                        case "Vanilla":
                            if ((this.isautoblocking || this.wasblocking) && c07.getAction().equals(Action.RELEASE_USE_ITEM) && e.permissionidstate < 5) {
                                e.cancel();
                            }
                    }
            }
        }

        if (e.getPacket() instanceof PlayerInteractItemC2SPacket) {
            PlayerInteractItemC2SPacket c0u = (PlayerInteractItemC2SPacket)packetp;
            String var10 = this.autoblock.getCurrentMode();
            switch (var10) {
                case "Shield":
                    String var14 = this.asmode.getCurrentMode();
                    switch (var14) {
                        case "ReBlock":
                            if ((this.isautoblocking || this.wasblocking) && e.permissionidstate < 5) {
                                e.cancel();
                            }

                            return;
                        default:
                            return;
                    }
                case "Sword":
                    String var13 = this.autoblock.getCurrentMode();
                    switch (var13) {
                        case "ReBlock":
                            if ((this.isautoblocking || this.wasblocking) && e.permissionidstate < 5) {
                                e.cancel();
                            }
                    }
            }
        }
    }

    @EventTarget
    public void onLook(EventLook e) {
        if (RotationUtils.lockedRots()) {
            e.setYaw(RotationUtils.lastyaw);
            e.setPitch(RotationUtils.lastpitch);
        }
    }

    @EventTarget
    public void onInput(EventMoveInput e) {
        String var2 = this.OnlyCritSR.getCurrentMode();
        switch (var2) {
            case "Legit":
                if (lasttarget != null
                    && mc.player.isSprinting()
                    && (this.completeclicks > 0 || this.isClicking(mc.player.getMainHandStack()) && mc.player.getAttackCooldownProgress(0.5F) >= 0.9F)) {
                    mc.player.setSprinting(false);
                    e.setSprint(false);
                }
        }
    }

    @EventTarget
    public void oRGL(EventRunGameLoop event) {
        if (this.isClicking(mc.player.getMainHandStack())) {
            if (lasttarget != null
                && (
                    !(EntityUtil.getMinDistanceToEntity(lasttarget, mc.player) > (double)(this.Clickrange.getValue() + range.getValue()))
                        || this.PerfectHit.isEnabled()
                )
                && (!(EntityUtil.getMinDistanceToEntity(lasttarget, mc.player) > (double)range.getValue()) || !this.PerfectHit.isEnabled())) {
                if (this.lastattacktimer.hasTimeElapsed((long)(1000.0 / (double)this.nextcps), true)) {
                    this.completeclicks++;
                    if (this.DoubleClicking.isEnabled() && Math.random() * 100.0 < (double)this.DoubleClickChance.getValue()) {
                        this.completeclicks++;
                    }

                    this.updatecps();
                }
            } else {
                this.completeclicks = Math.min(this.completeclicks, 1);
            }

            this.completeclicks = (int)Math.min((float)this.completeclicks, this.MaxClicksPerTick.getValue());
        }
    }

    List<Entity> getTargets() {
        Comparator<Entity> distanceComparator = Comparator.<Entity, Boolean>comparing(
                entity -> EntityUtil.getMinDistanceToEntity(entity, mc.player) - 0.03 <= (double)range.getValue()
            )
            .reversed();
        String sortMode = this.Sort.getCurrentMode(); // Переименовали переменную

        Comparator<Entity> finalComparator = switch (sortMode) {
            case "Health" -> distanceComparator.thenComparingDouble(
            entity -> (double)(((LivingEntity)entity).getHealth() * (float)((LivingEntity)entity).getArmor())
        );
            case "Angle" -> distanceComparator.thenComparingDouble(
            entity -> (double)RotationUtils.yawdiff(RotationUtils.lastyaw, this.getPerfectRot(entity)[0])
        );
            case "Distance" -> distanceComparator.thenComparingDouble(entity -> EntityUtil.getMinDistanceToEntity(entity, mc.player));
            case "HurtTime" -> distanceComparator.thenComparingDouble(entity -> (double)((LivingEntity)entity).hurtTime);
            case "None" -> distanceComparator;
            default -> distanceComparator;
        };
        List<Entity> targets = StreamSupport.<Entity>stream(mc.world.getEntities().spliterator(), false)
            .filter(LivingEntity.class::isInstance)
            .collect(Collectors.toList());
        return targets.stream()
            .filter(entity -> entity != null && EntityUtil.canSeeEntityAtFov(entity, this.FOV.getValue()) && this.canAttack(entity))
            .sorted(finalComparator)
            .collect(Collectors.toList());
    }

    private boolean canAttack(Entity ent) {
        if (!CombatTargets.isTarget(ent)) {
            return false;
        } else {
            LivingEntity player = (LivingEntity)ent;
            if (EntityUtil.getMinDistanceToEntity(player, mc.player) > (double)(this.Prerange.getValue() + range.getValue())) {
                return false;
            } else {
                return !player.canSee(mc.player) && !this.walls.isEnabled() ? false : player != mc.player;
            }
        }
    }

    public float[] getFtRot(Entity e) {
        double entX = e.getX();
        double entY = e.getY();
        double entZ = e.getZ();
        double ybest = (double)((float)entY + e.getEyeHeight(e.getPose()));
        double ymin = (double)((float)entY);
        double ymax = (double)((float)entY + e.getEyeHeight(e.getPose()));
        double entcenterX = (double)((float)entX);
        double entcenterZ = (double)((float)entZ);
        double playerX = mc.player.getX();
        double playerZ = mc.player.getZ();
        double xcentr = mc.player.getX();
        double zcentr = mc.player.getZ();
        if (entX + (double)(e.getWidth() / 2.0F) < xcentr) {
            entcenterX = entX + (double)(e.getWidth() / 2.0F);
        } else if (entX - (double)(e.getWidth() / 2.0F) > xcentr) {
            entcenterX = entX - (double)(e.getWidth() / 2.0F);
        } else {
            entcenterX = mc.player.getX();
            if (entcenterZ < mc.player.getZ()) {
                entcenterX += 0.05;
            }
        }

        if (entZ + (double)(e.getWidth() / 2.0F) < zcentr) {
            entcenterZ = entZ + (double)(e.getWidth() / 2.0F);
        } else if (entZ - (double)(e.getWidth() / 2.0F) > zcentr) {
            entcenterZ = entZ - (double)(e.getWidth() / 2.0F);
        } else {
            entcenterZ = mc.player.getZ();
        }

        float minyaw = 0.0F;
        float maxyaw = 0.0F;
        float randomyaw = (float)(Math.random() * (double)(maxyaw - minyaw + 1.0F) + (double)minyaw);
        if (Math.random() > 0.5) {
            randomyaw *= -1.0F;
        }

        float minpitch = 0.0F;
        float maxpitch = 0.0F;
        float randompitch = (float)(Math.random() * (double)(maxpitch - minpitch + 1.0F) + (double)minpitch);
        if (Math.random() > 0.5) {
            randompitch *= -1.0F;
        }

        double spredictmult = 0.0;
        double tpredictmult = 0.0;
        float deffval = (float)(Math.random() * 1.0E-4);
        float eyes = (float)(mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()));
        if (ymax < (double)eyes) {
            ybest = ymax - (double)deffval;
        } else if (ymin > (double)eyes) {
            ybest = ymin + (double)deffval;
        } else {
            if ((ymin + ymax) / 2.0 > (double)eyes) {
                deffval *= -1.0F;
            }

            ybest = (double)((float)(mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()) - (double)deffval));
        }

        float deltaX = (float)(
            entcenterX + e.getVelocity().getX() * tpredictmult - (playerX + mc.player.getVelocity().getX() * spredictmult)
        );
        float deltaY = (float)(
            ybest
                + e.getVelocity().getY() * tpredictmult
                - (
                    mc.player.getY()
                        + (double)mc.player.getEyeHeight(mc.player.getPose())
                        + mc.player.getVelocity().getY() * spredictmult
                )
        );
        float deltaZ = (float)(
            entcenterZ + e.getVelocity().getZ() * tpredictmult - (playerZ + mc.player.getVelocity().getZ() * spredictmult)
        );
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
        if (deltaX < 0.0F && deltaZ < 0.0F) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        } else if (deltaX > 0.0F && deltaZ < 0.0F) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        }

        Box ioriginBB = lasttarget.getBoundingBox();
        Box ibox = new Box(
            ioriginBB.minX + (double)lasttarget.getWidth() * 0.35,
            ioriginBB.minY + (double)lasttarget.getHeight() * 0.4,
            ioriginBB.minZ + (double)lasttarget.getWidth() * 0.35,
            ioriginBB.minX + (double)lasttarget.getWidth() * 0.65,
            ioriginBB.minY + (double)lasttarget.getHeight() * 0.9,
            ioriginBB.minZ + (double)lasttarget.getWidth() * 0.65
        );
        Rotation iLastRot = new Rotation(RotationUtils.lastyaw, RotationUtils.lastpitch);
        Vec3d ineedPoint = RotationUtils.getNearestVec(ibox, iLastRot);
        yaw = RotationUtils.getRotation(ineedPoint).getX();
        pitch = RotationUtils.getRotation(ineedPoint).getY();
        if (yaw < -360.0F) {
            yaw += 360.0F;
        }

        if (yaw > 360.0F) {
            yaw -= 360.0F;
        }

        pitch = Math.max(Math.min(pitch, 90.0F), -90.0F);
        if (Float.isNaN(yaw)) {
            yaw = RotationUtils.lastyaw;
        }

        if (Float.isNaN(pitch)) {
            pitch = RotationUtils.lastpitch;
        }

        return new float[]{yaw, pitch};
    }

    public float[] getPerfectRot(Entity e) {
        double entX = e.getX();
        double entY = e.getY();
        double entZ = e.getZ();
        double ybest = (double)((float)entY + e.getEyeHeight(e.getPose()));
        double ymin = (double)((float)entY);
        double ymax = (double)((float)entY + e.getEyeHeight(e.getPose()));
        double entcenterX = (double)((float)entX);
        double entcenterZ = (double)((float)entZ);
        double playerX = mc.player.getX();
        double playerZ = mc.player.getZ();
        double xcentr = mc.player.getX();
        double zcentr = mc.player.getZ();
        if (entX + (double)(e.getWidth() / 2.0F) < xcentr) {
            entcenterX = entX + (double)(e.getWidth() / 2.0F);
        } else if (entX - (double)(e.getWidth() / 2.0F) > xcentr) {
            entcenterX = entX - (double)(e.getWidth() / 2.0F);
        } else {
            entcenterX = mc.player.getX();
            if (entcenterZ < mc.player.getZ()) {
                entcenterX += 0.01;
            }
        }

        if (entZ + (double)(e.getWidth() / 2.0F) < zcentr) {
            entcenterZ = entZ + (double)(e.getWidth() / 2.0F);
        } else if (entZ - (double)(e.getWidth() / 2.0F) > zcentr) {
            entcenterZ = entZ - (double)(e.getWidth() / 2.0F);
        } else {
            entcenterZ = mc.player.getZ();
        }

        float eyes = (float)(mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()));
        if (ymax < (double)eyes) {
            ybest = ymax - 0.01;
        } else if (ymin > (double)eyes) {
            ybest = ymin + 0.01;
        } else {
            ybest = (double)((float)(mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose())));
        }

        float deltaX = (float)(entcenterX - playerX);
        float deltaY = (float)(ybest - (mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose())));
        float deltaZ = (float)(entcenterZ - playerZ);
        float getDistance = (float)(Math.sqrt(Math.pow((double)deltaX, 2.0)) + Math.sqrt(Math.pow((double)deltaZ, 2.0)));
        float yaw = (float)Math.toDegrees(-Math.atan((double)(deltaX / deltaZ)));
        float pitch = (float)(-Math.toDegrees(Math.atan((double)(deltaY / getDistance))));
        if (deltaX < 0.0F && deltaZ < 0.0F) {
            yaw = (float)(90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        } else if (deltaX > 0.0F && deltaZ < 0.0F) {
            yaw = (float)(-90.0 + Math.toDegrees(Math.atan((double)(deltaZ / deltaX))));
        }

        if (yaw < -360.0F) {
            yaw += 360.0F;
        }

        if (yaw > 360.0F) {
            yaw -= 360.0F;
        }

        if (Float.isNaN(yaw)) {
            yaw = RotationUtils.lastyaw;
        }

        if (Float.isNaN(pitch)) {
            pitch = RotationUtils.lastpitch;
        }

        return new float[]{yaw, pitch};
    }

    private void updatecps() {
        String var1 = this.CPSMode.getCurrentMode();
        switch (var1) {
            case "Random":
                this.nextcps = MathematicHelper.randomizeFloat(this.CpsMin.getValue(), this.CpsMax.getValue());
                break;
            case "Smooth":
                double chancetoincrease = 0.4;
                double chancetodincrease = 0.4;
                boolean smt = false;
                if (this.nextcps > this.CpsMin.getValue() && Math.random() <= chancetodincrease) {
                    this.nextcps--;
                    smt = true;
                }

                if (this.nextcps < this.CpsMax.getValue() && !smt && Math.random() <= chancetoincrease) {
                    this.nextcps++;
                    smt = true;
                }
                break;
            case "UpDown":
                float step = 1.0F;
                float rand121 = MathematicHelper.randomizeFloat(0.5F, 1.0F);
                if (this.cpsup) {
                    float delta = this.CpsMax.getValue() - this.nextcps;
                    step += (float)Math.round((delta - 1.0F) * rand121);
                    if (this.nextcps < this.CpsMax.getValue()) {
                        this.nextcps += step;
                    } else {
                        this.nextcps -= step;
                        this.cpsup = false;
                    }
                } else {
                    float delta = this.nextcps - this.CpsMin.getValue();
                    step += (float)Math.round((delta - 1.0F) * rand121);
                    if (this.nextcps > this.CpsMin.getValue()) {
                        this.nextcps -= step;
                    } else {
                        this.nextcps += step;
                        this.cpsup = true;
                    }
                }
        }

        this.cpsarray.add(this.nextcps);
    }

    private void cpsreset() {
        this.cpsup = true;
        this.cpsarray.clear();
    }

    private void proccesswing(boolean wasattack) {
        Hand hand = Hand.MAIN_HAND;
        if (this.AInteractionHand.getCurrentMode().equals("Left")) {
            hand = Hand.OFF_HAND;
        }

        if (this.swingMode.getCurrentMode().equals("Packet")) {
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
        } else if (this.swingMode.getCurrentMode().equals("Default")) {
            if (!this.ShowSwingNoHit.isEnabled() && !wasattack) {
                mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
            } else {
                mc.player.swingHand(hand);
            }
        }
    }

    boolean needhit(LivingEntity ltarget) {
        if (!mc.player.getMainHandStack().isIn(ItemTags.SWORDS)
            && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)
            && this.weaponOnly.isEnabled()) {
            return false;
        } else if (pc.ticknotusingitem >= 2
            || !this.usingItemCheck.getCurrentMode().equals("None")
                && (!this.usingItemCheck.getCurrentMode().equals("Only Consumable") || !EntityUtil.isConsuming(mc.player))) {
            if (!this.isCondition(Client.instance.packet)) {
                return false;
            } else if ((float)ltarget.hurtTime > this.MaxHurtTime.getValue()) {
                return false;
            } else if (this.ticksfromlasttargetupdate > 0) {
                return false;
            } else {
                boolean critweapon = true;
                if (this.isClicking(mc.player.getMainHandStack()) && this.AutoOnlyCrit.getCurrentMode().equals("Only 1.9+")
                    || !this.isClicking(mc.player.getMainHandStack()) && this.AutoOnlyCrit.getCurrentMode().equals("Only 1.8-")) {
                    critweapon = false;
                }

                return (!this.OnlyCrit.isEnabled() || !critweapon || CombatUtil.canCrit(true, !this.OnlyCritSR.getCurrentMode().equals("None")))
                    && !this.OnlyCritSR.getCurrentMode().equals("Legit");
            }
        } else {
            return false;
        }
    }

    private boolean isClicking(ItemStack item) {
        if (this.ClickType.getCurrentMode().equals("Clicking")) {
            return true;
        } else {
            return this.ClickType.getCurrentMode().equals("OnCooldown") ? false : mc.player.getAttributeValue(EntityAttributes.ATTACK_SPEED) > 16.0;
        }
    }

    private boolean isCondition(PacketHelper.Values pc) {
        if (this.GroundCondition.getCurrentMode().equals("Only Ground") && !pc.LastGround) {
            return false;
        } else {
            return this.GroundCondition.getCurrentMode().equals("Only Air") && pc.LastGround
                ? false
                : !this.GroundCondition.getCurrentMode().equals("Smart")
                    || !pc.LastGround && (!mc.player.isOnGround() || !mc.player.verticalCollision)
                    || !MoveUtil.motYstateh();
        }
    }

    public Entity getTarget() {
        return lasttarget;
    }
}
