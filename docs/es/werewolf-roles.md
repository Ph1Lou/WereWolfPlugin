# Roles de Hombre Lobo

Ganan cuando solo quedan Hombres Lobo.

## Lo que tienen en común todos los Hombres Lobo

- **Fuerza I de noche**, que varía con el [Honor](mechanics.md#honor) y [el tamaño de la manada](mechanics.md#new-pack).
- **Velocidad I y 2 ♥ de Absorción durante 1 minuto** tras cada jugador abatido.
- La **lista de Hombres Lobo**, 30 minutos después del inicio de la partida.
- El [chat de los Hombres Lobo](mechanics.md#werewolf-chat) y un [aullido](mechanics.md#howl) por partida.

Las descripciones siguientes solo indican lo que difiere de estas reglas.

## Hombre Lobo Alertador

*Aura neutra*

Una vez por episodio, `/ww alerte [Player]` señala a un jugador. Tras un total de 3 minutos a menos de 20 bloques, el rol del objetivo se revela a otro Hombre Lobo al azar. Los dos Hombres Lobo descubren el nombre del otro. El poder no tiene efecto sobre un Hombre Lobo.

## Hombre Lobo Alfa

*Aura oscura*

Al principio de cada noche, recibe 2 ♥ de Absorción durante 5 minutos. Los demás Hombres Lobo ven su nombre en el chat.

## Hombre Lobo Amnésico

*Aura oscura*

Solo aparece en la lista de Hombres Lobo en un momento aleatorio entre los 70 y los 90 minutos de juego. Su propia lista empieza vacía: se añade cada Hombre Lobo que pase a menos de 10 bloques. No tiene acceso al chat de los Hombres Lobo.

## Hombre Lobo Vengador

*Aura luminosa*

Empieza con 7 ♥ y gana 1 ♥ permanente cada vez que muere un Hombre Lobo, y luego medio ♥ a partir de 12 ♥. Su aura se vuelve Oscura por encima de 10 ♥.

## Gran Lobo Malo

*Aura oscura*

También tiene Fuerza I de día. Cuando muere otro Hombre Lobo, la pierde, y recupera la mitad tras un ciclo sin muertes de Hombres Lobo. Su aura es siempre Oscura.

## Hombre Lobo Sanguinario

*Aura oscura*

Los jugadores heridos dejan rastros rojos en el suelo durante 2 minutos, cada vez menos con el tiempo. El Hombre Lobo Sanguinario los ve a menos de 40 bloques, durante 1 minuto.

`/ww track [Player]` hace que la herida y los rastros de un jugador duren tres veces más, y los resalta. Puede rastrear a otro 15 minutos después de la muerte de su objetivo.

## Hombre Lobo Falsario

*Aura neutra*

Una vez por episodio, `/ww fausser [Player]` da a otro jugador un rol aparente hasta el final del episodio:

- un Hombre Lobo parece un aldeano o un solitario, con un aura Luminosa;
- los demás parecen un Hombre Lobo o un solitario, con un aura Oscura.

Si ese jugador muere mientras tanto, se anuncia el rol aparente, pero el Hombre Lobo Falsario pierde 2 ♥ permanentes.

## Hombre Lobo Desleal

*Aura oscura*

Dos veces por partida, `/ww nuire` quita 1 de Honor a todos los jugadores a menos de 30 bloques, salvo a él mismo. Los Hombres Lobo afectados son avisados y descubren su nombre.

## Lobo Falsificador

*Aura oscura*

Una vez por episodio, elige su rol aparente entre dos roles vivos ajenos a los Hombres Lobo. El que rechaza no se vuelve a proponer. Si no elige, se toma uno de los dos al azar. Los roles de información ven ese rol, y adopta su aura.

## Hombre Lobo Temeroso

*Aura neutra*

Sus efectos dependen del número de Hombres Lobo a menos de 20 bloques, incluido él:

| Hombres Lobo | Efecto |
| --- | --- |
| 5 o más | Debilidad I, sin Fuerza |
| 3 o 4 | Ninguno |
| 2 o menos | Resistencia I de día, Fuerza I de noche |
| Solo | Lo mismo, más Velocidad 0,5 |

Solo puede votar en blanco y no puede aullar. Su muerte no se anuncia, y no puede ser resucitado ni infectado.

## Hombre Lobo Mugriento

*Aura luminosa*

El primer jugador que mata puede anunciarse con el rol de un Hombre Lobo vivo. Cuando el Hombre Lobo Mugriento muere, se anuncia entonces con el rol de su víctima.

## Hombre Lobo Aullador

*Aura oscura*

Puede aullar 3 veces por partida. Cada vez que aúlla otro Hombre Lobo, recibe Regeneración II durante 7 segundos y el nombre de quien ha aullado.

## Infecto Padre de los Lobos

*Aura oscura*

Corrompe poco a poco a los jugadores a menos de 20 bloques: 100 % en 500 segundos si está solo, y más rápido cuando hay otros Hombres Lobo cerca de esos jugadores.

Una vez por partida, cuando un Hombre Lobo mata a un jugador corrompido al 100 %, puede infectarlo en los 5 segundos siguientes: el jugador resucita, conserva sus poderes y se une a los Hombres Lobo.

## Hombre Lobo Pérfido

*Aura neutra*

De noche, solo tiene Fuerza I si se quita la armadura, lo que además lo vuelve invisible. Deja entonces partículas rojas que ven la Niña Pequeña y el Fuego Fatuo, y a cambio ve las suyas.

## Hombre Lobo Místico

*Aura luminosa*

Cada vez que muere un Hombre Lobo, descubre el nombre y el rol de un jugador ajeno a su bando. No puede escribir en el chat de los Hombres Lobo.

## Lobito Travieso

*Aura oscura*

De noche, tiene Fuerza 0,5 en lugar de Fuerza I, y Velocidad 0,5.

## Hombre Lobo Mezquino

*Aura oscura*

El menú de una urna también le permite amañarla, en cualquier momento, incluso llena, y tres veces en total: los aldeanos que voten en ella contra un jugador ya no ganan Honor.

## Hombre Lobo Silenciador

*Aura oscura*

Una vez por episodio, `/ww muzzle [Player]` señala a un jugador. Si permanece 5 minutos a menos de 20 bloques de él antes del final del episodio, lo [silencia](mechanics.md#silence) durante todo el episodio siguiente. Cada Hombre Lobo más cerca del objetivo lo acelera.

Los demás Hombres Lobo conocen al objetivo. Si el objetivo no es de la Aldea, descubre quién lo ha silenciado.

## Lobo Tenebroso

*Aura luminosa*

Una vez por partida, de noche, `/ww darkness` ciega durante 15 segundos a todos los jugadores a menos de 100 bloques que no sean Hombres Lobo. Recibir un golpe cuerpo a cuerpo de un jugador acaba con el efecto. Su aura se vuelve entonces Oscura.

## Hombre Lobo

*Aura oscura*

No tiene ningún poder especial.
