package com.howlstudio.chatformat;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.UUID;

/** /r <message> — reply to last private message */
public class ReplyCommand extends AbstractPlayerCommand {

    private final MsgManager msgManager;

    public ReplyCommand(MsgManager msgManager) {
        super("r", "Reply to your last private message. Usage: /r <message>");
        this.msgManager = msgManager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        UUID uuid = playerRef.getUuid();
        if (uuid == null) return;

        String input = ctx.getInputString().trim();
        String[] parts = input.split("\\s+", 2);
        if (parts.length < 2) { playerRef.sendMessage(Message.raw("§cUsage: /r <message>")); return; }
        String message = parts[1];

        UUID targetUuid = msgManager.getReplyTarget(uuid);
        if (targetUuid == null) { playerRef.sendMessage(Message.raw("§c[MSG] §fNo one to reply to.")); return; }

        PlayerRef target = Universe.get().getPlayer(targetUuid);
        if (target == null) { playerRef.sendMessage(Message.raw("§c[MSG] §fThat player is no longer online.")); return; }

        String senderName = playerRef.getUsername() != null ? playerRef.getUsername() : "Unknown";
        String recipientName = target.getUsername() != null ? target.getUsername() : "Unknown";

        playerRef.sendMessage(Message.raw("§7[§fTo: §e" + recipientName + "§7] §f" + message));
        target.sendMessage(Message.raw("§7[§fFrom: §e" + senderName + "§7] §f" + message));
        msgManager.recordMessage(uuid, targetUuid);
    }
}
