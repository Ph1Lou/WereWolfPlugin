# Einzelgänger-Rollen

Sofern nicht anders angegeben, gewinnt eine Einzelgänger-Rolle allein. Die hybriden Rollen dieser Seite schließen sich im Lauf der Partie einem Lager an.

Dauern und Entfernungen sind die der Standardeinstellungen. „Einmal pro Episode“ entspricht der standardmäßig aktiven Einstellung „jeden zweiten Tag“.

## Engel

*Leuchtende Aura*

Er hat 12 ♥. Binnen 4 Minuten nach der Bekanntgabe der Rollen wird er Schutzengel (`/ww guardian`) oder gefallener Engel (`/ww fallen`). Ohne Wahl entscheidet der Zufall. Seine Aura bleibt immer leuchtend.

## Assassine

*Dunkle Aura*

Er hat tagsüber Stärke I. Zweimal pro Partie kann er den Tod eines soeben getöteten Spielers auslöschen: Er wird nicht verkündet, und nur er kennt die Rolle.

Gegenstände: Bücher mit Schärfe III, Schutz III und Stärke (Bogen) III. Er kann die Grenzen für Schärfe, Stärke (Bogen) und Schutz auf Diamant um eine Stufe überschreiten.

## Barbar

*Neutrale Aura*

Sein erster Treffer gegen jeden Spieler verursacht doppelten Schaden. Einmal pro Partie kann er die Rolle eines im Umkreis von 25 Blöcken Verstorbenen verbergen.

Gegenstand: ein Buch mit Schärfe III.

## Verführerin

*Leuchtende Aura*

`/ww charm [Player]` lässt einen Spieler glauben, er sei mit ihr ein Paar, aber die Verführerin muss ohne ihn gewinnen. Ohne Wahl wird das Ziel bei der Enthüllung der Paare zufällig bestimmt.

- Stirbt der Verführte vor 2 Stunden Spielzeit, verliert sie 3 dauerhafte ♥.
- Stirbt das echte Paar, erhält sie Schnelligkeit I und 10 ♥ Absorption.
- Wenn sie stirbt, erfährt der Verführte die Wahrheit.

## Gefallener Engel

*Leuchtende Aura*

Er hat 12 ♥ und erfährt den Namen seines zufälligen Ziels. Tötet er es oder ist er an seinem Tod beteiligt, steigt er auf 15 ♥. Er gewinnt allein.

## Schutzengel

*Leuchtende Aura*

Er hat 15 ♥ und muss mit einem zufälligen Schützling gewinnen, dessen Richtung er sieht. Einmal pro Partie, wenn der Schützling weniger als 4 ♥ hat, gibt ihm `/ww regen` 1 Minute Regeneration I.

Stirbt der Schützling, fällt der Schutzengel auf 12 ♥ mit dauerhafter Schwäche I und muss allein gewinnen. Mit einer Einstellung gewinnt er stattdessen mit dem Dorf.

## Imitator

*Neutrale Aura*

Er hat Stärke I bis zur Mitte von Episode 6 oder bis zu seiner ersten Imitation.

Nach jeder Tötung hat er 10 Sekunden, um über eine anklickbare Nachricht zu wählen, ob er sein Opfer imitiert. Er übernimmt dann dessen Rolle und Aura, muss aber weiterhin allein gewinnen. Er imitiert immer nur eine Rolle.

## Mastermind

*Neutrale Aura*

`/ww guess [Player]` versucht, die Rolle eines Spielers zu erraten, einmal pro Spieler: 1 dauerhaftes ♥ gewonnen, wenn es stimmt, sonst verloren. Für 1 dauerhaftes ♥ deaktiviert `/ww mindsilence [Player]` die Rolle eines Spielers, den er erraten hat.

## Nekromant

*Dunkle Aura*

Er markiert für 5 Minuten die Spieler, die ihm auf weniger als 20 Blöcke nahe kamen. Einmal pro Partie steht ein sterbender markierter Spieler verflucht wieder auf: Der Nekromant stiehlt ihm langsam dauerhafte Herzen (höchstens 7), aus der Nähe schneller.

Tötet ein anderer Spieler den Verfluchten, wird der Mörder stattdessen verflucht.

## Flötenspieler

*Leuchtende Aura*

Sobald seine Flöte hergestellt ist (ein Stock umgeben von 8 Goldbarren), verzaubert er die Spieler im Umkreis von 20 Blöcken, 1 % alle 6 Sekunden. Der erste Treffer auf einen Spieler gibt 10 % dazu.

Er kann weitere Flöten herstellen und einmal pro Episode eine per Rechtsklick einem Spieler zustecken. Dieser verzaubert dann die Umstehenden, dreimal langsamer, und kann sie nicht loswerden. Er wird in der nächsten Episode benachrichtigt.

| Lebende Verzauberte | Vorteil |
| --- | --- |
| 3 | 2 dauerhafte ♥ |
| 6 | Stärke 0,5 |
| 9 | Stärke I und Schnelligkeit 0,5 |
| 12 | 1 dauerhaftes ♥ und Schnelligkeit I |
| Alle (mindestens 6) | Resistenz I |

## Pyromane

*Leuchtende Aura*

- `/ww recouvrir [Player1] [Player2]` übergießt zwei Spieler, denen er schon begegnet ist, mit Benzin und benachrichtigt sie. Alle 10 Minuten.
- `/ww enflammer`, einmal pro Episode, zündet alle übergossenen Spieler an: Sie verlieren 10 Minuten lang 2 ♥. Außerdem erleiden sie 15 % mehr Schaden durch den Pyromanen, bei jedem weiteren Mal 5 % mehr, bis zu 30 %.
- `/ww trap`, einmal pro Episode, macht das Gebäude, in dem er ist, 20 Minuten lang zur Falle. Es brennt, sobald ein Spieler eintritt, und ist dann unbenutzbar. Spieler im Umkreis von 15 Blöcken werden mit Benzin übergossen. Nach dem Brand hat die Urne eines Wahlbüros nur halb so viele Plätze.

## Abtrünniger

*Neutrale Aura*

Jeder Spieler erhält heimlich eine Farbe, blau oder rot. Eine steht für das Dorf, die andere für die Werwölfe, ohne Bezug zu den echten Lagern. Der Abtrünnige entdeckt die Farbe eines Spielers, wenn er 10 Sekunden im Umkreis von 20 Blöcken bleibt. Einmal pro Episode tauscht `/ww swap [Player]` dann ihre beiden Farben.

Seine Anzeige beginnt bei 50 % jeder Farbe und neigt sich zur Farbe des nächsten Spielers. Bei 100 % oder an Tag 11 je nach Mehrheitsfarbe schließt er sich dem passenden Lager an. Er erfährt dann, wie viele entdeckte Spieler dieser Farbe in Wahrheit zum gegnerischen Lager gehören.

Er hat dann Resistenz 0,5: nachts, wenn er sich dem Dorf angeschlossen hat, tagsüber bei den Werwölfen.

## Rivale { #rival }

*Dunkle Aura*

Er muss einen der beiden Liebenden töten. Ein Kompass zeigt ihm Amor und, sobald das Paar erraten ist, die Liebenden.

- `/ww analyser [Player1] [Player2] [Player3]`: wie viele der drei zum Paar gehören (alle 15 Minuten).
- `/ww deviner [Player1] [Player2]`: das Paar erraten (alle 30 Minuten). Ist es gefunden, erleidet er durch das Paar 30 % weniger Schaden.
- `/ww isoler`: hindert den nächsten Liebenden (15 Blöcke) 3 Minuten lang daran, Leben zu geben oder zu erhalten. Zweimal, sobald das Paar erraten ist.

Tötet er einen Liebenden, überlebt der andere und gewinnt weiterhin mit seinem Amor. Der Rivale wählt dann mit `/ww bonus <1-4>` einen dauerhaften Vorteil: 25 goldene Äpfel, Schnelligkeit II, Stärke I oder Regeneration I.

Stirbt das Paar ohne ihn, verliert er 5 dauerhafte ♥ und erhält dann alle 5 Minuten 1 zurück, bis er alle hat.

## Romulus oder Remus

*Neutrale Aura · Hybrid*

Diese zwei Brüder können zunächst zu dritt mit ihrer Adoptivmutter gewinnen: einem Werwolf, von dem sie nur die Rolle kennen. Sie haben Resistenz I, wenn sie mehr als 50 Blöcke voneinander entfernt sind. Kommt einer seiner Mutter nahe, erfährt sie es 2 Minuten später.

Stirbt ihre Mutter, erfahren sie, wer sie sind: Romulus bleibt Einzelgänger, Remus schließt sich den Werwölfen an. Wer seinen Bruder tötet, erhält Stärke I. Die Werwölfe sehen Remus erst in ihrer Liste, wenn sein Bruder getötet wurde.

## Ronin { #ronin }

*Dunkle Aura*

Er hat seine eigene Ehre von -4 bis 4 und beginnt bei -4. Seine Gewinne sind größer, und er behält die Vorteile der höchsten erreichten Stufe:

| Stufe | Leben | Weitere Wirkungen |
| --- | --- | --- |
| 4 | 13 ♥ | Resistenz I und Schnelligkeit I |
| 3 | 12 ♥ | Resistenz I |
| 2 | 11 ♥ | Resistenz 0,5 |
| 1 | 10 ♥ | Resistenz 0,5 |
| 0 | 10 ♥ | – |
| -1, -2 | 9 ♥ | – |
| -3 | 8 ♥ | – |
| -4 | 8 ♥ | 10 % mehr erlittener Schaden |

Er gewinnt 2, wenn er einen Werwolf oder Einzelgänger tötet, wenn er gegen einen Spieler stimmt und wenn er die 4 Heiligtümer besucht. Er verliert 1, wenn er einen Dorfbewohner tötet, in einer weiteren Urne leer stimmt oder in einer zu großen Gruppe bleibt, und 2, wenn die Abstimmung ihn bestimmt. Nicht abzustimmen kostet ihn nichts.

Über den Spielern sieht er weiße (positive Ehre) oder rote Partikel (negative). Einmal pro Episode fordert `/ww duel [Player]` einen Spieler heraus, länger, wenn seine eigene Stufe hoch ist:

- **Blutung** (positive Ehre): Das Ziel ist verlangsamt, erleidet mehr Schaden, und jeder Treffer des Ronin nimmt 5 Sekunden später ein weiteres halbes Herz;
- **Schweigen** (negative Ehre): Die Kräfte des Ziels sind deaktiviert, für 4 bis 20 Minuten.

Sobald er Stufe 0 erreicht hat, kann er selbst nicht mehr zum Schweigen gebracht werden.

## Betrüger

*Neutrale Aura · Hybrid*

Er betrügt langsam die Spieler im Umkreis von 20 Blöcken, 1 % alle 9 Sekunden. Er nimmt endgültig die Rolle des ersten Spielers bei 100 %, der zum einfachen Werwolf wird, wenn er zu den Werwölfen gehörte, sonst zum einfachen Dorfbewohner.

## Serienmörder

*Dunkle Aura*

Er hat Stärke I bis zu seiner ersten Tötung. Jeder getötete Spieler gibt ihm 1 dauerhaftes ♥ und einen goldenen Apfel.

Gegenstände: Bücher mit Schärfe III, Schutz III und Stärke (Bogen) III. Er kann alle Grenzen für Schärfe, Schutz und Stärke (Bogen) um eine Stufe überschreiten.

## Sukkubus

*Dunkle Aura*

`/ww charm [Player]` betört einen Spieler: Sie muss insgesamt 3 Minuten im Umkreis von 20 Blöcken bleiben. Dieser Spieler gewinnt dann mit ihr. Stirbt der Sukkubus, stirbt der Betörte an ihrer Stelle. Stirbt der Betörte, kann sie jemand anderen betören.

## Dieb

*Neutrale Aura · Hybrid*

Er hat Resistenz I bis zu seiner ersten Tötung. Dann übernimmt er Rolle und Aura seines Opfers und gewinnt mit diesem Lager.

## Rowdy

*Neutrale Aura*

`/ww mask [Player]` verbirgt 10 Minuten lang den Namen über dem Kopf eines Spielers, einmal pro Spieler.

- Nach seiner ersten Tötung hat er Resistenz je nach Zahl der Spieler, die sein Opfer getötet hatte: 0,5 bei 1 oder weniger, 0,75 bei 2, I bei 3, 1,25 bei 4 oder mehr.
- Er erhält 1 dauerhaftes ♥ für jedes Opfer, das jemanden getötet hatte.
- Im Umkreis von 25 Blöcken um einen Tod nimmt er die Hälfte der goldenen Äpfel des Opfers.
- Bei jeder Tötung wird er mit einer Chance von 10 % in der Todesnachricht enthüllt, plus 10 % für jedes Mal, das er goldene Äpfel genommen hat.

## Weißer Werwolf

*Dunkle Aura*

Die Werwölfe halten ihn für einen der Ihren, und er hat dieselben Effekte und denselben Chat, aber er muss allein gewinnen. Er hat 15 ♥.

## Irrlicht

*Leuchtende Aura*

Ob Tag oder Nacht, wenn es seine Rüstung ablegt, wird es unsichtbar. Es wird wieder sichtbar, wenn es ein Teil anlegt, oder nach 10 Minuten: nach 5, wenn nur noch es das Ende der Partie verhindert. Solange es unsichtbar ist, sieht es die Partikel anderer unsichtbarer Spieler, und Fußspuren führen es zum nächsten Spieler in Blickrichtung.

Einmal pro Nacht gibt ein Rechtsklick auf einen Spieler, während es unsichtbar ist, dessen Rolle.

- **Feder**: Ein Rechtsklick teleportiert es 50 Blöcke in Blickrichtung. 10 Minuten Abklingzeit.
- **Feuerwahn** (`/ww madness`): 1 Minute lang hat es Schnelligkeit I, und seine Treffer und Pfeile setzen Spieler 8 Sekunden in Brand. 10 Minuten Abklingzeit.
