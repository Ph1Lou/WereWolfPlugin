# Mechanics

Durations, distances and numbers are those of the default settings.

## Death and resurrection

A killed player is not dead right away: they wait about 10 seconds for a possible resurrection. In order:

1. automatic powers, such as those of the Guard, the Elder, the Village Idiot, the Servitor, the Ghost Bride or the Necromancer,
   and infection by the Infect Father of the Wolves;
2. the Witch's potions, if nobody brought them back before.

A resurrected player is teleported to a random place on the map and their aura becomes Neutral. Otherwise, their death is announced
and their equipment drops where they died.

The Hermit, the Fearful Werewolf and a villager at -3 Honor die without an announcement and cannot be resurrected. The number of
players shown does not go down in that case.

### Role of the dead { #role-of-the-dead }

The role shown at death may be scrambled. The chances of reading it depend on **your** Honor:

| Your Honor | Chances |
| --- | --- |
| 3 | 80% |
| 2 | 70% |
| 1 | 60% |
| 0 | 50% |
| -1 | 40% |
| -2 | 30% |
| -3 | 20% |

Solitaries always have a 95% chance. After a Priestess dies, the table is reversed: 3 Honor only gives 20%.

## Honor

Honor goes from -3 to 3. Everyone starts between -1 and 1, at random, without knowing their level.

### What changes it

| Action | Effect |
| --- | --- |
| Voting against a player | +1 |
| Being designated by the vote | -2 |
| Not voting at all | -1 for the Village, nothing for the others |
| Casting one blank vote | nothing |
| Casting a blank vote in another box | -1 |
| Killing a Werewolf | +1 |
| Killing a villager | -1 |
| Killing a solitary | +2 for the Village, one step towards 0 for the others |
| Starting an episode in a group that is too large, within 30 blocks | -1 for the Village, one step towards 0 for the others |
| Visiting the 4 sanctuaries | +1 for the Village, one step further from 0 for the others |

Some roles and events also change it.

### Effects for the Village

| Honor | Effects |
| --- | --- |
| 3 | Vote counted twice, 1 permanent ♥ the first time |
| 2 | One chance in two of a vote counted twice |
| 1 | One chance in five of a vote counted twice |
| -1 | One chance in four that their name is scrambled when they die |
| -2 | One chance in two that their name is scrambled, and 1 vote against them in each vote |
| -3 | Death without announcement or resurrection, 1 vote against them in each vote, no more right to vote, 1 permanent ♥ lost the first time |

### Effects for the Werewolves

| Honor | Effects |
| --- | --- |
| 3 | Strength reduced by a quarter. Each night, list of the players within 80 blocks |
| 2 | Strength reduced by a sixth |
| 1 | Strength reduced by a twelfth |
| 0, -1 | None |
| -2 | 1 ♥ healed at the start of each night |
| -3 | 1 ♥ healed at the start of each night, no fall damage, no more right to vote |

### Effects for solitaries

| Honor | Effects |
| --- | --- |
| 3 | Looks like a villager to information roles. Each day, list of the players within 80 blocks. Same benefits as level 2 |
| 2 | Learns which role obtained information about them. Number of villagers each episode |
| 1 | Knows when a role obtains information about them, without knowing which one |
| 0 | None |
| -1 | With each kill, Speed I for 30 seconds and 1 ♥ of Absorption |
| -2 | With each kill, Speed I and 2 ♥ of Absorption for 30 seconds. 1 ♥ healed each day. Number of Werewolves each episode |
| -3 | Like level -2, but for 1 minute. No fall damage, no more right to vote |

The White Werewolf follows the Werewolves' table. The [Ronin](solitary-roles.md#ronin) has their own.

## Votes

### Ballot vote

Three votes take place during the game, at 30, 60 and 90 minutes. Each lasts 3 minutes and is held in the
[vote offices](#buildings): right-clicking the box opens the menu.

- You can vote **against a player**, once only, provided you have already come within 20 blocks of them.
- You can also cast a **blank** vote, then more blank votes in other boxes to fill them, at the cost of Honor.
- A box accepts 5 votes in the first vote, 4 in the second and 3 in the third.

The player with the most votes is designated if they have at least 3. In case of a tie, it is the Scape Goat if they are alive, and
random otherwise. A player who has already been designated can no longer be voted against.

| Vote | Penalties |
| --- | --- |
| First | -2 Honor, and Exposed |
| Second | -2 Honor, 2 permanent ♥ lost, and Exposed |
| Third | -2 Honor, 2 permanent ♥ lost, silence, and role revealed to everyone |

**Exposed** shows the player's name in the chat next to 4 roles present in the game, including theirs.

### Open vote

This is the former system, which the host can enable instead of the ballot boxes. From 40 minutes into the game, each day,
`/ww vote [Player]` lets you vote for 3 minutes against a player you have already come within 20 blocks of. The result comes one
minute later.

The player with the most votes, with at least 3, has Poison for 15 seconds, and everyone learns how far away they are, to the
nearest 100 blocks. These votes stop below 8 players.

## Buildings

They are placed at random within 400 blocks of the centre.

- **Vote offices** (6): they contain a ballot box.
- **Council chambers** (3): two players who each stand on a pressure plate see each other's Honor. Three times per player, with a
  10-minute wait.
- **Sanctuaries** (4): they appear one minute after the end of the second vote. Those you have not visited give off particles.
  Staying there 10 seconds gives a golden apple. Visiting all four changes your Honor and gives you your powers back if you had been
  silenced.
- **Decorative houses** (10): they have no use.

## Aura

Each player has a Light, Neutral or Dark aura, which first depends on their role. It then changes:

- killing a player who does not resurrect makes it Dark;
- resurrecting makes it Neutral;
- being protected by the Guard or the Protector makes it Light, for as long as the protection lasts.

Cases specific to a role are in its description. The aura of the Angel and the Priestess always stays Light, and that of the Big Bad
Wolf always Dark.

## Couples { #lovers }

The lovers are chosen by Cupid or at random, and discover each other 4 minutes after the roles are announced.

- If one dies, the other dies too.
- An arrow shows each of them where the other is.
- `/ww donate [%]` sends part of your health to the other. They must have enough room to receive it.
- They win if they are the last ones alive. Cupid can win with them.

If the [Rival](solitary-roles.md#rival) kills one of the lovers, the other survives and still wins with their Cupid.

There are two other kinds of couples:

- **Amnesiac Lovers**: the lovers only discover each other within 40 blocks. Before that, the death of one does not cause the
  other's.
- **Cursed Lovers**: as long as both are alive, each has 1 extra ♥ and takes no fall damage. They cannot win together, even in the
  same camp. When one dies, the other loses the bonus.

## New Pack { #new-pack }

A Werewolf's Strength goes down when other Werewolves are within 20 blocks:

| Werewolves together | Strength left |
| --- | --- |
| 1 | 100% |
| 2 | 80% |
| 3 | 60% |
| 4 or more | 25% |

A Werewolf with no ally within 80 blocks has their full Strength, whatever their Honor.

## Werewolf chat { #werewolf-chat }

At the start of each night, once the list has been revealed, the Werewolves have 30 seconds to write one anonymous message with
`/ww chatww [message]`. The Little Girl can read it.

## Howl

Once per game, a Werewolf can howl with `/ww howl`. The other Werewolves hear the howl and see its direction for 1 minute. The howler
learns how many Werewolves are within 50 blocks of them.

## Solo Werewolf

With this option, disabled by default, a random Werewolf must betray their own and win alone, once only some of the players are left
(between 65 and 90% of the starting number, at random). They go up to 14 ♥.

## Elections

This option, disabled by default, has a Mayor elected. At 50 minutes into the game, players have 2 minutes to run with
`/ww election [message]`, then 1 minute 30 to vote with `/ww election`. The Mayor's vote counts twice, and they receive one of these
powers:

- **Doctor**: they resurrect once.
- **Farmer**: they no longer need to eat and sometimes craft an extra golden apple.
- **Undertaker**: they gain a golden apple with each death in their camp.
- **Blacksmith**: they take 10% less damage.

## Silence

A silenced player can no longer use their role: their powers and effects are cut off. They keep their camp, their goal and the health
they have already gained.

The silence of the third vote lasts until the end, unless they visit the 4 sanctuaries. That of the Silencer Werewolf or the Ronin is
temporary: it ends even if the player who caused it dies first.

## Tellable actions { #tellable }

These are the actions seen by the Storyteller and the Spy: killing a player, resurrecting, or using certain powers, such as spying,
infecting, cursing or protecting. `/ww tellable` lists them for the roles of the game.
