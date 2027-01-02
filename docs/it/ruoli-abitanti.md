# Ruoli abitanti

Vincono quando restano solo membri del Villaggio. I ruoli ibridi di questa pagina possono cambiare campo o obiettivo durante la partita.

Le durate e le distanze sono quelle delle impostazioni predefinite. "Una volta per episodio" corrisponde all'opzione "un giorno su due", attiva di default.

## Abitante

*Aura Luminosa*

Non ha nessun potere.

## Analista

*Aura Luminosa · Informazioni minori*

Dopo 50 minuti di gioco, `/ww osservare [Giocatore]` dice se un giocatore ha almeno uno di questi effetti: Forza, Resistenza, Debolezza, Velocità, Invisibilità o Assorbimento. Cinque volte a partita, con 5 minuti di attesa tra due osservazioni.

Una volta a partita, `/ww analizzare [Giocatore]` dà la lista esatta degli effetti che un giocatore aveva quando è stato osservato. Il giocatore viene avvisato e, se non è del Villaggio, scopre il nome dell'Analista. L'aura dell'Analista diventa allora Oscura.

## Anziano

*Aura Neutra*

Ha Resistenza 0.5. La prima volta che un Lupo Mannaro lo uccide, resuscita ma perde questo effetto. Se lo uccide un membro del Villaggio, muore e il suo assassino perde i suoi poteri.

## Astronome

*Aura Oscura · Informazioni minori*

Una volta a notte, `/ww telescope` traccia una linea di particelle verso un giocatore a caso che non è del Villaggio e si trova a più di 20 blocchi. Dura 2 minuti e non segue gli spostamenti.

La sua aura è Luminosa di notte e Oscura di giorno.

## Aubergiste

*Aura Luminosa · Informazioni minori*

Ha 3 camere. Di giorno, un clic destro su un giocatore lo ospita per la notte. Il giorno dopo, un nuovo clic destro su questo cliente dà il numero di giocatori che ha incrociato a meno di 10 blocchi durante la notte, e il nome di uno di loro.

- Se un cliente uccide qualcuno, l'Aubergiste lo scopre e tutti i clienti vengono mandati via.
- Se un cliente muore, l'Aubergiste scopre il ruolo dell'assassino e perde la camera.

In entrambi i casi, la sua aura diventa Oscura.

## Avvocato

*Aura Luminosa*

`/ww defendre [Giocatore]` impedisce all'Onore di un giocatore di scendere per 10 minuti. Può sempre salire. Attesa di 10 minuti tra due difese, e mai due volte di fila lo stesso giocatore.

Alla fine, l'Avvocato scopre quanto Onore avrebbe perso il suo cliente o, se non è cambiato nulla, il suo livello esatto. Il cliente viene avvisato che la difesa è finita.

## Bambino Selvaggio

*Aura Neutra · Ibrido*

Nei 4 minuti che seguono l'annuncio dei ruoli, sceglie un modello con `/ww modello [Giocatore]` (a caso altrimenti). Vince con il Villaggio, ma diventa Lupo Mannaro se il suo modello muore.

Una volta trasformato, ogni ululato gli dà un'informazione: la distanza di chi ulula se l'Onore del suo modello era positivo, altrimenti il numero di Lupi Mannari intorno a chi ulula.

## Becchino

*Aura Luminosa · Ibrido*

La prima volta che viene ucciso da un giocatore, resuscita in coppia con il suo assassino.

## Benefattore

*Aura Luminosa*

Tre volte a partita, con 5 minuti di attesa, `/ww vita [Giocatore]` dà 1 ♥ permanente a un altro giocatore, che lo riceve 3 minuti dopo. Fatti i suoi tre doni, il Benefattore recupera 1 ♥ al minuto.

Oggetti: 2 libri Protezione II.

## Bibliotecario

*Aura Luminosa · Informazioni minori*

Tre volte a partita, `/ww libro [Giocatore]` chiede a un giocatore di scrivere nel suo libro. Alla morte del Bibliotecario, tutto il libro viene pubblicato in chat.

Oggetti: 4 librerie.

## Bohémienne

*Aura Luminosa · Informazioni maggiori*

Inizia con 1 di Onore e conosce sempre il suo livello. Ogni 10 minuti, `/ww boheme [Giocatore] [1-2-3]` sacrifica dell'Onore in cambio di un'informazione su un giocatore:

- **1**: il suo livello di Onore;
- **2**: il numero di comandi che lo hanno preso di mira e la natura dell'ultimo;
- **3**: il suo campo (Villaggio, Lupi Mannari o altro).

## Bouc émissaire

*Aura Oscura · Informazioni minori*

In caso di parità in un voto con urna, è lui a essere designato. Non subisce nessuna sanzione di voto e scopre chi ha votato contro di lui.

Nel voto a mano alzata, sceglie chi è designato tra i giocatori in parità, ed è designato lui stesso se non sceglie. Senza parità, scopre il ruolo di un giocatore in vita diverso da quello designato.

## Bracconiere

*Aura Neutra*

Sente i cadaveri dei Lupi Mannari per 15 minuti: a meno di 50 blocchi, vede la direzione e la distanza a passi di 10. Restando 10 secondi a meno di 10 blocchi, prende la pelliccia.

La prima pelliccia dà Resistenza 0.5, ognuna delle successive 0.1 in più. Dalla prima, la sua aura diventa Oscura e sembra un Lupo Mannaro ai ruoli d'informazione.

## Cacciatore

*Aura Neutra*

Contro i Lupi Mannari, infligge l'equivalente di Forza 0.5, più 0.1 per ogni Lupo ucciso, fino a Forza I. Un Lupo Mannaro che lo uccide non riceve i suoi bonus.

Alla sua morte, ha 30 secondi per sparare con `/ww tirare [Giocatore]` a un giocatore diverso dal suo assassino: il bersaglio perde 6 ♥, senza scendere sotto 1 ♥ e senza morirne.

Oggetti: 64 frecce e un libro Potenza IV. Può portare il suo arco a Potenza IV.

## Cane Lupo

*Aura Oscura · Ibrido*

Vince con il Villaggio, ma può passare con i Lupi Mannari con `/ww cambiare` prima che venga rivelata la lista dei Lupi.

- **Forma abitante**: i Lupi lo vedono nella loro lista, lui non li conosce. I ruoli d'informazione lo vedono tra i Lupi Mannari. Ha Forza di notte.
- **Forma Lupo Mannaro**: conosce i Lupi, ma non è nella loro lista. I ruoli d'informazione lo vedono nel Villaggio. Non ha Forza di notte e la sua aura diventa Luminosa.

## Cantastorie

*Aura Luminosa · Informazioni maggiori*

Dal giorno 5, una volta per episodio, riceve al mattino la lista dei giocatori che hanno fatto un'[azione raccontabile](meccaniche.md#raccontabili).

Oggetti: 2 librerie.

## Chiromante

*Aura Luminosa · Informazioni maggiori*

Una volta per episodio, `/ww vedere [Giocatore]` dà due ruoli: quello del giocatore e un altro, presente nella composizione. Almeno uno dei due è del Villaggio. Con l'opzione "Chiromante Chiacchierone", i due ruoli vengono annunciati anche a tutti.

Oggetti: 4 librerie e 4 ossidiane.

## Cittadino

*Aura Luminosa · Informazioni minori*

- **Voto con urna**: vicino a un ufficio di voto (15 blocchi), `/ww annuler` annulla i voti di questo ufficio, una volta per voto. Alla fine, se ha votato, riceve il numero di voti non bianchi e la lista dei giocatori votati.
- **Voto a mano alzata**: tre volte a partita, vede i voti di ognuno 30 secondi prima del risultato. Una volta a partita, `/ww detourner [Giocatore]` cambia il giocatore designato.

Se la composizione è nascosta, riceve 3 ruoli per episodio, di cui uno solo è presente nella partita. Vede anche l'autore di ogni messaggio dell'evento Voci.

## Comediano

*Aura Neutra*

Ha tre maschere: Forza, Resistenza e Velocità. Ogni mattina può indossarne una fino alla mattina dopo con `/ww maschera`. Ogni maschera serve una sola volta.

## Commerciante di Frutta

*Aura Luminosa · Informazioni minori*

`/ww contare` conta le mele d'oro dei giocatori a meno di 50 blocchi. Riceve questo numero, poi quello nuovo 10 minuti dopo. Il potere torna dopo 20 minuti. Se un giocatore contato muore nel frattempo, ne viene informata.

Una mela d'oro su quattro le rende 3 ♥ invece di 2, e il cibo la nutre un po' di più.

## Coniglio

*Aura Luminosa*

I membri del Villaggio a meno di 15 blocchi subiscono il 10% di danni in meno, tranne se hanno già Resistenza. Corre il 10% più veloce, o il 20% sotto i 3 ♥, ma ha Debolezza I di notte.

## Corvo

*Aura Oscura*

Vota a distanza con `/ww voto [Giocatore]`, anche contro un giocatore mai incrociato. Il suo voto conta triplo, ma occupa un solo posto nell'urna.

Il giocatore votato ha Debolezza I per 10 minuti. Se viene designato dal voto, la sua scheda successiva non sarà contata.

## Croupier

*Aura Neutra · Informazioni maggiori*

Una volta per episodio, `/ww distribuer [Giocatore]` manda al giocatore scelto il nome di un giocatore a caso e 3 ruoli, tra cui quello di questo giocatore. Uno stesso giocatore può essere scelto una sola volta.

## Cupido

*Aura Luminosa · Ibrido*

Nei 4 minuti che seguono l'annuncio dei ruoli, forma la [coppia](meccaniche.md#coppie) con `/ww coppia [Giocatore1] [Giocatore2]`. Senza scelta, la coppia è a caso. Vince con la sua coppia o, se non esiste più, con il Villaggio.

Oggetti: un libro Punch I, 64 frecce e 3 fili.

## Detective

*Aura Luminosa · Informazioni maggiori*

Dal giorno 5, una volta per episodio, `/ww inspettare [Giocatore1] [Giocatore2]` confronta due giocatori già incontrati. Riceve un colore, blu o giallo: uno vuol dire "stesso campo", l'altro "campi diversi". Il significato è fisso per la partita, ma lui non lo conosce.

Dal giorno 9, può provare a indovinarlo dopo un'indagine con `/ww deviner`. Se sbaglia, perde il suo potere.

## Druido

*Aura Oscura · Informazioni minori*

Dal giorno 5, una volta per episodio, mangiando una mela d'oro mentre è accovacciato, scopre quanti giocatori a meno di 50 blocchi hanno un'aura Oscura.

## Eremita

*Aura Neutra*

I suoi effetti dipendono dal numero di giocatori a meno di 20 blocchi, lui compreso:

| Giocatori | Effetto |
| --- | --- |
| 5 o più | Debolezza I |
| 4 o meno | Forza I di giorno, Resistenza I di notte |
| Da solo | Gli stessi, più Velocità 0.5 |

Può votare solo bianco. La sua morte non è annunciata, e non può essere né resuscitato né infettato.

## Fratello Siamese

*Aura Neutra*

Sono in due, con 2 ♥ permanenti in più ciascuno, e si scoprono con la lista dei Lupi. Oltre i 5 ♥, le loro vite sono legate: i danni subiti da uno abbassano la vita dell'altro.

## Gemello

*Aura Luminosa*

Sono in due e si scoprono dopo 45 minuti di gioco. Dal giorno 6, a metà di ogni episodio, se sono a più di 100 blocchi l'uno dall'altro, uno riceve il ruolo di uno dei giocatori a meno di 50 blocchi dal suo gemello, e l'altro un campo (Lupi Mannari o solitari) a cui un giocatore vicino al suo non appartiene. Le due informazioni si scambiano a ogni episodio.

- A più di 50 blocchi l'uno dall'altro, una mela d'oro mangiata da uno dà l'Assorbimento anche all'altro.
- Se uno muore, l'altro ha Forza 0.5 e Velocità 0.5 per 5 minuti.

## Guardiano

*Aura Neutra*

Ogni giorno, `/ww proteggere [Giocatore]` protegge un altro giocatore per 10 minuti. Ogni giocatore può essere protetto una sola volta. La protezione dà un'aura Luminosa.

Se il protetto viene ucciso da un Lupo Mannaro, resuscita. Il Guardiano perde allora il suo potere, ottiene Resistenza 0.5 per 20 minuti e la sua aura diventa Oscura.

## Idiota del Villaggio

*Aura Luminosa*

La prima volta che viene ucciso da un giocatore che non è un Lupo Mannaro, resuscita con 2 ♥ permanenti in meno, e il suo ruolo viene annunciato a tutti.

## Illusionista

*Aura Neutra*

Una volta a partita, attiva il suo potere con `/ww activate`. Alla morte successiva, un giocatore a caso che non è un Lupo Mannaro appare nella lista dei Lupi. Un minuto dopo, questo giocatore lo scopre, e l'Illusionista riceve 3 nomi tra cui il suo.

## Inquisiteur

*Aura Neutra · Informazioni minori*

All'inizio del giorno, può punire un giocatore con `/ww chatiment [Giocatore]`. Un Lupo Mannaro perde i suoi poteri e i suoi effetti. Se il bersaglio non è un Lupo, è l'Inquisiteur a perdere il suo potere.

## Interprete

*Aura Neutra*

Ha una lista di 4 ruoli del Villaggio assenti dalla partita: uno con informazioni maggiori, uno con informazioni minori e altri due. Prima di ogni episodio, può sceglierne uno e giocarlo per tutto l'episodio.

Bisogna aspettare 2 episodi prima di riprendere lo stesso ruolo, che torna nello stato in cui lo aveva lasciato.

## Modello di test

*Aura Neutra · Informazioni minori*

Mangiando una mela d'oro, scopre quale giocatore ha meno vita rispetto al suo massimo. Viene avvisato quando un giocatore a meno di 60 blocchi scende sotto i 3 ♥, e riceve 1 ♥ di Assorbimento quando succede a lui.

## Mostratore di Orsi

*Aura Luminosa · Informazioni maggiori*

Una volta per episodio, all'inizio del giorno, il suo orso ringhia in chat una volta per ogni Lupo Mannaro a meno di 50 blocchi.

La sua aura segue il numero di ringhi: Luminosa per 0, Neutra per 1, Oscura da 2.

## Occulista

*Aura Oscura · Informazioni minori*

Vede il ruolo di un morto solo se questo, o il suo assassino, ha un'aura Oscura. Il suo Onore non cambia nulla.

Dopo ogni uccisione, l'assassino è segnato da particelle nere, che passano ai giocatori che incrocia, poi a quelli che questi incrociano. Lui le vede da 1 a 5 minuti dopo la morte.

## Oracolo

*Aura Neutra · Informazioni minori*

Dal giorno 6, può conoscere ogni giorno l'aura di un giocatore con `/ww oracolo [Giocatore]`.

## Piantagrane

*Aura Neutra*

All'annuncio dei ruoli, scopre se vince con il Villaggio o da solo. In questo secondo caso, può portare la sua spada a un livello di Affilatezza in più. Ognuno dei suoi poteri serve una volta:

- `/ww cambiare [Giocatore1] [Giocatore2]` scambia i ruoli di due giocatori, prima che venga rivelata la lista dei Lupi;
- `/ww tp [Giocatore]` teletrasporta un giocatore a caso sulla mappa;
- `/ww tpall` disperde tutti gli altri giocatori. Se non l'ha usato, succede alla sua morte.

## Piccola Bambina

*Aura Neutra*

Di notte, diventa invisibile togliendosi l'armatura. Lascia allora delle particelle blu che vedono il Lupo Mannaro Perfido e il Fuoco Folletto, e vede a sua volta le loro. Legge la chat dei Lupi e sente i loro ululati.

Oggetti: 3 TNT.

## Profetessa

*Aura Neutra · Informazioni minori*

All'inizio di ogni episodio, riceve la lista dei giocatori la cui aura non è più la stessa dell'inizio dell'episodio precedente.

## Rebouteux

*Aura Luminosa*

`/ww guerir [Giocatore]` protegge fino a 3 giocatori a partita, senza avvisarli. Quando un protetto scende sotto i 4 ♥, recupera 3 ♥, una sola volta. Il Rebouteux sa che c'è stata una guarigione, ma non per chi.

Le mele d'oro gli rendono 3 ♥ invece di 2.

## Sacerdotessa

*Aura Luminosa · Informazioni maggiori*

Di giorno, `/ww consulter [Giocatore]` spia un giocatore a meno di 10 blocchi in cambio di 2 ♥ permanenti. Scopre il suo ruolo se è un Lupo Mannaro, e niente altrimenti. Recupera 1 ♥ quando un giocatore spiato muore.

Vede sempre il vero ruolo dei morti. Quando muore, le probabilità di vedere il ruolo dei morti [si invertono](meccaniche.md#ruolo-dei-morti) per tutti. La sua aura resta sempre Luminosa.

Oggetti: 4 ossidiane.

## Salvatore

*Aura Luminosa*

Una volta per episodio, `/ww proteggere [Giocatore]` dà a un giocatore Resistenza I, il 50% di danni da caduta in meno e un'aura Luminosa fino alla fine dell'episodio. Il giocatore non viene avvisato.

## Scavatore di tombe

*Aura Oscura · Informazioni minori*

Restando 10 secondi sul luogo di una morte, scopre quali giocatori il morto ha incrociato per ultimi (6 al massimo). Il cadavere si degrada ogni 7 minuti:

| Stato | Cosa scopre |
| --- | --- |
| 0 | 2/3 dei giocatori incrociati e il vero ruolo del morto |
| 1 | 2/3 dei giocatori incrociati |
| 2 | 1/3 dei giocatori incrociati |
| 3 | Niente |

Una volta per episodio, `/ww dig` segue il prossimo morto: delle particelle mostrano la sua direzione, in modo sempre più preciso, e ottiene un terzo di giocatori in più sul posto.

## Sciamano

*Aura Neutra · Informazioni minori*

Quando un giocatore viene ucciso, può sacrificare 1 ♥ permanente entro 30 secondi per ricevere 4 nomi, tra cui quello dell'assassino. La sua aura diventa allora Oscura.

Vede sempre il vero ruolo dei morti, tranne se la morte è nascosta: allora sa solo che qualcuno è morto e non può cercare l'assassino.

## Serva dedicata

*Aura Neutra*

Una volta a partita, quando un membro del Villaggio viene ucciso, può prendere il suo ruolo. Il morto viene allora annunciato come Serva dedicata. Non può farlo se è lei l'assassina.

## Servitore

*Aura Luminosa*

Dal giorno 5, a ogni episodio gli viene assegnato un padrone a caso, senza che questo lo sappia. A meno di 25 blocchi da lui, ha Forza 0.5.

Se il suo padrone lo uccide, resuscita, una sola volta. Poi mantiene questo padrone e ha Debolezza I vicino a lui.

## Sorella

*Aura Luminosa*

A meno di 20 blocchi da un'altra Sorella, ha Resistenza I. Le Sorelle si scoprono dopo 50 minuti di gioco. Quando una muore, ogni sopravvissuta sceglie di conoscere il nome oppure il ruolo dell'assassino.

## Spia

*Aura Neutra · Informazioni minori*

Dal giorno 5, `/ww spy [Giocatore1] [Giocatore2]` spia uno o due giocatori per 10 minuti. Scopre poi se almeno uno di loro ha fatto un'[azione raccontabile](meccaniche.md#raccontabili). Non può spiare lo stesso giocatore due volte di fila.

## Stregha

*Aura Oscura*

A ogni morte di un giocatore non infetto, ha 5 secondi per usare una delle sue due pozioni, una sola volta ciascuna:

- **Pozione di vita**: resuscita il morto. Di default, resuscita anche sé stessa.
- **Pozione di morte**: finché è in vita, ogni mela d'oro dà 1 ♥ di Assorbimento in meno all'assassino.

Conosce l'identità del morto solo se si trova a meno di 80 blocchi.

## Témoin

*Aura Luminosa · Informazioni minori*

Con la lista dei Lupi, scopre il nome di un Lupo Mannaro, il colpevole. Infligge il 30% di danni in meno a questo giocatore e perde 2 ♥ permanenti se questo muore.

## Trapper

*Aura Luminosa*

Ogni giorno, `/ww pistare [Giocatore]` gli mostra la direzione di un giocatore, che ne viene avvisato.

## Vaudouiste

*Aura Oscura · Informazioni minori*

Dopo 2 minuti passati in totale a meno di 20 blocchi da un giocatore, `/ww vaudou [Giocatore]` crea la sua bambola per 15 minuti (3 alla volta al massimo). Viene avvisato di ogni danno che questo giocatore subisce.

Se questo giocatore viene ucciso, `/ww sacrifier` gli rivela il ruolo dell'assassino in cambio di 1 ♥ permanente.

## Vecchio saggio

*Aura Luminosa · Informazioni minori*

Dal giorno 6, conta le aure intorno a lui: ogni secondo passato a meno di 15 blocchi da un giocatore aggiunge 1 al contatore della sua aura. Riceve i tre contatori a ogni episodio, poi ripartono da zero.

## Volpe

*Aura Luminosa · Informazioni minori*

Ha Velocità 0.5 di notte. Tre volte a partita, una sola volta a notte, `/ww annusare [Giocatore]` annusa un giocatore: bisogna restare 90 secondi a meno di 15 blocchi. Dopo il terzo, scopre quanti Lupi Mannari ci sono tra i giocatori annusati.

La sua aura diventa Oscura se ha annusato un Lupo Mannaro.
