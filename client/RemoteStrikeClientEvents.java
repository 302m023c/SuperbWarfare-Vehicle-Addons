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
package cn.blockforge.generated.safeimpactmode.client;

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.network.MarkTargetMessage;
import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.network.VehicleRadarMessage;
import cn.blockforge.generated.safeimpactmode.strike.VehicleRelations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 客户端快捷键处理：按下标记 / 取消标记键时，沿视线找一个实体发给服务端。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID, value = Dist.CLIENT)
public final class RemoteStrikeClientEvents {

    /** 视线选取范围（客户端实际只能看到已同步的实体，这里给一个足够大的上限）。 */
    private static final double MARK_RANGE = 512.0;

    private RemoteStrikeClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        while (RemoteStrikeKeybinds.MARK_TARGET.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                handleKey(minecraft, true);
            }
        }
        while (RemoteStrikeKeybinds.UNMARK_TARGET.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                handleKey(minecraft, false);
            }
        }
        while (RemoteStrikeKeybinds.OPEN_TARGETS.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                minecraft.setScreen(new MarkedTargetsScreen());
            }
        }
        // 载具雷达：模式键循环 关闭 → 被动 → 主动 → 关闭；扫描键只在主动模式下触发手动扫描。
        while (RemoteStrikeKeybinds.RADAR_MODE.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                SafeModeNetwork.sendToServer(new VehicleRadarMessage(VehicleRadarMessage.ACTION_CYCLE));
            }
        }
        while (RemoteStrikeKeybinds.RADAR_SCAN.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                SafeModeNetwork.sendToServer(new VehicleRadarMessage(VehicleRadarMessage.ACTION_SCAN));
            }
        }
        if (minecraft.player == null || minecraft.level == null) {
            ClientRadar.reset();
            ClientVehicleAbilities.reset();
        } else {
            ClientRadar.tick();
            ClientVehicleAbilities.tick();
        }
    }

    private static void handleKey(Minecraft minecraft, boolean mark) {
        Entity target = findTarget(minecraft);
        if (target == null) {
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(
                        Component.translatable("remote_strike.feedback.no_target"), true);
            }
            return;
        }
        SafeModeNetwork.sendToServer(new MarkTargetMessage(target.getId(), mark));
    }

    private static Entity findTarget(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.level == null) {
            return null;
        }
        Entity player = minecraft.player;
        // 以实际渲染使用的摄像机为准：第三人称、载具自定义摄像机（例如卓越前线 AH-6 的
        // AircraftCameraPos）的位置/朝向和玩家眼睛并不相同，用眼睛位置发出的射线会和准星错位。
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 start;
        Vec3 view;
        if (camera.isInitialized()) {
            start = camera.getPosition();
            Vector3f look = camera.getLookVector();
            view = new Vec3(look.x, look.y, look.z);
            if (view.lengthSqr() < 1.0E-6D) {
                view = player.getViewVector(1.0F);
            } else {
                view = view.normalize();
            }
        } else {
            start = player.getEyePosition(1.0F);
            view = player.getViewVector(1.0F);
        }
        Vec3 end = start.add(view.scale(MARK_RANGE));
        // 不再只取最近的一个命中：先收集射线上所有命中的实体，按距离排序，再依次跳过
        // 非标记候选和「自身骑乘的载具」相关实体，最终取第一个可以标记的目标。
        // 这样即使自己的载具由多个实体零件/座位组成、或先命中的是自身载具，也能继续向后找。
        AABB box = new AABB(start, end).inflate(4.0);
        List<EntityHitResult> hits = new ArrayList<>();
        for (Entity candidate : minecraft.level.getEntities(player, box, entity -> true)) {
            AABB bounds = candidate.getBoundingBox().inflate(candidate.getPickRadius());
            Optional<Vec3> clip = bounds.clip(start, end);
            if (clip.isPresent()) {
                double distanceSq = start.distanceToSqr(clip.get());
                if (distanceSq < MARK_RANGE * MARK_RANGE) {
                    hits.add(new EntityHitResult(candidate, clip.get()));
                }
            }
        }
        hits.sort(Comparator.comparingDouble(hit -> start.distanceToSqr(hit.getLocation())));
        for (EntityHitResult hit : hits) {
            Entity candidate = hit.getEntity();
            if (isMarkableTarget(player, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isMarkableTarget(Entity player, Entity entity) {
        return entity != null
                && entity != player
                && !entity.isSpectator()
                && entity.isPickable()
                && entity.isAlive()
                && !VehicleRelations.isOwnVehicleRelated(player, entity);
    }
}
