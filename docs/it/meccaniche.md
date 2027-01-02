# Meccaniche

Le durate, le distanze e i numeri sono quelli delle impostazioni predefinite.

## Morte e resurrezione

Un giocatore ucciso non è morto subito: aspetta circa 10 secondi un'eventuale resurrezione. Nell'ordine:

1. i poteri automatici, come quelli del Guardiano, dell'Anziano, dell'Idiota del Villaggio, del Servitore, del Becchino o del
   Negromante, e l'infezione da parte dell'Infect Padre dei Lupi;
2. le pozioni della Stregha, se nessuno lo ha riportato in vita prima.

Un giocatore resuscitato viene teletrasportato a caso sulla mappa e la sua aura diventa Neutra. Altrimenti, la sua morte viene
annunciata e il suo equipaggiamento cade dove è morto.

L'Eremita, il Lupo Mannaro Timoroso e un abitante a -3 di Onore muoiono senza annuncio e non possono essere resuscitati. In questo caso
il numero di giocatori mostrato non scende.

### Ruolo dei morti { #ruolo-dei-morti }

Il ruolo mostrato alla morte può essere illeggibile. Le probabilità di leggerlo dipendono dal **vostro** Onore:

| Il vostro Onore | Probabilità |
| --- | --- |
| 3 | 80% |
| 2 | 70% |
| 1 | 60% |
| 0 | 50% |
| -1 | 40% |
| -2 | 30% |
| -3 | 20% |

I solitari hanno sempre il 95% di probabilità. Dopo la morte di una Sacerdotessa, la tabella si inverte: un Onore di 3 dà solo il 20%.

## Onore

L'Onore va da -3 a 3. Ognuno comincia tra -1 e 1, a caso, senza conoscere il suo livello.

### Cosa lo fa variare

| Azione | Effetto |
| --- | --- |
| Votare contro un giocatore | +1 |
| Essere designato dal voto | -2 |
| Non votare affatto | -1 per il Villaggio, niente per gli altri |
| Votare bianco una volta | niente |
| Votare bianco in un'altra urna | -1 |
| Uccidere un Lupo Mannaro | +1 |
| Uccidere un abitante | -1 |
| Uccidere un solitario | +2 per il Villaggio, un passo verso 0 per gli altri |
| Iniziare un episodio in un gruppo troppo grande, a meno di 30 blocchi | -1 per il Villaggio, un passo verso 0 per gli altri |
| Visitare i 4 santuari | +1 per il Villaggio, un passo più lontano da 0 per gli altri |

Anche alcuni ruoli ed eventi lo modificano.

### Effetti per il Villaggio

| Onore | Effetti |
| --- | --- |
| 3 | Voto contato doppio, 1 ♥ permanente la prima volta |
| 2 | Una possibilità su due di avere un voto contato doppio |
| 1 | Una possibilità su cinque di avere un voto contato doppio |
| -1 | Una possibilità su quattro che il suo nome sia illeggibile alla sua morte |
| -2 | Una possibilità su due che il suo nome sia illeggibile, e 1 voto contro di lui a ogni voto |
| -3 | Morte senza annuncio né resurrezione, 1 voto contro di lui a ogni voto, niente più diritto di voto, 1 ♥ permanente perso la prima volta |

### Effetti per i Lupi Mannari

| Onore | Effetti |
| --- | --- |
| 3 | Forza ridotta di un quarto. Ogni notte, lista dei giocatori a meno di 80 blocchi |
| 2 | Forza ridotta di un sesto |
| 1 | Forza ridotta di un dodicesimo |
| 0, -1 | Nessuno |
| -2 | 1 ♥ curato all'inizio di ogni notte |
| -3 | 1 ♥ curato all'inizio di ogni notte, niente danni da caduta, niente più diritto di voto |

### Effetti per i solitari

| Onore | Effetti |
| --- | --- |
| 3 | Sembra un abitante ai ruoli d'informazione. Ogni giorno, lista dei giocatori a meno di 80 blocchi. Stessi vantaggi del livello 2 |
| 2 | Scopre quale ruolo ha ottenuto un'informazione su di lui. Numero di abitanti a ogni episodio |
| 1 | Sa quando un ruolo ottiene un'informazione su di lui, senza sapere quale |
| 0 | Nessuno |
| -1 | A ogni uccisione, Velocità I per 30 secondi e 1 ♥ di Assorbimento |
| -2 | A ogni uccisione, Velocità I e 2 ♥ di Assorbimento per 30 secondi. 1 ♥ curato ogni giorno. Numero di Lupi Mannari a ogni episodio |
| -3 | Come il livello -2, ma per 1 minuto. Niente danni da caduta, niente più diritto di voto |

Il Lupo Mannaro Bianco segue la tabella dei Lupi Mannari. Il [Ronin](ruoli-solitari.md#ronin) ha la sua.

## Voti

### Voto con urna

Ci sono tre voti nella partita, a 30, 60 e 90 minuti. Ognuno dura 3 minuti e si svolge negli [uffici di voto](#edifici): un clic destro
sull'urna apre il menu.

- Si può votare **contro un giocatore**, una sola volta, a condizione di averlo già incrociato a meno di 20 blocchi.
- Si può anche votare **bianco**, poi ancora bianco in altre urne per riempirle, in cambio di Onore.
- Un'urna accetta 5 voti al primo voto, 4 al secondo e 3 al terzo.

Il giocatore più votato è designato se ha almeno 3 voti. In caso di parità, è il Bouc émissaire se è in vita, altrimenti decide il caso.
Un giocatore già designato non può più essere votato.

| Voto | Sanzioni |
| --- | --- |
| Primo | -2 di Onore, ed Esposto |
| Secondo | -2 di Onore, 2 ♥ permanenti persi, ed Esposto |
| Terzo | -2 di Onore, 2 ♥ permanenti persi, silenzio, e ruolo rivelato a tutti |

**Esposto** mostra in chat il nome del giocatore accanto a 4 ruoli presenti nella partita, tra cui il suo.

### Voto a mano alzata

È il vecchio sistema, che l'organizzatore può attivare al posto delle urne. Da 40 minuti di gioco, ogni giorno, `/ww voto [Giocatore]`
permette di votare per 3 minuti contro un giocatore già incrociato a meno di 20 blocchi. Il risultato arriva un minuto dopo.

Il giocatore più votato, con almeno 3 voti, ha Veleno per 15 secondi, e ognuno scopre a che distanza si trova, con una precisione di 100
blocchi. Questi voti finiscono sotto gli 8 giocatori.

## Edifici

Sono posti a caso a meno di 400 blocchi dal centro.

- **Uffici di voto** (6): contengono un'urna.
- **Camere del consiglio** (3): due giocatori che si mettono ognuno su una pedana a pressione vedono l'Onore dell'altro. Tre volte per
  giocatore, con 10 minuti di attesa.
- **Santuari** (4): appaiono un minuto dopo la fine del secondo voto. Quelli che non avete visitato emettono particelle. Restarci 10
  secondi dà una mela d'oro. Visitarli tutti e quattro modifica il vostro Onore e vi ridà i vostri poteri se eravate ridotti al silenzio.
- **Case decorative** (10): non servono a niente.

## Aura

Ogni giocatore ha un'aura Luminosa, Neutra od Oscura, che dipende prima dal suo ruolo. Poi cambia:

- uccidere un giocatore che non resuscita la rende Oscura;
- resuscitare la rende Neutra;
- essere protetti dal Guardiano o dal Salvatore la rende Luminosa, per la durata della protezione.

I casi propri di un ruolo sono nella sua scheda. L'aura dell'Angelo e della Sacerdotessa resta sempre Luminosa, quella del Grande Lupo
Cattivo sempre Oscura.

## Coppie

Gli innamorati sono scelti da Cupido o a caso, e si scoprono 4 minuti dopo l'annuncio dei ruoli.

- Se uno muore, muore anche l'altro.
- Una freccia indica a ognuno dove si trova l'altro.
- `/ww dono [%]` manda una parte della propria vita all'altro. Deve avere abbastanza spazio per riceverla.
- Vincono se sono gli ultimi in vita. Cupido può vincere con loro.

Se il [Rivale](ruoli-solitari.md#rivale) uccide uno degli innamorati, l'altro sopravvive e vince sempre con il suo Cupido.

Esistono altri due tipi di coppia:

- **Coppia amnesica**: gli innamorati si scoprono solo a meno di 40 blocchi l'uno dall'altro. Prima, la morte di uno non provoca quella
  dell'altro.
- **Coppia maledetta**: finché tutti e due sono in vita, ognuno ha 1 ♥ in più e non subisce danni da caduta. Non possono vincere insieme,
  nemmeno se sono dello stesso campo. Alla morte di uno, l'altro perde il bonus.

## New Pack { #new-pack }

La Forza di un Lupo Mannaro scende quando altri Lupi sono a meno di 20 blocchi:

| Lupi riuniti | Forza rimasta |
| --- | --- |
| 1 | 100% |
| 2 | 80% |
| 3 | 60% |
| 4 o più | 25% |

Un Lupo senza alleati a meno di 80 blocchi ha tutta la sua Forza, qualunque sia il suo Onore.

## Chat dei Lupi { #chat-dei-lupi }

All'inizio di ogni notte, una volta rivelata la lista, i Lupi Mannari hanno 30 secondi per scrivere un messaggio anonimo con
`/ww chatlm [messaggio]`. La Piccola Bambina può leggerlo.

## Ululato

Una volta a partita, un Lupo Mannaro può ululare con `/ww hurler`. Gli altri Lupi sentono l'ululato e ne vedono la direzione per 1 minuto.
Chi ulula scopre quanti Lupi si trovano a meno di 50 blocchi da lui.

## Lupo Solitario

Con questa opzione, disattivata di default, un Lupo Mannaro a caso deve tradire i suoi e vincere da solo, quando resta solo una parte dei
giocatori (tra il 65 e il 90% dell'inizio, a caso). Passa a 14 ♥.

## Elezioni

Questa opzione, disattivata di default, fa eleggere un Sindaco. A 50 minuti di gioco, i giocatori hanno 2 minuti per candidarsi con
`/ww election [messaggio]`, poi 1 minuto e 30 per votare con `/ww election`. Il voto del Sindaco conta doppio, e riceve uno di questi
poteri:

- **Docteur** (medico): resuscita una volta.
- **Fermier** (contadino): non ha più bisogno di mangiare e a volte fabbrica una mela d'oro in più.
- **Croque Mort** (becchino): guadagna una mela d'oro a ogni morte nel suo campo.
- **Forgeron** (fabbro): subisce il 10% di danni in meno.

## Silenzio

Un giocatore ridotto al silenzio non può più usare il suo ruolo: i suoi poteri e i suoi effetti sono disattivati. Mantiene il suo campo,
il suo obiettivo e la vita già guadagnata.

Il silenzio del terzo voto dura fino alla fine, tranne visitando i 4 santuari. Quello del Lupo Mannaro Imbavagliatore o del Ronin è
temporaneo: finisce anche se il suo autore muore prima.

## Azioni raccontabili { #raccontabili }

Sono le azioni che vedono il Cantastorie e la Spia: uccidere un giocatore, resuscitare, o usare certi poteri, come spiare, infettare,
maledire o proteggere. `/ww raccontabili` dà la lista per i ruoli della partita.
