package com.howlstudio.chatformat;

import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

/**
 * ChatFormat — Rank-aware chat formatting with private messaging and @mentions.
 *
 * Features:
 *   - Configurable chat format with rank prefix, username, message variables
 *   - Rank-based colored prefixes (Owner/Admin/Mod/VIP/Default out of the box)
 *   - Color code support (& → § translation in chat)
 *   - @mention highlighting — bold+color when a player is mentioned
 *   - Private messaging: /msg <player> <text> and /r (reply)
 *   - Admin rank management: /chatrank set/get/list
 *   - Persistent rank assignments across restarts
 *   - Configurable via plugins/ChatFormat/chatformat.properties
 *
 * Default format: {prefix}§7{name}§f: {message}
 *
 * Example output:
 *   §c[Admin] §fSteve: hello world
 *   §a[VIP] §fAlex: @Steve §e§l@Steve§r how are you?
 */
public final class ChatFormatPlugin extends JavaPlugin {

    private RankStore rankStore;

    public ChatFormatPlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        System.out.println("[ChatFormat] Loading...");

        ChatConfig config = new ChatConfig(getDataDirectory());
        rankStore = new RankStore(getDataDirectory());
        MsgManager msgManager = new MsgManager();

        new ChatFormatListener(config, rankStore, msgManager).register();

        CommandManager.get().register(new MsgCommand(msgManager));
        CommandManager.get().register(new ReplyCommand(msgManager));
        CommandManager.get().register(new ChatRankCommand(rankStore, config));

        System.out.println("[ChatFormat] Ready! Format: " + config.getChatFormat());
    }

    @Override
    protected void shutdown() {
        if (rankStore != null) rankStore.save();
        System.out.println("[ChatFormat] Stopped.");
    }
}
