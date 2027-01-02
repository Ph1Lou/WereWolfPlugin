# Solitary roles

Unless stated otherwise, a solitary role wins alone. The hybrid roles on this page join a camp during the game.

Durations and distances are those of the default settings. "Once per episode" matches the "every other day" setting, enabled by default.

## Angel

*Light aura*

They have 12 ♥. Within 4 minutes of the roles being announced, they become a Guardian Angel (`/ww guardian`) or a Fallen Angel (`/ww fallen`). Without a choice, it is decided at random. Their aura always stays Light.

## Assassin

*Dark aura*

They have Strength I during the day. Twice per game, they can erase the death of a player they have just killed: it is not announced and only they know the role.

Items: Sharpness III, Protection III and Power III books. They can go one level above the limits for Sharpness, Power, and Protection on diamond.

## Barbarian

*Neutral aura*

Their first hit on each player deals double damage. Once per game, they can hide the role of someone who died within 25 blocks.

Item: a Sharpness III book.

## Charmer

*Light aura*

`/ww charm [Player]` makes a player believe they are in a couple with them, but the Charmer must win without them. Without a choice, the target is picked at random when the couples are revealed.

- If the charmed player dies before 2 hours into the game, they lose 3 permanent ♥.
- If the real couple dies, they gain Speed I and 10 ♥ of Absorption.
- When they die, the charmed player learns the truth.

## Fallen Angel

*Light aura*

They have 12 ♥ and learn the name of their target, picked at random. If they kill it or take part in its death, they go up to 15 ♥. They win alone.

## Guardian Angel

*Light aura*

They have 15 ♥ and must win with a random protégé, whose direction they can see. Once per game, when the protégé has less than 4 ♥, `/ww regen` gives them Regeneration I for 1 minute.

If the protégé dies, the Guardian Angel drops to 12 ♥ with permanent Weakness I and must win alone. A setting makes them win with the Village instead.

## Imitator

*Neutral aura*

They have Strength I until the middle of episode 6, or until their first imitation.

After each kill, they have 10 seconds to choose to imitate their victim, with a clickable message. They then take their role and aura, but must still win alone. They imitate only one role at a time.

## Mastermind

*Neutral aura*

`/ww guess [Player]` tries to guess a player's role, once per player: 1 permanent ♥ gained if it is right, lost otherwise. For 1 permanent ♥, `/ww mindsilence [Player]` disables the role of a player they have guessed.

## Necromancer

*Dark aura*

For 5 minutes, they mark the players who came within 20 blocks. Once per game, when a marked player dies, they resurrect cursed: the Necromancer slowly steals permanent hearts from them (7 at most), faster when close.

If another player kills the cursed one, the killer becomes cursed instead.

## Pied Piper

*Light aura*

Once their flute is crafted (a stick surrounded by 8 gold ingots), they charm the players within 20 blocks, 1% every 6 seconds. The first hit on a player adds 10%.

They can craft more flutes and slip one to a player by right-clicking, once per episode. That player then charms those around them, three times slower, and cannot get rid of it. They are told in the next episode.

| Charmed players alive | Bonus |
| --- | --- |
| 3 | 2 permanent ♥ |
| 6 | Strength 0.5 |
| 9 | Strength I and Speed 0.5 |
| 12 | 1 permanent ♥ and Speed I |
| Everyone (6 at least) | Resistance I |

## Pyromaniac

*Light aura*

- `/ww recouvrir [Player1] [Player2]` covers two players they have already met in gasoline, and tells them. Every 10 minutes.
- `/ww enflammer`, once per episode, ignites all covered players: they lose 2 ♥ for 10 minutes. They also take 15% more damage from the Pyromaniac, 5% more each new time, up to 30%.
- `/ww trap`, once per episode, traps the building they are in for 20 minutes. It catches fire as soon as a player enters and can no longer be used. Players within 15 blocks are covered in gasoline. After the fire, the box of a vote office has half as many places.

## Renegade

*Neutral aura*

Each player secretly receives a colour, blue or red. One stands for the Village, the other for the Werewolves, with no link to the players' real camps. The Renegade discovers a player's colour by staying within 20 blocks of them for 10 seconds. Once per episode, `/ww swap [Player]` then swaps their two colours.

Their gauge starts at 50% of each colour and leans towards that of the closest player. At 100%, or on day 11 according to the majority colour, they join the matching camp. They then learn how many discovered players of that colour really belong to the opposite camp.

They then have Resistance 0.5: at night if they joined the Village, during the day if they joined the Werewolves.

## Rival

*Dark aura*

They must kill one of the two lovers. A compass shows them Cupid, then the lovers once the couple has been guessed.

- `/ww analyser [Player1] [Player2] [Player3]`: how many of the three are in the couple (every 15 minutes).
- `/ww deviner [Player1] [Player2]`: guess the couple (every 30 minutes). Once found, they take 30% less damage from them.
- `/ww isoler`: for 3 minutes, stops the closest lover (15 blocks) from giving or receiving health. Twice, once the couple has been guessed.

If they kill a lover, the other survives and still wins with their Cupid. The Rival then chooses a permanent bonus with `/ww bonus <1-4>`: 25 golden apples, Speed II, Strength I or Regeneration I.

If the couple dies without them, they lose 5 permanent ♥, then get 1 back every 5 minutes until they have them all.

## Romulus or Remus

*Neutral aura · Hybrid*

These two brothers can first win as three, with their adoptive mother: a Werewolf of whom they only know the role. They have Resistance I when more than 50 blocks apart. If one passes near their mother, she learns it 2 minutes later.

If their mother dies, they discover who they are: Romulus stays solitary, Remus joins the Werewolves. Whoever kills his brother gains Strength I. The Werewolves only see Remus in their list once his brother has been killed.

## Ronin

*Dark aura*

They have their own Honor, from -4 to 4, and start at -4. Their gains are larger, and they keep the benefits of the highest level they have reached:

| Level | Health | Other effects |
| --- | --- | --- |
| 4 | 13 ♥ | Resistance I and Speed I |
| 3 | 12 ♥ | Resistance I |
| 2 | 11 ♥ | Resistance 0.5 |
| 1 | 10 ♥ | Resistance 0.5 |
| 0 | 10 ♥ | – |
| -1, -2 | 9 ♥ | – |
| -3 | 8 ♥ | – |
| -4 | 8 ♥ | 10% more damage taken |

They gain 2 by killing a Werewolf or a solitary, by voting against a player and by visiting the 4 sanctuaries. They lose 1 by killing a villager, by casting a blank vote in another box or by staying in a group that is too large, and 2 when the vote designates them. Not voting costs them nothing.

Above players, they see white particles (positive Honor) or red ones (negative). Once per episode, `/ww duel [Player]` challenges a player, for longer if their own level is high:

- **Haemorrhage** (positive Honor): the target is slowed, takes more damage, and each of the Ronin's hits takes another half heart 5 seconds later;
- **Silence** (negative Honor): the target's powers are disabled, for 4 to 20 minutes.

Once they have reached level 0, they can no longer be silenced themselves.

## Scammer

*Neutral aura · Hybrid*

They slowly scam the players within 20 blocks, 1% every 9 seconds. They permanently take the role of the first player at 100%, who becomes a plain Werewolf if they were with the Werewolves, and a plain Villager otherwise.

## Serial Killer

*Dark aura*

They have Strength I until their first kill. Each player killed gives them 1 permanent ♥ and a golden apple.

Items: Sharpness III, Protection III and Power III books. They can go one level above all the limits for Sharpness, Protection and Power.

## Succubus

*Dark aura*

`/ww charm [Player]` charms a player: they must stay within 20 blocks for a total of 3 minutes. This player then wins with them. If the Succubus dies, the charmed player dies in their place. If the charmed player dies, they can charm someone else.

## Thief

*Neutral aura · Hybrid*

They have Resistance I until their first kill. They then take their victim's role and aura, and win with that camp.

## Thug

*Neutral aura*

`/ww mask [Player]` hides the name above a player's head for 10 minutes, once per player.

- After their first kill, they have Resistance depending on how many players their victim had killed: 0.5 for 1 or fewer, 0.75 for 2, I for 3, 1.25 for 4 or more.
- They gain 1 permanent ♥ for each victim who had killed someone.
- Within 25 blocks of a death, they take half of the victim's golden apples.
- With each kill, they have a 10% chance of being revealed in the death message, plus 10% each time they take golden apples.

## White Werewolf

*Dark aura*

The Werewolves see them as one of their own, and they have the same effects and chat, but they must win alone. They have 15 ♥.

## Will-O-Wisp

*Light aura*

Day or night, by taking off their armor, they become invisible. They become visible again when they put a piece back on, or after 10 minutes: 5 if they are the last one keeping the game from ending. While invisible, they see the particles of other invisible players, and footprints lead them to the nearest player in the direction they are looking.

Once per night, right-clicking a player while invisible gives their role.

- **Feather**: a right-click teleports them 50 blocks in the direction they are looking. 10-minute cooldown.
- **Incendiary madness** (`/ww madness`): for 1 minute, they have Speed I and their hits and arrows set players on fire for 8 seconds. 10-minute cooldown.
