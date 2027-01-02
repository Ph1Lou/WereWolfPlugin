# Mecánicas

Las duraciones, distancias y cifras son las de los ajustes predeterminados.

## Muerte y resurrección

Un jugador abatido no muere de inmediato: espera unos 10 segundos una posible resurrección. En este orden:

1. los poderes automáticos, como los del Guardia, el Anciano, el Tonto del Pueblo, el Sirviente, el Seductor o el Nigromante, y la infección del Infecto Padre de los Lobos;
2. las pociones de la Bruja, si nadie lo ha revivido antes.

Un jugador resucitado se teletransporta a un lugar aleatorio del mapa y su aura pasa a ser Neutra. Si no, se anuncia su muerte y su equipo cae donde murió.

El Ermitaño, el Hombre Lobo Temeroso y un aldeano con -3 de Honor mueren sin anuncio y no pueden ser resucitados. En ese caso, el número de jugadores mostrado no baja.

### Rol de los muertos { #role-of-the-dead }

El rol mostrado al morir puede estar cifrado. La probabilidad de leerlo depende de **tu** Honor:

| Tu Honor | Probabilidad |
| --- | --- |
| 3 | 80 % |
| 2 | 70 % |
| 1 | 60 % |
| 0 | 50 % |
| -1 | 40 % |
| -2 | 30 % |
| -3 | 20 % |

Los solitarios siempre tienen un 95 % de probabilidad. Tras la muerte de una Sacerdotisa, la tabla se invierte: 3 de Honor solo da un 20 %.

## Honor { #honor }

El Honor va de -3 a 3. Todos empiezan entre -1 y 1, al azar, sin conocer su nivel.

### Qué lo cambia

| Acción | Efecto |
| --- | --- |
| Votar contra un jugador | +1 |
| Ser designado por la votación | -2 |
| No votar en absoluto | -1 para la Aldea, nada para los demás |
| Emitir un voto en blanco | nada |
| Emitir un voto en blanco en otra urna | -1 |
| Matar a un Hombre Lobo | +1 |
| Matar a un aldeano | -1 |
| Matar a un solitario | +2 para la Aldea, un paso hacia 0 para los demás |
| Empezar un episodio en un grupo demasiado grande, a menos de 30 bloques | -1 para la Aldea, un paso hacia 0 para los demás |
| Visitar los 4 santuarios | +1 para la Aldea, un paso más lejos de 0 para los demás |

Algunos roles y eventos también lo cambian.

### Efectos para la Aldea

| Honor | Efectos |
| --- | --- |
| 3 | El voto cuenta doble, 1 ♥ permanente la primera vez |
| 2 | Una probabilidad de cada dos de que el voto cuente doble |
| 1 | Una probabilidad de cada cinco de que el voto cuente doble |
| -1 | Una probabilidad de cada cuatro de que su nombre aparezca cifrado al morir |
| -2 | Una probabilidad de cada dos de que su nombre aparezca cifrado, y 1 voto en contra en cada votación |
| -3 | Muerte sin anuncio ni resurrección, 1 voto en contra en cada votación, sin derecho a votar, 1 ♥ permanente perdido la primera vez |

### Efectos para los Hombres Lobo

| Honor | Efectos |
| --- | --- |
| 3 | Fuerza reducida en un cuarto. Cada noche, lista de los jugadores a menos de 80 bloques |
| 2 | Fuerza reducida en un sexto |
| 1 | Fuerza reducida en un doceavo |
| 0, -1 | Ninguno |
| -2 | 1 ♥ curado al principio de cada noche |
| -3 | 1 ♥ curado al principio de cada noche, sin daño por caída, sin derecho a votar |

### Efectos para los solitarios

| Honor | Efectos |
| --- | --- |
| 3 | Parece un aldeano para los roles de información. Cada día, lista de los jugadores a menos de 80 bloques. Mismas ventajas que el nivel 2 |
| 2 | Sabe qué rol ha obtenido información sobre él. Número de aldeanos en cada episodio |
| 1 | Sabe cuándo un rol obtiene información sobre él, sin saber cuál |
| 0 | Ninguno |
| -1 | Con cada muerte que causa, Velocidad I durante 30 segundos y 1 ♥ de Absorción |
| -2 | Con cada muerte que causa, Velocidad I y 2 ♥ de Absorción durante 30 segundos. 1 ♥ curado cada día. Número de Hombres Lobo en cada episodio |
| -3 | Como el nivel -2, pero durante 1 minuto. Sin daño por caída, sin derecho a votar |

El Hombre Lobo Blanco sigue la tabla de los Hombres Lobo. El [Ronin](solitary-roles.md#ronin) tiene la suya.

## Votaciones

### Votación en urna

Durante la partida hay tres votaciones, a los 30, 60 y 90 minutos. Cada una dura 3 minutos y se celebra en las [oficinas de voto](#buildings): un clic derecho en la urna abre el menú.

- Puedes votar **contra un jugador**, una sola vez, siempre que ya hayas pasado a menos de 20 bloques de él.
- También puedes emitir un voto **en blanco**, y después más votos en blanco en otras urnas para llenarlas, a costa de Honor.
- Una urna acepta 5 votos en la primera votación, 4 en la segunda y 3 en la tercera.

El jugador con más votos queda designado si tiene al menos 3. En caso de empate, es el Chivo Expiatorio si sigue vivo, y si no, al azar. Ya no se puede votar contra un jugador que ya ha sido designado.

| Votación | Sanciones |
| --- | --- |
| Primera | -2 de Honor, y Expuesto |
| Segunda | -2 de Honor, 2 ♥ permanentes perdidos, y Expuesto |
| Tercera | -2 de Honor, 2 ♥ permanentes perdidos, silencio, y rol revelado a todos |

**Expuesto** muestra en el chat el nombre del jugador junto a 4 roles presentes en la partida, incluido el suyo.

### Votación abierta

Es el sistema antiguo, que el anfitrión puede activar en lugar de las urnas. A partir de los 40 minutos de juego, cada día, `/ww vote [Player]` permite votar durante 3 minutos contra un jugador del que ya hayas estado a menos de 20 bloques. El resultado llega un minuto después.

El jugador con más votos, con un mínimo de 3, sufre Veneno durante 15 segundos, y todos saben a qué distancia está, redondeada a 100 bloques. Estas votaciones terminan por debajo de 8 jugadores.

## Edificios { #buildings }

Se colocan al azar a menos de 400 bloques del centro.

- **Oficinas de voto** (6): contienen una urna.
- **Salas del consejo** (3): dos jugadores, cada uno sobre una placa de presión, ven el Honor del otro. Tres veces por jugador, con 10 minutos de espera.
- **Santuarios** (4): aparecen un minuto después del final de la segunda votación. Los que no has visitado desprenden partículas. Quedarse 10 segundos da una manzana dorada. Visitar los cuatro cambia tu Honor y te devuelve tus poderes si habías sido silenciado.
- **Casas decorativas** (10): no tienen ninguna utilidad.

## Aura

Cada jugador tiene un aura Luminosa, Neutra u Oscura, que al principio depende de su rol. Después cambia:

- matar a un jugador que no resucita la vuelve Oscura;
- resucitar la vuelve Neutra;
- estar protegido por el Guardia o el Protector la vuelve Luminosa, mientras dure la protección.

Los casos propios de un rol están en su descripción. El aura del Ángel y de la Sacerdotisa es siempre Luminosa, y la del Gran Lobo Malo siempre Oscura.

## Parejas { #lovers }

Cupido o el azar eligen a los amantes, que se descubren 4 minutos después del anuncio de los roles.

- Si uno muere, el otro también.
- Una flecha muestra a cada uno dónde está el otro.
- `/ww donate [%]` envía parte de tu vida al otro. Debe tener espacio suficiente para recibirla.
- Ganan si son los últimos con vida. Cupido puede ganar con ellos.

Si el [Rival](solitary-roles.md#rival) mata a uno de los amantes, el otro sobrevive y sigue ganando con su Cupido.

Existen otros dos tipos de pareja:

- **Amantes Amnésicos**: los amantes solo se descubren a menos de 40 bloques. Antes de eso, la muerte de uno no causa la del otro.
- **Amantes Malditos**: mientras ambos estén vivos, cada uno tiene 1 ♥ adicional y no sufre daño por caída. No pueden ganar juntos, ni siquiera en el mismo bando. Cuando uno muere, el otro pierde la ventaja.

## Nueva manada { #new-pack }

La Fuerza de un Hombre Lobo baja cuando hay otros Hombres Lobo a menos de 20 bloques:

| Hombres Lobo juntos | Fuerza restante |
| --- | --- |
| 1 | 100 % |
| 2 | 80 % |
| 3 | 60 % |
| 4 o más | 25 % |

Un Hombre Lobo sin aliados a menos de 80 bloques tiene toda su Fuerza, sea cual sea su Honor.

## Chat de los Hombres Lobo { #werewolf-chat }

Al principio de cada noche, una vez revelada la lista, los Hombres Lobo tienen 30 segundos para escribir un mensaje anónimo con `/ww chatww [message]`. La Niña Pequeña puede leerlo.

## Aullido { #howl }

Una vez por partida, un Hombre Lobo puede aullar con `/ww howl`. Los demás Hombres Lobo oyen el aullido y ven su dirección durante 1 minuto. Quien aúlla sabe cuántos Hombres Lobo hay a menos de 50 bloques.

## Lobo Solitario

Con esta opción, desactivada por defecto, un Hombre Lobo al azar debe traicionar a los suyos y ganar solo cuando solo quede una parte de los jugadores (entre el 65 y el 90 % del número inicial, al azar). Pasa a 14 ♥.

## Elecciones

Esta opción, desactivada por defecto, hace elegir un Alcalde. A los 50 minutos de juego, los jugadores tienen 2 minutos para presentarse con `/ww election [message]` y luego 1 minuto y 30 segundos para votar con `/ww election`. El voto del Alcalde cuenta doble, y recibe uno de estos poderes:

- **Doctor**: resucita una vez.
- **Granjero**: ya no necesita comer y a veces fabrica una manzana dorada de más.
- **Enterrador**: gana una manzana dorada con cada muerte en su bando.
- **Herrero**: recibe un 10 % menos de daño.

## Silencio { #silence }

Un jugador silenciado ya no puede usar su rol: pierde sus poderes y efectos. Conserva su bando, su objetivo y la vida que ya ha ganado.

El silencio de la tercera votación dura hasta el final, salvo que visite los 4 santuarios. El del Hombre Lobo Silenciador o el del Ronin es temporal: termina aunque su autor muera antes.

## Acciones narrables { #tellable }

Son las acciones que ven la Cuentacuentos y el Espía: matar a un jugador, resucitar o usar ciertos poderes, como espiar, infectar, maldecir o proteger. `/ww tellable` las enumera para los roles de la partida.
