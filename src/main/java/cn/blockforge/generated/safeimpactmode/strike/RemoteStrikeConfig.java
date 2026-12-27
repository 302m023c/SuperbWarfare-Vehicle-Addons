/*
 * 卓越前线:载具组件 (Superb Warfare: Vehicle Addons)
 * Copyright (C) 2026 AutoMods
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License only.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: GPL-3.0-only
 */
package cn.blockforge.generated.safeimpactmode.strike;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 服务端配置（config/superbwarfare_vehicle_addons-server.toml；旧名 safe_impact_mode-server.toml 已不再加载）。
 */
public final class RemoteStrikeConfig {

    public static final int DEFAULT_MAX_LOAD_DISTANCE = 1024;
    public static final int MIN_MAX_LOAD_DISTANCE = 16;
    public static final int MAX_MAX_LOAD_DISTANCE = 16384;
    public static final int DEFAULT_MAX_VISIBLE_DISTANCE = 512;
    public static final int MIN_MAX_VISIBLE_DISTANCE = 16;
    public static final int MAX_MAX_VISIBLE_DISTANCE = 16384;
    public static final int DEFAULT_HIGHLIGHT_DISTANCE = 512;
    public static final int MIN_HIGHLIGHT_DISTANCE = 0;
    public static final int MAX_HIGHLIGHT_DISTANCE = 16384;
    public static final int DEFAULT_MAX_MARKS = 8;
    public static final int DEFAULT_RADAR_PASSIVE_RANGE = 300;
    public static final int DEFAULT_RADAR_ACTIVE_RANGE = 512;
    public static final int MIN_RADAR_RANGE = 1;
    public static final int MAX_RADAR_RANGE = 16384;
    public static final int DEFAULT_RADAR_PASSIVE_INTERVAL_SECONDS = 3;
    public static final int DEFAULT_RADAR_ACTIVE_COOLDOWN_SECONDS = 3;
    public static final int MIN_RADAR_SECONDS = 1;
    public static final int MAX_RADAR_SECONDS = 300;
    public static final int DEFAULT_RADAR_PASSIVE_HIGHLIGHT_SECONDS = 3;
    public static final int DEFAULT_RADAR_ACTIVE_HIGHLIGHT_SECONDS = 10;
    /**
     * 载具雷达安装黑名单默认值：沿用 r10 的拒绝列表，并按后续需求调整：
     * 允许 Ju-87 / KV-16（投弹为60mm迫击炮弹）；允许可乘坐炮塔 HPJ-11；允许 happiest_ghast（飞行载具）；
     * 禁止 type_63 手拉式多管火箭炮和空间不足的固定 TOW 发射器；激光塔 / 波纹塔等无人防御设施仍在列表中。
     */
    public static final List<String> DEFAULT_RADAR_BLACKLIST = List.of(
            "superbwarfare:air_sheep",
            "superbwarfare:kirov",
            "superbwarfare:sodayo_pick_up",
            "superbwarfare:sodayo_pick_up_hmg",
            "superbwarfare:sodayo_pick_up_rocket",
            "superbwarfare:sodayo_pick_up_tow",
            "superbwarfare:speedboat",
            "superbwarfare:tiny_speedboat",
            "superbwarfare:tom_6",
            "superbwarfare:wheel_chair",
            "superbwarfare:drone",
            "superbwarfare:truck",
            "superbwarfare:vehicle_assembling_table",
            "superbwarfare:laser_tower",
            "superbwarfare:waveforce_tower",
            "superbwarfare:tow",
            "superbwarfare:type_63"
    );
    /** 主动防御默认可以拦截的弹药实体 ID 白名单。 */
    public static final List<String> DEFAULT_INTERCEPTION_WHITELIST = List.of(
            "superbwarfare:rpg_rocket_standard",
            "superbwarfare:rpg_rocket_tbg",
            "superbwarfare:small_rocket",
            "superbwarfare:medium_rocket",
            "superbwarfare:agm_65",
            "superbwarfare:kh_39",
            "superbwarfare:fim_92_missile",
            "superbwarfare:igla_9k38_missile",
            "superbwarfare:javelin_missile",
            "superbwarfare:ru_3m14_missile",
            "superbwarfare:ru_9m100_missile",
            "superbwarfare:ru_9m336_missile",
            "superbwarfare:wire_guide_missile"
    );
    /**
     * 主动防御默认安装黑名单：r15 中只允许 12 辆可移动地面主战类载具（bmp_2、bradley、fh_77bw、
     * lav_150、lav_25、lav_ad、m_1a_2、plz_05、prism_tank、t_90a、yx_100、ztz_99a），
     * 其余 31 辆全部在此列表中。以后可在配置里单独增删，不受雷达/维修黑名单影响。
     */
    public static final List<String> DEFAULT_ACTIVE_DEFENSE_BLACKLIST = List.of(
            "superbwarfare:a_10a", "superbwarfare:ac_130h", "superbwarfare:ah_6",
            "superbwarfare:air_sheep", "superbwarfare:annihilator", "superbwarfare:bl_132",
            "superbwarfare:drone", "superbwarfare:happiest_ghast", "superbwarfare:hpj_11",
            "superbwarfare:j_16", "superbwarfare:ju_87", "superbwarfare:kirov",
            "superbwarfare:kv_16", "superbwarfare:laser_tower", "superbwarfare:mi_28",
            "superbwarfare:mk_42", "superbwarfare:mle_1934", "superbwarfare:mortar",
            "superbwarfare:sodayo_pick_up", "superbwarfare:sodayo_pick_up_hmg",
            "superbwarfare:sodayo_pick_up_rocket", "superbwarfare:sodayo_pick_up_tow",
            "superbwarfare:speedboat", "superbwarfare:tiny_speedboat", "superbwarfare:tom_6",
            "superbwarfare:tow", "superbwarfare:truck", "superbwarfare:type_63",
            "superbwarfare:vehicle_assembling_table", "superbwarfare:waveforce_tower",
            "superbwarfare:wheel_chair"
    );

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue MAX_LOAD_DISTANCE;
    public static final ForgeConfigSpec.IntValue MAX_VISIBLE_DISTANCE;
    public static final ForgeConfigSpec.IntValue HIGHLIGHT_DISTANCE;
    public static final ForgeConfigSpec.IntValue MAX_MARKS_PER_PLAYER;
    public static final ForgeConfigSpec.IntValue RADAR_PASSIVE_RANGE;
    public static final ForgeConfigSpec.IntValue RADAR_ACTIVE_RANGE;
    public static final ForgeConfigSpec.IntValue RADAR_PASSIVE_INTERVAL_SECONDS;
    public static final ForgeConfigSpec.IntValue RADAR_ACTIVE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue RADAR_PASSIVE_HIGHLIGHT_SECONDS;
    public static final ForgeConfigSpec.IntValue RADAR_ACTIVE_HIGHLIGHT_SECONDS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> RADAR_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> INTERCEPTION_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ACTIVE_DEFENSE_BLACKLIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> REPAIR_TOOL_BLACKLIST;
    public static final ForgeConfigSpec.IntValue ACTIVE_DEFENSE_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue ACTIVE_DEFENSE_DURATION_SECONDS;
    public static final ForgeConfigSpec.BooleanValue ACTIVE_DEFENSE_CONSUMES_INTERCEPTORS;
    public static final ForgeConfigSpec.IntValue REPAIR_TOOL_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.IntValue REPAIR_TOOL_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue REPAIR_HEAL_PERCENT;
    public static final ForgeConfigSpec.DoubleValue REPAIR_MAX_HEAL_AMOUNT;
    public static final ForgeConfigSpec.BooleanValue REPAIR_CONSUMES_MATERIALS;
    public static final ForgeConfigSpec.BooleanValue REPAIR_INTERRUPT_ON_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue ACTIVE_DEFENSE_REPAIR_MUTUALLY_EXCLUSIVE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Remote Strike settings / 远程打击设置").push("remote_strike");
        MAX_LOAD_DISTANCE = builder
                .comment("Maximum distance in blocks between a player and a marked target for the target to stay loaded.",
                        "玩家与被标记目标之间允许保持加载的最大距离（单位：格）。")
                .defineInRange("maxLoadDistance", DEFAULT_MAX_LOAD_DISTANCE,
                        MIN_MAX_LOAD_DISTANCE, MAX_MAX_LOAD_DISTANCE);
        MAX_VISIBLE_DISTANCE = builder
                .comment("Maximum distance in blocks at which a marked target is visible to the player who marked it.",
                        "Marked targets beyond the render distance are kept visible up to this distance.",
                        "The effective value is also limited by maxLoadDistance because an unloaded entity cannot be shown.",
                        "玩家能看到自己标记目标的最大距离（单位：格）。超出渲染距离的标记目标在该距离内仍然可见。",
                        "实际生效值同时受 maxLoadDistance 限制：超过最大加载距离的实体不会被强制加载，也就无法显示。")
                .defineInRange("maxVisibleDistance", DEFAULT_MAX_VISIBLE_DISTANCE,
                        MIN_MAX_VISIBLE_DISTANCE, MAX_MAX_VISIBLE_DISTANCE);
        HIGHLIGHT_DISTANCE = builder
                .comment("Maximum distance in blocks at which a marked target is highlighted (glowing outline) for the player who marked it.",
                        "Only targets that are loaded and visible to the marker can be highlighted. Set to 0 to disable highlighting.",
                        "玩家看到自己标记目标高亮（发光轮廓）的最大距离（单位：格）。只有已加载且对标记玩家可见的目标才能被高亮，设为 0 可关闭高亮。",
                        "实际生效值不超过最大可见距离 maxVisibleDistance。")
                .defineInRange("highlightDistance", DEFAULT_HIGHLIGHT_DISTANCE,
                        MIN_HIGHLIGHT_DISTANCE, MAX_HIGHLIGHT_DISTANCE);
        MAX_MARKS_PER_PLAYER = builder
                .comment("Maximum number of targets a player can mark at the same time.",
                        "每位玩家同时可以标记的最大目标数量。")
                .defineInRange("maxMarksPerPlayer", DEFAULT_MAX_MARKS, 1, 64);
        builder.pop();
        builder.comment("Vehicle radar settings / 载具雷达设置").push("vehicle_radar");
        RADAR_PASSIVE_RANGE = builder
                .comment("Scan range in blocks for passive radar mode. Default: 300 blocks.",
                        "载具雷达被动模式每次自动扫描的范围，默认 300 格。")
                .defineInRange("passiveScanRange", DEFAULT_RADAR_PASSIVE_RANGE,
                        MIN_RADAR_RANGE, MAX_RADAR_RANGE);
        RADAR_ACTIVE_RANGE = builder
                .comment("Scan range in blocks for active radar mode. Default: 512 blocks.",
                        "载具雷达主动模式手动扫描的范围，默认 512 格。")
                .defineInRange("activeScanRange", DEFAULT_RADAR_ACTIVE_RANGE,
                        MIN_RADAR_RANGE, MAX_RADAR_RANGE);
        RADAR_PASSIVE_INTERVAL_SECONDS = builder
                .comment("How often passive radar scans, in seconds. Default: 3 seconds.",
                        "被动模式每隔多少秒自动扫描一次，默认 3 秒。")
                .defineInRange("passiveScanIntervalSeconds", DEFAULT_RADAR_PASSIVE_INTERVAL_SECONDS,
                        MIN_RADAR_SECONDS, MAX_RADAR_SECONDS);
        RADAR_ACTIVE_COOLDOWN_SECONDS = builder
                .comment("Cooldown between active radar scans, in seconds. Default: 3 seconds.",
                        "主动模式每次手动扫描后的冷却时间，默认 3 秒。")
                .defineInRange("activeScanCooldownSeconds", DEFAULT_RADAR_ACTIVE_COOLDOWN_SECONDS,
                        MIN_RADAR_SECONDS, MAX_RADAR_SECONDS);
        RADAR_PASSIVE_HIGHLIGHT_SECONDS = builder
                .comment("How long entities found by a passive scan stay visible and highlighted, in seconds. Default: 3 seconds.",
                        "被动模式扫描到的实体保持可见并高亮的时间，默认 3 秒。")
                .defineInRange("passiveHighlightSeconds", DEFAULT_RADAR_PASSIVE_HIGHLIGHT_SECONDS,
                        MIN_RADAR_SECONDS, MAX_RADAR_SECONDS);
        RADAR_ACTIVE_HIGHLIGHT_SECONDS = builder
                .comment("How long entities found by an active scan stay visible and highlighted, in seconds. Default: 10 seconds.",
                        "主动模式扫描到的实体保持可见并高亮的时间，默认 10 秒。")
                .defineInRange("activeHighlightSeconds", DEFAULT_RADAR_ACTIVE_HIGHLIGHT_SECONDS,
                        MIN_RADAR_SECONDS, MAX_RADAR_SECONDS);
        RADAR_BLACKLIST = builder
                .comment("Vehicle IDs that are NOT allowed to install the Vehicle Radar component (blacklist).",
                        "Format: \"namespace:path\" (e.g. \"superbwarfare:type_63\"); a bare path is also accepted for Superb Warfare vehicles.",
                        "Default: civilian/joke/low-armament vehicles, hand-pulled rocket artillery type_63, unmanned defense towers, and the TOW launcher; happiest_ghast is allowed.",
                        "不可以安装载具雷达的载具 ID 黑名单。格式为 \"命名空间:路径\"（如 \"superbwarfare:type_63\"），卓越前线载具也可只写短 ID。",
                        "默认：民用/整活/武备不足载具、手拉式多管火箭炮 type_63、不能坐人的防御塔、空间不足的固定 TOW；happiest_ghast 作为飞行载具允许。")
                .defineListAllowEmpty("radarBlacklist", DEFAULT_RADAR_BLACKLIST,
                        value -> value instanceof String);
        builder.pop();
        builder.comment("Active defense settings / 主动防御设置").push("active_defense");
        INTERCEPTION_WHITELIST = builder
                .comment("Entity IDs that active defense may intercept as incoming ammunition (whitelist).",
                        "Default: both RPG rockets, small/medium rockets, and all Superb Warfare missiles (including AGM-65 and Kh-39).",
                        "Active defense detonates whitelisted projectiles in mid-air using their own explosion. Short IDs without namespace are matched against superbwarfare:ammo.",
                        "主动防御可以拦截的弹药实体 ID 白名单。默认包括 RPG 两种火箭弹、小型/中型火箭弹，以及全部卓越前线导弹（含 AGM-65、Kh-39）。",
                        "命中后会让弹药按自身爆炸参数在空中爆炸并移除；不在此列表中的弹药不会被主动防御拦截（C4 与无人机另有专门判定）。")
                .defineListAllowEmpty("interceptionWhitelist", DEFAULT_INTERCEPTION_WHITELIST,
                        value -> value instanceof String);
        ACTIVE_DEFENSE_BLACKLIST = builder
                .comment("Vehicle IDs that are NOT allowed to install Active Defense (independent blacklist).",
                        "Default = all vehicles except the 12 movable ground main combat vehicles that were eligible before this config existed.",
                        "Format: \"namespace:path\" or a bare Superb Warfare path. Remove an ID here to allow it, or add one to forbid it.",
                        "不可以安装主动防御的载具 ID 黑名单（独立配置，不影响雷达/维修工具）。",
                        "默认等于 r15 中除12辆可移动地面主战类之外的全部其它载具；可在此单独增删，例如把 happiest_ghast 移出即可允许它安装主动防御。")
                .defineListAllowEmpty("activeDefenseBlacklist", DEFAULT_ACTIVE_DEFENSE_BLACKLIST,
                        value -> value instanceof String);
        ACTIVE_DEFENSE_COOLDOWN_SECONDS = builder
                .comment("Active Defense cooldown time in seconds. Default: 30.",
                        "主动防御冷却时间（秒），默认 30 秒。")
                .defineInRange("cooldownSeconds", 30, 0, 3600);
        ACTIVE_DEFENSE_DURATION_SECONDS = builder
                .comment("How long an Active Defense activation stays effective after pressing the key, in seconds. Default: 8.",
                        "主动防御开启后持续生效时间（秒），默认 8 秒。")
                .defineInRange("durationSeconds", 8, 1, 3600);
        ACTIVE_DEFENSE_CONSUMES_INTERCEPTORS = builder
                .comment("Whether each Active Defense interception consumes 1 interceptor from the vehicle inventory. Default: true.",
                        "When false, interception never consumes interceptors and works with zero interceptors (creative ammo box still works as before).",
                        "主动防御每次拦截是否消耗载具物品栏中的1发拦截弹。默认 true；设为 false 时不会消耗拦截弹，没有拦截弹也可以拦截。")
                .define("consumeInterceptors", true);
        builder.pop();
        builder.comment("Repair tool settings / 维修工具设置").push("repair_tool");
        REPAIR_TOOL_BLACKLIST = builder
                .comment("Vehicle IDs that are NOT allowed to install the Repair Tool (independent blacklist).",
                        "Default is the same set as the default Vehicle Radar blacklist; can be adjusted separately.",
                        "Format: \"namespace:path\" or a bare Superb Warfare path.",
                        "不可以安装维修工具的载具 ID 黑名单（独立配置，不影响雷达/主动防御）。",
                        "默认与雷达默认黑名单相同，但之后可分别调整；格式同雷达黑名单。")
                .defineListAllowEmpty("repairToolBlacklist", DEFAULT_RADAR_BLACKLIST,
                        value -> value instanceof String);
        REPAIR_TOOL_COOLDOWN_SECONDS = builder
                .comment("Repair Tool cooldown time in seconds. Default: 30.",
                        "维修工具冷却时间（秒），默认 30 秒。")
                .defineInRange("cooldownSeconds", 30, 0, 3600);
        REPAIR_TOOL_DURATION_SECONDS = builder
                .comment("How long the Repair Tool takes to restore its total healing amount, in seconds. Default: 8.",
                        "维修工具完成本次总恢复量所需的维修时长（秒），默认 8 秒。",
                        "总恢复量会在这段时间内匀速恢复。")
                .defineInRange("durationSeconds", 8, 1, 3600);
        REPAIR_HEAL_PERCENT = builder
                .comment("Total repair amount per use as a percentage of the vehicle's maximum durability. Default: 25 (%).",
                        "单次维修恢复的载具最大耐久百分比，默认 25（即 25%）。")
                .defineInRange("healPercent", 25.0D, 0.0D, 100.0D);
        REPAIR_MAX_HEAL_AMOUNT = builder
                .comment("Maximum total durability restored by one repair use, in durability points. Default: 150.",
                        "Set to 0 to disable the cap and heal only by healPercent of max durability.",
                        "单次维修的总恢复量最大值（耐久点数），默认 150 点；设为 0 表示不设上限，仅按 healPercent 计算。",
                        "实际总恢复量 = min(载具最大耐久 × healPercent / 100, maxHealAmount)，总恢复量在5秒内匀速恢复。")
                .defineInRange("maxHealAmount", 150.0D, 0.0D, 1_000_000.0D);
        REPAIR_CONSUMES_MATERIALS = builder
                .comment("Whether using the Repair Tool consumes 1 matching armor repair material. Default: true.",
                        "Creative Ammo Boxes can always substitute for any repair material when this is true.",
                        "使用维修工具是否消耗1个对应类型的维修材料。默认 true；为 false 时不需要也不消耗材料。",
                        "为 true 时，载具上的创造模式弹药盒可以替代任意维修材料。")
                .define("consumeMaterials", true);
        REPAIR_INTERRUPT_ON_DAMAGE = builder
                .comment("Whether taking damage (health loss) during an active repair interrupts the remaining healing. Default: false.",
                        "When true, the repair stops healing on the next tick after the vehicle loses health; its cooldown still runs normally.",
                        "维修生效期间载具受击掉血是否会打断维修（停止后续治疗）。默认 false（不打断）。",
                        "设为 true 时，载具在维修期间掉血会立刻中止剩余治疗；冷却仍照常计算。")
                .define("interruptOnDamage", false);
        builder.pop();
        builder.comment("Cross-component settings / 跨组件设置").push("components");
        ACTIVE_DEFENSE_REPAIR_MUTUALLY_EXCLUSIVE = builder
                .comment("Whether Active Defense and Repair Tool are mutually exclusive on the same vehicle. Default: false.",
                        "When true, a vehicle cannot install both at once (placing the second is rejected).",
                        "If both were already installed when enabling this, both become inactive until one is removed.",
                        "同一辆载具上的主动防御与维修工具组件是否互斥。默认 false（可同时安装）。",
                        "设为 true 时，已装其中一种就不能再装另一种；若启用时车上已同时存在两种，则两者都暂不生效，拆掉其中一个后另一个恢复可用。")
                .define("activeDefenseRepairMutuallyExclusive", false);
        builder.pop();
        SPEC = builder.build();
    }

    private RemoteStrikeConfig() {
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC,
                "superbwarfare_vehicle_addons-server.toml");
    }

    public static int maxLoadDistance() {
        return MAX_LOAD_DISTANCE.get();
    }

    public static int maxVisibleDistance() {
        return MAX_VISIBLE_DISTANCE.get();
    }

    /**
     * 实际生效的最大可见距离：不超过最大加载距离。
     * 大于加载距离的实体不会被标记票据强制加载，因此没有可显示的客户端实体。
     */
    public static int effectiveMaxVisibleDistance() {
        return Math.min(maxVisibleDistance(), maxLoadDistance());
    }

    public static int highlightDistance() {
        return HIGHLIGHT_DISTANCE.get();
    }

    /**
     * 实际生效的最大高亮距离：不超过实际最大可见距离。
     * 客户端拿不到超过可见距离的标记实体，因此高亮范围不可能比可见范围更远。
     */
    public static int effectiveHighlightDistance() {
        return Math.min(highlightDistance(), effectiveMaxVisibleDistance());
    }

    public static int maxMarksPerPlayer() {
        return MAX_MARKS_PER_PLAYER.get();
    }

    public static int radarPassiveRange() {
        return RADAR_PASSIVE_RANGE.get();
    }

    public static int radarActiveRange() {
        return RADAR_ACTIVE_RANGE.get();
    }

    public static int radarPassiveIntervalTicks() {
        return RADAR_PASSIVE_INTERVAL_SECONDS.get() * 20;
    }

    public static int radarActiveCooldownTicks() {
        return RADAR_ACTIVE_COOLDOWN_SECONDS.get() * 20;
    }

    public static int radarPassiveHighlightTicks() {
        return RADAR_PASSIVE_HIGHLIGHT_SECONDS.get() * 20;
    }

    public static int radarActiveHighlightTicks() {
        return RADAR_ACTIVE_HIGHLIGHT_SECONDS.get() * 20;
    }

    /** 载具雷达扫描到的实体最多需要被追踪到多远（以最大扫描范围为准，另加一段活动余量）。 */
    public static int radarTrackingRange() {
        return Math.max(radarPassiveRange(), radarActiveRange());
    }

    /**
     * 配置黑名单判断：条目可用完整 ID（namespace:path），也可对卓越前线载具只写短 ID（如 type_63）。
     * 未配置或不是载具 ID 的条目会被忽略；若传给 null 则视为允许。
     */
    public static boolean isRadarBlacklisted(@Nullable ResourceLocation entityId) {
        return matchesEntityList(RADAR_BLACKLIST.get(), entityId);
    }

    public static boolean isInterceptionWhitelisted(@Nullable ResourceLocation entityId) {
        return matchesEntityList(INTERCEPTION_WHITELIST.get(), entityId);
    }

    public static boolean isActiveDefenseBlacklisted(@Nullable ResourceLocation entityId) {
        return matchesEntityList(ACTIVE_DEFENSE_BLACKLIST.get(), entityId);
    }

    public static boolean isRepairToolBlacklisted(@Nullable ResourceLocation entityId) {
        return matchesEntityList(REPAIR_TOOL_BLACKLIST.get(), entityId);
    }

    public static int activeDefenseCooldownSeconds() {
        return ACTIVE_DEFENSE_COOLDOWN_SECONDS.get();
    }

    public static int activeDefenseDurationSeconds() {
        return ACTIVE_DEFENSE_DURATION_SECONDS.get();
    }

    public static boolean activeDefenseConsumesInterceptors() {
        return ACTIVE_DEFENSE_CONSUMES_INTERCEPTORS.get();
    }

    public static int repairCooldownSeconds() {
        return REPAIR_TOOL_COOLDOWN_SECONDS.get();
    }

    public static int repairDurationSeconds() {
        return REPAIR_TOOL_DURATION_SECONDS.get();
    }

    public static double repairHealPercent() {
        return REPAIR_HEAL_PERCENT.get();
    }

    public static double repairMaxHealAmount() {
        return REPAIR_MAX_HEAL_AMOUNT.get();
    }

    public static boolean repairConsumesMaterials() {
        return REPAIR_CONSUMES_MATERIALS.get();
    }

    public static boolean repairInterruptOnDamage() {
        return REPAIR_INTERRUPT_ON_DAMAGE.get();
    }

    public static boolean activeDefenseRepairMutuallyExclusive() {
        return ACTIVE_DEFENSE_REPAIR_MUTUALLY_EXCLUSIVE.get();
    }

    private static boolean matchesEntityList(List<? extends String> entries, @Nullable ResourceLocation entityId) {
        if (entityId == null) {
            return false;
        }
        String full = entityId.toString();
        String path = entityId.getPath();
        for (Object raw : entries) {
            if (!(raw instanceof String entry)) {
                continue;
            }
            String value = entry.trim().toLowerCase(java.util.Locale.ROOT);
            if (value.isEmpty()) {
                continue;
            }
            if (value.equals(full) || (!value.contains(":") && value.equals(path))) {
                return true;
            }
        }
        return false;
    }

    public static void setMaxLoadDistance(int value) {
        int clamped = Math.max(MIN_MAX_LOAD_DISTANCE, Math.min(MAX_MAX_LOAD_DISTANCE, value));
        MAX_LOAD_DISTANCE.set(clamped);
        SPEC.save();
    }

    public static void setMaxVisibleDistance(int value) {
        int clamped = Math.max(MIN_MAX_VISIBLE_DISTANCE, Math.min(MAX_MAX_VISIBLE_DISTANCE, value));
        MAX_VISIBLE_DISTANCE.set(clamped);
        SPEC.save();
    }

    public static void setHighlightDistance(int value) {
        int clamped = Math.max(MIN_HIGHLIGHT_DISTANCE, Math.min(MAX_HIGHLIGHT_DISTANCE, value));
        HIGHLIGHT_DISTANCE.set(clamped);
        SPEC.save();
    }
}
