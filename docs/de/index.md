# Regeln von LG UHC

Werewolf UHC verbindet Minecraft-UHC mit dem Werwolf-Spiel. Jeder Spieler erhält eine geheime Rolle, das Leben regeneriert sich nicht von selbst, und um zu überleben, muss man herausfinden, wer zu welchem Lager gehört.

!!! info "Woher diese Regeln stammen"
    Sie beschreiben, was [WereWolfPlugin](https://github.com/Ph1Lou/WereWolfPlugin) mit seinen Standardeinstellungen tut. Der Host kann fast alles ändern: `/ww configurations`, `/ww configroles` und `/ww timers` zeigen die Einstellungen der laufenden Partie. Viele Mechaniken folgen der [Dokumentation von UHC World](https://doc.uhcworld.fr/loup-garou/) (auf Französisch), deren Einstellungen abweichen können.

!!! note "Befehle"
    Die Befehle sind auf Englisch. Einige haben noch einen französischen Namen, wie im Spiel.

## Ziel

- Das **Dorf** gewinnt, wenn nur noch Mitglieder des Dorfes übrig sind.
- Die **Werwölfe** gewinnen, wenn nur noch Werwölfe übrig sind.
- Jeder **Einzelgänger** gewinnt als letzter Überlebender, sofern seine Rolle nichts anderes sagt.
- Ein **Liebespaar** gewinnt, wenn die beiden die letzten Überlebenden sind, egal zu welchen Lagern sie gehören.

Das Ziel kann sich während der Partie ändern: Infektion, Tod eines Vorbilds, gestohlene Rolle, Zufallsereignis…

Die Rollen sind nach Lager beschrieben: [Dorfbewohner](villager-roles.md), [Werwölfe](werewolf-roles.md) und [Einzelgänger](solitary-roles.md).

## Ablauf einer Partie

Ein Tag und eine Nacht dauern je 5 Minuten. Eine **Episode** dauert 20 Minuten, also zwei Tage und zwei Nächte. Tag 1 beginnt mit der Partie, Tag 3 bei 20 Minuten, Tag 5 bei 40 Minuten.

| Spielzeit | Was passiert |
| --- | --- |
| 0 min | Die Spieler werden über die Karte verteilt und sind 30 Sekunden unverwundbar |
| 20 min | Alle erfahren ihre Rolle |
| 24 min | Die Liebespaare werden enthüllt |
| 25 min | PvP wird aktiviert |
| 30 min | Die Werwölfe erhalten ihre Liste, und die erste Abstimmung beginnt |
| 60 min | Zweite Abstimmung, und die Grenze beginnt zu schrumpfen |
| 64 min | Die Heiligtümer erscheinen |
| 70 min | Der Bergbau wird deaktiviert |
| 90 min | Dritte und letzte Abstimmung |

Die Grenze schrumpft von einer Größe von 2000 auf 300 Blöcke.

## Gruppengröße

Es ist verboten, in einer größeren Gruppe als der angekündigten zu spielen, alle Lager zusammengezählt. Die Größe sinkt mit der Zahl der lebenden Spieler.

| Lebende Spieler | Höchstgröße |
| --- | --- |
| 19 oder mehr | 5 |
| 12 bis 18 | 4 |
| 11 oder weniger | 3 |

## Verhaltensregeln

- Beweise deine Rolle oder deine Effekte niemals mit Mitteln außerhalb des Spiels. Du darfst darüber reden und lügen.
- Gib die Werwolfliste niemandem, der keiner ist, außer deinem Partner.
- Die Werwölfe greifen nicht alle gemeinsam dieselbe Gruppe an.

## Kampf und Ausrüstung

- **Stärke I** gibt 30 % mehr Schaden, **Resistenz I** nimmt 20 % weg. „Stärke 0,5“ oder „Resistenz 0,5“ sind die Hälfte davon wert.
- **Schnelligkeit 0,5** lässt dich 10 % schneller laufen.

| Verzauberung | Eisen | Diamant |
| --- | --- | --- |
| Schutz | III | II |
| Schärfe | IV | III |

Bögen sind auf Stärke (Bogen) III und Schlag I begrenzt. Rückstoß und Wasserläufer sind deaktiviert. Manche Rollen überschreiten diese Grenzen. `/ww enchantment` zeigt sie im Spiel.

Die standardmäßig aktiven Szenarien stehen unter [Befehle und Szenarien](commands.md#scenarios).

## Eine Partie vorbereiten

UHC World empfiehlt 19 bis 30 Spieler, davon etwa die Hälfte Dorfbewohner, darunter zwei oder drei mit Informationen, ein gutes Drittel Werwölfe und der Rest Hybride und Einzelgänger. Am besten aktiviert man nur wenige [Zufallsereignisse](random-events.md) gleichzeitig.
