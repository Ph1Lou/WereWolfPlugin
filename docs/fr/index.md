# Règles du LG UHC

Le Loup-Garou UHC mélange l'UHC de Minecraft et le jeu des loups-garous. Chaque joueur reçoit un rôle secret, la vie ne se
régénère pas toute seule et il faut découvrir qui est dans quel camp pour survivre.

!!! info "D'où viennent ces règles"
    Elles décrivent ce que fait le plugin [WereWolfPlugin](https://github.com/Ph1Lou/WereWolfPlugin), avec ses réglages par
    défaut. L'organisateur peut presque tout changer : `/ww configurations`, `/ww configroles` et `/ww timers` montrent les
    réglages de la partie en cours. Beaucoup de mécaniques suivent celles de la
    [documentation d'UHC World](https://doc.uhcworld.fr/loup-garou/), dont les réglages peuvent être différents.

## But du jeu

- Le **Village** gagne quand il ne reste que des membres du Village.
- Les **Loups-Garous** gagnent quand il ne reste que des Loups-Garous.
- Chaque **solitaire** gagne en étant le dernier en vie, sauf règle propre à son rôle.
- Un **couple** gagne si les amoureux sont les derniers en vie, quels que soient leurs camps.

Un objectif peut changer pendant la partie : infection, mort d'un modèle, vol de rôle, événement aléatoire…

Les rôles sont décrits par camp : [villageois](roles-villageois.md), [loups-garous](roles-loups-garous.md) et
[solitaires](roles-solitaires.md).

## Déroulé d'une partie

Un jour et une nuit durent 5 minutes chacun. Un **épisode** dure 20 minutes, soit deux jours et deux nuits. Le jour 1
commence au début de la partie, le jour 3 à 20 minutes, le jour 5 à 40 minutes.

| Temps de jeu | Ce qui se passe |
| --- | --- |
| 0 min | Les joueurs sont dispersés sur la carte, invulnérables pendant 30 secondes |
| 20 min | Chacun découvre son rôle |
| 24 min | Les couples sont révélés |
| 25 min | Le PvP est activé |
| 30 min | Les Loups-Garous reçoivent leur liste, et le premier vote commence |
| 60 min | Deuxième vote, et la bordure commence à se réduire |
| 64 min | Les sanctuaires apparaissent |
| 70 min | Le minage est désactivé |
| 90 min | Troisième et dernier vote |

La bordure passe d'une taille de 2000 à 300 blocs.

## Taille des groupes

Il est interdit de jouer à plus que la taille annoncée, tous camps confondus. Elle baisse avec le nombre de joueurs en vie.

| Joueurs en vie | Taille maximale |
| --- | --- |
| 19 ou plus | 5 |
| 12 à 18 | 4 |
| 11 ou moins | 3 |

## Règles de conduite

- Ne prouvez jamais votre rôle ou vos effets par un moyen extérieur au jeu. Vous pouvez en parler, et mentir.
- Ne donnez pas la liste des Loups-Garous à quelqu'un qui n'en est pas un, sauf à votre amoureux.
- Les Loups-Garous n'attaquent pas tous ensemble un même groupe.

## Combat et équipement

- **Force I** ajoute 30 % de dégâts, **Résistance I** en retire 20 %. « Force 0.5 » ou « Résistance 0.5 » en valent la moitié.
- **Vitesse 0.5** fait courir 10 % plus vite.

| Enchantement | Fer | Diamant |
| --- | --- | --- |
| Protection | III | II |
| Tranchant | IV | III |

L'arc est limité à Puissance III et Frappe I. Recul et Agilité aquatique sont désactivés. Certains rôles dépassent ces
limites. `/ww enchantement` les affiche en jeu.

Les scénarios actifs par défaut sont listés dans [Commandes et scénarios](commandes.md#scenarios).

## Composer une partie

UHC World conseille 19 à 30 joueurs, avec environ la moitié de villageois, dont deux ou trois à informations, un bon tiers de
loups-garous et le reste en hybrides et solitaires. Mieux vaut activer peu d'[événements aléatoires](evenements-aleatoires.md) à
la fois.
