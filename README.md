# WereWolfPlugin / LG UHC

[![Crowdin](https://badges.crowdin.net/plugin-werewolf-uhc/localized.svg)](https://crowdin.com/project/plugin-werewolf-uhc)

This project is a minecraft spigot plugin to play UHC Werewolf.

# Règles du jeu

<https://werewolf.ph1lou.fr/rules>

Le texte est dans le dossier `docs/`, en français, en anglais et en italien. Le site le reprend au moins une fois par jour, et
une copie est publiée sur <https://werewolf-rules.ph1lou.fr/> à chaque
modification sur `master`. Quand un rôle ou un réglage par défaut change dans le code, sa page est à mettre à jour dans les
trois langues. Pour l'essayer chez soi : `pip install -r requirements-docs.txt`, puis `zensical serve` (ajouter
`-f zensical.en.toml` ou `-f zensical.it.toml` pour les deux autres langues).

# Versions de Minecraft

Un seul jar pour Spigot 1.8.8 et toutes les versions suivantes, numérotage 26.x compris. Tout ce qui change d'une
version à l'autre passe par l'API (`VersionUtils`, `UniversalMaterial`, `UniversalParticle`, `Sound`…) : ne pas
utiliser directement une constante ou une méthode Bukkit absente de la 1.8.8.

## Relief : forêts à la place des océans et des montagnes

- Jusqu'à la 1.17, les biomes sont remplacés au démarrage (BiomeMapping).
- À partir de la 1.18, le relief ne dépend plus du biome : le plugin le modifie en mémoire pendant la création de la
  carte (`ForestTerrain`). Rien à installer ni à redémarrer, et les autres mondes du serveur ne sont pas touchés.
- Une carte déjà générée avant la mise à jour du plugin garde son ancien relief : arrêter la partie ou recharger la
  carte en crée une nouvelle.
- En 1.18 et 1.18.1, les rivières restent.
- Si une version n'est pas reconnue, un avertissement s'affiche et la carte garde le relief normal.

Limites connues :

- avant la 1.14, le feu de camp est remplacé par un feu sur de la netherrack ;
- si l'enclume de saisie (AnvilGUI) ne gère pas encore une version, la sauvegarde reçoit un nom daté.

# Parties publiées sur le site

À la fin d'une partie, son récapitulatif est enregistré dans `plugins/WereWolfPlugin/statistics/`. S'il y avait au moins
17 joueurs et qu'elle a duré une heure, il est aussi publié sur le
[site des parties](https://ph1lou.github.io/werewolf-parties/) et le lien s'affiche dans le chat. Il n'y a rien à
configurer.

Tous les joueurs doivent être authentifiés par Mojang : les parties des serveurs hors ligne (« crack ») ou avec un joueur
Bedrock ne sont pas publiées. Derrière un proxy, il doit transmettre les UUID (`ip_forward` sur BungeeCord,
`player-info-forwarding` sur Velocity).

Le site montre les pseudos des joueurs, leurs rôles et le déroulé de la partie. L'adresse IP du serveur n'est pas publiée.
Pour garder ses parties chez soi, mettre `publication.enabled` à `false` dans `plugins/WereWolfPlugin/config.yml`, puis
redémarrer le serveur.

# Tests

Le dossier [`tests`](tests/src/main/java/fr/ph1lou/werewolftests) contient les tests des rôles et des événements
aléatoires. Ils se jouent dans de vraies parties, sur Spigot 1.8.8 et 1.21.4, à chaque PR. Pour en écrire un, voir la
documentation du [kit de test](https://github.com/Ph1Lou/WereWolfAPI/tree/master/testkit) de WereWolfAPI.

# Découvrez l'API du plugin ici

<https://github.com/Ph1Lou/WereWolfAPI>

# Librairies used

<https://github.com/MrMicky-FR/FastBoard>  
<https://github.com/MinusKube/SmartInvs>  
<https://github.com/WesJD/AnvilGUI>  
<https://www.spigotmc.org/>  
<https://github.com/Mezy/BiomeMapping>  

## License

This project is licensed under the GNU Affero General Public License v3.0 - see the [LICENSE](LICENSE) file for details
