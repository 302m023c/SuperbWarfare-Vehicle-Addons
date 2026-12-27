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

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.UUID;

/**
 * 一条“被标记的目标”记录。
 *
 * <p>持久化字段（拥有者、实体 UUID、维度、最后已知坐标、名称）会写入存档；
 * 其余字段是服务端运行时状态（区块票据、加载状态等），不写入存档。
 */
public final class MarkedTarget {

    public static final byte STATUS_OUT_OF_RANGE = 0;
    public static final byte STATUS_LOADING = 1;
    public static final byte STATUS_LOADED = 2;
    public static final byte STATUS_MISSING = 3;

    private static final String TAG_OWNER = "Owner";
    private static final String TAG_ENTITY = "Entity";
    private static final String TAG_DIMENSION = "Dimension";
    private static final String TAG_X = "X";
    private static final String TAG_Y = "Y";
    private static final String TAG_Z = "Z";
    private static final String TAG_NAME = "Name";

    public final UUID ownerId;
    public final UUID entityId;
    public ResourceLocation dimensionId;
    public double x;
    public double y;
    public double z;
    /** 目标显示名称的 JSON 文本（保留翻译键，客户端按自己的语言显示）。 */
    public String nameJson;

    // ---- 运行时状态（不存档） ----
    public boolean ticketActive;
    @Nullable
    public ResourceKey<Level> ticketDimension;
    @Nullable
    public ChunkPos ticketChunk;
    public int missingTicks;
    public byte status = STATUS_LOADING;

    private transient Component cachedName;
    private transient String cachedNameJson;

    public MarkedTarget(UUID ownerId, UUID entityId, ResourceLocation dimensionId,
                        double x, double y, double z, String nameJson) {
        this.ownerId = ownerId;
        this.entityId = entityId;
        this.dimensionId = dimensionId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.nameJson = nameJson == null ? "" : nameJson;
    }

    /** 区块票据的唯一键：同一位玩家标记同一个目标只占一张票据。 */
    public String ticketKey() {
        return ownerId + ":" + entityId;
    }

    public ResourceKey<Level> dimensionKey() {
        return ResourceKey.create(Registries.DIMENSION, dimensionId);
    }

    public Component displayName() {
        if (cachedName == null || !Objects.equals(cachedNameJson, nameJson)) {
            Component parsed = null;
            if (nameJson != null && !nameJson.isEmpty()) {
                try {
                    parsed = Component.Serializer.fromJson(nameJson);
                } catch (RuntimeException ignored) {
                    parsed = null;
                }
            }
            if (parsed == null) {
                parsed = Component.translatable("remote_strike.unknown_target");
            }
            cachedName = parsed;
            cachedNameJson = nameJson;
        }
        return cachedName;
    }

    public static String statusTranslationKey(byte status) {
        return switch (status) {
            case STATUS_LOADED -> "remote_strike.status.loaded";
            case STATUS_LOADING -> "remote_strike.status.loading";
            case STATUS_MISSING -> "remote_strike.status.missing";
            default -> "remote_strike.status.out_of_range";
        };
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID(TAG_OWNER, ownerId);
        tag.putUUID(TAG_ENTITY, entityId);
        tag.putString(TAG_DIMENSION, dimensionId.toString());
        tag.putDouble(TAG_X, x);
        tag.putDouble(TAG_Y, y);
        tag.putDouble(TAG_Z, z);
        tag.putString(TAG_NAME, nameJson == null ? "" : nameJson);
        return tag;
    }

    @Nullable
    public static MarkedTarget load(CompoundTag tag) {
        if (!tag.hasUUID(TAG_OWNER) || !tag.hasUUID(TAG_ENTITY)) {
            return null;
        }
        ResourceLocation dimension = ResourceLocation.tryParse(tag.getString(TAG_DIMENSION));
        if (dimension == null) {
            dimension = Level.OVERWORLD.location();
        }
        return new MarkedTarget(
                tag.getUUID(TAG_OWNER),
                tag.getUUID(TAG_ENTITY),
                dimension,
                tag.getDouble(TAG_X),
                tag.getDouble(TAG_Y),
                tag.getDouble(TAG_Z),
                tag.getString(TAG_NAME)
        );
    }
}
