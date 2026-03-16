package com.howlstudio.chatformat;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Maps player UUID → rank name. Persists to ranks.dat. */
public class RankStore {

    private final Path dataDir;
    private final Map<UUID, String> ranks = new ConcurrentHashMap<>();

    public RankStore(Path dataDir) {
        this.dataDir = dataDir;
        load();
    }

    public String getRank(UUID uuid) {
        return ranks.getOrDefault(uuid, "default");
    }

    public void setRank(UUID uuid, String rank) {
        ranks.put(uuid, rank.toLowerCase());
        save();
    }

    public void removeRank(UUID uuid) {
        ranks.remove(uuid);
        save();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        Path file = dataDir.resolve("ranks.dat");
        if (!Files.exists(file)) return;
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(file))) {
            ranks.putAll((Map<UUID, String>) ois.readObject());
        } catch (Exception ignored) {}
    }

    public void save() {
        try {
            Files.createDirectories(dataDir);
            try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(dataDir.resolve("ranks.dat")))) {
                oos.writeObject(new HashMap<>(ranks));
            }
        } catch (IOException ignored) {}
    }
}
