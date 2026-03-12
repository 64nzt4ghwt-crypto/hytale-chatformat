# ChatFormat for Hytale

Rank-aware chat formatting with private messaging and @mention highlights.

## Features
- **Custom chat format** — configure prefix, name, message layout via `chatformat.properties`
- **Rank prefixes** — Owner/Admin/Mod/VIP/Default with colored prefixes, fully configurable
- **Color codes** — players with `&` codes get them translated to color in chat
- **@mention highlighting** — `@PlayerName` gets highlighted in gold bold for all recipients
- **Private messaging** — `/msg <player> <text>` with `/r` quick-reply
- **Admin rank management** — `/chatrank set/get/list`
- **Persistent** — rank assignments survive restarts

## Commands

| Command | Description |
|---------|-------------|
| `/msg <player> <message>` | Send a private message |
| `/r <message>` | Reply to your last private message |
| `/chatrank set <player> <rank>` | Set a player's chat rank |
| `/chatrank get <player>` | Show a player's current rank |
| `/chatrank list` | List all configured ranks and their prefixes |

## Configuration

Edit `plugins/ChatFormat/chatformat.properties`:
```properties
format={prefix}§7{name}§f: {message}
mention.color=§e§l
color_codes=true
rank.owner.prefix=§4[Owner] §c
rank.admin.prefix=§c[Admin] §f
rank.mod.prefix=§b[Mod] §f
rank.vip.prefix=§a[VIP] §f
rank.default.prefix=§7
```
