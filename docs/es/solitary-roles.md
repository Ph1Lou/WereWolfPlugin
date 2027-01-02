# Roles solitarios

Salvo que se indique lo contrario, un rol solitario gana solo. Los roles híbridos de esta página se unen a un bando durante la partida.

Las duraciones y distancias son las de los ajustes predeterminados. «Una vez por episodio» corresponde al ajuste «un día de cada dos», activo por defecto.

## Ángel

*Aura luminosa*

Tiene 12 ♥. En los 4 minutos siguientes al anuncio de los roles, se convierte en Ángel de la Guarda (`/ww guardian`) o en Ángel Caído (`/ww fallen`). Si no elige, se decide al azar. Su aura es siempre Luminosa.

## Asesino

*Aura oscura*

Tiene Fuerza I de día. Dos veces por partida, puede borrar la muerte de un jugador que acaba de matar: no se anuncia y solo él conoce el rol.

Objetos: libros de Filo III, Protección III y Poder III. Puede superar en un nivel los límites de Filo, Poder y Protección en diamante.

## Bárbaro

*Aura neutra*

Su primer golpe a cada jugador hace el doble de daño. Una vez por partida, puede ocultar el rol de alguien muerto a menos de 25 bloques.

Objeto: un libro de Filo III.

## Hechicera

*Aura luminosa*

`/ww charm [Player]` hace creer a un jugador que está en pareja con ella, pero la Hechicera debe ganar sin él. Si no elige, el objetivo se decide al azar al revelarse las parejas.

- Si el hechizado muere antes de las 2 horas de juego, pierde 3 ♥ permanentes.
- Si muere la verdadera pareja, gana Velocidad I y 10 ♥ de Absorción.
- Cuando ella muere, el hechizado descubre la verdad.

## Ángel Caído

*Aura luminosa*

Tiene 12 ♥ y conoce el nombre de su objetivo, elegido al azar. Si lo mata o participa en su muerte, pasa a 15 ♥. Gana solo.

## Ángel de la Guarda

*Aura luminosa*

Tiene 15 ♥ y debe ganar con un protegido elegido al azar, cuya dirección ve. Una vez por partida, cuando el protegido tiene menos de 4 ♥, `/ww regen` le da Regeneración I durante 1 minuto.

Si el protegido muere, el Ángel de la Guarda baja a 12 ♥ con Debilidad I permanente y debe ganar solo. Un ajuste permite que gane con la Aldea.

## Imitador

*Aura neutra*

Tiene Fuerza I hasta la mitad del episodio 6, o hasta su primera imitación.

Tras cada muerte que causa, tiene 10 segundos para elegir imitar a su víctima, con un mensaje en el que se puede hacer clic. Toma entonces su rol y su aura, pero sigue teniendo que ganar solo. Solo imita un rol a la vez.

## Mastermind

*Aura neutra*

`/ww guess [Player]` intenta adivinar el rol de un jugador, una vez por jugador: gana 1 ♥ permanente si acierta y lo pierde si falla. Por 1 ♥ permanente, `/ww mindsilence [Player]` desactiva el rol de un jugador que ha adivinado.

## Nigromante

*Aura oscura*

Durante 5 minutos, marca a los jugadores que han estado a menos de 20 bloques. Una vez por partida, cuando muere un jugador marcado, resucita maldito: el Nigromante le roba poco a poco corazones permanentes (7 como máximo), más rápido de cerca.

Si otro jugador mata al maldito, el asesino pasa a ser el maldito.

## Flautista

*Aura luminosa*

Una vez fabricada su flauta (un palo rodeado de 8 lingotes de oro), encanta a los jugadores a menos de 20 bloques, un 1 % cada 6 segundos. El primer golpe a un jugador añade un 10 %.

Puede fabricar más flautas y colarle una a un jugador con un clic derecho, una vez por episodio. Ese jugador encanta entonces a quienes lo rodean, tres veces más despacio, y no puede deshacerse de ella. Se le avisa en el episodio siguiente.

| Encantados vivos | Ventaja |
| --- | --- |
| 3 | 2 ♥ permanentes |
| 6 | Fuerza 0,5 |
| 9 | Fuerza I y Velocidad 0,5 |
| 12 | 1 ♥ permanente y Velocidad I |
| Todos (al menos 6) | Resistencia I |

## Pirómano

*Aura luminosa*

- `/ww recouvrir [Player1] [Player2]` rocía con gasolina a dos jugadores con los que ya se ha cruzado, y los avisa. Cada 10 minutos.
- `/ww enflammer`, una vez por episodio, prende fuego a todos los jugadores rociados: pierden 2 ♥ durante 10 minutos. Además reciben un 15 % más de daño del Pirómano, y un 5 % más cada nueva vez, hasta el 30 %.
- `/ww trap`, una vez por episodio, pone una trampa en el edificio donde está durante 20 minutos. Se incendia en cuanto entra un jugador y ya no se puede usar. Los jugadores a menos de 15 bloques quedan rociados con gasolina. Tras el incendio, la urna de una oficina de voto tiene la mitad de plazas.

## Renegado

*Aura neutra*

Cada jugador recibe en secreto un color, azul o rojo. Uno representa a la Aldea y el otro a los Hombres Lobo, sin relación con los verdaderos bandos de los jugadores. El Renegado descubre el color de un jugador si permanece a menos de 20 bloques de él durante 10 segundos. Una vez por episodio, `/ww swap [Player]` intercambia entonces sus dos colores.

Su indicador empieza con un 50 % de cada color y se inclina hacia el del jugador más cercano. Al 100 %, o el día 11 según el color mayoritario, se une al bando correspondiente. Descubre entonces cuántos de los jugadores descubiertos de ese color pertenecen en realidad al bando contrario.

Tiene entonces Resistencia 0,5: de noche si se ha unido a la Aldea, de día si se ha unido a los Hombres Lobo.

## Rival { #rival }

*Aura oscura*

Debe matar a uno de los dos amantes. Una brújula le muestra a Cupido, y después a los amantes una vez adivinada la pareja.

- `/ww analyser [Player1] [Player2] [Player3]`: cuántos de los tres forman parte de la pareja (cada 15 minutos).
- `/ww deviner [Player1] [Player2]`: adivinar la pareja (cada 30 minutos). Una vez encontrada, recibe un 30 % menos de daño de ella.
- `/ww isoler`: durante 3 minutos, impide al amante más cercano (15 bloques) dar o recibir vida. Dos veces, una vez adivinada la pareja.

Si mata a un amante, el otro sobrevive y sigue ganando con su Cupido. El Rival elige entonces una ventaja permanente con `/ww bonus <1-4>`: 25 manzanas doradas, Velocidad II, Fuerza I o Regeneración I.

Si la pareja muere sin él, pierde 5 ♥ permanentes y luego recupera 1 cada 5 minutos hasta tenerlos todos.

## Rómulo o Remo

*Aura neutra · Híbrido*

Estos dos hermanos pueden ganar primero los tres juntos, con su madre adoptiva: un Hombre Lobo del que solo conocen el rol. Tienen Resistencia I cuando están a más de 50 bloques el uno del otro. Si uno pasa cerca de su madre, ella lo sabe 2 minutos después.

Si su madre muere, descubren quiénes son: Rómulo sigue siendo solitario, Remo se une a los Hombres Lobo. El que mate a su hermano gana Fuerza I. Los Hombres Lobo solo ven a Remo en su lista una vez asesinado su hermano.

## Ronin { #ronin }

*Aura oscura*

Tiene su propio Honor, de -4 a 4, y empieza en -4. Sus ganancias son mayores, y conserva las ventajas del nivel más alto que haya alcanzado:

| Nivel | Vida | Otros efectos |
| --- | --- | --- |
| 4 | 13 ♥ | Resistencia I y Velocidad I |
| 3 | 12 ♥ | Resistencia I |
| 2 | 11 ♥ | Resistencia 0,5 |
| 1 | 10 ♥ | Resistencia 0,5 |
| 0 | 10 ♥ | – |
| -1, -2 | 9 ♥ | – |
| -3 | 8 ♥ | – |
| -4 | 8 ♥ | Recibe un 10 % más de daño |

Gana 2 al matar a un Hombre Lobo o a un solitario, al votar contra un jugador y al visitar los 4 santuarios. Pierde 1 al matar a un aldeano, al votar en blanco en otra urna más o al permanecer en un grupo demasiado grande, y 2 cuando la votación lo designa. No votar no le cuesta nada.

Sobre los jugadores ve partículas blancas (Honor positivo) o rojas (negativo). Una vez por episodio, `/ww duel [Player]` desafía a un jugador, durante más tiempo si su propio nivel es alto:

- **Hemorragia** (Honor positivo): el objetivo queda ralentizado, recibe más daño, y cada golpe del Ronin quita otro medio corazón 5 segundos después;
- **Silencio** (Honor negativo): los poderes del objetivo quedan desactivados, de 4 a 20 minutos.

Una vez alcanzado el nivel 0, ya no puede ser silenciado.

## Estafador

*Aura neutra · Híbrido*

Estafa poco a poco a los jugadores a menos de 20 bloques, un 1 % cada 9 segundos. Toma definitivamente el rol del primer jugador que llega al 100 %, que se convierte en un simple Hombre Lobo si estaba con los Hombres Lobo, y en un simple Aldeano en caso contrario.

## Asesino en Serie

*Aura oscura*

Tiene Fuerza I hasta su primera muerte. Cada jugador abatido le da 1 ♥ permanente y una manzana dorada.

Objetos: libros de Filo III, Protección III y Poder III. Puede superar en un nivel todos los límites de Filo, Protección y Poder.

## Súcubo

*Aura oscura*

`/ww charm [Player]` embruja a un jugador: debe permanecer a menos de 20 bloques un total de 3 minutos. Ese jugador gana entonces con ella. Si el Súcubo muere, el embrujado muere en su lugar. Si el embrujado muere, puede embrujar a otro.

## Ladrón

*Aura neutra · Híbrido*

Tiene Resistencia I hasta su primera muerte. Toma entonces el rol y el aura de su víctima, y gana con ese bando.

## Matón

*Aura neutra*

`/ww mask [Player]` oculta el nombre sobre la cabeza de un jugador durante 10 minutos, una vez por jugador.

- Tras su primera muerte, tiene Resistencia según el número de jugadores que había matado su víctima: 0,5 para 1 o menos, 0,75 para 2, I para 3, 1,25 para 4 o más.
- Gana 1 ♥ permanente por cada víctima que había matado a alguien.
- A menos de 25 bloques de una muerte, toma la mitad de las manzanas doradas de la víctima.
- Con cada muerte que causa, tiene un 10 % de probabilidad de ser revelado en el mensaje de muerte, más un 10 % cada vez que toma manzanas doradas.

## Hombre Lobo Blanco

*Aura oscura*

Los Hombres Lobo lo ven como uno de los suyos, y tiene los mismos efectos y el mismo chat, pero debe ganar solo. Tiene 15 ♥.

## Fuego Fatuo

*Aura luminosa*

De día o de noche, al quitarse la armadura, se vuelve invisible. Vuelve a ser visible cuando se pone una pieza, o tras 10 minutos: 5 si es el último que impide que termine la partida. Mientras es invisible, ve las partículas de los demás jugadores invisibles, y unas huellas lo guían hacia el jugador más cercano en la dirección en la que mira.

Una vez por noche, un clic derecho en un jugador mientras es invisible da su rol.

- **Pluma**: un clic derecho lo teletransporta 50 bloques en la dirección en la que mira. 10 minutos de recarga.
- **Locura incendiaria** (`/ww madness`): durante 1 minuto, tiene Velocidad I y sus golpes y flechas prenden fuego a los jugadores durante 8 segundos. 10 minutos de recarga.
