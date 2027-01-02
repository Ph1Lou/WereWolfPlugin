# Rôles loups-garous

Ils gagnent quand il ne reste plus que des Loups-Garous.

## Ce que tous les Loups-Garous ont en commun

- **Force I la nuit**, qui varie selon [l'Honneur](mecaniques.md#honneur) et [la taille de la meute](mecaniques.md#nouvelle-meute).
- **Speed I et 2 ♥ d'Absorption pendant 1 minute** après chaque joueur tué.
- La **liste des Loups-Garous**, 30 minutes après le début de la partie.
- Le [chat des Loups](mecaniques.md#chat-des-loups) et un [hurlement](mecaniques.md#hurlement) par partie.

Les fiches ci-dessous ne donnent que ce qui change par rapport à ces règles.

## Grand Méchant Loup

*Aura Obscure*

Il a aussi Force I le jour. Quand un autre Loup-Garou meurt, il la perd, puis en retrouve la moitié après un cycle sans mort de Loup. Son aura reste toujours Obscure.

## Infect Père des Loups

*Aura Obscure*

Il corrompt peu à peu les joueurs à moins de 20 blocs : 100 % en 500 secondes s'il est seul, et plus vite quand d'autres Loups sont près d'eux.

Une fois par partie, quand un joueur corrompu à 100 % est tué par un Loup-Garou, il peut l'infecter dans les 5 secondes : le joueur ressuscite, garde ses pouvoirs et rejoint les Loups-Garous.

## Loup Sanguinaire

*Aura Obscure*

Les joueurs blessés laissent des traces rouges au sol pendant 2 minutes, de moins en moins nombreuses. Il les voit à moins de 40 blocs, pendant 1 minute.

`/ww traquer [Pseudo]` fait durer trois fois plus longtemps la plaie et les traces d'un joueur, et les met en évidence. Il peut traquer quelqu'un d'autre 15 minutes après la mort de sa cible.

## Loup Ténébreux

*Aura Lumineuse*

Une fois par partie, la nuit, `/ww tenebres` aveugle pendant 15 secondes tous les joueurs à moins de 100 blocs qui ne sont pas Loups-Garous. Être frappé au corps-à-corps par un joueur fait cesser l'effet. Son aura devient alors Obscure.

## Loup-Garou

*Aura Obscure*

Il n'a pas de pouvoir particulier.

## Loup-Garou Alerteur

*Aura Neutre*

Une fois par épisode, `/ww alerte [Pseudo]` cible un joueur. Après 3 minutes passées au total à moins de 20 blocs, le rôle de la cible est révélé à un autre Loup-Garou au hasard. Les deux Loups apprennent le pseudo l'un de l'autre. Le pouvoir est sans effet sur un Loup-Garou.

## Loup-Garou Alpha

*Aura Obscure*

Au début de chaque nuit, il reçoit 2 ♥ d'Absorption pendant 5 minutes. Son pseudo est visible des autres Loups dans le chat.

## Loup-Garou Amnésique

*Aura Obscure*

Les autres Loups ne le découvrent dans leur liste qu'entre 70 et 90 minutes de jeu, à un horaire tiré au hasard. Lui part d'une liste vide, qui se remplit à mesure qu'il croise des Loups (10 blocs). Il n'a pas accès au chat des Loups.

## Loup-Garou Craintif

*Aura Neutre*

La compagnie des siens l'affaiblit. On compte les Loups-Garous dans un rayon de 20 blocs, et lui avec :

| Loups-Garous | Effet |
| --- | --- |
| 5 ou plus | Faiblesse I, sans Force |
| 3 ou 4 | Aucun |
| 2 ou moins | Résistance I le jour, Force I la nuit |
| Seul | Les mêmes, avec Vitesse 0.5 en plus |

Il ne peut voter que blanc et ne peut pas hurler. Sa mort n'est pas annoncée, et il ne peut être ni ressuscité ni infecté.

## Loup-Garou Déloyal

*Aura Obscure*

`/ww nuire`, utilisable deux fois, fait perdre 1 d'Honneur à quiconque se trouve à moins de 30 blocs de lui. Les Loups-Garous touchés en sont avertis et apprennent son pseudo.

## Loup-Garou Faussaire

*Aura Neutre*

Une fois par épisode, `/ww fausser [Pseudo]` donne un rôle de façade à un autre joueur jusqu'à la fin de l'épisode :

- un Loup-Garou passe pour un villageois ou un solitaire, avec une aura Lumineuse ;
- les autres passent pour un Loup-Garou ou un solitaire, avec une aura Obscure.

Si ce joueur meurt pendant ce temps, c'est sa façade qui est annoncée, mais le Faussaire perd 2 ♥ permanents.

## Loup-Garou Feutré

*Aura Obscure*

Une fois par épisode, il choisit son rôle de façade parmi deux rôles encore en vie hors des Loups-Garous. Celui qu'il écarte n'est plus jamais proposé. Sans choix, l'un des deux est pris au hasard. C'est ce rôle que voient les rôles à informations, et il en prend l'aura.

## Loup-Garou Grimeur

*Aura Lumineuse*

Le premier joueur qu'il tue peut être annoncé avec le rôle d'un Loup-Garou encore en vie. À sa propre mort, le Grimeur est alors annoncé avec le rôle de sa victime.

## Loup-Garou Hurleur

*Aura Obscure*

Il a droit à 3 hurlements au lieu d'un. Quand un autre Loup hurle, il reçoit Régénération II pendant 7 secondes et le pseudo du hurleur.

## Loup-Garou Mesquin

*Aura Obscure*

Le menu d'une urne lui propose aussi de la saboter, à n'importe quel moment, même pleine, et trois fois au total : les villageois qui y votent contre un joueur ne gagnent alors plus d'Honneur.

## Loup-Garou Museleur

*Aura Obscure*

Une fois par épisode, `/ww museler [Pseudo]` cible un joueur. En restant 5 minutes à moins de 20 blocs de lui avant la fin de l'épisode, il le réduit au [silence](mecaniques.md#silence) pendant tout l'épisode suivant. Chaque autre Loup proche de la cible accélère le muselage.

Les autres Loups connaissent sa cible. Si elle n'est pas du Village, elle apprend qui l'a muselée.

## Loup-Garou Mystique

*Aura Lumineuse*

À chaque mort d'un Loup-Garou, il apprend le pseudo et le rôle d'un joueur hors de son camp. Il ne peut pas écrire dans le chat des Loups.

## Loup-Garou Perfide

*Aura Neutre*

La nuit, il n'a Force I qu'en enlevant son armure, ce qui le rend aussi invisible. Il laisse alors des particules rouges que voient la Petite Fille et le Feu Follet, et voit lui-même leurs particules.

## Loup-Garou Vengeur

*Aura Lumineuse*

Il commence avec 7 ♥ et gagne 1 ♥ permanent à chaque mort d'un Loup-Garou, puis un demi à partir de 12 ♥. Son aura devient Obscure au-dessus de 10 ♥.

## Vilain Petit Loup

*Aura Obscure*

La nuit, il a Force 0.5 au lieu de Force I, et Vitesse 0.5.
