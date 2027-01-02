# Rôles villageois

Ils gagnent quand il ne reste plus que des membres du Village. Les rôles hybrides de cette page peuvent changer de camp ou d'objectif en cours de partie.

Les durées et distances sont celles des réglages par défaut. « Une fois par épisode » correspond au réglage « tous les deux jours », actif par défaut.

## Analyste

*Aura Lumineuse · Informations mineures*

À partir de 50 minutes de jeu, `/ww observer [Pseudo]` indique si un joueur possède au moins un de ces effets : Force, Résistance, Faiblesse, Vitesse, Invisibilité ou Absorption. Cinq fois par partie, avec 5 minutes d'attente entre deux observations.

Une fois par partie, `/ww analyser [Pseudo]` donne la liste exacte des effets qu'avait un joueur au moment où il a été observé. Ce joueur en est averti et, s'il n'est pas du Village, il apprend le pseudo de l'Analyste. L'aura de l'Analyste devient alors Obscure.

## Ancien

*Aura Neutre*

Il a Résistance 0.5. La première fois qu'il est tué par un Loup-Garou, il ressuscite, mais perd cet effet. Face à un tueur du Village, pas de résurrection, mais ce tueur perd ses pouvoirs.

## Astronome

*Aura Obscure · Informations mineures*

Une fois par nuit, `/ww telescope` trace une ligne de particules vers un joueur au hasard qui n'est pas du Village et se trouve à plus de 20 blocs. Elle reste 2 minutes et ne suit pas les déplacements.

Son aura est Lumineuse la nuit et Obscure le jour.

## Aubergiste

*Aura Lumineuse · Informations mineures*

Il a 3 chambres. Le jour, un clic droit sur un joueur l'héberge pour la nuit. Le lendemain, un nouveau clic droit sur ce client donne le nombre de joueurs qu'il a croisés à moins de 10 blocs pendant la nuit, et le nom de l'un d'eux.

- Si un client tue quelqu'un, l'Aubergiste l'apprend et tous les clients sont renvoyés.
- La mort d'un client lui coûte la chambre, mais lui apprend le rôle du tueur.

Dans ces deux cas, son aura devient Obscure.

## Avocat

*Aura Lumineuse*

`/ww defendre [Pseudo]` empêche l'Honneur d'un joueur de baisser pendant 10 minutes. Il peut toujours augmenter. Attente de 10 minutes entre deux défenses, et jamais deux fois de suite le même joueur.

À la fin, l'Avocat apprend combien d'Honneur son client aurait perdu ou, si rien n'a changé, son niveau exact. Le client est prévenu que sa défense a pris fin.

## Bibliothécaire

*Aura Lumineuse · Informations mineures*

Trois fois par partie, `/ww livre [Pseudo]` demande à un joueur d'écrire dans son livre. À la mort du Bibliothécaire, tout le livre est publié dans le chat.

Objets : 4 bibliothèques.

## Bienfaiteur

*Aura Lumineuse*

Trois fois par partie, avec 5 minutes d'attente, `/ww conferer [Pseudo]` donne 1 ♥ permanent à un autre joueur, qui le reçoit 3 minutes plus tard. Une fois ses trois dons faits, le Bienfaiteur récupère 1 ♥ par minute.

Objets : 2 livres Protection II.

## Bohémienne

*Aura Lumineuse · Informations majeures*

Son Honneur vaut 1 au départ, et elle en connaît toujours le niveau. Toutes les 10 minutes, `/ww boheme [Pseudo] [1-2-3]` sacrifie de l'Honneur contre une information sur un joueur :

- **1** : son niveau d'Honneur ;
- **2** : le nombre de commandes qui l'ont visé et la nature de la dernière ;
- **3** : son camp (Village, Loups-Garous ou autre).

## Bouc émissaire

*Aura Obscure · Informations mineures*

En cas d'égalité à un vote par urne, c'est lui qui est désigné. Il ne subit aucune sanction de vote et apprend qui a voté contre lui.

Au vote à main levée, il choisit qui est désigné parmi les joueurs à égalité, et il est désigné lui-même s'il ne choisit pas. Sans égalité, il apprend le rôle d'un joueur en vie qui n'est pas le joueur désigné.

## Braconnier

*Aura Neutre*

Il sent les cadavres de Loups-Garous pendant 15 minutes : à moins de 50 blocs, il voit leur direction et leur distance par paliers de 10. En restant 10 secondes à moins de 10 blocs, il prend la fourrure.

La première fourrure donne Résistance 0.5, chaque suivante 0.1 de plus. Dès la première, son aura devient Obscure et il passe pour un Loup-Garou auprès des rôles à informations.

## Chaman

*Aura Neutre · Informations mineures*

Quand un joueur est tué, il peut sacrifier 1 ♥ permanent dans les 30 secondes pour recevoir 4 pseudos, dont celui du tueur. Son aura devient alors Obscure.

Il voit toujours le vrai rôle des morts, sauf si la mort est cachée : il sait alors seulement que quelqu'un est mort, et ne peut pas chercher le tueur.

## Chasseur

*Aura Neutre*

Contre les Loups-Garous, il inflige l'équivalent de Force 0.5, et 0.1 de plus par Loup tué, jusqu'à Force I. Un Loup-Garou qui le tue ne reçoit pas ses bonus.

À sa mort, il a 30 secondes pour tirer avec `/ww tirer [Pseudo]` sur un joueur autre que son tueur : la cible perd 6 ♥, sans descendre sous 1 ♥ et sans en mourir.

Objets : 64 flèches et un livre Puissance IV. Il peut monter son arc à Puissance IV.

## Chien Loup

*Aura Obscure · Hybride*

Il gagne avec le Village, mais peut passer chez les Loups-Garous avec `/ww changer` avant la révélation de la liste des Loups.

- **Forme villageoise** : les Loups le voient dans leur liste, lui ne les connaît pas. Les rôles à informations le voient chez les Loups-Garous. Il a Force la nuit.
- **Forme Loup-Garou** : il connaît les Loups, mais n'est pas dans leur liste. Les rôles à informations le voient au Village. Il n'a pas Force la nuit et son aura devient Lumineuse.

## Citoyen

*Aura Lumineuse · Informations mineures*

- **Vote par urne** : près d'un bureau (15 blocs), `/ww annuler` annule les votes de ce bureau, une fois par vote. À la fin, s'il a voté, il apprend combien de bulletins n'étaient pas blancs et qui était visé.
- **Vote à main levée** : trois fois par partie, il voit les votes de chacun 30 secondes avant le résultat. Une fois par partie, `/ww detourner [Pseudo]` change le joueur désigné.

Si la composition est cachée, il reçoit 3 rôles par épisode, dont un seul est présent dans la partie. Il voit aussi l'auteur de chaque message de l'événement Rumeurs.

## Comédien

*Aura Neutre*

Il a trois masques : Force, Résistance et Vitesse. Chaque matin, il peut en mettre un jusqu'au matin suivant avec `/ww masque`. Chaque masque ne sert qu'une fois.

## Conteuse

*Aura Lumineuse · Informations majeures*

À partir du jour 5, une fois par épisode, elle reçoit le matin la liste des joueurs qui ont fait une [action racontable](mecaniques.md#actions-racontables).

Objets : 2 bibliothèques.

## Corbeau

*Aura Obscure*

Il vote à distance avec `/ww vote [Pseudo]`, même contre un joueur jamais croisé. Son vote compte triple, mais ne prend qu'une place dans l'urne.

Le joueur visé subit Faiblesse I pendant 10 minutes. S'il est désigné par le vote, son bulletin suivant ne sera pas compté.

## Croupier

*Aura Neutre · Informations majeures*

Une fois par épisode, `/ww distribuer [Pseudo]` envoie au joueur choisi le pseudo d'un joueur au hasard et 3 rôles, dont celui de ce joueur. Un même joueur ne peut être choisi qu'une fois.

## Cupidon

*Aura Lumineuse · Hybride*

Dans les 4 minutes qui suivent l'annonce des rôles, il forme le [couple](mecaniques.md#couples) avec `/ww couple [Pseudo1] [Pseudo2]`. Sans choix, le couple est tiré au hasard. Il gagne avec son couple ou, s'il n'existe plus, avec le Village.

Objets : un livre Frappe I, 64 flèches et 3 ficelles.

## Détective

*Aura Lumineuse · Informations majeures*

À partir du jour 5, une fois par épisode, `/ww inspecter [Pseudo1] [Pseudo2]` compare deux joueurs déjà rencontrés. Il reçoit une couleur, bleu ou jaune : l'une veut dire « même camp », l'autre « camps différents ». Le sens est fixe pour la partie, mais il ne le connaît pas.

À partir du jour 9, il peut tenter de le trouver après une enquête avec `/ww deviner`. S'il se trompe, il perd son pouvoir.

## Druide

*Aura Obscure · Informations mineures*

À partir du jour 5, une fois par épisode, en mangeant une pomme d'or en étant accroupi, il apprend combien de joueurs ont une aura Obscure à moins de 50 blocs.

## Enfant Sauvage

*Aura Neutre · Hybride*

Dans les 4 minutes qui suivent l'annonce des rôles, il choisit un modèle avec `/ww choisir [Pseudo]` (au hasard sinon). Il gagne avec le Village, mais devient Loup-Garou si son modèle meurt.

Une fois transformé, chaque hurlement lui donne une information : la distance du hurleur si l'Honneur de son modèle était positif, sinon le nombre de Loups-Garous autour du hurleur.

## Ermite

*Aura Neutre*

Il perd ses forces au milieu de la foule. On compte les joueurs dans un rayon de 20 blocs, et lui avec :

| Joueurs | Effet |
| --- | --- |
| 5 ou plus | Faiblesse I |
| 4 ou moins | Force I le jour, Résistance I la nuit |
| Seul | Les mêmes, avec Vitesse 0.5 en plus |

Il ne peut voter que blanc. Sa mort n'est pas annoncée, et il ne peut être ni ressuscité ni infecté.

## Espion

*Aura Neutre · Informations mineures*

À partir du jour 5, `/ww spy [Pseudo1] [Pseudo2]` espionne un ou deux joueurs pendant 10 minutes. Il apprend ensuite si au moins l'un d'eux a fait une [action racontable](mecaniques.md#actions-racontables). Il ne peut pas espionner deux fois de suite le même joueur.

## Fossoyeur

*Aura Obscure · Informations mineures*

En restant 10 secondes sur le lieu d'une mort, il apprend quels joueurs le mort a croisés en dernier (6 au maximum). Le cadavre se dégrade toutes les 7 minutes :

| État | Ce qu'il apprend |
| --- | --- |
| 0 | 2/3 des joueurs croisés et le vrai rôle du mort |
| 1 | 2/3 des joueurs croisés |
| 2 | 1/3 des joueurs croisés |
| 3 | Rien |

Une fois par épisode, `/ww fossoyer` traque le prochain mort : des particules montrent sa direction, de plus en plus précisément, et il obtient un tiers de joueurs en plus sur place.

## Frère Siamois

*Aura Neutre*

Ils sont deux, avec 2 ♥ permanents en plus chacun, et se découvrent avec la liste des Loups. Au-delà de 5 ♥, leurs vies sont liées : les dégâts de l'un font baisser la vie de l'autre.

## Garde

*Aura Neutre*

Chaque jour, `/ww garder [Pseudo]` protège un autre joueur pendant 10 minutes. Chaque joueur ne peut être protégé qu'une fois. La protection donne une aura Lumineuse.

Si le protégé est tué par un Loup-Garou, il ressuscite. Le Garde perd alors son pouvoir, gagne Résistance 0.5 pendant 20 minutes et son aura devient Obscure.

## Idiot du Village

*Aura Lumineuse*

S'il tombe sous les coups d'un villageois ou d'un solitaire, il ressuscite une fois, avec 2 ♥ permanents en moins, et son rôle est annoncé à tous.

## Illusionniste

*Aura Neutre*

Une fois par partie, il active son pouvoir avec `/ww activate`. À la mort suivante, un joueur au hasard qui n'est pas Loup-Garou apparaît dans la liste des Loups. Une minute plus tard, ce joueur l'apprend, et l'Illusionniste reçoit 3 pseudos dont le sien.

## Inquisiteur

*Aura Neutre · Informations mineures*

Au début du jour, il peut châtier un joueur avec `/ww chatiment [Pseudo]`. Un Loup-Garou perd ses pouvoirs et ses effets. Si la cible n'est pas un Loup, c'est l'Inquisiteur qui perd son pouvoir.

## Interprête

*Aura Neutre*

Il a une liste de 4 rôles du Village absents de la partie : un à informations majeures, un à informations mineures et deux autres. Avant chaque épisode, il peut en choisir un et le jouer pendant tout l'épisode.

Il faut attendre 2 épisodes avant de reprendre le même rôle, qui revient dans l'état où il l'avait laissé.

## Jumeau

*Aura Lumineuse*

Ils sont deux et se découvrent après 45 minutes de jeu. À partir du jour 6, au milieu de chaque épisode, si plus de 100 blocs les séparent, chacun reçoit une information sur l'entourage de son jumeau (50 blocs) : pour l'un, un rôle qui s'y trouve ; pour l'autre, un camp (Loups-Garous ou solitaires) auquel un joueur présent n'appartient pas. Les deux informations s'échangent à chaque épisode.

- À plus de 50 blocs l'un de l'autre, une pomme d'or mangée par l'un donne aussi l'Absorption à l'autre.
- Si l'un meurt, l'autre a Force 0.5 et Vitesse 0.5 pendant 5 minutes.

## Lapin

*Aura Lumineuse*

Les membres du Village à moins de 15 blocs subissent 10 % de dégâts en moins, sauf s'ils ont déjà Résistance. Il court 10 % plus vite, ou 20 % sous 3 ♥, mais a Faiblesse I la nuit.

## Marchande de Fruit

*Aura Lumineuse · Informations mineures*

`/ww compter` compte les pommes d'or des joueurs à moins de 50 blocs. Elle reçoit ce nombre, puis le nouveau 10 minutes plus tard. Le pouvoir revient au bout de 20 minutes. Si un joueur compté meurt entre-temps, elle en est informée.

Une pomme d'or sur quatre lui rend 3 ♥ au lieu de 2, et la nourriture la nourrit un peu plus.

## Mire

*Aura Neutre · Informations mineures*

En mangeant une pomme d'or, il apprend quel joueur a le moins de vie par rapport à son maximum. Il est prévenu quand un joueur à moins de 60 blocs passe sous 3 ♥, et reçoit 1 ♥ d'Absorption quand c'est lui.

## Montreur d'Ours

*Aura Lumineuse · Informations majeures*

Une fois par épisode, au début du jour, son ours grogne dans le chat une fois par Loup-Garou à moins de 50 blocs.

Son aura suit le nombre de grognements : Lumineuse pour 0, Neutre pour 1, Obscure à partir de 2.

## Occultiste

*Aura Obscure · Informations mineures*

Il ne voit le rôle d'un mort que si celui-ci, ou son tueur, a une aura Obscure. Son Honneur n'y change rien.

Après chaque meurtre, le tueur est marqué de particules noires, qui passent aux joueurs qu'il croise, puis à ceux que ces joueurs croisent. L'Occultiste les voit entre 1 et 5 minutes après la mort.

## Oracle

*Aura Neutre · Informations mineures*

À partir du jour 6, il peut connaître chaque jour l'aura d'un joueur avec `/ww oracle [Pseudo]`.

## Petite Fille

*Aura Neutre*

La nuit, elle devient invisible en enlevant son armure. Elle laisse alors des particules bleues que voient le Loup-Garou Perfide et le Feu Follet, et voit elle-même leurs particules. Elle lit le chat des Loups et entend leurs hurlements.

Objets : 3 TNT.

## Prêtresse

*Aura Lumineuse · Informations majeures*

Le jour, `/ww consulter [Pseudo]` espionne un joueur à moins de 10 blocs contre 2 ♥ permanents. Elle apprend son rôle si c'est un Loup-Garou, et rien sinon. Elle récupère 1 ♥ quand un joueur espionné meurt.

Elle voit toujours le vrai rôle des morts. Sa mort [inverse le tableau](mecaniques.md#role-des-morts) des rôles affichés, pour tout le monde. Son aura reste toujours Lumineuse.

Objets : 4 obsidiennes.

## Prophétesse

*Aura Neutre · Informations mineures*

À chaque nouvel épisode, elle apprend quels joueurs ont changé d'aura depuis le début du précédent.

## Rebouteux

*Aura Lumineuse*

`/ww guerir [Pseudo]` protège jusqu'à 3 joueurs dans la partie, sans les prévenir. Quand un protégé passe sous 4 ♥, il récupère 3 ♥, une seule fois. Le Rebouteux sait qu'une guérison a eu lieu, mais pas pour qui.

Les pommes d'or lui rendent 3 ♥ au lieu de 2.

## Renard

*Aura Lumineuse · Informations mineures*

Il a Vitesse 0.5 la nuit. Trois fois par partie, une seule fois par nuit, `/ww flairer [Pseudo]` flaire un joueur : il faut rester 90 secondes à moins de 15 blocs. Après le troisième, il apprend combien de Loups-Garous se trouvent parmi les joueurs flairés.

Son aura devient Obscure s'il a flairé un Loup-Garou.

## Salvateur

*Aura Lumineuse*

Une fois par épisode, `/ww proteger [Pseudo]` donne à un joueur Résistance I, 50 % de dégâts de chute en moins et une aura Lumineuse jusqu'à la fin de l'épisode. Le joueur n'est pas prévenu.

## Servante dévouée

*Aura Neutre*

Une fois par partie, quand un membre du Village est tué, elle peut prendre son rôle. Le mort est alors annoncé comme Servante dévouée. Elle ne peut pas le faire si elle est la tueuse.

## Serviteur

*Aura Lumineuse*

À partir du jour 5, un maître lui est attribué au hasard à chaque épisode, sans que celui-ci le sache. À moins de 25 blocs de lui, il a Force 0.5.

Si son maître le tue, il ressuscite, une seule fois. Il garde ensuite ce maître et a Faiblesse I près de lui.

## Soeur

*Aura Lumineuse*

À moins de 20 blocs d'une autre Sœur, elle a Résistance I. Les Sœurs se découvrent avec la liste des Loups. Quand l'une meurt, chaque survivante choisit de connaître soit le pseudo, soit le rôle du tueur.

## Sorcière

*Aura Obscure*

À chaque mort d'un joueur non infecté, elle a 5 secondes pour utiliser une de ses deux potions, une seule fois chacune :

- **Potion de vie** : ressuscite le mort. Par défaut, elle se ressuscite aussi elle-même.
- **Potion de mort** : le tueur reçoit 1 ♥ d'Absorption de moins par pomme d'or, jusqu'à la mort de la Sorcière.

Elle ne connaît l'identité du mort que s'il est à moins de 80 blocs.

## Témoin

*Aura Lumineuse · Informations mineures*

Avec la liste des Loups, il apprend le pseudo d'un Loup-Garou, le coupable. Il inflige 30 % de dégâts en moins à ce joueur et perd 2 ♥ permanents si celui-ci meurt.

## Tombeur

*Aura Lumineuse · Hybride*

La première fois qu'il est tué par un joueur, il ressuscite en couple avec son tueur.

## Trappeur

*Aura Lumineuse*

Chaque jour, `/ww pister [Pseudo]` lui montre la direction d'un joueur, qui en est averti.

## Trublion

*Aura Neutre*

À l'annonce des rôles, il apprend s'il gagne avec le Village ou seul. Dans ce second cas, il peut monter son épée un niveau de Tranchant plus haut. Chacun de ses pouvoirs sert une fois :

- `/ww switch [Pseudo1] [Pseudo2]` échange les rôles de deux joueurs, avant la révélation de la liste des Loups ;
- `/ww tp [Pseudo]` téléporte un joueur au hasard sur la carte ;
- `/ww tpall` disperse tous les autres joueurs. S'il ne l'a pas utilisé, cela arrive à sa mort.

## Vaudouiste

*Aura Obscure · Informations mineures*

Après 2 minutes passées au total à moins de 20 blocs d'un joueur, `/ww vaudou [Pseudo]` crée sa poupée pour 15 minutes (3 à la fois au maximum). Il est prévenu de chaque dégât que ce joueur subit.

Si ce joueur est tué, `/ww sacrifier` lui révèle le rôle du tueur contre 1 ♥ permanent.

## Vieux sage

*Aura Lumineuse · Informations mineures*

À partir du jour 6, il compte les auras autour de lui : un joueur qui reste à moins de 15 blocs fait monter le compteur de son aura de 1 par seconde. Les trois totaux lui sont donnés à chaque épisode, puis repartent de zéro.

## Villageois

*Aura Lumineuse*

Il n'a aucun pouvoir.

## Voyante

*Aura Lumineuse · Informations majeures*

Une fois par épisode, `/ww voir [Pseudo]` donne deux rôles : le vrai, et un second pris dans la composition. La paire compte toujours au moins un rôle du Village. Avec le réglage « Voyante bavarde », les deux rôles sont aussi annoncés à tous.

Objets : 4 bibliothèques et 4 obsidiennes.
