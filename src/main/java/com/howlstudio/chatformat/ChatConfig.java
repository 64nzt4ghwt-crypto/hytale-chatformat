package com.howlstudio.chatformat;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Loads chat format config from chatformat.properties.
 *
 * Example config:
 *   format={prefix}§7{name}§f: {message}
 *   rank.owner.prefix=§4[Owner] §c
 *   rank.admin.prefix=§c[Admin] §f
 *   rank.mod.prefix=§b[Mod] §f
 *   rank.vip.prefix=§a[VIP] §f
 *   rank.default.prefix=§7
 *   mention.color=§e§l
 */
public class ChatConfig {

    private final Properties props = new Properties();
    private final Path configFile;

    /** rank name → color prefix string */
    private final Map<String, String> rankPrefixes = new LinkedHashMap<>();
    private String chatFormat;
    private String mentionColor;
    private boolean colorCodesEnabled;

    public ChatConfig(Path dataDir) {
        this.configFile = dataDir.resolve("chatformat.properties");
        loadDefaults();
        load();
    }

    private void loadDefaults() {
        chatFormat = "{prefix}§7{name}§f: {message}";
        mentionColor = "§e§l";
        colorCodesEnabled = true;
        rankPrefixes.put("owner", "§4[Owner] §c");
        rankPrefixes.put("admin", "§c[Admin] §f");
        rankPrefixes.put("mod", "§b[Mod] §f");
        rankPrefixes.put("vip", "§a[VIP] §f");
        rankPrefixes.put("default", "§7");
    }

    private void load() {
        if (!Files.exists(configFile)) {
            save(); // write defaults
            return;
        }
        try (InputStream is = Files.newInputStream(configFile)) {
            props.load(is);
            chatFormat = props.getProperty("format", chatFormat);
            mentionColor = props.getProperty("mention.color", mentionColor);
            colorCodesEnabled = Boolean.parseBoolean(props.getProperty("color_codes", "true"));
            // Load rank prefixes
            for (String key : props.stringPropertyNames()) {
                if (key.startsWith("rank.") && key.endsWith(".prefix")) {
                    String rank = key.substring(5, key.length() - 7);
                    rankPrefixes.put(rank, props.getProperty(key));
                }
            }
        } catch (IOException ignored) {}
    }

    private void save() {
        try {
            Files.createDirectories(configFile.getParent());
            props.setProperty("format", chatFormat);
            props.setProperty("mention.color", String.valueOf(colorCodesEnabled));
            props.setProperty("mention.color", mentionColor);
            rankPrefixes.forEach((rank, prefix) ->
                props.setProperty("rank." + rank + ".prefix", prefix));
            try (OutputStream os = Files.newOutputStream(configFile)) {
                props.store(os, "ChatFormat configuration");
            }
        } catch (IOException ignored) {}
    }

    public String getChatFormat() { return chatFormat; }
    public String getMentionColor() { return mentionColor; }
    public boolean isColorCodesEnabled() { return colorCodesEnabled; }
    public Map<String, String> getRankPrefixes() { return Collections.unmodifiableMap(rankPrefixes); }

    /** Get prefix for a rank, falling back to "default". */
    public String getPrefix(String rank) {
        return rankPrefixes.getOrDefault(rank == null ? "default" : rank.toLowerCase(),
            rankPrefixes.getOrDefault("default", "§7"));
    }
}
