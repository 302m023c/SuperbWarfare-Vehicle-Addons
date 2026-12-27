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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 写在世界存档里的“已标记目标”数据（保存在主世界的数据目录中，所有维度共用）。
 */
public final class RemoteStrikeData extends SavedData {

    public static final String DATA_NAME = "safe_impact_mode_remote_strike";
    private static final String TAG_MARKS = "Marks";

    private final Map<UUID, List<MarkedTarget>> marksByPlayer = new LinkedHashMap<>();

    public RemoteStrikeData() {
    }

    public static RemoteStrikeData load(CompoundTag tag) {
        RemoteStrikeData data = new RemoteStrikeData();
        ListTag list = tag.getList(TAG_MARKS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            MarkedTarget mark = MarkedTarget.load(list.getCompound(i));
            if (mark != null) {
                data.addMarkInternal(mark);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (MarkedTarget mark : getAllMarks()) {
            list.add(mark.save());
        }
        tag.put(TAG_MARKS, list);
        return tag;
    }

    public List<MarkedTarget> getMarks(UUID playerId) {
        List<MarkedTarget> list = marksByPlayer.get(playerId);
        return list == null ? Collections.emptyList() : list;
    }

    @Nullable
    public MarkedTarget findMark(UUID playerId, UUID entityId) {
        List<MarkedTarget> list = marksByPlayer.get(playerId);
        if (list == null) {
            return null;
        }
        for (MarkedTarget mark : list) {
            if (mark.entityId.equals(entityId)) {
                return mark;
            }
        }
        return null;
    }

    public boolean isMarked(UUID entityId) {
        for (List<MarkedTarget> list : marksByPlayer.values()) {
            for (MarkedTarget mark : list) {
                if (mark.entityId.equals(entityId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean addMark(MarkedTarget mark) {
        List<MarkedTarget> list = marksByPlayer.computeIfAbsent(mark.ownerId, key -> new ArrayList<>());
        for (MarkedTarget existing : list) {
            if (existing.entityId.equals(mark.entityId)) {
                return false;
            }
        }
        list.add(mark);
        setDirty();
        return true;
    }

    private void addMarkInternal(MarkedTarget mark) {
        marksByPlayer.computeIfAbsent(mark.ownerId, key -> new ArrayList<>()).add(mark);
    }

    @Nullable
    public MarkedTarget removeMark(UUID playerId, UUID entityId) {
        List<MarkedTarget> list = marksByPlayer.get(playerId);
        if (list == null) {
            return null;
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).entityId.equals(entityId)) {
                MarkedTarget removed = list.remove(i);
                if (list.isEmpty()) {
                    marksByPlayer.remove(playerId);
                }
                setDirty();
                return removed;
            }
        }
        return null;
    }

    public List<MarkedTarget> removeAllMarks(UUID playerId) {
        List<MarkedTarget> removed = marksByPlayer.remove(playerId);
        if (removed == null) {
            return Collections.emptyList();
        }
        setDirty();
        return removed;
    }

    /** 返回所有标记的副本，遍历时可以安全地增删。 */
    public List<MarkedTarget> getAllMarks() {
        List<MarkedTarget> all = new ArrayList<>();
        for (List<MarkedTarget> list : marksByPlayer.values()) {
            all.addAll(list);
        }
        return all;
    }
}
