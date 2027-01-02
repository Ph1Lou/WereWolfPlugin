# Mécaniques

Les durées, distances et nombres sont ceux des réglages par défaut.

## Mort et résurrection

Un joueur tué n'est pas mort tout de suite : il attend environ 10 secondes une éventuelle résurrection. Dans l'ordre :

1. les pouvoirs automatiques, comme ceux du Garde, de l'Ancien, de l'Idiot du Village, du Serviteur, du Tombeur ou du
   Nécromancien, et l'infection par l'Infect Père des Loups ;
2. les potions de la Sorcière, si personne ne l'a ramené avant.

Un joueur ressuscité est téléporté au hasard sur la carte et son aura devient Neutre. Sinon, sa mort est annoncée et son
équipement tombe là où il est mort.

L'Ermite, le Loup-Garou Craintif et un villageois à -3 d'Honneur meurent sans annonce et ne peuvent pas être ressuscités. Le
nombre de joueurs affiché ne baisse alors pas.

### Rôle des morts { #role-des-morts }

Le rôle affiché à la mort peut être brouillé. Les chances de le lire dépendent de **votre** Honneur :

| Votre Honneur | Chances |
| --- | --- |
| 3 | 80 % |
| 2 | 70 % |
| 1 | 60 % |
| 0 | 50 % |
| -1 | 40 % |
| -2 | 30 % |
| -3 | 20 % |

Les solitaires ont toujours 95 % de chances. Après la mort d'une Prêtresse, le tableau s'inverse : un Honneur de 3 ne donne plus
que 20 %.

## Honneur

L'Honneur va de -3 à 3. Chacun commence entre -1 et 1, au hasard, sans connaître son niveau.

### Ce qui le fait varier

| Action | Effet |
| --- | --- |
| Voter contre un joueur | +1 |
| Être désigné par le vote | -2 |
| Ne pas voter du tout | -1 pour le Village, rien pour les autres |
| Voter blanc une fois | rien |
| Voter blanc dans une autre urne | -1 |
| Tuer un Loup-Garou | +1 |
| Tuer un villageois | -1 |
| Tuer un solitaire | +2 pour le Village, un pas vers 0 pour les autres |
| Commencer un épisode dans un groupe trop grand, à moins de 30 blocs | -1 pour le Village, un pas vers 0 pour les autres |
| Visiter les 4 sanctuaires | +1 pour le Village, un pas de plus loin de 0 pour les autres |

Certains rôles et événements le modifient aussi.

### Effets pour le Village

| Honneur | Effets |
| --- | --- |
| 3 | Vote compté double, 1 ♥ permanent la première fois |
| 2 | Une chance sur deux d'avoir un vote compté double |
| 1 | Une chance sur cinq d'avoir un vote compté double |
| -1 | Une chance sur quatre que son nom soit brouillé à sa mort |
| -2 | Une chance sur deux que son nom soit brouillé, et 1 vote contre lui à chaque vote |
| -3 | Mort sans annonce ni résurrection, 1 vote contre lui à chaque vote, plus de droit de vote, 1 ♥ permanent perdu la première fois |

### Effets pour les Loups-Garous

| Honneur | Effets |
| --- | --- |
| 3 | Force réduite d'un quart. Chaque nuit, liste des joueurs à moins de 80 blocs |
| 2 | Force réduite d'un sixième |
| 1 | Force réduite d'un douzième |
| 0, -1 | Aucun |
| -2 | 1 ♥ soigné au début de chaque nuit |
| -3 | 1 ♥ soigné au début de chaque nuit, pas de dégâts de chute, plus de droit de vote |

### Effets pour les solitaires

| Honneur | Effets |
| --- | --- |
| 3 | Passe pour un villageois auprès des rôles à informations. Chaque jour, liste des joueurs à moins de 80 blocs. Mêmes avantages que le niveau 2 |
| 2 | Apprend quel rôle a obtenu une information sur lui. Nombre de villageois à chaque épisode |
| 1 | Sait quand un rôle obtient une information sur lui, sans savoir lequel |
| 0 | Aucun |
| -1 | À chaque meurtre, Speed I pendant 30 secondes et 1 ♥ d'Absorption |
| -2 | À chaque meurtre, Speed I et 2 ♥ d'Absorption pendant 30 secondes. 1 ♥ soigné chaque jour. Nombre de Loups-Garous à chaque épisode |
| -3 | Comme le niveau -2, mais pendant 1 minute. Pas de dégâts de chute, plus de droit de vote |

Le Loup-Garou Blanc suit le tableau des Loups-Garous. Le [Ronin](roles-solitaires.md#ronin) a le sien.

## Votes

### Vote par urne

Trois votes ont lieu dans la partie, à 30, 60 et 90 minutes. Chacun dure 3 minutes et se déroule dans les
[bureaux de vote](#batiments) : un clic droit sur l'urne ouvre le menu.

- On peut voter **contre un joueur**, une seule fois, à condition de l'avoir déjà croisé à moins de 20 blocs.
- On peut aussi voter **blanc**, puis encore blanc dans d'autres urnes pour les remplir, contre de l'Honneur.
- Une urne accepte 5 votes au premier vote, 4 au deuxième et 3 au troisième.

Le joueur le plus voté est désigné s'il a au moins 3 voix. En cas d'égalité, c'est le Bouc émissaire s'il est en vie, sinon le
hasard. Un joueur déjà désigné ne peut plus être visé.

| Vote | Sanctions |
| --- | --- |
| Premier | -2 d'Honneur, et Exposed |
| Deuxième | -2 d'Honneur, 2 ♥ permanents perdus, et Exposed |
| Troisième | -2 d'Honneur, 2 ♥ permanents perdus, silence, et rôle révélé à tous |

**Exposed** affiche dans le chat le pseudo du joueur à côté de 4 rôles présents dans la partie, dont le sien.

### Vote à main levée

C'est l'ancien système, que l'organisateur peut activer à la place des urnes. À partir de 40 minutes de jeu, chaque jour,
`/ww vote [Pseudo]` permet de voter pendant 3 minutes contre un joueur déjà croisé à moins de 20 blocs. Le résultat tombe une
minute plus tard.

Le joueur le plus voté, avec au moins 3 voix, a Poison pendant 15 secondes, et chacun apprend à quelle distance il se trouve, à
100 blocs près. Ces votes s'arrêtent à moins de 8 joueurs.

## Bâtiments { #batiments }

Ils sont placés au hasard à moins de 400 blocs du centre.

- **Bureaux de vote** (6) : ils contiennent une urne.
- **Chambres du conseil** (3) : à deux, une plaque de pression chacun, et chaque joueur lit l'Honneur de son partenaire.
  Trois fois par joueur, avec 10 minutes d'attente.
- **Sanctuaires** (4) : ils apparaissent une minute après la fin du deuxième vote. Ceux que vous n'avez pas visités émettent des
  particules. Y rester 10 secondes donne une pomme d'or. Visiter les quatre modifie votre Honneur et vous rend vos pouvoirs si
  vous étiez réduit au silence.
- **Maisons décoratives** (10) : elles ne servent à rien.

## Aura

Chaque joueur a une aura Lumineuse, Neutre ou Obscure, qui dépend d'abord de son rôle. Elle change ensuite :

- tuer un joueur qui ne ressuscite pas la rend Obscure ;
- ressusciter la rend Neutre ;
- être protégé par le Garde ou le Salvateur la rend Lumineuse, le temps de la protection.

Les cas propres à un rôle sont dans sa fiche. L'aura de l'Ange et de la Prêtresse reste toujours Lumineuse, celle du Grand Méchant
Loup toujours Obscure.

## Couples

Les amoureux sont choisis par le Cupidon ou tirés au hasard, et se découvrent 4 minutes après l'annonce des rôles.

- Si l'un meurt, l'autre meurt aussi.
- Une flèche leur indique où se trouve l'autre.
- `/ww don [%]` envoie une partie de sa vie à l'autre. Il faut qu'il ait assez de place pour la recevoir.
- Ils gagnent s'ils sont les derniers en vie. Le Cupidon peut gagner avec eux.

Exception : une mort causée par le [Rival](roles-solitaires.md#rival) n'entraîne pas celle du second amoureux, qui cherche
encore à gagner avec son Cupidon.

Deux autres sortes de couples existent :

- **Couple amnésique** : les amoureux ne se découvrent qu'à moins de 40 blocs l'un de l'autre. Avant cela, la mort de l'un
  n'entraîne pas celle de l'autre.
- **Couple maudit** : tant que les deux sont en vie, chacun a 1 ♥ de plus et ne subit pas de dégâts de chute. Ils ne peuvent pas
  gagner ensemble, même du même camp. À la mort de l'un, l'autre perd le bonus.

## Nouvelle Meute { #nouvelle-meute }

La Force d'un Loup-Garou baisse quand d'autres Loups sont à moins de 20 blocs :

| Loups réunis | Force restante |
| --- | --- |
| 1 | 100 % |
| 2 | 80 % |
| 3 | 60 % |
| 4 ou plus | 25 % |

Un Loup sans allié à moins de 80 blocs a toute sa Force, quel que soit son Honneur.

## Chat des Loups { #chat-des-loups }

Au début de chaque nuit, une fois la liste révélée, les Loups-Garous ont 30 secondes pour écrire un message anonyme avec
`/ww chatlg [message]`. La Petite Fille peut le lire.

## Hurlement

`/ww hurler` sert une seule fois à chaque Loup-Garou. Les autres Loups entendent le hurlement et voient sa direction
pendant 1 minute. Le hurleur apprend combien de Loups se trouvent à moins de 50 blocs de lui.

## Loup-Garou solitaire { #loup-garou-solitaire }

Avec cette option, désactivée par défaut, un Loup-Garou au hasard doit trahir les siens et gagner seul, une fois qu'il ne reste
qu'une partie des joueurs (entre 65 et 90 % du départ, au hasard). Il passe à 14 ♥.

## Élections

Cette option, désactivée par défaut, fait élire un Maire. À 50 minutes de jeu, les joueurs ont 2 minutes pour se présenter avec
`/ww election [message]`, puis 1 minute 30 pour voter avec `/ww election`. Le vote du Maire compte double, et il reçoit un de ces
pouvoirs :

- **Docteur** : il ressuscite une fois.
- **Fermier** : il n'a plus besoin de manger et fabrique parfois une pomme d'or de plus.
- **Croque-mort** : il gagne une pomme d'or à chaque mort dans son camp.
- **Forgeron** : il subit 10 % de dégâts en moins.

## Silence

Un joueur réduit au silence ne peut plus utiliser son rôle : ses pouvoirs et ses effets sont coupés. Il garde son camp, son
objectif et la vie déjà gagnée.

Le silence du troisième vote dure jusqu'à la fin, sauf en visitant les 4 sanctuaires. Celui du Loup-Garou Museleur ou du Ronin est
temporaire : il se termine même si son auteur meurt avant.

## Actions racontables { #actions-racontables }

Ce sont les actions que voient la Conteuse et l'Espion : tuer un joueur, ressusciter, ou utiliser certains pouvoirs, comme
espionner, infecter, ensorceler ou protéger. `/ww racontables` donne la liste pour les rôles de la partie.
