# Werwolf-Rollen

Sie gewinnen, wenn nur noch Werwölfe übrig sind.

## Was alle Werwölfe gemeinsam haben

- **Stärke I bei Nacht**, je nach [Ehre](mechanics.md#honor) und [Größe des Rudels](mechanics.md#new-pack).
- **Schnelligkeit I und 2 ♥ Absorption für 1 Minute** nach jedem getöteten Spieler.
- Die **Werwolfliste**, 30 Minuten nach Beginn der Partie.
- Den [Chat der Werwölfe](mechanics.md#werewolf-chat) und ein [Heulen](mechanics.md#howl) pro Partie.

Die folgenden Beschreibungen nennen nur, was von diesen Regeln abweicht.

## Alarm-Werwolf

*Neutrale Aura*

Einmal pro Episode bestimmt `/ww alerte [Player]` einen Spieler. Nach insgesamt 3 Minuten im Umkreis von 20 Blöcken wird die Rolle des Ziels einem anderen zufälligen Werwolf enthüllt. Die beiden Werwölfe erfahren den Namen des anderen. Auf einen Werwolf hat die Kraft keine Wirkung.

## Alpha-Werwolf

*Dunkle Aura*

Zu Beginn jeder Nacht erhält er 2 ♥ Absorption für 5 Minuten. Die anderen Werwölfe sehen seinen Namen im Chat.

## Amnesischer Werwolf

*Dunkle Aura*

Er erscheint erst zu einem zufälligen Zeitpunkt zwischen 70 und 90 Minuten Spielzeit in der Werwolfliste. Seine eigene Liste ist anfangs leer: Jeder Werwolf, dem er auf weniger als 10 Blöcke nahe kommt, kommt hinzu. Er hat keinen Zugang zum Chat der Werwölfe.

## Rächer-Werwolf

*Leuchtende Aura*

Er beginnt mit 7 ♥ und erhält bei jedem Tod eines Werwolfs 1 dauerhaftes ♥, ab 12 ♥ nur noch ein halbes. Über 10 ♥ wird seine Aura dunkel.

## Großer böser Wolf

*Dunkle Aura*

Er hat auch tagsüber Stärke I. Stirbt ein anderer Werwolf, verliert er sie und erhält nach einem Zyklus ohne Tod eines Werwolfs die Hälfte zurück. Seine Aura bleibt immer dunkel.

## Blutrünstiger Werwolf

*Dunkle Aura*

Verletzte Spieler hinterlassen 2 Minuten lang rote Spuren am Boden, mit der Zeit immer weniger. Der blutrünstige Werwolf sieht sie 1 Minute lang im Umkreis von 40 Blöcken.

`/ww track [Player]` lässt Wunde und Spuren eines Spielers dreimal so lange anhalten und hebt sie hervor. 15 Minuten nach dem Tod seines Ziels kann er jemand anderen verfolgen.

## Falschspieler-Werwolf

*Neutrale Aura*

Einmal pro Episode gibt `/ww fausser [Player]` einem anderen Spieler bis zum Ende der Episode eine Scheinrolle:

- Ein Werwolf wirkt wie ein Dorfbewohner oder Einzelgänger, mit leuchtender Aura;
- die anderen wirken wie ein Werwolf oder Einzelgänger, mit dunkler Aura.

Stirbt dieser Spieler in der Zwischenzeit, wird die Scheinrolle verkündet, aber der Falschspieler-Werwolf verliert 2 dauerhafte ♥.

## Treuloser Werwolf

*Dunkle Aura*

Zweimal pro Partie nimmt `/ww nuire` jedem Spieler im Umkreis von 30 Blöcken 1 Ehre, außer ihm selbst. Betroffene Werwölfe werden benachrichtigt und erfahren seinen Namen.

## Fälscher-Wolf

*Dunkle Aura*

Einmal pro Episode wählt er seine Scheinrolle aus zwei lebenden Rollen außerhalb der Werwölfe. Die abgelehnte wird nie wieder angeboten. Ohne Wahl wird eine der beiden zufällig genommen. Informationsrollen sehen diese Rolle, und er übernimmt ihre Aura.

## Ängstlicher Werwolf

*Neutrale Aura*

Seine Effekte hängen von der Zahl der Werwölfe im Umkreis von 20 Blöcken ab, ihn eingeschlossen:

| Werwölfe | Wirkung |
| --- | --- |
| 5 oder mehr | Schwäche I, keine Stärke |
| 3 oder 4 | Keine |
| 2 oder weniger | Resistenz I am Tag, Stärke I bei Nacht |
| Allein | Dasselbe, dazu Schnelligkeit 0,5 |

Er kann nur leere Stimmen abgeben und nicht heulen. Sein Tod wird nicht verkündet, und er kann weder wiederbelebt noch infiziert werden.

## Schmink-Werwolf

*Leuchtende Aura*

Der erste Spieler, den er tötet, kann mit der Rolle eines lebenden Werwolfs verkündet werden. Stirbt der Schmink-Werwolf, wird er dann mit der Rolle seines Opfers verkündet.

## Heulender Werwolf

*Dunkle Aura*

Er kann 3 Mal pro Partie heulen. Jedes Mal, wenn ein anderer Werwolf heult, erhält er 7 Sekunden Regeneration II und dessen Namen.

## Infektiöser Vater der Wölfe

*Dunkle Aura*

Er verdirbt langsam die Spieler im Umkreis von 20 Blöcken: allein 100 % in 500 Sekunden, schneller, wenn andere Werwölfe in der Nähe dieser Spieler sind.

Einmal pro Partie, wenn ein zu 100 % verdorbener Spieler von einem Werwolf getötet wird, kann er ihn binnen 5 Sekunden infizieren: Der Spieler steht auf, behält seine Kräfte und schließt sich den Werwölfen an.

## Hinterhältiger Werwolf

*Neutrale Aura*

Nachts hat er nur Stärke I, wenn er seine Rüstung ablegt, was ihn auch unsichtbar macht. Er hinterlässt dann rote Partikel, die das kleine Mädchen und das Irrlicht sehen, und sieht im Gegenzug ihre.

## Mystischer Werwolf

*Leuchtende Aura*

Bei jedem Tod eines Werwolfs erfährt er Namen und Rolle eines Spielers außerhalb seines Lagers. Er kann nicht im Chat der Werwölfe schreiben.

## Ungezogener kleiner Wolf

*Dunkle Aura*

Nachts hat er Stärke 0,5 statt Stärke I, und Schnelligkeit 0,5.

## Gemeiner Werwolf

*Dunkle Aura*

Im Menü einer Urne kann er sie auch manipulieren, jederzeit, selbst wenn sie voll ist, und insgesamt dreimal: Dorfbewohner, die dort gegen einen Spieler stimmen, erhalten dann keine Ehre mehr.

## Knebel-Werwolf

*Dunkle Aura*

Einmal pro Episode bestimmt `/ww muzzle [Player]` einen Spieler. Bleibt er vor dem Ende der Episode 5 Minuten im Umkreis von 20 Blöcken um ihn, [bringt er ihn](mechanics.md#silence) für die ganze nächste Episode zum Schweigen. Jeder weitere Werwolf in der Nähe des Ziels beschleunigt dies.

Die anderen Werwölfe kennen das Ziel. Gehört das Ziel nicht zum Dorf, erfährt es, wer es zum Schweigen gebracht hat.

## Finsterer Wolf

*Leuchtende Aura*

Einmal pro Partie, nachts, blendet `/ww darkness` für 15 Sekunden alle Spieler im Umkreis von 100 Blöcken, die keine Werwölfe sind. Ein Nahkampftreffer eines Spielers beendet die Wirkung. Danach wird seine Aura dunkel.

## Werwolf

*Dunkle Aura*

Er hat keine besondere Kraft.
