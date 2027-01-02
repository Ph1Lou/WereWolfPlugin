# Ne plus dépendre directement de Bukkit

WereWolfPlugin n'utilise plus l'API Bukkit / Spigot / md_5 que par l'intermédiaire de WereWolfAPI, sauf dans les
fichiers listés plus bas. Les implémentations Bukkit vivent dans WereWolfAPI, paquet
`fr.ph1lou.werewolfapi.platform.bukkit`.

## État mesuré

Fichiers Java qui importent Bukkit, `src` et `tests` compris : **368 sur 465 avant, 77 sur 469 après**.

```bash
git grep -lE '^import (static )?(org\.bukkit|org\.spigotmc|net\.md_5)' <commit> -- src tests | wc -l
```

Détail de `src/main`, fichiers concernés / fichiers du paquet, puis nombre de lignes d'import :

| Paquet | Avant | Après | Imports |
|---|---|---|---|
| `Main.java` | 1 / 1 | 1 / 1 | 3 → 3 |
| `Register.java` | 1 / 1 | 1 / 1 | 4 → 4 |
| `Replacer.java` | 1 / 1 | 0 / 1 | 1 → 0 |
| `addons` | 3 / 5 | 3 / 5 | 5 → 6 |
| `buildings` | 7 / 7 | 6 / 7 | 15 → 13 |
| `commands` | 82 / 134 | 7 / 134 | 153 → 17 |
| `configs` | 15 / 23 | 0 / 23 | 48 → 0 |
| `effects` | 0 / 1 | 0 / 1 | 0 → 0 |
| `game` | 11 / 13 | 6 / 13 | 45 → 31 |
| `guis` | 32 / 32 | 5 / 33 | 104 → 5 |
| `listeners` | 16 / 16 | 8 / 16 | 128 → 62 |
| `random_events` | 29 / 29 | 4 / 29 | 112 → 36 |
| `roles` | 97 / 106 | 2 / 106 | 387 → 16 |
| `save` | 5 / 5 | 3 / 5 | 15 → 10 |
| `scenarios` | 29 / 29 | 6 / 30 | 141 → 35 |
| `scoreboards` | 1 / 1 | 0 / 1 | 3 → 0 |
| `statistiks` | 3 / 5 | 1 / 5 | 10 → 4 |
| `tasks` | 3 / 3 | 2 / 3 | 18 → 13 |
| `timers` | 7 / 10 | 0 / 10 | 25 → 0 |
| `utils` | 5 / 11 | 2 / 13 | 8 → 2 |
| `worldloader` | 3 / 6 | 3 / 6 | 10 → 9 |
| **Total** | 351 / 439 | 60 / 443 | 1235 → 266 |

Un import ne dit pas tout : `event.getBlock().getType()` utilise Bukkit sans l'importer. En comptant, avec le
compilateur, chaque type, méthode ou constante de Bukkit nommés dans `src/main` : **7 576 références dans 377 fichiers
avant, 1 969 dans 67 fichiers après**. Une valeur qui ne fait que passer (un `ItemStack` rendu par
`UniversalMaterial.getStack()` et donné à `addItem`) n'est pas comptée. (Ce second compte date d'avant la reprise de `master` du 2 janvier 2027.)

## Règles

1. Rôles, scénarios, événements aléatoires, commandes, menus, configurations et timers : pas de nouvel import
   `org.bukkit`, `org.spigotmc` ou `net.md_5`. S'il manque quelque chose, l'ajouter à l'API.
2. `BukkitAdapter` passe d'un monde à l'autre. Il est réservé au code qui a encore besoin de Bukkit : le chercher donne
   une partie de ce qu'il reste à faire.
3. Ne pas cacher un usage de Bukkit derrière un nom complet dans le code.
4. Comparer deux `GameWorld`, `OnlinePlayer`, `GameBlock` ou `Position` avec `equals` ou `isSameWorld`, **jamais avec
   `==`** : chaque appel crée un nouvel objet, `==` est toujours faux.
5. `Position` est immuable : `position.add(0, 1, 0)` seul sur sa ligne ne fait rien, il faut garder le résultat.
6. Ne jamais tester `entity instanceof OnlinePlayer` sur un objet Bukkit : toujours faux, sans erreur de compilation.

## Correspondances

| Bukkit | WereWolfAPI |
|---|---|
| `Bukkit.getPluginManager().callEvent(e)` | `GameEvents.call(e)` |
| `HandlerList.unregisterAll(l)` | `GameEvents.unregister(l)` |
| `@EventHandler(priority = EventPriority.HIGH)` | `@GameEventHandler(priority = HandlerPriority.HIGH)` |
| `HandlerList.getRegisteredListeners(plugin)` | `GameEvents.getListeners(Type.class)` |
| `implements Listener` | `extends ListenerWerewolf` |
| `EntityDamageByEntityEvent`, `PlayerItemConsumeEvent`, `BlockBreakEvent`… | `PlayerHitEvent`, `PlayerConsumeEvent`, `PlayerBreakBlockEvent`… (`platform.events`) |
| `Player`, `Bukkit.getPlayer(uuid)` | `OnlinePlayer`, `GameServer.getPlayer(uuid)` (null si déconnecté, comme avant) |
| `Location`, `World`, `Block` | `Position`, `GameWorld`, `GameBlock` |
| `Bukkit.broadcastMessage`, `getLogger`, `getOnlinePlayers` | `GameServer.broadcast`, `getLogger`, `getOnlinePlayers` |
| `BukkitRunnable`, `Bukkit.getScheduler()` | `GameScheduler` (hors partie), `BukkitUtils.scheduleSyncDelayedTask` (annulé avec la partie) |
| `TextComponent`, `ClickEvent` | `ChatMessage.runCommand(texte, commande, survol)` |
| `SmartInventory`, `InventoryProvider`, `ClickableItem` | `Menu`, `MenuProvider`, `MenuItem` (`platform.menu`) |
| `ICommand`, `IParameterizedCommand` | `IPlayerCommand`, `IParameterizedPlayerCommand` |
| `Material`, `DyeColor` + `PatternType`, `ChatColor` | `UniversalMaterial`, `BannerColor` + `BannerPattern`, `TextColor` |

## Choix sur les points difficiles

- **Événements du serveur.** Une méthode qui demande un `PlayerHitEvent` est enregistrée directement sur
  l'`EntityDamageByEntityEvent` de Bukkit, avec sa priorité et son `ignoreCancelled`. Aucun second événement n'est
  envoyé : l'ordre par rapport aux autres écouteurs et aux autres plugins est conservé. Les vues lisent et modifient
  l'événement d'origine. `EventBridges.register` permet d'en ajouter.
- **Événements de l'API.** Ils étendent toujours `org.bukkit.event.Event` : changer cela casserait tous les addons.
- **Gardes.** `@RequireOwner`, `@RequireAbility`, `@RequireAlive` et `@RequirePower` marchent avec `@GameEventHandler`.
  Sur un événement du serveur : `@RequireOwner("getPlayer")`.
- **Portails.** `PlayerTeleportationEvent` ne reçoit pas le passage d'un portail : écouter aussi `PlayerPortalCrossingEvent`.
- **`@EventHandler`** reste accepté partout. `@GameEventHandler` n'est connu que de `BukkitUtils.registerListener` ;
  un écouteur donné directement à `PluginManager.registerEvents` ne verrait pas ces méthodes.
- **`ItemStack`** reste le type des items qui circulent (équipements, butins, menus). L'abstraire toucherait
  `IStuffManager`, `IPlayerWW.addItem` et les fichiers de sauvegarde, pour un faible gain.
- **Menus.** SmartInvs est toujours utilisé, mais seulement dans l'API.

## Ce qui reste

- **Irréductible** : `Main` est un `JavaPlugin` ; `addons/` isole des écouteurs et des commandes Bukkit ;
  `ListenersManager` lit les écouteurs des addons ; `Register` parcourt les plugins chargés ; `commands/Command` et
  `commands/Admin` sont des `TabExecutor` ; `StatisticsEvents` et `HorseLess` enregistrent des classes d'événements
  trouvées à l'exécution.
- **Liaison avec le serveur, à garder ou à déplacer d'un bloc** : `listeners/` (connexion, chat, mort, enchantements,
  tab), `game/PlayerWW`, `GameManager`, `MapManager`, `worldloader/`, `save/`, `tasks/TransportationTask`, `GameTask`.
- **À migrer ensuite** : `buildings/` et les événements aléatoires qui posent des blocs (`LootBox`, `Tombstones`,
  `Campfire`, `GriGriImmunity`) ; `FlutePlayer` (recette, clics dans l'inventaire) ; `DoubleJump`, `FastSmelting`,
  `Timber`, `NoEggSnowBall` ; les couleurs de joueurs (`ColorsGUI`, `ChoiceGui`), liées à `IPlayerWW.getColor`.

## Étapes suivantes proposées

1. Donner des `Position` aux bâtiments (`IBuilding`, `IVoteOffice`), ce qui libère `buildings/` et `Campfire`.
2. Ajouter panneaux, coffres et porte-armures à l'API pour les trois autres événements aléatoires.
3. Passer `IPlayerWW.getColor` à `TextColor`, en gardant l'ancienne méthode en `@Deprecated`.
4. Vérifier la règle 1 en CI, avec la liste des fichiers encore autorisés.

## Addons

Un addon existant continue de fonctionner sans changement : aucune classe ni signature de l'API n'a été retirée, et
Bukkit reste accessible aux addons. Seul `Utils.getDiscord` est devenu `@Deprecated`.

Ce qui change pour un addon qui utilisait des classes **du plugin**, hors API : les `getInventory()` des menus
renvoient un `Menu` et non plus un `SmartInventory`, et les commandes reçoivent un `OnlinePlayer`. Un rôle du plugin
doit être enregistré avec `BukkitUtils.registerListener`.

Pour migrer un rôle, rien d'urgent, et fichier par fichier :

```java
// avant
@EventHandler(priority = EventPriority.HIGH)
public void onHit(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player)) return;
    if (!(event.getDamager() instanceof Player)) return;
    if (!event.getDamager().getUniqueId().equals(getPlayerUUID())) return;
    event.setDamage(event.getDamage() * 2);
}

// après
@GameEventHandler(priority = HandlerPriority.HIGH)
public void onHit(PlayerHitEvent event) {
    OnlinePlayer attacker = event.getMeleeAttacker(); // getAttacker() pour compter aussi les flèches
    if (attacker == null || !attacker.getUniqueId().equals(getPlayerUUID())) return;
    event.setDamage(event.getDamage() * 2);
}
```
