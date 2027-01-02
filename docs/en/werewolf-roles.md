# Werewolf roles

They win when only Werewolves are left.

## What all Werewolves have in common

- **Strength I at night**, which varies with [Honor](mechanics.md#honor) and [the size of the pack](mechanics.md#new-pack).
- **Speed I and 2 ♥ of Absorption for 1 minute** after each player killed.
- The **Werewolf list**, 30 minutes after the start of the game.
- The [Werewolf chat](mechanics.md#werewolf-chat) and one [howl](mechanics.md#howl) per game.

The descriptions below only give what differs from these rules.

## Alerter Werewolf

*Neutral aura*

Once per episode, `/ww alerte [Player]` targets a player. After a total of 3 minutes within 20 blocks, the target's role is revealed to another random Werewolf. The two Werewolves learn each other's name. The power has no effect on a Werewolf.

## Alpha Werewolf

*Dark aura*

At the start of each night, they receive 2 ♥ of Absorption for 5 minutes. Their name is visible to the other Werewolves in the chat.

## Amnesiac Werewolf

*Dark aura*

They only appear in the Werewolf list at a random time between 70 and 90 minutes into the game. Their own list starts empty: each Werewolf they come within 10 blocks of is added to it. They have no access to the Werewolf chat.

## Avenging Werewolf

*Light aura*

They start with 7 ♥ and gain 1 permanent ♥ each time a Werewolf dies, then half a ♥ from 12 ♥. Their aura becomes Dark above 10 ♥.

## Big Bad Wolf

*Dark aura*

They also have Strength I during the day. When another Werewolf dies, they lose it, then get half of it back after a cycle without a Werewolf death. Their aura always stays Dark.

## Bloodthirsty Werewolf

*Dark aura*

Wounded players leave red traces on the ground for 2 minutes, fewer and fewer over time. The Bloodthirsty Werewolf sees them within 40 blocks, for 1 minute.

`/ww track [Player]` makes a player's wound and traces last three times longer, and highlights them. They can track someone else 15 minutes after their target dies.

## Counterfeiter Werewolf

*Neutral aura*

Once per episode, `/ww fausser [Player]` gives another player a facade role until the end of the episode:

- a Werewolf looks like a villager or a solitary, with a Light aura;
- the others look like a Werewolf or a solitary, with a Dark aura.

If this player dies in the meantime, the facade is announced, but the Counterfeiter Werewolf loses 2 permanent ♥.

## Disloyal Werewolf

*Dark aura*

Twice per game, `/ww nuire` takes 1 Honor from every player within 30 blocks, except themselves. The Werewolves affected are told and learn their name.

## Falsifier Wolf

*Dark aura*

Once per episode, they choose their facade role from two living roles outside the Werewolves. The one they reject is never offered again. Without a choice, one of the two is picked at random. Information roles see this role, and they take its aura.

## Fearful Werewolf

*Neutral aura*

Their effects depend on the number of Werewolves within 20 blocks, themselves included:

| Werewolves | Effect |
| --- | --- |
| 5 or more | Weakness I, no Strength |
| 3 or 4 | None |
| 2 or fewer | Resistance I during the day, Strength I at night |
| Alone | The same, plus Speed 0.5 |

They can only cast blank votes and cannot howl. Their death is not announced, and they can be neither resurrected nor infected.

## Grimy Werewolf

*Light aura*

The first player they kill can be announced with the role of a living Werewolf. When the Grimy Werewolf dies, they are then announced with their victim's role.

## Howling Werewolf

*Dark aura*

They can howl 3 times per game. Each time another Werewolf howls, they receive Regeneration II for 7 seconds and the howler's name.

## Infect Father of the Wolves

*Dark aura*

They slowly corrupt the players within 20 blocks: 100% in 500 seconds on their own, and faster when other Werewolves are near those players.

Once per game, when a player corrupted at 100% is killed by a Werewolf, they can infect them within 5 seconds: the player resurrects, keeps their powers and joins the Werewolves.

## Mischievous Wolf

*Neutral aura*

At night, they only have Strength I by taking off their armor, which also makes them invisible. They then leave red particles seen by the Little Girl and the Will-O-Wisp, and see theirs in return.

## Mystic Werewolf

*Light aura*

Each time a Werewolf dies, they learn the name and role of a player outside their camp. They cannot write in the Werewolf chat.

## Naughty Little Wolf

*Dark aura*

At night, they have Strength 0.5 instead of Strength I, and Speed 0.5.

## Petty Werewolf

*Dark aura*

The menu of a ballot box also lets them rig it, at any time, even when it is full, and three times in total: villagers who vote against a player in it then no longer gain Honor.

## Silencer Werewolf

*Dark aura*

Once per episode, `/ww muzzle [Player]` targets a player. By staying 5 minutes within 20 blocks of them before the end of the episode, they [silence](mechanics.md#silence) them for the whole next episode. Each other Werewolf near the target speeds this up.

The other Werewolves know the target. If the target is not in the Village, they learn who silenced them.

## Tenebrous Wolf

*Light aura*

Once per game, at night, `/ww darkness` blinds for 15 seconds all players within 100 blocks who are not Werewolves. Being hit in melee by a player ends the effect. Their aura then becomes Dark.

## Werewolf

*Dark aura*

They have no special power.
