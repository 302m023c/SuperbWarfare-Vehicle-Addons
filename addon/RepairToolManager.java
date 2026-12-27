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
package cn.blockforge.generated.safeimpactmode.addon;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 载具组件「维修工具」的服务端逻辑。
 *
 * <ul>
 *     <li>按插件键（默认 End）使用；5 秒（100 tick）内恢复载具最大耐久的 25%；</li>
 *     <li>冷却 30 秒（600 tick）；状态和冷却都绑定到载具 UUID，不依赖乘员继续留在车上；</li>
 *     <li>只有可安装载具雷达的卓越前线载具/炮塔才允许安装维修工具。</li>
 * </ul>
 */
public final class RepairToolManager {

    public static final int DURATION_TICKS = 8 * 20;
    public static final int COOLDOWN_TICKS = 30 * 20;
    public static final float HEAL_FRACTION = 0.25F;

    private static final Map<UUID, RepairState> STATES = new HashMap<>();

    private static final class RepairState {
        ResourceKey<Level> dimension;
        long activeUntil;
        long cooldownEnd;
        long lastHealTick;
        float healPerTick;
        float remainingHeal;
        float lastObservedHealth;
    }

    private RepairToolManager() {
    }

    /** 维修材料分类：重型装甲 / 轻型装甲 / 飞行载具。 */
    public enum ArmorClass {
        HEAVY,
        LIGHT,
        FLIGHT
    }

    private static long now(MinecraftServer server) {
        return (long) server.getTickCount();
    }

    /** 维修工具键：请求对当前骑乘的载具开始维修。 */
    public static void use(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Entity vehicle = VehicleAddonManager.getRiddenSuperbVehicle(player);
        if (vehicle == null) {
            feedback(player, "repair_tool.feedback.need_vehicle");
            return;
        }
        if (!VehicleAddonManager.canInstallRepairTool(vehicle)
                || !VehicleAddonManager.hasInstalledRepairTool(vehicle)) {
            feedback(player, "repair_tool.feedback.need_component");
            return;
        }
        long currentTick = now(server);
        RepairState state = STATES.get(vehicle.getUUID());
        if (state != null && currentTick < state.activeUntil) {
            feedback(player, "repair_tool.feedback.running", formatTicks(state.activeUntil - currentTick));
            return;
        }
        if (state != null && currentTick < state.cooldownEnd) {
            feedback(player, "repair_tool.feedback.cooldown", formatTicks(state.cooldownEnd - currentTick));
            return;
        }
        if (RemoteStrikeConfig.repairConsumesMaterials() && !hasCreativeAmmoBox(vehicle)) {
            ArmorClass armorClass = armorClass(vehicle);
            Item material = materialFor(armorClass);
            if (!consumeMaterial(vehicle, player, material)) {
                feedback(player, "repair_tool.feedback.missing_material",
                        Component.translatable(material.getDescriptionId()));
                return;
            }
        }
        RepairState started = new RepairState();
        started.dimension = vehicle.level().dimension();
        int durationTicks = Math.max(1, RemoteStrikeConfig.repairDurationSeconds() * 20);
        started.activeUntil = currentTick + durationTicks;
        started.cooldownEnd = currentTick
                + Math.max(0L, (long) RemoteStrikeConfig.repairCooldownSeconds() * 20L);
        started.lastHealTick = currentTick - 1;
        VehicleEntity superb = (VehicleEntity) (Object) vehicle;
        float maxHealth = superb.getMaxHealth();
        double totalHeal = maxHealth * RemoteStrikeConfig.repairHealPercent() / 100.0D;
        double cap = RemoteStrikeConfig.repairMaxHealAmount();
        if (cap > 0.0D) {
            totalHeal = Math.min(totalHeal, cap);
        }
        started.remainingHeal = (float) Math.max(0.0D, totalHeal);
        started.healPerTick = started.remainingHeal / (float) durationTicks;
        started.lastObservedHealth = superb.getHealth();
        STATES.put(vehicle.getUUID(), started);
        feedback(player, "repair_tool.feedback.activated",
                String.valueOf(RemoteStrikeConfig.repairDurationSeconds()),
                String.format(Locale.ROOT, "%.1f", started.remainingHeal),
                String.valueOf(RemoteStrikeConfig.repairCooldownSeconds()));
        VehicleAbilitySync.syncVehicle(vehicle);
    }

    /**
     * 重型装甲：所有 VehicleType.TANK，以及 annihilator（歼灭者能量炮）。
     * 飞行载具：AIRPLANE / HELICOPTER / AIRSHIP / DRONE。
     * 其余（APC、AA、Artillery、Car、Boat、Defense 等）为轻型装甲。
     */
    public static ArmorClass armorClass(Entity vehicle) {
        if ((Object) vehicle instanceof VehicleEntity superb) {
            try {
                ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
                if (id != null && "annihilator".equals(id.getPath())) {
                    return ArmorClass.HEAVY;
                }
                DefaultVehicleData data = superb.computed();
                if (data != null && data.getType() != null) {
                    VehicleType type = data.getType();
                    switch (type) {
                        case TANK:
                            return ArmorClass.HEAVY;
                        case AIRPLANE:
                        case HELICOPTER:
                        case AIRSHIP:
                        case DRONE:
                            return ArmorClass.FLIGHT;
                        default:
                            return ArmorClass.LIGHT;
                    }
                }
            } catch (RuntimeException | LinkageError ignored) {
                // 无法读取数据时归为轻型装甲，至少不会导致崩溃。
            }
        }
        return ArmorClass.LIGHT;
    }

    public static Item materialFor(ArmorClass armorClass) {
        return switch (armorClass) {
            case HEAVY -> VehicleAddons.HEAVY_ARMOR_REPAIR_MATERIAL.get();
            case FLIGHT -> VehicleAddons.FLIGHT_VEHICLE_REPAIR_MATERIAL.get();
            default -> VehicleAddons.LIGHT_ARMOR_REPAIR_MATERIAL.get();
        };
    }

    /** 先从载具自身物品栏扣除 1 个对应维修材料；若没有，再从使用者的玩家背包（含副手）扣除。 */
    private static boolean consumeMaterial(Entity vehicle, ServerPlayer player, Item material) {
        if ((Object) vehicle instanceof VehicleEntity superb) {
            try {
                VehicleContainerHandler inventory = superb.getInventory();
                if (inventory != null) {
                    for (int i = 0; i < inventory.getSlots(); i++) {
                        ItemStack stack = inventory.getStackInSlot(i);
                        if (!stack.isEmpty() && stack.is(material)) {
                            ItemStack removed = inventory.extractItem(i, 1, false);
                            if (!removed.isEmpty()) {
                                return true;
                            }
                        }
                    }
                }
            } catch (RuntimeException | LinkageError ignored) {
                // 继续尝试玩家背包。
            }
        }
        Inventory playerInventory = player.getInventory();
        for (ItemStack stack : playerInventory.items) {
            if (!stack.isEmpty() && stack.is(material)) {
                stack.shrink(1);
                playerInventory.setChanged();
                return true;
            }
        }
        for (ItemStack stack : playerInventory.offhand) {
            if (!stack.isEmpty() && stack.is(material)) {
                stack.shrink(1);
                playerInventory.setChanged();
                return true;
            }
        }
        return false;
    }

    /** 创造模式弹药盒可以替代任意维修材料，且自身不会被消耗。 */
    private static boolean hasCreativeAmmoBox(Entity vehicle) {
        if ((Object) vehicle instanceof VehicleEntity superb) {
            try {
                return superb.hasCreativeAmmoBoxCached();
            } catch (RuntimeException | LinkageError ignored) {
                return false;
            }
        }
        return false;
    }

    public static void onServerTick(MinecraftServer server) {
        if (STATES.isEmpty()) {
            return;
        }
        long currentTick = now(server);
        Iterator<Map.Entry<UUID, RepairState>> iterator = STATES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, RepairState> entry = iterator.next();
            RepairState state = entry.getValue();
            if (currentTick >= state.cooldownEnd && currentTick >= state.activeUntil) {
                iterator.remove();
                continue;
            }
            ServerLevel level = server.getLevel(state.dimension);
            if (level == null) {
                iterator.remove();
                continue;
            }
            Entity vehicle = level.getEntity(entry.getKey());
            if (vehicle == null || vehicle.isRemoved() || !vehicle.isAlive()
                    || !VehicleAddonManager.canInstallRepairTool(vehicle)
                    || !VehicleAddonManager.hasInstalledRepairTool(vehicle)) {
                iterator.remove();
                continue;
            }
            VehicleEntity superb = (VehicleEntity) (Object) vehicle;
            float currentHealth = superb.getHealth();
            if (currentTick < state.activeUntil && RemoteStrikeConfig.repairInterruptOnDamage()
                    && currentHealth < state.lastObservedHealth - 0.0001F) {
                // 受击掉血：中止剩余治疗，但保留冷却状态（不可立即再次维修）。
                state.activeUntil = currentTick;
                state.remainingHeal = 0.0F;
                state.lastObservedHealth = currentHealth;
                for (Entity passenger : vehicle.getPassengers()) {
                    if (passenger instanceof ServerPlayer serverPlayer) {
                        feedback(serverPlayer, "repair_tool.feedback.interrupted");
                    }
                }
                continue;
            }
            if (currentTick >= state.activeUntil) {
                // 如果因激活时刻与 tick 处理的先后关系少了几 tick，在结束前补齐剩余的25%总量。
                if (state.remainingHeal > 0.0F) {
                    superb.heal(state.remainingHeal);
                    state.remainingHeal = 0.0F;
                }
                continue;
            }
            if (currentTick != state.lastHealTick && state.remainingHeal > 0.0F) {
                float healAmount = Math.min(state.healPerTick, state.remainingHeal);
                superb.heal(healAmount);
                state.remainingHeal -= healAmount;
                state.lastHealTick = currentTick;
            }
            state.lastObservedHealth = superb.getHealth();
        }
    }

    public static int activeRemainingTicks(@Nullable Entity vehicle, long currentTick) {
        if (vehicle == null) {
            return 0;
        }
        RepairState state = STATES.get(vehicle.getUUID());
        if (state == null) {
            return 0;
        }
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, state.activeUntil - currentTick));
    }

    public static int cooldownRemainingTicks(@Nullable Entity vehicle, long currentTick) {
        if (vehicle == null) {
            return 0;
        }
        RepairState state = STATES.get(vehicle.getUUID());
        if (state == null) {
            return 0;
        }
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, state.cooldownEnd - currentTick));
    }

    private static String formatTicks(long ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0D);
    }

    private static void feedback(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }
}
