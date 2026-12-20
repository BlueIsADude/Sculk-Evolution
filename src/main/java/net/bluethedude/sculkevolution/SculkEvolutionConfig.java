package net.bluethedude.sculkevolution;

import eu.midnightdust.lib.config.MidnightConfig;

public class SculkEvolutionConfig extends MidnightConfig {
    public static final String MAIN = "main";
    @Client public static final String CLIENT = "client";

    public enum WardenSpawn {
        TRUE, FALSE, GAMERULE
    }

    @Comment(category = MAIN, centered = true) public static Comment umbraVault;
    @Entry(category = MAIN) public static WardenSpawn wardenSpawn = WardenSpawn.GAMERULE;

    @Comment(category = MAIN, centered = true) public static Comment sickleBase;
    @Entry(category = MAIN) public static boolean loseAllSickleDamage = false;
    @Entry(category = MAIN, min = 0) public static int sickleDamageLossCooldown = 32;
    @Entry(category = MAIN, min = 0.0F) public static float sickleDamageMultiplier = 1.0F;
    @Entry(category = MAIN, min = 1) public static int sickleSculkGrowth = 3;

    @Comment(category = MAIN, centered = true) public static Comment sickleEnchants;
    @Entry(category = MAIN, min = 0) public static int echoChamberCooldown = 64;
    @Entry(category = MAIN) public static boolean multiEchoChamber = true;
    @Entry(category = MAIN, min = 0) public static int soulLungeCooldown = 32;
    @Entry(category = MAIN, min = 0.0F) public static float soulLungeVelocity = 2.5F;
    @Entry(category = MAIN, min = 0) public static int leechDamageLossCooldown = 64;

    @Comment(category = MAIN, centered = true) public static Comment miscOptions;
    @Entry(category = MAIN) public static boolean creativeTab = false;
    @Entry(category = MAIN) public static boolean mitesDestroyClusters = true;

    @Comment(category = CLIENT, centered = true) public static Comment clientOptions;
    @Entry(category = CLIENT) public static boolean sickleBarVisible = true;
    @Entry(category = CLIENT) public static boolean sickleTooltipVisible = true;
}
