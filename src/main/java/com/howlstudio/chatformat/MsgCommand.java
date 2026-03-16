package com.howlstudio.chatformat;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.NameMatching;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

/** /msg <player> <message> — private messages */
public class MsgCommand extends AbstractPlayerCommand {

    private final MsgManager msgManager;

    public MsgCommand(MsgManager msgManager) {
        super("msg", "Send a private message. Usage: /msg <player> <message>");
        this.msgManager = msgManager;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        String input = ctx.getInputString().trim();
        String[] parts = input.split("\\s+", 3);
        if (parts.length < 3) { playerRef.sendMessage(Message.raw("§cUsage: /msg <player> <message>")); return; }

        String targetName = parts[1];
        String message = parts[2];

        PlayerRef target = Universe.get().getPlayer(targetName, NameMatching.EXACT_IGNORE_CASE);
        if (target == null) { playerRef.sendMessage(Message.raw("§c[MSG] §fPlayer not found: §e" + targetName)); return; }
        if (target.getUuid() != null && target.getUuid().equals(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("§c[MSG] §fYou can't message yourself.")); return;
        }

        String senderName = playerRef.getUsername() != null ? playerRef.getUsername() : "Unknown";
        String recipientName = target.getUsername() != null ? target.getUsername() : "Unknown";

        playerRef.sendMessage(Message.raw("§7[§fTo: §e" + recipientName + "§7] §f" + message));
        target.sendMessage(Message.raw("§7[§fFrom: §e" + senderName + "§7] §f" + message));

        if (playerRef.getUuid() != null && target.getUuid() != null) {
            msgManager.recordMessage(playerRef.getUuid(), target.getUuid());
        }
    }
}
