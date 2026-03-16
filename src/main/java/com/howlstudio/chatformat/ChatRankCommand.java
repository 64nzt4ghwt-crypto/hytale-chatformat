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

import java.util.Map;

/**
 * /chatrank <set|get|list> [player] [rank]
 * Admin command to assign chat formatting ranks.
 */
public class ChatRankCommand extends AbstractPlayerCommand {

    private final RankStore rankStore;
    private final ChatConfig config;

    public ChatRankCommand(RankStore rankStore, ChatConfig config) {
        super("chatrank", "[Admin] Manage chat ranks. Usage: /chatrank <set <player> <rank>|get <player>|list>");
        this.rankStore = rankStore;
        this.config = config;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                           PlayerRef playerRef, World world) {
        String input = ctx.getInputString().trim();
        String[] parts = input.split("\\s+");
        String sub = parts.length > 1 ? parts[1].toLowerCase() : "list";

        switch (sub) {

            case "set" -> {
                if (parts.length < 4) { playerRef.sendMessage(Message.raw("§cUsage: /chatrank set <player> <rank>")); return; }
                String targetName = parts[2];
                String rank = parts[3].toLowerCase();

                PlayerRef target = Universe.get().getPlayer(targetName, NameMatching.EXACT_IGNORE_CASE);
                if (target == null || target.getUuid() == null) {
                    playerRef.sendMessage(Message.raw("§c[ChatRank] Player not found (must be online): §e" + targetName)); return;
                }
                rankStore.setRank(target.getUuid(), rank);
                String prefix = config.getPrefix(rank);
                playerRef.sendMessage(Message.raw("§a[ChatRank] §e" + targetName + " §frank set to §e"
                    + rank + " §f(" + prefix + "preview§r)"));
                target.sendMessage(Message.raw("§a[ChatRank] §fYour chat rank is now §e" + rank + "§f."));
            }

            case "get" -> {
                if (parts.length < 3) { playerRef.sendMessage(Message.raw("§cUsage: /chatrank get <player>")); return; }
                PlayerRef target = Universe.get().getPlayer(parts[2], NameMatching.EXACT_IGNORE_CASE);
                if (target == null || target.getUuid() == null) {
                    playerRef.sendMessage(Message.raw("§c[ChatRank] Player not online: §e" + parts[2])); return;
                }
                String rank = rankStore.getRank(target.getUuid());
                String prefix = config.getPrefix(rank);
                playerRef.sendMessage(Message.raw("§6[ChatRank] §e" + target.getUsername()
                    + " §f→ rank=§e" + rank + " §fprefix=" + prefix + "example§r"));
            }

            case "list" -> {
                playerRef.sendMessage(Message.raw("§6§l--- Configured Ranks ---"));
                Map<String, String> prefixes = config.getRankPrefixes();
                if (prefixes.isEmpty()) playerRef.sendMessage(Message.raw("§7None configured."));
                prefixes.forEach((rank, prefix) ->
                    playerRef.sendMessage(Message.raw("  §e" + rank + " §7→ " + prefix + "Example§r")));
            }

            default -> playerRef.sendMessage(Message.raw("§cUsage: /chatrank <set <player> <rank>|get <player>|list>"));
        }
    }
}
