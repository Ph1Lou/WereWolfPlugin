# Dorfbewohner-Rollen

Sie gewinnen, wenn nur noch Mitglieder des Dorfes übrig sind. Die hybriden Rollen dieser Seite können im Lauf der Partie Lager oder Ziel wechseln.

Dauern und Entfernungen sind die der Standardeinstellungen. „Einmal pro Episode“ entspricht der standardmäßig aktiven Einstellung „jeden zweiten Tag“.

## Analytiker

*Leuchtende Aura · Kleine Information*

Ab 50 Minuten Spielzeit sagt `/ww observe [Player]`, ob ein Spieler mindestens einen dieser Effekte hat: Stärke, Resistenz, Schwäche, Schnelligkeit, Unsichtbarkeit oder Absorption. Fünfmal pro Partie, mit 5 Minuten zwischen zwei Beobachtungen.

Einmal pro Partie gibt `/ww analyse [Player]` die genaue Liste der Effekte, die ein Spieler bei der Beobachtung hatte. Dieser wird benachrichtigt und erfährt, wenn er nicht zum Dorf gehört, den Namen des Analytikers. Die Aura des Analytikers wird dann dunkel.

## Astronom

*Dunkle Aura · Kleine Information*

Einmal pro Nacht zieht `/ww telescope` eine Partikellinie zu einem zufälligen Spieler, der nicht zum Dorf gehört und mehr als 20 Blöcke entfernt ist. Sie hält 2 Minuten und folgt Bewegungen nicht.

Seine Aura ist nachts leuchtend und tagsüber dunkel.

## Bärenführer

*Leuchtende Aura · Große Information*

Einmal pro Episode, zu Beginn des Tages, knurrt sein Bär im Chat einmal für jeden Werwolf im Umkreis von 50 Blöcken.

Seine Aura folgt der Zahl der Knurrer: leuchtend bei 0, neutral bei 1, dunkel ab 2.

## Wohltäter

*Leuchtende Aura*

Dreimal pro Partie, mit 5 Minuten Abstand, gibt `/ww conferer [Player]` einem anderen Spieler 1 dauerhaftes ♥, das 3 Minuten später ankommt. Nach allen drei Geschenken heilt der Wohltäter 1 ♥ pro Minute.

Gegenstände: 2 Bücher mit Schutz II.

## Wahrsagerin

*Leuchtende Aura · Große Information*

Sie beginnt mit 1 Ehre und kennt immer ihre Stufe. Alle 10 Minuten tauscht `/ww boheme [Player] [1-2-3]` Ehre gegen Informationen über einen Spieler:

- **1**: seine Ehrenstufe;
- **2**: die Zahl der Befehle, die auf ihn gerichtet waren, und die Art des letzten;
- **3**: sein Lager (Dorf, Werwölfe oder anderes).

## Knocheneinrenker

*Leuchtende Aura*

`/ww guerir [Player]` schützt bis zu 3 Spieler pro Partie, ohne sie zu benachrichtigen. Fällt ein geschützter Spieler unter 4 ♥, heilt er 3 ♥, nur einmal. Der Knocheneinrenker weiß, dass eine Heilung stattfand, aber nicht bei wem.

Goldene Äpfel heilen ihn um 3 ♥ statt 2.

## Bürger

*Leuchtende Aura · Kleine Information*

- **Urnenabstimmung**: In der Nähe eines Wahlbüros (15 Blöcke) annulliert `/ww annuler` dessen Stimmen, einmal pro Abstimmung. Am Ende erhält er, falls er abgestimmt hat, die Zahl der nicht leeren Stimmen und die Liste der Spieler, gegen die gestimmt wurde.
- **Offene Abstimmung**: Dreimal pro Partie sieht er 30 Sekunden vor dem Ergebnis alle Stimmen. Einmal pro Partie ändert `/ww detourner [Player]`, wer bestimmt wird.

Ist die Zusammenstellung verborgen, erhält er jede Episode 3 Rollen, von denen nur eine in der Partie ist. Außerdem sieht er beim Ereignis Gerüchte, wer welche Nachricht geschrieben hat.

## Komödiant

*Neutrale Aura*

Er hat drei Masken: Stärke, Resistenz und Schnelligkeit. Jeden Morgen kann er mit `/ww mask` eine bis zum nächsten Morgen aufsetzen. Jede Maske ist nur einmal verwendbar.

## Croupier

*Neutrale Aura · Große Information*

Einmal pro Episode schickt `/ww distribute [Player]` dem gewählten Spieler den Namen eines zufälligen Spielers und 3 Rollen, darunter dessen Rolle. Derselbe Spieler kann nur einmal gewählt werden.

## Amor

*Leuchtende Aura · Hybrid*

Binnen 4 Minuten nach der Bekanntgabe der Rollen bildet er mit `/ww lovers [Player1] [Player2]` das [Liebespaar](mechanics.md#lovers). Ohne Wahl ist das Paar zufällig. Er gewinnt mit seinem Paar oder, wenn es nicht mehr existiert, mit dem Dorf.

Gegenstände: ein Buch mit Schlag I, 64 Pfeile und 3 Fäden.

## Detektiv

*Leuchtende Aura · Große Information*

Ab Tag 5 vergleicht `/ww inspect [Player1] [Player2]` einmal pro Episode zwei Spieler, denen er schon begegnet ist. Er erhält eine Farbe, blau oder gelb: Eine bedeutet „gleiches Lager“, die andere „verschiedene Lager“. Die Bedeutung steht für die Partie fest, aber er kennt sie nicht.

Ab Tag 9 kann er nach einer Ermittlung mit `/ww guess` versuchen, sie zu erraten. Liegt er falsch, verliert er seine Kraft.

## Ergebene Magd

*Neutrale Aura*

Einmal pro Partie, wenn ein Mitglied des Dorfes getötet wird, kann sie dessen Rolle übernehmen. Das Opfer wird dann als ergebene Magd verkündet. Sie kann das nicht, wenn sie selbst getötet hat.

## Druide

*Dunkle Aura · Kleine Information*

Ab Tag 5, einmal pro Episode, erfährt er, wenn er geduckt einen goldenen Apfel isst, wie viele Spieler im Umkreis von 50 Blöcken eine dunkle Aura haben.

## Ältester

*Neutrale Aura*

Er hat Resistenz 0,5. Tötet ihn zum ersten Mal ein Werwolf, steht er wieder auf, verliert aber diesen Effekt. Tötet ihn ein Mitglied des Dorfes, stirbt er, und sein Mörder verliert seine Kräfte.

## Fuchs

*Leuchtende Aura · Kleine Information*

Er hat nachts Schnelligkeit 0,5. Dreimal pro Partie, aber nur einmal pro Nacht, beschnüffelt `/ww smell [Player]` einen Spieler: Er muss 90 Sekunden im Umkreis von 15 Blöcken bleiben. Nach dem dritten erfährt er, wie viele Werwölfe unter den Beschnüffelten sind.

Seine Aura wird dunkel, wenn er einen Werwolf beschnüffelt hat.

## Obsthändlerin

*Leuchtende Aura · Kleine Information*

`/ww count` zählt die goldenen Äpfel der Spieler im Umkreis von 50 Blöcken. Sie erhält diese Zahl und 10 Minuten später die neue. Die Kraft kehrt nach 20 Minuten zurück. Stirbt inzwischen ein gezählter Spieler, wird sie benachrichtigt.

Jeder vierte goldene Apfel heilt sie um 3 ♥ statt 2, und Nahrung sättigt sie etwas mehr.

## Herzensbrecher

*Leuchtende Aura · Hybrid*

Wird er zum ersten Mal von einem Spieler getötet, steht er als Liebespaar mit seinem Mörder wieder auf.

## Totengräber

*Dunkle Aura · Kleine Information*

Bleibt er 10 Sekunden an einer Todesstelle, erfährt er, welchen Spielern das Opfer zuletzt begegnet ist (höchstens 6). Die Leiche verfällt alle 7 Minuten:

| Zustand | Was er erfährt |
| --- | --- |
| 0 | 2/3 der Spieler und die wahre Rolle des Opfers |
| 1 | 2/3 der Spieler |
| 2 | 1/3 der Spieler |
| 3 | Nichts |

Einmal pro Episode verfolgt `/ww dig` den nächsten Tod: Partikel zeigen immer genauer die Richtung, und er erhält vor Ort ein Drittel der Spieler mehr.

## Wache

*Neutrale Aura*

Jeden Tag schützt `/ww garder [Player]` einen anderen Spieler für 10 Minuten. Jeder Spieler kann nur einmal geschützt werden. Der Schutz gibt eine leuchtende Aura.

Wird der Geschützte von einem Werwolf getötet, steht er wieder auf. Die Wache verliert dann ihre Kraft, erhält 20 Minuten Resistenz 0,5, und ihre Aura wird dunkel.

## Eremit

*Neutrale Aura*

Seine Effekte hängen von der Zahl der Spieler im Umkreis von 20 Blöcken ab, ihn eingeschlossen:

| Spieler | Wirkung |
| --- | --- |
| 5 oder mehr | Schwäche I |
| 4 oder weniger | Stärke I am Tag, Resistenz I bei Nacht |
| Allein | Dasselbe, dazu Schnelligkeit 0,5 |

Er kann nur leere Stimmen abgeben. Sein Tod wird nicht verkündet, und er kann weder wiederbelebt noch infiziert werden.

## Jäger

*Neutrale Aura*

Gegen Werwölfe verursacht er so viel wie mit Stärke 0,5, plus 0,1 pro getötetem Werwolf, bis Stärke I. Ein Werwolf, der ihn tötet, erhält die üblichen Vorteile nicht.

Wenn er stirbt, hat er 30 Sekunden, um mit `/ww shot [Player]` auf einen anderen Spieler als seinen Mörder zu schießen: Das Ziel verliert 6 ♥, fällt aber nicht unter 1 ♥ und stirbt nicht daran.

Gegenstände: 64 Pfeile und ein Buch mit Stärke (Bogen) IV. Er kann seinen Bogen auf Stärke (Bogen) IV bringen.

## Illusionist

*Neutrale Aura*

Einmal pro Partie aktiviert er mit `/ww activate` seine Kraft. Beim nächsten Tod erscheint ein zufälliger Spieler, der kein Werwolf ist, in der Werwolfliste. Eine Minute später wird dieser benachrichtigt, und der Illusionist erhält 3 Namen, darunter dessen Namen.

## Gastwirt

*Leuchtende Aura · Kleine Information*

Er hat 3 Zimmer. Am Tag beherbergt ein Rechtsklick auf einen Spieler diesen für die Nacht. Am nächsten Tag gibt ein weiterer Rechtsklick auf diesen Gast die Zahl der Spieler, denen er nachts auf weniger als 10 Blöcke begegnet ist, und den Namen eines davon.

- Tötet ein Gast jemanden, wird der Gastwirt benachrichtigt, und alle Gäste werden hinausgeworfen.
- Stirbt ein Gast, erfährt der Gastwirt die Rolle des Mörders und verliert das Zimmer.

In beiden Fällen wird seine Aura dunkel.

## Inquisitor

*Neutrale Aura · Kleine Information*

Zu Beginn des Tages kann er mit `/ww punishment [Player]` einen Spieler bestrafen. Ein Werwolf verliert seine Kräfte und Effekte. Ist das Ziel kein Werwolf, verliert stattdessen der Inquisitor seine Kraft.

## Darsteller

*Neutrale Aura*

Er hat eine Liste von 4 Dorfrollen, die nicht in der Partie sind: eine mit großer Information, eine mit kleiner Information und zwei weitere. Vor jeder Episode kann er eine wählen und sie die ganze Episode spielen.

Er muss 2 Episoden warten, bevor er dieselbe Rolle wieder nimmt. Sie kehrt in dem Zustand zurück, in dem er sie verlassen hat.

## Anwalt

*Leuchtende Aura*

`/ww defendre [Player]` verhindert 10 Minuten lang, dass die Ehre eines Spielers sinkt. Steigen kann sie weiterhin. Zwischen zwei Verteidigungen liegen 10 Minuten, und nie zweimal hintereinander derselbe Spieler.

Am Ende erfährt der Anwalt, wie viel Ehre sein Mandant verloren hätte, oder, wenn sich nichts geändert hat, seine genaue Stufe. Dem Mandanten wird mitgeteilt, dass seine Verteidigung beendet ist.

## Bibliothekarin

*Leuchtende Aura · Kleine Information*

Dreimal pro Partie bittet `/ww book [Player]` einen Spieler, in ihr Buch zu schreiben. Stirbt die Bibliothekarin, wird das ganze Buch im Chat veröffentlicht.

Gegenstände: 4 Bücherregale.

## Kleines Mädchen

*Neutrale Aura*

Nachts wird es unsichtbar, wenn es seine Rüstung ablegt. Es hinterlässt dann blaue Partikel, die der hinterhältige Werwolf und das Irrlicht sehen, und sieht im Gegenzug ihre. Es liest den Chat der Werwölfe und hört ihr Heulen.

Gegenstände: 3 TNT.

## Mire

*Neutrale Aura · Kleine Information*

Isst sie einen goldenen Apfel, erfährt sie, welcher Spieler im Verhältnis zu seinem Maximum am wenigsten Leben hat. Sie wird gewarnt, wenn ein Spieler im Umkreis von 60 Blöcken unter 3 ♥ fällt, und erhält 1 ♥ Absorption, wenn es ihr selbst passiert.

## Okkultist

*Dunkle Aura · Kleine Information*

Er sieht die Rolle eines Toten nur, wenn dieser oder sein Mörder eine dunkle Aura hat. Seine eigene Ehre spielt keine Rolle.

Nach jeder Tötung wird der Mörder mit schwarzen Partikeln markiert, die auf die Spieler übergehen, denen er begegnet, und dann auf die, denen diese begegnen. Der Okkultist sieht sie 1 bis 5 Minuten nach dem Tod.

## Alter Weiser

*Leuchtende Aura · Kleine Information*

Ab Tag 6 zählt er die Auren um sich herum: Jede Sekunde im Umkreis von 15 Blöcken um einen Spieler erhöht den Zähler von dessen Aura um 1. Er erhält die drei Zähler jede Episode, dann beginnen sie wieder bei null.

## Orakel

*Neutrale Aura · Kleine Information*

Ab Tag 6 kann es mit `/ww oracle [Player]` jeden Tag die Aura eines Spielers erfahren.

## Wilderer

*Neutrale Aura*

Er spürt die Leichen der Werwölfe 15 Minuten lang: Im Umkreis von 50 Blöcken sieht er die Richtung und die Entfernung in Zehnerschritten. 10 Sekunden im Umkreis von 10 Blöcken geben ihm das Fell.

Das erste Fell gibt Resistenz 0,5, jedes weitere 0,1 mehr. Ab dem ersten wird seine Aura dunkel, und er wirkt auf Informationsrollen wie ein Werwolf.

## Priesterin

*Leuchtende Aura · Große Information*

Tagsüber späht `/ww consulter [Player]` für 2 dauerhafte ♥ einen Spieler im Umkreis von 10 Blöcken aus. Sie erfährt die Rolle, wenn es ein Werwolf ist, sonst nichts. Sie erhält 1 ♥ zurück, wenn ein ausgespähter Spieler stirbt.

Sie sieht immer die wahre Rolle der Toten. Stirbt sie, [kehren sich](mechanics.md#role-of-the-dead) für alle die Chancen um, die Rolle der Toten zu sehen. Ihre Aura bleibt immer leuchtend.

Gegenstände: 4 Obsidian.

## Prophetin

*Neutrale Aura · Kleine Information*

Zu Beginn jeder Episode erhält sie die Liste der Spieler, deren Aura nicht mehr dieselbe ist wie zu Beginn der vorigen Episode.

## Beschützer

*Leuchtende Aura*

Einmal pro Episode gibt `/ww protect [Player]` einem Spieler bis zum Ende der Episode Resistenz I, 50 % weniger Fallschaden und eine leuchtende Aura. Der Spieler wird nicht benachrichtigt.

## Hase

*Leuchtende Aura*

Mitglieder des Dorfes im Umkreis von 15 Blöcken erleiden 10 % weniger Schaden, sofern sie nicht schon Resistenz haben. Der Hase läuft 10 % schneller, unter 3 ♥ 20 %, hat aber nachts Schwäche I.

## Rabe

*Dunkle Aura*

Er stimmt mit `/ww vote [Player]` aus der Ferne ab, auch gegen jemanden, dem er nie begegnet ist. Seine Stimme zählt dreifach, belegt aber nur einen Platz in der Urne.

Das Ziel hat 10 Minuten Schwäche I. Wird es durch die Abstimmung bestimmt, zählt seine nächste Stimme nicht.

## Sündenbock

*Dunkle Aura · Kleine Information*

Bei einer Urnenabstimmung wird er bei Gleichstand bestimmt. Er erleidet keine Strafe der Abstimmung und erfährt, wer gegen ihn gestimmt hat.

Bei einer offenen Abstimmung wählt er unter den Gleichplatzierten, wer bestimmt wird, und wird selbst bestimmt, wenn er nicht wählt. Ohne Gleichstand erfährt er die Rolle eines anderen lebenden Spielers als des bestimmten.

## Seherin

*Leuchtende Aura · Große Information*

Einmal pro Episode gibt `/ww see [Player]` zwei Rollen: die des Spielers und eine andere aus der Zusammenstellung. Mindestens eine gehört zum Dorf. Mit der Einstellung „Geschwätzige Seherin“ werden beide Rollen auch allen verkündet.

Gegenstände: 4 Bücherregale und 4 Obsidian.

## Diener

*Leuchtende Aura*

Ab Tag 5 wird ihm jede Episode zufällig ein Herr gegeben, ohne dass dieser es weiß. Im Umkreis von 25 Blöcken um ihn hat er Stärke 0,5.

Tötet ihn sein Herr, steht er wieder auf, nur einmal. Er behält dann diesen Herrn und hat in dessen Nähe Schwäche I.

## Schamane

*Neutrale Aura · Kleine Information*

Wird ein Spieler getötet, kann er binnen 30 Sekunden auf 1 dauerhaftes ♥ verzichten, um 4 Namen zu erhalten, darunter den des Mörders. Seine Aura wird dann dunkel.

Er sieht immer die wahre Rolle der Toten, außer der Tod ist verborgen: Dann weiß er nur, dass jemand gestorben ist, und kann den Mörder nicht suchen.

## Siamesischer Zwilling

*Neutrale Aura*

Es gibt zwei, jeder mit 2 zusätzlichen dauerhaften ♥, und sie entdecken einander mit der Werwolfliste. Über 5 ♥ sind ihre Leben verbunden: Schaden am einen senkt das Leben des anderen.

## Schwester

*Leuchtende Aura*

Im Umkreis von 20 Blöcken um eine andere Schwester hat sie Resistenz I. Die Schwestern entdecken einander nach 50 Minuten Spielzeit. Stirbt eine, wählt jede Überlebende, ob sie den Namen des Mörders oder seine Rolle erfährt.

## Spion

*Neutrale Aura · Kleine Information*

Ab Tag 5 späht `/ww spy [Player1] [Player2]` einen oder zwei Spieler 10 Minuten lang aus. Er erfährt dann, ob mindestens einer eine [erzählbare Aktion](mechanics.md#tellable) ausgeführt hat. Er kann denselben Spieler nicht zweimal hintereinander ausspähen.

## Erzählerin

*Leuchtende Aura · Große Information*

Ab Tag 5 erhält sie einmal pro Episode am Morgen die Liste der Spieler, die eine [erzählbare Aktion](mechanics.md#tellable) ausgeführt haben.

Gegenstände: 2 Bücherregale.

## Fallensteller

*Leuchtende Aura*

Jeden Tag zeigt ihm `/ww track [Player]` die Richtung eines Spielers, der benachrichtigt wird.

## Unruhestifter

*Neutrale Aura*

Bei der Bekanntgabe der Rollen erfährt er, ob er mit dem Dorf oder allein gewinnt. Im zweiten Fall kann er sein Schwert um eine Schärfestufe höher bringen. Jede seiner Kräfte ist einmal verwendbar:

- `/ww switch [Player1] [Player2]` vertauscht die Rollen zweier Spieler, bevor die Werwolfliste enthüllt wird;
- `/ww tp [Player]` teleportiert einen Spieler an einen zufälligen Ort der Karte;
- `/ww tpall` zerstreut alle anderen Spieler. Wurde es nicht benutzt, geschieht es bei seinem Tod.

## Zwilling

*Leuchtende Aura*

Es gibt zwei, und sie entdecken einander nach 45 Minuten Spielzeit. Ab Tag 6, in der Mitte jeder Episode, erhält, wenn sie mehr als 100 Blöcke voneinander entfernt sind, der eine die Rolle eines Spielers im Umkreis von 50 Blöcken um seinen Zwilling und der andere ein Lager (Werwölfe oder Einzelgänger), zu dem ein Spieler in der Nähe des seinen nicht gehört. Die beiden Informationen wechseln jede Episode.

- Sind sie mehr als 50 Blöcke voneinander entfernt, gibt ein goldener Apfel, den einer isst, auch dem anderen Absorption.
- Stirbt einer, hat der andere 5 Minuten lang Stärke 0,5 und Schnelligkeit 0,5.

## Dorftrottel

*Leuchtende Aura*

Tötet ihn zum ersten Mal ein Spieler, der kein Werwolf ist, steht er mit 2 dauerhaften ♥ weniger wieder auf, und seine Rolle wird allen verkündet.

## Dorfbewohner

*Leuchtende Aura*

Er hat keine Kraft.

## Voodoo-Priester

*Dunkle Aura · Kleine Information*

Nach insgesamt 2 Minuten im Umkreis von 20 Blöcken um einen Spieler erschafft `/ww vaudou [Player]` für 15 Minuten dessen Puppe (höchstens 3 gleichzeitig). Er erfährt von jedem Schaden, den dieser Spieler erleidet.

Wird dieser Spieler getötet, enthüllt `/ww sacrifier` für 1 dauerhaftes ♥ die Rolle des Mörders.

## Wildes Kind

*Neutrale Aura · Hybrid*

Binnen 4 Minuten nach der Bekanntgabe der Rollen wählt es mit `/ww choisir [Player]` ein Vorbild (sonst zufällig). Es gewinnt mit dem Dorf, wird aber zum Werwolf, wenn sein Vorbild stirbt.

Nach der Verwandlung gibt ihm jedes Heulen eine Information: die Entfernung zum Heulenden, wenn die Ehre seines Vorbilds positiv war, sonst die Zahl der Werwölfe um den Heulenden.

## Hexe

*Dunkle Aura*

Bei jedem Tod eines nicht infizierten Spielers hat sie 5 Sekunden, um einen ihrer zwei Tränke zu benutzen, jeden nur einmal:

- **Lebenstrank**: erweckt das Opfer. Standardmäßig erweckt sie auch sich selbst.
- **Todestrank**: Solange die Hexe lebt, gibt jeder goldene Apfel dem Mörder 1 ♥ weniger Absorption.

Sie weiß nur, wer gestorben ist, wenn es im Umkreis von 80 Blöcken geschah.

## Zeuge

*Leuchtende Aura · Kleine Information*

Mit der Werwolfliste erfährt er den Namen eines Werwolfs, des Schuldigen. Er fügt diesem Spieler 30 % weniger Schaden zu und verliert 2 dauerhafte ♥, wenn der Schuldige stirbt.

## Wolfshund

*Dunkle Aura · Hybrid*

Er gewinnt mit dem Dorf, kann sich aber mit `/ww change` den Werwölfen anschließen, bevor die Werwolfliste enthüllt wird.

- **Dorfbewohnergestalt**: Die Werwölfe sehen ihn in ihrer Liste, aber er kennt sie nicht. Informationsrollen sehen ihn als Werwolf. Er hat nachts Stärke.
- **Werwolfgestalt**: Er kennt die Werwölfe, steht aber nicht in ihrer Liste. Informationsrollen sehen ihn im Dorf. Er hat nachts keine Stärke, und seine Aura wird leuchtend.
