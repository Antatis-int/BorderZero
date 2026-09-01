package com.antatis.borderzero.world.storage;

import com.antatis.borderzero.BorderZero;
import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
public class OriginLockingSavedData extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DATA_ID = BorderZero.MOD_ID + "_origin_locking";
    private static final String SIDECAR_DIRECTORY = BorderZero.MOD_ID + "/origin_locking";

    private final Map<UUID, List<Entry>> pendingEntries = new HashMap<>();

    public static @NotNull OriginLockingSavedData get(@NotNull ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(OriginLockingSavedData::new, OriginLockingSavedData::load),
                DATA_ID
        );
    }

    public static @NotNull OriginLockingSavedData load(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        OriginLockingSavedData data = new OriginLockingSavedData();
        ListTag players = tag.getList("Players", Tag.TAG_COMPOUND);

        for (int i = 0; i < players.size(); i++) {
            CompoundTag playerTag = players.getCompound(i);
            if (!playerTag.hasUUID("Player")) {
                continue;
            }

            UUID playerId = playerTag.getUUID("Player");
            List<Entry> entries = data.pendingEntries.computeIfAbsent(playerId, ignored -> new ArrayList<>());
            ListTag entryTags = playerTag.getList("Entries", Tag.TAG_COMPOUND);

            for (int j = 0; j < entryTags.size(); j++) {
                Entry entry = Entry.load(entryTags.getCompound(j));
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }

        data.pendingEntries.values().removeIf(List::isEmpty);
        return data;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        ListTag players = new ListTag();

        pendingEntries.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .sorted(Comparator.comparing(entry -> entry.getKey().toString()))
                .forEach(entry -> {
                    CompoundTag playerTag = new CompoundTag();
                    playerTag.putUUID("Player", entry.getKey());

                    ListTag entryTags = new ListTag();
                    entry.getValue().stream()
                            .sorted(Comparator.comparing(Entry::key))
                            .forEach(originLockingEntry -> entryTags.add(originLockingEntry.save()));

                    playerTag.put("Entries", entryTags);
                    players.add(playerTag);
                });

        tag.put("Players", players);
        return tag;
    }

    public @NotNull List<Entry> getPending(@NotNull UUID playerId) {
        return copyEntries(pendingEntries.getOrDefault(playerId, List.of()));
    }

    public void mergePending(@NotNull UUID playerId, @NotNull Collection<Entry> entries) {
        if (entries.isEmpty()) {
            return;
        }

        List<Entry> playerEntries = pendingEntries.computeIfAbsent(playerId, ignored -> new ArrayList<>());
        Set<String> existingKeys = new HashSet<>();
        for (Entry entry : playerEntries) {
            existingKeys.add(entry.key());
        }

        boolean changed = false;
        for (Entry entry : entries) {
            if (existingKeys.add(entry.key())) {
                playerEntries.add(entry.copy());
                changed = true;
            }
        }

        if (changed) {
            setDirty();
        }
    }

    public void clearPending(@NotNull UUID playerId) {
        if (pendingEntries.remove(playerId) != null) {
            setDirty();
        }
    }

    public static @NotNull List<Entry> readSidecar(@NotNull MinecraftServer server, @NotNull UUID playerId) {
        Path file = sidecarFile(server, playerId);
        if (!Files.exists(file)) {
            return List.of();
        }

        try {
            CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            ListTag entries = tag.getList("Entries", Tag.TAG_COMPOUND);
            List<Entry> result = new ArrayList<>();

            for (int i = 0; i < entries.size(); i++) {
                Entry entry = Entry.load(entries.getCompound(i));
                if (entry != null) {
                    result.add(entry);
                }
            }

            return result;
        } catch (IOException exception) {
            LOGGER.error("Failed to read Origin Locking sidecar data for {}", playerId, exception);
            return List.of();
        }
    }

    public static boolean writeSidecar(@NotNull MinecraftServer server, @NotNull UUID playerId, @NotNull Collection<Entry> entries) {
        Path file = sidecarFile(server, playerId);

        try {
            Files.createDirectories(file.getParent());

            if (entries.isEmpty()) {
                Files.deleteIfExists(file);
                Files.deleteIfExists(tempSidecarFile(file));
                return true;
            }

            CompoundTag tag = new CompoundTag();
            tag.putUUID("Player", playerId);

            ListTag entryTags = new ListTag();
            entries.stream()
                    .sorted(Comparator.comparing(Entry::key))
                    .forEach(entry -> entryTags.add(entry.save()));
            tag.put("Entries", entryTags);

            Path tempFile = tempSidecarFile(file);
            NbtIo.writeCompressed(tag, tempFile);
            moveIntoPlace(tempFile, file);
            return true;
        } catch (IOException exception) {
            LOGGER.error("Failed to write Origin Locking sidecar data for {}", playerId, exception);
            return false;
        }
    }

    public static void deleteSidecar(@NotNull MinecraftServer server, @NotNull UUID playerId) {
        Path file = sidecarFile(server, playerId);

        try {
            Files.deleteIfExists(file);
            Files.deleteIfExists(tempSidecarFile(file));
        } catch (IOException exception) {
            LOGGER.error("Failed to delete Origin Locking sidecar data for {}", playerId, exception);
        }
    }

    public static @NotNull List<Entry> mergeEntries(@NotNull Collection<Entry> first, @NotNull Collection<Entry> second) {
        Map<String, Entry> merged = new HashMap<>();

        for (Entry entry : first) {
            merged.putIfAbsent(entry.key(), entry.copy());
        }

        for (Entry entry : second) {
            merged.putIfAbsent(entry.key(), entry.copy());
        }

        return new ArrayList<>(merged.values());
    }

    private static @NotNull List<Entry> copyEntries(@NotNull Collection<Entry> entries) {
        List<Entry> copies = new ArrayList<>();
        for (Entry entry : entries) {
            copies.add(entry.copy());
        }
        return copies;
    }

    private static @NotNull Path sidecarFile(@NotNull MinecraftServer server, @NotNull UUID playerId) {
        return server.getWorldPath(LevelResource.ROOT)
                .resolve(SIDECAR_DIRECTORY)
                .resolve(playerId + ".dat");
    }

    private static @NotNull Path tempSidecarFile(@NotNull Path file) {
        return file.resolveSibling(file.getFileName() + ".tmp");
    }

    private static void moveIntoPlace(@NotNull Path tempFile, @NotNull Path targetFile) throws IOException {
        try {
            Files.move(tempFile, targetFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static class Entry {
        private final UUID transactionId;
        private final int slot;
        private final CompoundTag stackTag;
        private final long createdGameTime;
        private final long createdRealTime;

        public Entry(
                @NotNull UUID transactionId,
                int slot,
                @NotNull ItemStack stack,
                @NotNull HolderLookup.Provider registries,
                long createdGameTime,
                long createdRealTime
        ) {
            this(transactionId, slot, (CompoundTag) stack.save(registries, new CompoundTag()), createdGameTime, createdRealTime);
        }

        private Entry(@NotNull UUID transactionId, int slot, @NotNull CompoundTag stackTag, long createdGameTime, long createdRealTime) {
            this.transactionId = transactionId;
            this.slot = slot;
            this.stackTag = stackTag.copy();
            this.createdGameTime = createdGameTime;
            this.createdRealTime = createdRealTime;
        }

        public static @Nullable Entry load(@NotNull CompoundTag tag) {
            if (!tag.hasUUID("Transaction") || !tag.contains("Stack", Tag.TAG_COMPOUND)) {
                return null;
            }

            return new Entry(
                    tag.getUUID("Transaction"),
                    tag.getInt("Slot"),
                    tag.getCompound("Stack"),
                    tag.getLong("CreatedGameTime"),
                    tag.getLong("CreatedRealTime")
            );
        }

        public @NotNull CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Transaction", transactionId);
            tag.putInt("Slot", slot);
            tag.put("Stack", stackTag.copy());
            tag.putLong("CreatedGameTime", createdGameTime);
            tag.putLong("CreatedRealTime", createdRealTime);
            return tag;
        }

        public @NotNull Entry copy() {
            return new Entry(transactionId, slot, stackTag, createdGameTime, createdRealTime);
        }

        public @NotNull String key() {
            return transactionId + ":" + slot;
        }

        public int slot() {
            return slot;
        }

        public @NotNull ItemStack stack(@NotNull HolderLookup.Provider registries) {
            return ItemStack.parse(registries, stackTag.copy()).orElse(ItemStack.EMPTY);
        }
    }
}
