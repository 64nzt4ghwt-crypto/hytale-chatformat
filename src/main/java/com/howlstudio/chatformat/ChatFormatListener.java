package com.howlstudio.chatformat;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;

import java.util.*;

public class ChatFormatListener {

    private final ChatConfig config;
    private final RankStore rankStore;
    private final MsgManager msgManager;

    public ChatFormatListener(ChatConfig config, RankStore rankStore, MsgManager msgManager) {
        this.config = config;
        this.rankStore = rankStore;
        this.msgManager = msgManager;
    }

    public void register() {
        var bus = HytaleServer.get().getEventBus();
        bus.registerGlobal(PlayerChatEvent.class, this::onChat);
        bus.registerGlobal(PlayerDisconnectEvent.class, this::onLeave);
    }

    private void onChat(PlayerChatEvent event) {
        PlayerRef sender = event.getSender();
        if (sender == null || sender.getUuid() == null) return;

        String name = sender.getUsername() != null ? sender.getUsername() : "Unknown";
        String rank = rankStore.getRank(sender.getUuid());
        String prefix = config.getPrefix(rank);

        String rawMsg = event.getContent();
        if (rawMsg == null) rawMsg = "";

        // Apply color codes if allowed (& → §)
        String message = config.isColorCodesEnabled() ? applyColors(rawMsg) : rawMsg;

        // Mention highlighting: replace @playerName with highlighted version
        message = highlightMentions(message, event.getTargets());

        // Build formatted message using config pattern
        String formatted = config.getChatFormat()
            .replace("{prefix}", prefix)
            .replace("{name}", name)
            .replace("{rank}", rank)
            .replace("{message}", message);

        // Override the formatter to emit our custom format
        final String finalFormatted = formatted;
        event.setFormatter((p, msg) -> Message.raw(finalFormatted));

        // Log to console
        System.out.println("[Chat] [" + rank + "] " + name + ": " + rawMsg);
    }

    private void onLeave(PlayerDisconnectEvent event) {
        PlayerRef ref = event.getPlayerRef();
        if (ref != null && ref.getUuid() != null) {
            msgManager.cleanup(ref.getUuid());
        }
    }

    /** Translate & color codes to § codes. */
    private String applyColors(String text) {
        return text.replace('&', '§');
    }

    /** Bold+color any @username that matches an online player. */
    private String highlightMentions(String message, List<PlayerRef> targets) {
        try {
            Collection<PlayerRef> players = Universe.get().getPlayers();
            for (PlayerRef p : players) {
                String username = p.getUsername();
                if (username == null) continue;
                String mention = "@" + username;
                if (message.contains(mention)) {
                    message = message.replace(mention,
                        config.getMentionColor() + mention + "§r");
                }
            }
        } catch (Exception ignored) {}
        return message;
    }
}
