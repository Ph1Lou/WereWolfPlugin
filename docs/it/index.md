# Regole del LG UHC

Il Lupo Mannaro UHC unisce l'UHC di Minecraft e il gioco dei lupi mannari. Ogni giocatore riceve un ruolo segreto, la vita non si
rigenera da sola e bisogna scoprire chi è in quale campo per sopravvivere.

!!! info "Da dove vengono queste regole"
    Descrivono quello che fa il plugin [WereWolfPlugin](https://github.com/Ph1Lou/WereWolfPlugin), con le sue impostazioni
    predefinite. L'organizzatore può cambiare quasi tutto: `/ww configurazioni`, `/ww configurazioneruoli` e `/ww timers` mostrano
    le impostazioni della partita in corso. Molte meccaniche seguono quelle della
    [documentazione di UHC World](https://doc.uhcworld.fr/loup-garou/) (in francese), le cui impostazioni possono essere diverse.

!!! note "Nomi e comandi"
    I nomi dei ruoli e i comandi sono quelli di un server impostato in italiano. Alcuni hanno ancora il nome francese, come nel gioco.

## Scopo del gioco

- Il **Villaggio** vince quando restano solo membri del Villaggio.
- I **Lupi Mannari** vincono quando restano solo Lupi Mannari.
- Ogni **solitario** vince restando l'ultimo in vita, salvo regola propria del suo ruolo.
- Una **coppia** vince se gli innamorati sono gli ultimi in vita, qualunque sia il loro campo.

Un obiettivo può cambiare durante la partita: infezione, morte di un modello, furto di ruolo, evento casuale…

I ruoli sono descritti per campo: [abitanti](ruoli-abitanti.md), [lupi mannari](ruoli-lupi-mannari.md) e
[solitari](ruoli-solitari.md).

## Svolgimento di una partita

Un giorno e una notte durano 5 minuti ciascuno. Un **episodio** dura 20 minuti, cioè due giorni e due notti. Il giorno 1 comincia
all'inizio della partita, il giorno 3 a 20 minuti, il giorno 5 a 40 minuti.

| Tempo di gioco | Cosa succede |
| --- | --- |
| 0 min | I giocatori sono dispersi sulla mappa, invulnerabili per 30 secondi |
| 20 min | Ognuno scopre il suo ruolo |
| 24 min | Le coppie vengono rivelate |
| 25 min | Il PvP è attivato |
| 30 min | I Lupi Mannari ricevono la loro lista, e comincia il primo voto |
| 60 min | Secondo voto, e il bordo comincia a ridursi |
| 64 min | Appaiono i santuari |
| 70 min | Il minaggio è disattivato |
| 90 min | Terzo e ultimo voto |

Il bordo passa da una dimensione di 2000 a 300 blocchi.

## Dimensione dei gruppi

È vietato giocare in un gruppo più grande della dimensione annunciata, tutti i campi compresi. Scende con il numero di giocatori in
vita.

| Giocatori in vita | Dimensione massima |
| --- | --- |
| 19 o più | 5 |
| da 12 a 18 | 4 |
| 11 o meno | 3 |

## Regole di condotta

- Non provate mai il vostro ruolo o i vostri effetti con un mezzo esterno al gioco. Potete parlarne, e mentire.
- Non date la lista dei Lupi Mannari a qualcuno che non lo è, tranne al vostro innamorato.
- I Lupi Mannari non attaccano tutti insieme uno stesso gruppo.

## Combattimento ed equipaggiamento

- **Forza I** aggiunge il 30% di danni, **Resistenza I** ne toglie il 20%. "Forza 0.5" o "Resistenza 0.5" valgono la metà.
- **Velocità 0.5** fa correre il 10% più veloce.

| Incantesimo | Ferro | Diamante |
| --- | --- | --- |
| Protezione | III | II |
| Affilatezza | IV | III |

L'arco è limitato a Potenza III e Punch I. Knockback e Depth Strider sono disattivati. Alcuni ruoli superano
questi limiti. `/ww Incantamento` li mostra in gioco.

Gli scenari attivi di default sono elencati in [Comandi e scenari](comandi.md#scenari).

## Comporre una partita

UHC World consiglia da 19 a 30 giocatori, con circa la metà di abitanti, di cui due o tre con informazioni, un buon terzo di lupi
mannari e il resto in ibridi e solitari. Meglio attivare pochi [eventi casuali](eventi-casuali.md) alla volta.
