# Roles de aldeano

Ganan cuando solo quedan miembros de la Aldea. Los roles híbridos de esta página pueden cambiar de bando o de objetivo durante la partida.

Las duraciones y distancias son las de los ajustes predeterminados. «Una vez por episodio» corresponde al ajuste «un día de cada dos», activo por defecto.

## Analista

*Aura luminosa · Información menor*

A partir de los 50 minutos de juego, `/ww observe [Player]` indica si un jugador tiene al menos uno de estos efectos: Fuerza, Resistencia, Debilidad, Velocidad, Invisibilidad o Absorción. Cinco veces por partida, con 5 minutos entre dos observaciones.

Una vez por partida, `/ww analyse [Player]` da la lista exacta de los efectos que tenía un jugador cuando lo observaste. Ese jugador es avisado y, si no es de la Aldea, descubre el nombre del Analista. El aura del Analista se vuelve entonces Oscura.

## Astrónomo

*Aura oscura · Información menor*

Una vez por noche, `/ww telescope` traza una línea de partículas hacia un jugador al azar que no es de la Aldea y está a más de 20 bloques. Dura 2 minutos y no sigue los desplazamientos.

Su aura es Luminosa de noche y Oscura de día.

## Domador de Osos

*Aura luminosa · Información mayor*

Una vez por episodio, al principio del día, su oso gruñe en el chat una vez por cada Hombre Lobo a menos de 50 bloques.

Su aura sigue el número de gruñidos: Luminosa con 0, Neutra con 1, Oscura a partir de 2.

## Benefactor

*Aura luminosa*

Tres veces por partida, con 5 minutos de intervalo, `/ww conferer [Player]` da a otro jugador 1 ♥ permanente, que llega 3 minutos después. Una vez hechos los tres regalos, el Benefactor se cura 1 ♥ por minuto.

Objetos: 2 libros de Protección II.

## Bohemia

*Aura luminosa · Información mayor*

Empieza con 1 de Honor y siempre conoce su nivel. Cada 10 minutos, `/ww boheme [Player] [1-2-3]` cambia Honor por información sobre un jugador:

- **1**: su nivel de Honor;
- **2**: el número de comandos que lo han tenido como objetivo y la naturaleza del último;
- **3**: su bando (Aldea, Hombres Lobo u otro).

## Curandero

*Aura luminosa*

`/ww guerir [Player]` protege hasta a 3 jugadores por partida, sin avisarlos. Cuando un jugador protegido baja de 4 ♥, se cura 3 ♥, una sola vez. El Curandero sabe que ha habido una curación, pero no de quién.

Las manzanas doradas le curan 3 ♥ en lugar de 2.

## Ciudadano

*Aura luminosa · Información menor*

- **Votación en urna**: cerca de una oficina de voto (15 bloques), `/ww annuler` anula los votos de esa oficina, una vez por votación. Al final, si ha votado, recibe el número de votos no en blanco y la lista de los jugadores votados.
- **Votación abierta**: tres veces por partida, ve los votos de todos 30 segundos antes del resultado. Una vez por partida, `/ww detourner [Player]` cambia al designado.

Si la composición está oculta, recibe 3 roles en cada episodio, de los que solo uno está en la partida. También ve quién ha escrito cada mensaje del evento Rumores.

## Comediante

*Aura neutra*

Tiene tres máscaras: Fuerza, Resistencia y Velocidad. Cada mañana, puede ponerse una hasta la mañana siguiente con `/ww mask`. Cada máscara solo sirve una vez.

## Crupier

*Aura neutra · Información mayor*

Una vez por episodio, `/ww distribute [Player]` envía al jugador elegido el nombre de un jugador al azar y 3 roles, incluido el de ese jugador. Un mismo jugador solo puede ser elegido una vez.

## Cupido

*Aura luminosa · Híbrido*

En los 4 minutos siguientes al anuncio de los roles, forma la [pareja](mechanics.md#lovers) con `/ww lovers [Player1] [Player2]`. Si no elige, la pareja es aleatoria. Gana con su pareja o, si ya no existe, con la Aldea.

Objetos: un libro de Empuje (arco) I, 64 flechas y 3 hilos.

## Detective

*Aura luminosa · Información mayor*

Desde el día 5, una vez por episodio, `/ww inspect [Player1] [Player2]` compara a dos jugadores con los que ya se ha cruzado. Recibe un color, azul o amarillo: uno significa «mismo bando» y el otro «bandos distintos». El significado es fijo durante la partida, pero no lo conoce.

Desde el día 9, puede intentar adivinarlo tras una investigación con `/ww guess`. Si se equivoca, pierde su poder.

## Sirvienta Devota

*Aura neutra*

Una vez por partida, cuando matan a un miembro de la Aldea, puede tomar su rol. La víctima se anuncia entonces como la Sirvienta Devota. No puede hacerlo si es la asesina.

## Druida

*Aura oscura · Información menor*

Desde el día 5, una vez por episodio, al comer una manzana dorada agachado, descubre cuántos jugadores a menos de 50 bloques tienen un aura Oscura.

## Anciano

*Aura neutra*

Tiene Resistencia 0,5. La primera vez que lo mata un Hombre Lobo, resucita pero pierde ese efecto. Si lo mata un miembro de la Aldea, muere y su asesino pierde sus poderes.

## Zorro

*Aura luminosa · Información menor*

Tiene Velocidad 0,5 de noche. Tres veces por partida, y solo una vez por noche, `/ww smell [Player]` olfatea a un jugador: debe permanecer a menos de 15 bloques durante 90 segundos. Tras el tercero, descubre cuántos Hombres Lobo hay entre los olfateados.

Su aura se vuelve Oscura si ha olfateado a un Hombre Lobo.

## Frutera

*Aura luminosa · Información menor*

`/ww count` cuenta las manzanas doradas de los jugadores a menos de 50 bloques. Recibe ese número, y el nuevo 10 minutos después. El poder vuelve a los 20 minutos. Si un jugador contado muere mientras tanto, se le avisa.

Una manzana dorada de cada cuatro le cura 3 ♥ en lugar de 2, y la comida la alimenta un poco más.

## Seductor

*Aura luminosa · Híbrido*

La primera vez que lo mata un jugador, resucita en pareja con su asesino.

## Sepulturero

*Aura oscura · Información menor*

Si permanece 10 segundos donde alguien murió, descubre con qué jugadores se cruzó la víctima por última vez (6 como máximo). El cuerpo se degrada cada 7 minutos:

| Estado | Lo que descubre |
| --- | --- |
| 0 | 2/3 de los jugadores y el verdadero rol de la víctima |
| 1 | 2/3 de los jugadores |
| 2 | 1/3 de los jugadores |
| 3 | Nada |

Una vez por episodio, `/ww dig` rastrea la próxima muerte: unas partículas muestran su dirección, cada vez con más precisión, y obtiene un tercio más de los jugadores en el lugar.

## Guardia

*Aura neutra*

Cada día, `/ww garder [Player]` protege a otro jugador durante 10 minutos. Cada jugador solo puede ser protegido una vez. La protección da un aura Luminosa.

Si un Hombre Lobo mata al protegido, este resucita. El Guardia pierde entonces su poder, gana Resistencia 0,5 durante 20 minutos y su aura se vuelve Oscura.

## Ermitaño

*Aura neutra*

Sus efectos dependen del número de jugadores a menos de 20 bloques, incluido él:

| Jugadores | Efecto |
| --- | --- |
| 5 o más | Debilidad I |
| 4 o menos | Fuerza I de día, Resistencia I de noche |
| Solo | Lo mismo, más Velocidad 0,5 |

Solo puede votar en blanco. Su muerte no se anuncia, y no puede ser resucitado ni infectado.

## Cazador

*Aura neutra*

Contra los Hombres Lobo, hace el equivalente a Fuerza 0,5, más 0,1 por cada Hombre Lobo abatido, hasta Fuerza I. Un Hombre Lobo que lo mata no recibe las ventajas habituales.

Al morir, tiene 30 segundos para disparar con `/ww shot [Player]` a un jugador que no sea su asesino: el objetivo pierde 6 ♥, sin bajar de 1 ♥ y sin morir por ello.

Objetos: 64 flechas y un libro de Poder IV. Puede subir su arco a Poder IV.

## Ilusionista

*Aura neutra*

Una vez por partida, activa su poder con `/ww activate`. En la siguiente muerte, un jugador al azar que no es Hombre Lobo aparece en la lista de Hombres Lobo. Un minuto después, se avisa a ese jugador y el Ilusionista recibe 3 nombres, incluido el suyo.

## Posadero

*Aura luminosa · Información menor*

Tiene 3 habitaciones. De día, un clic derecho en un jugador lo aloja para la noche. Al día siguiente, otro clic derecho en ese huésped da el número de jugadores con los que se cruzó a menos de 10 bloques durante la noche y el nombre de uno de ellos.

- Si un huésped mata a alguien, se avisa al Posadero y todos los huéspedes son expulsados.
- Si un huésped muere, el Posadero descubre el rol del asesino y pierde la habitación.

En ambos casos, su aura se vuelve Oscura.

## Inquisidor

*Aura neutra · Información menor*

Al principio del día, puede castigar a un jugador con `/ww punishment [Player]`. Un Hombre Lobo pierde sus poderes y efectos. Si el objetivo no es un Hombre Lobo, es el Inquisidor quien pierde su poder.

## Intérprete

*Aura neutra*

Tiene una lista de 4 roles de la Aldea que no están en la partida: uno con información mayor, uno con información menor y otros dos. Antes de cada episodio, puede elegir uno y jugarlo durante todo el episodio.

Debe esperar 2 episodios antes de volver a tomar el mismo rol. Lo recupera en el estado en que lo dejó.

## Abogado

*Aura luminosa*

`/ww defendre [Player]` impide que el Honor de un jugador baje durante 10 minutos. Aún puede subir. Hay 10 minutos de espera entre dos defensas, y nunca el mismo jugador dos veces seguidas.

Al final, el Abogado descubre cuánto Honor habría perdido su cliente o, si nada ha cambiado, su nivel exacto. Se avisa al cliente de que su defensa ha terminado.

## Bibliotecaria

*Aura luminosa · Información menor*

Tres veces por partida, `/ww book [Player]` pide a un jugador que escriba en su libro. Cuando la Bibliotecaria muere, todo el libro se publica en el chat.

Objetos: 4 estanterías.

## Niña Pequeña

*Aura neutra*

De noche, se vuelve invisible al quitarse la armadura. Deja entonces partículas azules que ven el Hombre Lobo Pérfido y el Fuego Fatuo, y a cambio ve las suyas. Lee el chat de los Hombres Lobo y oye sus aullidos.

Objetos: 3 TNT.

## Mira

*Aura neutra · Información menor*

Al comer una manzana dorada, descubre qué jugador tiene menos vida en relación con su máximo. Se la avisa cuando un jugador a menos de 60 bloques baja de 3 ♥, y recibe 1 ♥ de Absorción cuando le ocurre a ella.

## Ocultista

*Aura oscura · Información menor*

Solo ve el rol de un muerto si este, o su asesino, tiene un aura Oscura. Su propio Honor no cambia nada.

Tras cada muerte, el asesino queda marcado con partículas negras, que pasan a los jugadores con los que se cruza y luego a los que estos se cruzan. El Ocultista las ve de 1 a 5 minutos después de la muerte.

## Viejo Sabio

*Aura luminosa · Información menor*

Desde el día 6, cuenta las auras a su alrededor: cada segundo a menos de 15 bloques de un jugador suma 1 al contador del aura de ese jugador. Recibe los tres contadores en cada episodio, y luego vuelven a cero.

## Oráculo

*Aura neutra · Información menor*

Desde el día 6, puede descubrir el aura de un jugador cada día con `/ww oracle [Player]`.

## Cazador Furtivo

*Aura neutra*

Percibe los cuerpos de los Hombres Lobo durante 15 minutos: a menos de 50 bloques, ve la dirección y la distancia de 10 en 10. Permanecer 10 segundos a menos de 10 bloques le da la piel.

La primera piel da Resistencia 0,5, y cada una de las siguientes 0,1 más. Desde la primera, su aura se vuelve Oscura y parece un Hombre Lobo para los roles de información.

## Sacerdotisa

*Aura luminosa · Información mayor*

De día, `/ww consulter [Player]` espía a un jugador a menos de 10 bloques por 2 ♥ permanentes. Descubre el rol si es un Hombre Lobo, y nada en caso contrario. Recupera 1 ♥ cuando muere un jugador al que ha espiado.

Siempre ve el verdadero rol de los muertos. Cuando ella muere, las probabilidades de ver el rol de los muertos [se invierten](mechanics.md#role-of-the-dead) para todos. Su aura es siempre Luminosa.

Objetos: 4 de obsidiana.

## Profetisa

*Aura neutra · Información menor*

Al principio de cada episodio, recibe la lista de los jugadores cuya aura ya no es la misma que al principio del episodio anterior.

## Protector

*Aura luminosa*

Una vez por episodio, `/ww protect [Player]` da a un jugador Resistencia I, un 50 % menos de daño por caída y un aura Luminosa hasta el final del episodio. No se avisa al jugador.

## Conejo

*Aura luminosa*

Los miembros de la Aldea a menos de 15 bloques reciben un 10 % menos de daño, salvo que ya tengan Resistencia. El Conejo corre un 10 % más rápido, o un 20 % por debajo de 3 ♥, pero tiene Debilidad I de noche.

## Cuervo

*Aura oscura*

Vota a distancia con `/ww vote [Player]`, incluso contra alguien con quien nunca se ha cruzado. Su voto cuenta triple, pero solo ocupa una plaza en la urna.

El objetivo sufre Debilidad I durante 10 minutos. Si la votación lo designa, su próxima papeleta no se contará.

## Chivo Expiatorio

*Aura oscura · Información menor*

En una votación en urna, es él el designado en caso de empate. No sufre ninguna sanción de la votación y descubre quién ha votado contra él.

En una votación abierta, elige al designado entre los empatados, y es designado él mismo si no elige. Sin empate, descubre el rol de un jugador vivo distinto del designado.

## Vidente

*Aura luminosa · Información mayor*

Una vez por episodio, `/ww see [Player]` da dos roles: el del jugador y otro de la composición. Al menos uno de los dos pertenece a la Aldea. Con el ajuste «Vidente Parlanchina», los dos roles también se anuncian a todos.

Objetos: 4 estanterías y 4 de obsidiana.

## Sirviente

*Aura luminosa*

Desde el día 5, en cada episodio se le asigna un amo al azar, sin que este lo sepa. A menos de 25 bloques de él, tiene Fuerza 0,5.

Si su amo lo mata, resucita, una sola vez. Conserva entonces ese amo y tiene Debilidad I cerca de él.

## Chamán

*Aura neutra · Información menor*

Cuando matan a un jugador, puede renunciar a 1 ♥ permanente en los 30 segundos siguientes para recibir 4 nombres, incluido el del asesino. Su aura se vuelve entonces Oscura.

Siempre ve el verdadero rol de los muertos, salvo si la muerte está oculta: entonces solo sabe que alguien ha muerto y no puede buscar al asesino.

## Hermano Siamés

*Aura neutra*

Son dos, cada uno con 2 ♥ permanentes adicionales, y se descubren con la lista de Hombres Lobo. Por encima de 5 ♥, sus vidas están unidas: el daño de uno baja la vida del otro.

## Hermana

*Aura luminosa*

A menos de 20 bloques de otra Hermana, tiene Resistencia I. Las Hermanas se descubren tras 50 minutos de juego. Cuando una muere, cada superviviente elige descubrir el nombre del asesino o su rol.

## Espía

*Aura neutra · Información menor*

Desde el día 5, `/ww spy [Player1] [Player2]` espía a uno o dos jugadores durante 10 minutos. Descubre entonces si al menos uno de ellos ha hecho una [acción narrable](mechanics.md#tellable). No puede espiar al mismo jugador dos veces seguidas.

## Cuentacuentos

*Aura luminosa · Información mayor*

Desde el día 5, una vez por episodio, recibe por la mañana la lista de los jugadores que han hecho una [acción narrable](mechanics.md#tellable).

Objetos: 2 estanterías.

## Trampero

*Aura luminosa*

Cada día, `/ww track [Player]` le muestra la dirección de un jugador, que es avisado.

## Alborotador

*Aura neutra*

Al anunciarse los roles, descubre si gana con la Aldea o solo. En el segundo caso, puede subir su espada un nivel más de Filo. Cada uno de sus poderes se usa una sola vez:

- `/ww switch [Player1] [Player2]` intercambia los roles de dos jugadores, antes de revelarse la lista de Hombres Lobo;
- `/ww tp [Player]` teletransporta a un jugador a un lugar aleatorio del mapa;
- `/ww tpall` dispersa a todos los demás jugadores. Si no lo ha usado, ocurre al morir.

## Gemelo

*Aura luminosa*

Son dos, y se descubren a los 45 minutos de juego. Desde el día 6, a mitad de cada episodio, si están a más de 100 bloques, uno recibe el rol de uno de los jugadores a menos de 50 bloques de su gemelo, y el otro un bando (Hombres Lobo o solitarios) al que no pertenece un jugador cercano al suyo. Las dos informaciones se intercambian en cada episodio.

- Cuando están a más de 50 bloques, una manzana dorada que come uno también da Absorción al otro.
- Si uno muere, el otro tiene Fuerza 0,5 y Velocidad 0,5 durante 5 minutos.

## Tonto del Pueblo

*Aura luminosa*

La primera vez que lo mata un jugador que no es un Hombre Lobo, resucita con 2 ♥ permanentes menos, y su rol se anuncia a todos.

## Aldeano

*Aura luminosa*

No tiene ningún poder.

## Vudú

*Aura oscura · Información menor*

Tras un total de 2 minutos a menos de 20 bloques de un jugador, `/ww vaudou [Player]` crea su muñeco durante 15 minutos (3 a la vez como máximo). Se le avisa de todo daño que reciba ese jugador.

Si matan a ese jugador, `/ww sacrifier` revela el rol del asesino por 1 ♥ permanente.

## Niño Salvaje

*Aura neutra · Híbrido*

En los 4 minutos siguientes al anuncio de los roles, elige un modelo con `/ww choisir [Player]` (si no, al azar). Gana con la Aldea, pero se convierte en Hombre Lobo si su modelo muere.

Una vez transformado, cada aullido le da una información: la distancia hasta quien aúlla si el Honor de su modelo era positivo, o si no, el número de Hombres Lobo a su alrededor.

## Bruja

*Aura oscura*

Con cada muerte de un jugador que no es infectado, tiene 5 segundos para usar una de sus dos pociones, cada una solo una vez:

- **Poción de vida**: resucita a la víctima. Por defecto, también se resucita a sí misma.
- **Poción de muerte**: mientras la Bruja viva, cada manzana dorada da al asesino 1 ♥ menos de Absorción.

Solo sabe quién ha muerto si ocurrió a menos de 80 bloques.

## Testigo

*Aura luminosa · Información menor*

Con la lista de Hombres Lobo, descubre el nombre de un Hombre Lobo, el culpable. Hace un 30 % menos de daño a ese jugador y pierde 2 ♥ permanentes si el culpable muere.

## Perro Lobo

*Aura oscura · Híbrido*

Gana con la Aldea, pero puede unirse a los Hombres Lobo con `/ww change` antes de que se revele la lista de Hombres Lobo.

- **Forma de aldeano**: los Hombres Lobo lo ven en su lista, pero él no los conoce. Los roles de información lo ven como un Hombre Lobo. Tiene Fuerza de noche.
- **Forma de Hombre Lobo**: conoce a los Hombres Lobo, pero no está en su lista. Los roles de información lo ven en la Aldea. No tiene Fuerza de noche y su aura se vuelve Luminosa.
