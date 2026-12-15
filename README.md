# MineageGive

Copies the stack in a staff member's hand to every other online player.

## Supports

* MineageGive 1.0.0 targets Java 8 and Spigot 1.8.8.

## Features

* Keeps the sender's item and gives each recipient the original quantity, including names, lore, enchantments, durability and custom item data.
* Fills matching partial stacks first, then empty slots. Lower player inventory limits are respected on both merges and new stacks. Only the excess drops at the recipient's feet. Other players can pick up dropped items.
* Splits oversized stacks at the item's stack limit. The held count must fit the Minecraft 1.8 saved item count range of 1 to 127.
* Reports when nobody else is online. If a drop is blocked, the console identifies the affected player and the command continues with the other recipients. Check the log before repeating a giveaway because some items may already have arrived.

## Installation

Place `MineageGive.jar` in `plugins/` and start the server. Keep your existing `plugins/MineageGive/config.yml`. Missing messages use the bundled defaults without rewriting your file.

Edit the `messages` section, then run `/mineagegive reload`. Use `&` color codes or an empty quoted string to silence a message. Duplicate keys and missing values are reported during reload. If a reload fails, the previous messages stay active. At startup, a broken file is left in place and the plugin uses the bundled defaults until a successful reload.

Set `messages.Prefix` to change the prefix on command feedback. The plugin adds one space after it. Use `Prefix: ""` to disable it. `InGameOnly`, `NoPermissions`, `PlayerNotFound`, `IncorrectUsage` and `NoRecipients` always use their own text and colors.

## Building from source

Run `mvn clean package` with a Java 8 JDK. Maven runs the regression tests and produces `target/MineageGive.jar`.

## Commands

| **Command** | **Description** |
| --- | --- |
| `/giveall`, `/mineagegiveall` | Hold the full stack you want to give and run either command in-game with no arguments. |
| `/mineagegive reload` | Reloads the configured messages from the server console or in-game. |

## Permissions

| **Permission** | **Description** | **Default** |
| --- | --- | --- |
| `mineage.admin` | Distribute items and reload the plugin's messages. | Operator |

## Placeholders

| Placeholder | Where to use it | Description |
| --- | --- | --- |
| `%usage%` | `messages.IncorrectUsage` | The correct syntax for the attempted command. |
| `%failed%` | `messages.GiveAllFailed` | Number of players whose delivery could not be completed. |

These placeholders are local to the command messages in `config.yml`.
