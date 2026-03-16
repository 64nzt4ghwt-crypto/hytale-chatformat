package com.howlstudio.chatformat;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks private message reply targets (/r shortcut). */
public class MsgManager {

    // sender UUID → last recipient UUID
    private final Map<UUID, UUID> lastMsg = new ConcurrentHashMap<>();

    public void recordMessage(UUID sender, UUID recipient) {
        lastMsg.put(sender, recipient);
        lastMsg.put(recipient, sender); // recipient can /r back
    }

    public UUID getReplyTarget(UUID uuid) {
        return lastMsg.get(uuid);
    }

    public void cleanup(UUID uuid) {
        lastMsg.remove(uuid);
    }
}
