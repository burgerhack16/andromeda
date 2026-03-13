package base.client.managers;

import base.client.feature.Module;
import base.client.feature.impl.Type;
import base.client.feature.impl.client.ChatSettings;
import base.client.feature.impl.client.ClientSounds;
import base.client.feature.impl.client.CombatTargets;
import base.client.feature.impl.client.CommandSettings;
import base.client.feature.impl.combat.AlliesNoHit;
import base.client.feature.impl.combat.Animations;
import base.client.feature.impl.combat.AntiBot;
import base.client.feature.impl.combat.AutoClicker;
import base.client.feature.impl.combat.AutoGapple;
import base.client.feature.impl.combat.AutoTool;
import base.client.feature.impl.combat.BackRotate;
import base.client.feature.impl.combat.Criticals;
import base.client.feature.impl.combat.FakeItem;
import base.client.feature.impl.combat.FastBow;
import base.client.feature.impl.combat.KeepSprint;
import base.client.feature.impl.combat.KillAuraNew;
import base.client.feature.impl.combat.MoreKB;
import base.client.feature.impl.combat.MoreSwing;
import base.client.feature.impl.combat.Reach;
import base.client.feature.impl.combat.ShieldBreaker;
import base.client.feature.impl.combat.SwordBlockHit;
import base.client.feature.impl.combat.TriggerBot;
import base.client.feature.impl.combat.Velocity;
import base.client.feature.impl.combat.anarchyhelper.AnarchyHelper;
import base.client.feature.impl.exploit.AntiExploit;
import base.client.feature.impl.exploit.AntiServerItemSwap;
import base.client.feature.impl.exploit.Blink;
import base.client.feature.impl.exploit.ChatBypass;
import base.client.feature.impl.exploit.Disabler;
import base.client.feature.impl.exploit.FastLatency;
import base.client.feature.impl.exploit.GodMode;
import base.client.feature.impl.exploit.InfiniteDurability;
import base.client.feature.impl.exploit.NoRotate;
import base.client.feature.impl.exploit.PacketFixer;
import base.client.feature.impl.exploit.Regen;
import base.client.feature.impl.exploit.SelfDamage;
import base.client.feature.impl.exploit.SilentGui;
import base.client.feature.impl.exploit.TeleportBack;
import base.client.feature.impl.hud.Notifications;
import base.client.feature.impl.info.AntiVanish;
import base.client.feature.impl.info.ChatNotifier;
import base.client.feature.impl.info.FlagDetector;
import base.client.feature.impl.info.StaffDetector;
import base.client.feature.impl.minigames.AntiFireball;
import base.client.feature.impl.minigames.BWAutoLeave;
import base.client.feature.impl.minigames.BWJoinHelper;
import base.client.feature.impl.misc.AntiAfk;
import base.client.feature.impl.misc.AutoAuth;
import base.client.feature.impl.misc.BetterFightSound;
import base.client.feature.impl.misc.HandDerp;
import base.client.feature.impl.misc.Spammer;
import base.client.feature.impl.misc.TestModule;
import base.client.feature.impl.movement.AirJump;
import base.client.feature.impl.movement.AirStuck;
import base.client.feature.impl.movement.AntiPush;
import base.client.feature.impl.movement.AntiVoid;
import base.client.feature.impl.movement.CollideBoost;
import base.client.feature.impl.movement.ElytraPlus;
import base.client.feature.impl.movement.ElytraSpeed;
import base.client.feature.impl.movement.FastClimb;
import base.client.feature.impl.movement.FastSlabs;
import base.client.feature.impl.movement.FastSneak;
import base.client.feature.impl.movement.Flight;
import base.client.feature.impl.movement.Glide;
import base.client.feature.impl.movement.HighJump;
import base.client.feature.impl.movement.InvMove;
import base.client.feature.impl.movement.LongJump;
import base.client.feature.impl.movement.MoveFix;
import base.client.feature.impl.movement.NoClip;
import base.client.feature.impl.movement.NoSlow;
import base.client.feature.impl.movement.NoWeb;
import base.client.feature.impl.movement.Phase;
import base.client.feature.impl.movement.Speed;
import base.client.feature.impl.movement.Spider;
import base.client.feature.impl.movement.Sprint;
import base.client.feature.impl.movement.Step;
import base.client.feature.impl.movement.Strafe;
import base.client.feature.impl.movement.TargetStrafe;
import base.client.feature.impl.movement.VoidBouncer;
import base.client.feature.impl.movement.WaterBypass;
import base.client.feature.impl.player.AutoArmor;
import base.client.feature.impl.player.AutoJump;
import base.client.feature.impl.player.AutoRespawn;
import base.client.feature.impl.player.Breaker;
import base.client.feature.impl.player.ChestStealer;
import base.client.feature.impl.player.DeathTP;
import base.client.feature.impl.player.Eagle;
import base.client.feature.impl.player.FastBreak;
import base.client.feature.impl.player.FastClick;
import base.client.feature.impl.player.FastUse;
import base.client.feature.impl.player.FreeCam;
import base.client.feature.impl.player.NoDelay;
import base.client.feature.impl.player.NoFall;
import base.client.feature.impl.player.NoSlowBreak;
import base.client.feature.impl.player.Scaffold;
import base.client.feature.impl.player.SmartReselect;
import base.client.feature.impl.player.Timer;
import base.client.feature.impl.player.Zoot;
import base.client.feature.impl.visual.Ambience;
import base.client.feature.impl.visual.Brightness;
import base.client.feature.impl.visual.CameraNoClip;
import base.client.feature.impl.visual.ClientRotations;
import base.client.feature.impl.visual.EntityESP;
import base.client.feature.impl.visual.HUD;
import base.client.feature.impl.visual.NoRender;
import base.client.feature.impl.visual.Optimizator;
import base.client.feature.impl.visual.PersonViewer;
import base.client.feature.impl.visual.TargetESP;
import base.client.feature.impl.visual.Watermark;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ModuleManager {
    public CopyOnWriteArrayList<Module> modules = new CopyOnWriteArrayList<>();

    public ModuleManager() {
        this.initModules();
    }

    public void initModules() {
        if (!this.modules.isEmpty()) {
            this.modules.clear();
        }

        KillAuraNew killAura = new KillAuraNew();
        this.modules.add(killAura);
        this.modules.add(new TargetStrafe());
        this.modules.add(new Flight());
        this.modules.add(new MoveFix());
        this.modules.add(new TestModule());
        this.modules.add(new ClientSounds());
        this.modules.add(new TargetESP(killAura));
        this.modules.add(new Optimizator());
        this.modules.add(new NoSlow());
        this.modules.add(new FastClimb());
        this.modules.add(new PacketFixer());
        this.modules.add(new Disabler());
        this.modules.add(new CollideBoost(killAura));
        this.modules.add(new WaterBypass());
        this.modules.add(new BackRotate(killAura));
        this.modules.add(new InvMove());
        this.modules.add(new DeathTP());
        this.modules.add(new Speed());
        this.modules.add(new FastBreak());
        this.modules.add(new ElytraSpeed(killAura));
        this.modules.add(new Blink());
        this.modules.add(new FastLatency());
        this.modules.add(new NoDelay());
        this.modules.add(new MoreKB());
        this.modules.add(new TriggerBot());
        this.modules.add(new ClientRotations());
        this.modules.add(new FlagDetector());
        this.modules.add(new AnarchyHelper());
        this.modules.add(new HUD());
        this.modules.add(new HighJump());
        this.modules.add(new Timer());
        this.modules.add(new SelfDamage());
        this.modules.add(new FastSlabs());
        this.modules.add(new FastClick());
        this.modules.add(new AirStuck());
        this.modules.add(new LongJump());
        this.modules.add(new Strafe());
        this.modules.add(new Notifications());
        this.modules.add(new Velocity());
        this.modules.add(new NoFall());
        this.modules.add(new TeleportBack());
        this.modules.add(new KeepSprint());
        this.modules.add(new Sprint());
        this.modules.add(new FastUse());
        this.modules.add(new AntiAfk());
        this.modules.add(new ChatSettings());
        this.modules.add(new AntiBot());
        this.modules.add(new Phase());
        this.modules.add(new FastBow());
        this.modules.add(new FastBreak());
        this.modules.add(new AutoJump());
        this.modules.add(new AirJump());
        this.modules.add(new AutoGapple());
        this.modules.add(new GodMode());
        this.modules.add(new FakeItem());
        this.modules.add(new NoWeb());
        this.modules.add(new Criticals());
        this.modules.add(new VoidBouncer());
        this.modules.add(new MoreSwing());
        this.modules.add(new AlliesNoHit());
        this.modules.add(new Zoot());
        this.modules.add(new ShieldBreaker());
        this.modules.add(new SwordBlockHit());
        this.modules.add(new AutoTool());
        this.modules.add(new NoSlowBreak());
        this.modules.add(new AutoArmor());
        this.modules.add(new ChestStealer());
        this.modules.add(new BWJoinHelper());
        this.modules.add(new BWAutoLeave());
        this.modules.add(new HandDerp());
        this.modules.add(new Spammer());
        this.modules.add(new FreeCam());
        this.modules.add(new AntiPush());
        this.modules.add(new AntiVanish());
        this.modules.add(new AutoRespawn());
        this.modules.add(new Step());
        this.modules.add(new NoRender());
        this.modules.add(new Brightness());
        this.modules.add(new Animations());
        this.modules.add(new AntiServerItemSwap());
        this.modules.add(new NoRotate());
        this.modules.add(new ChatNotifier());
        this.modules.add(new BetterFightSound());
        this.modules.add(new StaffDetector());
        this.modules.add(new AntiFireball());
        this.modules.add(new CameraNoClip());
        this.modules.add(new PersonViewer());
        this.modules.add(new FastSneak());
        this.modules.add(new Ambience());
        this.modules.add(new Breaker());
        this.modules.add(new EntityESP());
        this.modules.add(new Watermark());
        this.modules.add(new CombatTargets());
        this.modules.add(new SmartReselect());
        this.modules.add(new Scaffold());
        this.modules.add(new SilentGui());
        this.modules.add(new ElytraPlus());
        this.modules.add(new AntiExploit());
        this.modules.add(new CommandSettings());
        this.modules.add(new ChatBypass());
        this.modules.add(new AutoAuth());
        this.modules.add(new Reach());
        this.modules.add(new AutoClicker());
        this.modules.add(new NoClip());
        this.modules.add(new Regen());
        this.modules.add(new Eagle());
        this.modules.add(new InfiniteDurability());
        this.modules.add(new Spider());
        this.modules.add(new AntiVoid());
        this.modules.add(new Glide());
    }

    public List<Module> getModuleList() {
        return this.modules;
    }

    public List<Module> getModulesForCategory(Type category) {
        List<Module> featureList = new ArrayList<>();

        for (Module feature : this.getModuleList()) {
            if (feature.getType() == category) {
                featureList.add(feature);
            }
        }

        return featureList;
    }

    public Module getModuleByClass(Class<? extends Module> classFeature) {
        for (Module feature : this.getModuleList()) {
            if (feature != null && feature.getClass() == classFeature) {
                return feature;
            }
        }

        return null;
    }

    public Module getModuleByLabelNoSpace(String name) {
        if (name.isEmpty()) {
            return null;
        } else {
            String nname = name.replaceAll(" ", "");

            for (Module feature : this.getModuleList()) {
                if (feature.getLabel().replaceAll(" ", "").toLowerCase().equals(nname.toLowerCase())) {
                    return feature;
                }
            }

            return null;
        }
    }

    public Module getModuleByLabel(String name) {
        for (Module feature : this.getModuleList()) {
            if (feature.getLabel().toLowerCase().equals(name.toLowerCase())) {
                return feature;
            }
        }

        return null;
    }

    public Module getModuleByPartialName(String partialName) {
        if (partialName != null && !partialName.isEmpty()) {
            partialName = partialName.toLowerCase();
            Module bestMatch = null;
            int bestScore = Integer.MIN_VALUE;

            for (Module module : this.getModuleList()) {
                String moduleName = module.getLabel().replaceAll(" ", "").toLowerCase();
                int score = 0;
                if (moduleName.contains(partialName)) {
                    score = partialName.length();
                }

                if (moduleName.equals(partialName)) {
                    score = Integer.MAX_VALUE;
                } else if (moduleName.startsWith(partialName)) {
                    score += 10;
                }

                if (score > bestScore) {
                    bestScore = score;
                    bestMatch = module;
                }
            }

            return bestScore > 0 ? bestMatch : null;
        } else {
            return null;
        }
    }

    private int levenshteinDistance(String keyCodec, String elementCodec) {
        int[][] dp = new int[keyCodec.length() + 1][elementCodec.length() + 1];

        for (int i = 0; i <= keyCodec.length(); i++) {
            for (int j = 0; j <= elementCodec.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = this.min(dp[i - 1][j - 1] + (keyCodec.charAt(i - 1) == elementCodec.charAt(j - 1) ? 0 : 1), dp[i - 1][j] + 1, dp[i][j - 1] + 1);
                }
            }
        }

        return dp[keyCodec.length()][elementCodec.length()];
    }

    private int min(int keyCodec, int elementCodec, int c) {
        return Math.min(Math.min(keyCodec, elementCodec), c);
    }
}
