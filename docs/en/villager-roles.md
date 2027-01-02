# Villager roles

They win when only members of the Village are left. The hybrid roles on this page may change camp or goal during the game.

Durations and distances are those of the default settings. "Once per episode" matches the "every other day" setting, enabled by default.

## Analyst

*Light aura · Minor information*

From 50 minutes into the game, `/ww observe [Player]` tells you whether a player has at least one of these effects: Strength, Resistance, Weakness, Speed, Invisibility or Absorption. Five times per game, with 5 minutes between two observations.

Once per game, `/ww analyse [Player]` gives the exact list of effects a player had when you observed them. That player is told about it and, if they are not in the Village, they learn the Analyst's name. The Analyst's aura then becomes Dark.

## Astronomer

*Dark aura · Minor information*

Once per night, `/ww telescope` draws a line of particles towards a random player who is not in the Village and is more than 20 blocks away. It lasts 2 minutes and does not follow movement.

Their aura is Light at night and Dark during the day.

## Bear Trainer

*Light aura · Major information*

Once per episode, at the start of the day, their bear growls in the chat once for each Werewolf within 50 blocks.

Their aura follows the number of growls: Light for 0, Neutral for 1, Dark from 2.

## Benefactor

*Light aura*

Three times per game, with 5 minutes in between, `/ww conferer [Player]` gives another player 1 permanent ♥, which arrives 3 minutes later. Once all three gifts are made, the Benefactor heals 1 ♥ per minute.

Items: 2 Protection II books.

## Bohemian

*Light aura · Major information*

They start with 1 Honor and always know their level. Every 10 minutes, `/ww boheme [Player] [1-2-3]` trades Honor for information about a player:

- **1**: their Honor level;
- **2**: the number of commands that targeted them and the nature of the last one;
- **3**: their camp (Village, Werewolves or other).

## Bonesetter

*Light aura*

`/ww guerir [Player]` protects up to 3 players per game, without telling them. When a protected player drops below 4 ♥, they heal 3 ♥, once only. The Bonesetter knows that a healing took place, but not for whom.

Golden apples heal them 3 ♥ instead of 2.

## Citizen

*Light aura · Minor information*

- **Ballot vote**: near a vote office (15 blocks), `/ww annuler` cancels the votes of that office, once per vote. At the end, if they voted, they receive the number of non-blank votes and the list of players voted against.
- **Open vote**: three times per game, they see everyone's votes 30 seconds before the result. Once per game, `/ww detourner [Player]` changes who is designated.

If the composition is hidden, they receive 3 roles each episode, only one of which is in the game. They also see who wrote each message in the Rumors event.

## Comedian

*Neutral aura*

They have three masks: Strength, Resistance and Speed. Each morning, they can wear one until the next morning with `/ww mask`. Each mask can only be used once.

## Croupier

*Neutral aura · Major information*

Once per episode, `/ww distribute [Player]` sends the chosen player the name of a random player and 3 roles, including that player's. The same player can only be chosen once.

## Cupid

*Light aura · Hybrid*

Within 4 minutes of the roles being announced, they form the [couple](mechanics.md#lovers) with `/ww lovers [Player1] [Player2]`. Without a choice, the couple is random. They win with their couple or, if it no longer exists, with the Village.

Items: a Punch I book, 64 arrows and 3 strings.

## Detective

*Light aura · Major information*

From day 5, once per episode, `/ww inspect [Player1] [Player2]` compares two players they have already met. They receive a colour, blue or yellow: one means "same camp", the other "different camps". The meaning is fixed for the game, but they do not know it.

From day 9, they can try to guess it after an investigation with `/ww guess`. If they are wrong, they lose their power.

## Devoted Servant

*Neutral aura*

Once per game, when a member of the Village is killed, they can take their role. The victim is then announced as the Devoted Servant. They cannot do this if they are the killer.

## Druid

*Dark aura · Minor information*

From day 5, once per episode, by eating a golden apple while crouching, they learn how many players within 50 blocks have a Dark aura.

## Elder

*Neutral aura*

They have Resistance 0.5. The first time a Werewolf kills them, they resurrect but lose this effect. If a member of the Village kills them, they die and their killer loses their powers.

## Fox

*Light aura · Minor information*

They have Speed 0.5 at night. Three times per game, and only once per night, `/ww smell [Player]` sniffs a player: they must stay within 15 blocks for 90 seconds. After the third, they learn how many Werewolves are among the players sniffed.

Their aura becomes Dark if they sniffed a Werewolf.

## Fruit Merchant

*Light aura · Minor information*

`/ww count` counts the golden apples of the players within 50 blocks. They receive that number, then the new one 10 minutes later. The power comes back after 20 minutes. If a counted player dies in the meantime, they are told.

One golden apple in four heals them 3 ♥ instead of 2, and food feeds them a little more.

## Ghost Bride

*Light aura · Hybrid*

The first time they are killed by a player, they resurrect in a couple with their killer.

## Gravedigger

*Dark aura · Minor information*

By staying 10 seconds where someone died, they learn which players the victim last met (6 at most). The body decays every 7 minutes:

| State | What they learn |
| --- | --- |
| 0 | 2/3 of the players met and the victim's true role |
| 1 | 2/3 of the players met |
| 2 | 1/3 of the players met |
| 3 | Nothing |

Once per episode, `/ww dig` tracks the next death: particles show its direction, more and more precisely, and they get one more third of the players on site.

## Guard

*Neutral aura*

Each day, `/ww garder [Player]` protects another player for 10 minutes. Each player can only be protected once. The protection gives a Light aura.

If the protected player is killed by a Werewolf, they resurrect. The Guard then loses their power, gains Resistance 0.5 for 20 minutes and their aura becomes Dark.

## Hermit

*Neutral aura*

Their effects depend on the number of players within 20 blocks, themselves included:

| Players | Effect |
| --- | --- |
| 5 or more | Weakness I |
| 4 or fewer | Strength I during the day, Resistance I at night |
| Alone | The same, plus Speed 0.5 |

They can only cast blank votes. Their death is not announced, and they can be neither resurrected nor infected.

## Hunter

*Neutral aura*

Against Werewolves, they deal the equivalent of Strength 0.5, plus 0.1 per Werewolf killed, up to Strength I. A Werewolf who kills them does not get the usual bonuses.

When they die, they have 30 seconds to shoot with `/ww shot [Player]` at a player other than their killer: the target loses 6 ♥, without going below 1 ♥ and without dying from it.

Items: 64 arrows and a Power IV book. They can raise their bow to Power IV.

## Illusionist

*Neutral aura*

Once per game, they activate their power with `/ww activate`. At the next death, a random player who is not a Werewolf appears in the Werewolf list. One minute later, that player is told, and the Illusionist receives 3 names including theirs.

## Innkeeper

*Light aura · Minor information*

They have 3 rooms. During the day, right-clicking a player hosts them for the night. The next day, right-clicking that guest again gives the number of players they met within 10 blocks during the night, and the name of one of them.

- If a guest kills someone, the Innkeeper is told and all guests are sent away.
- If a guest dies, the Innkeeper learns the killer's role and loses the room.

In both cases, their aura becomes Dark.

## Inquisitor

*Neutral aura · Minor information*

At the start of the day, they can punish a player with `/ww punishment [Player]`. A Werewolf loses their powers and effects. If the target is not a Werewolf, the Inquisitor loses their power instead.

## Interpreter

*Neutral aura*

They have a list of 4 Village roles that are not in the game: one with major information, one with minor information and two others. Before each episode, they can choose one and play it for the whole episode.

They must wait 2 episodes before taking the same role again. It comes back in the state they left it in.

## Lawyer

*Light aura*

`/ww defendre [Player]` stops a player's Honor from going down for 10 minutes. It can still go up. There is a 10-minute wait between two defences, and never the same player twice in a row.

At the end, the Lawyer learns how much Honor their client would have lost or, if nothing changed, their exact level. The client is told that their defence has ended.

## Librarian

*Light aura · Minor information*

Three times per game, `/ww book [Player]` asks a player to write in their book. When the Librarian dies, the whole book is published in the chat.

Items: 4 bookshelves.

## Little Girl

*Neutral aura*

At night, they become invisible by taking off their armor. They then leave blue particles seen by the Mischievous Wolf and the Will-O-Wisp, and see theirs in return. They read the Werewolf chat and hear their howls.

Items: 3 TNT.

## Mire

*Neutral aura · Minor information*

By eating a golden apple, they learn which player has the least health compared to their maximum. They are warned when a player within 60 blocks drops below 3 ♥, and get 1 ♥ of Absorption when it happens to them.

## Occultist

*Dark aura · Minor information*

They only see the role of a dead player if that player, or their killer, has a Dark aura. Their own Honor makes no difference.

After each kill, the killer is marked with black particles, which pass to the players they meet, then to those these players meet. The Occultist sees them from 1 to 5 minutes after the death.

## Old wise

*Light aura · Minor information*

From day 6, they count the auras around them: each second within 15 blocks of a player adds 1 to the counter of that player's aura. They receive the three counters each episode, then they start again from zero.

## Oracle

*Neutral aura · Minor information*

From day 6, they can learn one player's aura each day with `/ww oracle [Player]`.

## Poacher

*Neutral aura*

They sense the bodies of Werewolves for 15 minutes: within 50 blocks, they see the direction and the distance in steps of 10. Staying 10 seconds within 10 blocks gives them the fur.

The first fur gives Resistance 0.5, and each one after that 0.1 more. From the first one, their aura becomes Dark and they look like a Werewolf to information roles.

## Priestess

*Light aura · Major information*

During the day, `/ww consulter [Player]` spies on a player within 10 blocks for 2 permanent ♥. They learn the role if it is a Werewolf, and nothing otherwise. They get 1 ♥ back when a player they spied on dies.

They always see the true role of the dead. When they die, the chances of seeing the role of the dead [are reversed](mechanics.md#role-of-the-dead) for everyone. Their aura always stays Light.

Items: 4 obsidian.

## Prophetess

*Neutral aura · Minor information*

At the start of each episode, they receive the list of players whose aura is no longer the same as at the start of the previous episode.

## Protector

*Light aura*

Once per episode, `/ww protect [Player]` gives a player Resistance I, 50% less fall damage and a Light aura until the end of the episode. The player is not told.

## Rabbit

*Light aura*

Members of the Village within 15 blocks take 10% less damage, unless they already have Resistance. The Rabbit runs 10% faster, or 20% below 3 ♥, but has Weakness I at night.

## Raven

*Dark aura*

They vote from a distance with `/ww vote [Player]`, even against someone they never met. Their vote counts three times, but takes only one place in the box.

The target has Weakness I for 10 minutes. If they are designated by the vote, their next ballot will not be counted.

## Scape Goat

*Dark aura · Minor information*

In a ballot vote, they are the one designated if there is a tie. They suffer no vote penalty and learn who voted against them.

In an open vote, they choose who is designated among the tied players, and are designated themselves if they do not choose. Without a tie, they learn the role of a living player other than the one designated.

## Seer

*Light aura · Major information*

Once per episode, `/ww see [Player]` gives two roles: the player's and another one from the composition. At least one of the two belongs to the Village. With the "Chatty Seer" setting, both roles are also announced to everyone.

Items: 4 bookshelves and 4 obsidian.

## Servitor

*Light aura*

From day 5, a master is given to them at random each episode, without the master knowing. Within 25 blocks of them, they have Strength 0.5.

If their master kills them, they resurrect, once only. They then keep this master and have Weakness I near them.

## Shaman

*Neutral aura · Minor information*

When a player is killed, they can give up 1 permanent ♥ within 30 seconds to receive 4 names, including the killer's. Their aura then becomes Dark.

They always see the true role of the dead, unless the death is hidden: they then only know that someone has died, and cannot look for the killer.

## Siamese Twin

*Neutral aura*

There are two of them, each with 2 extra permanent ♥, and they discover each other with the Werewolf list. Above 5 ♥, their lives are linked: damage to one lowers the other's health.

## Sister

*Light aura*

Within 20 blocks of another Sister, they have Resistance I. The Sisters discover each other after 50 minutes of play. When one dies, each survivor chooses to learn either the killer's name or their role.

## Spy

*Neutral aura · Minor information*

From day 5, `/ww spy [Player1] [Player2]` spies on one or two players for 10 minutes. They then learn whether at least one of them did a [tellable action](mechanics.md#tellable). They cannot spy on the same player twice in a row.

## Storyteller

*Light aura · Major information*

From day 5, once per episode, they receive in the morning the list of players who did a [tellable action](mechanics.md#tellable).

Items: 2 bookshelves.

## Trapper

*Light aura*

Each day, `/ww track [Player]` shows them the direction of a player, who is told about it.

## Troublemaker

*Neutral aura*

When the roles are announced, they learn whether they win with the Village or alone. In the second case, they can raise their sword one Sharpness level higher. Each of their powers can be used once:

- `/ww switch [Player1] [Player2]` swaps the roles of two players, before the Werewolf list is revealed;
- `/ww tp [Player]` teleports a player to a random place on the map;
- `/ww tpall` scatters all the other players. If it was not used, this happens when they die.

## Twin

*Light aura*

There are two of them, and they discover each other 45 minutes into the game. From day 6, in the middle of each episode, if they are more than 100 blocks apart, one receives the role of one of the players within 50 blocks of their twin, and the other a camp (Werewolves or solitaries) that a player near theirs does not belong to. The two pieces of information swap each episode.

- When they are more than 50 blocks apart, a golden apple eaten by one also gives Absorption to the other.
- If one dies, the other has Strength 0.5 and Speed 0.5 for 5 minutes.

## Village Idiot

*Light aura*

The first time they are killed by a player who is not a Werewolf, they resurrect with 2 fewer permanent ♥, and their role is announced to everyone.

## Villager

*Light aura*

They have no power.

## Voodoo Priest

*Dark aura · Minor information*

After a total of 2 minutes within 20 blocks of a player, `/ww vaudou [Player]` creates their doll for 15 minutes (3 at a time at most). They are told of any damage this player takes.

If this player is killed, `/ww sacrifier` reveals the killer's role for 1 permanent ♥.

## Wild Child

*Neutral aura · Hybrid*

Within 4 minutes of the roles being announced, they choose a model with `/ww choisir [Player]` (random otherwise). They win with the Village, but become a Werewolf if their model dies.

Once transformed, each howl gives them information: the distance to the howler if their model's Honor was positive, otherwise the number of Werewolves around the howler.

## Witch

*Dark aura*

At each death of a player who is not infected, they have 5 seconds to use one of their two potions, each only once:

- **Life potion**: resurrects the victim. By default, they also resurrect themselves.
- **Death potion**: as long as the Witch is alive, each golden apple gives the killer 1 ♥ less Absorption.

They only know who died if it happened within 80 blocks.

## Witness

*Light aura · Minor information*

With the Werewolf list, they learn the name of one Werewolf, the culprit. They deal 30% less damage to this player and lose 2 permanent ♥ if the culprit dies.

## Wolf Dog

*Dark aura · Hybrid*

They win with the Village, but can join the Werewolves with `/ww change` before the Werewolf list is revealed.

- **Villager form**: the Werewolves see them in their list, but they do not know the Werewolves. Information roles see them as a Werewolf. They have Strength at night.
- **Werewolf form**: they know the Werewolves, but are not in their list. Information roles see them in the Village. They have no Strength at night and their aura becomes Light.
