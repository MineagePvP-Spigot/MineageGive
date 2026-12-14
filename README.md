# MineageGive

Distributes copies of the item stack a staff member is holding to online players.

## Supports

* Build target is Java 8 and Spigot 1.8.8.

## Features

* Copies the item stack from the command sender's hand, using its current quantity and item metadata.
* Skips adding a copy to the sender's inventory. The command drops a copy at an online player's location if their inventory has no free slot.
* Allows editing the command feedback in `plugins/MineageGive/config.yml`.

## Building from source

Run `mvn clean package` with a Java 8 JDK. The plugin JAR is `target/GiveCommand-1.0-SNAPSHOT.jar`.

## Commands

| **Command** | **Description** |
| --- | --- |
| `/giveall`, `/mineagegiveall` | Distributes the held stack. The sender must be in-game and hold an item. |

## Permissions

| **Permission** | **Description** | **Default** |
| --- | --- | --- |
| `mineage.admin` | Use the give-all command | operator (Bukkit fallback) |

## Placeholders

| Placeholder | Where to use it | Description |
| --- | --- | --- |
| `%usage%` | `messages.IncorrectUsage` in `config.yml` | Shows the `/mineagegiveall` command syntax. |
