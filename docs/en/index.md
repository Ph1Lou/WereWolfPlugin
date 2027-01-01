# LG UHC rules

Werewolf UHC mixes Minecraft UHC with the werewolf party game. Each player receives a secret role, health does not regenerate on
its own, and you have to work out who is in which camp to survive.

!!! info "Where these rules come from"
    They describe what [WereWolfPlugin](https://github.com/Ph1Lou/WereWolfPlugin) does with its default settings. The host can
    change almost everything: `/ww configurations`, `/ww configroles` and `/ww timers` show the settings of the current game. Many
    mechanics follow those of the [UHC World documentation](https://doc.uhcworld.fr/loup-garou/) (in French), whose settings may
    differ.

!!! note "Commands"
    Commands are those of a server set to English. Some of them still have a French name, as in the game.

## Goal

- The **Village** wins when only members of the Village are left.
- The **Werewolves** win when only Werewolves are left.
- Each **solitary** wins by being the last one alive, unless their role says otherwise.
- A **couple** wins if the lovers are the last ones alive, whatever their camps.

A goal can change during the game: infection, death of a model, stolen role, random event…

The roles are described by camp: [villagers](villager-roles.md), [werewolves](werewolf-roles.md) and
[solitaries](solitary-roles.md).

## Course of a game

A day and a night last 5 minutes each. An **episode** lasts 20 minutes, which is two days and two nights. Day 1 starts with the
game, day 3 at 20 minutes, day 5 at 40 minutes.

| Game time | What happens |
| --- | --- |
| 0 min | Players are scattered over the map, invulnerable for 30 seconds |
| 20 min | Everyone discovers their role |
| 24 min | Couples are revealed |
| 25 min | PvP is enabled |
| 30 min | The Werewolves receive their list, and the first vote starts |
| 60 min | Second vote, and the border starts to shrink |
| 64 min | The sanctuaries appear |
| 70 min | Mining is disabled |
| 90 min | Third and last vote |

The border goes from a size of 2000 to 300 blocks.

## Group size

Playing in a group larger than the announced size is forbidden, all camps included. It goes down with the number of players alive.

| Players alive | Maximum size |
| --- | --- |
| 19 or more | 5 |
| 12 to 18 | 4 |
| 11 or fewer | 3 |

## Code of conduct

- Never prove your role or your effects by any means outside the game. You may talk about them, and lie.
- Do not give the Werewolf list to anyone who is not one, except your lover.
- Werewolves do not all attack the same group together.

## Combat and equipment

- **Strength I** adds 30% damage, **Resistance I** removes 20%. "Strength 0.5" or "Resistance 0.5" are worth half of that.
- **Speed 0.5** makes you run 10% faster.

| Enchantment | Iron | Diamond |
| --- | --- | --- |
| Protection | III | II |
| Sharpness | IV | III |

Bows are limited to Power III and Punch I. Knockback and Depth Strider are disabled. Some roles go above these limits.
`/ww enchantment` shows them in game.

The scenarios enabled by default are listed in [Commands and scenarios](commands.md#scenarios).

## Setting up a game

UHC World recommends 19 to 30 players, with about half villagers, including two or three with information, a good third of
werewolves, and the rest hybrids and solitaries. It is better to enable only a few [random events](random-events.md) at a time.
