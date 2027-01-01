# Reglas de LG UHC

Werewolf UHC mezcla el UHC de Minecraft con el juego del Hombre Lobo. Cada jugador recibe un rol secreto, la vida no se regenera sola y hay que averiguar quién está en qué bando para sobrevivir.

!!! info "De dónde vienen estas reglas"
    Describen lo que hace [WereWolfPlugin](https://github.com/Ph1Lou/WereWolfPlugin) con sus ajustes predeterminados. El anfitrión puede cambiar casi todo: `/ww configurations`, `/ww configroles` y `/ww timers` muestran los ajustes de la partida actual. Muchas mecánicas siguen las de la [documentación de UHC World](https://doc.uhcworld.fr/loup-garou/) (en francés), cuyos ajustes pueden ser distintos.

!!! note "Comandos"
    Los comandos están en inglés. Algunos conservan un nombre francés, como en el juego.

## Objetivo

- La **Aldea** gana cuando solo quedan miembros de la Aldea.
- Los **Hombres Lobo** ganan cuando solo quedan Hombres Lobo.
- Cada **solitario** gana si es el último con vida, salvo que su rol diga otra cosa.
- Una **pareja** gana si los amantes son los últimos con vida, sean cuales sean sus bandos.

El objetivo puede cambiar durante la partida: infección, muerte de un modelo, rol robado, evento aleatorio…

Los roles se describen por bando: [aldeanos](villager-roles.md), [hombres lobo](werewolf-roles.md) y [solitarios](solitary-roles.md).

## Desarrollo de una partida

Un día y una noche duran 5 minutos cada uno. Un **episodio** dura 20 minutos, es decir, dos días y dos noches. El día 1 empieza con la partida, el día 3 a los 20 minutos y el día 5 a los 40 minutos.

| Tiempo de juego | Qué ocurre |
| --- | --- |
| 0 min | Los jugadores se reparten por el mapa, invulnerables durante 30 segundos |
| 20 min | Todos descubren su rol |
| 24 min | Se revelan las parejas |
| 25 min | Se activa el PvP |
| 30 min | Los Hombres Lobo reciben su lista y empieza la primera votación |
| 60 min | Segunda votación, y el borde empieza a reducirse |
| 64 min | Aparecen los santuarios |
| 70 min | Se desactiva la minería |
| 90 min | Tercera y última votación |

El borde pasa de un tamaño de 2000 a 300 bloques.

## Tamaño de los grupos

Está prohibido jugar en un grupo mayor que el tamaño anunciado, sumando todos los bandos. Disminuye con el número de jugadores vivos.

| Jugadores vivos | Tamaño máximo |
| --- | --- |
| 19 o más | 5 |
| De 12 a 18 | 4 |
| 11 o menos | 3 |

## Código de conducta

- Nunca demuestres tu rol ni tus efectos por medios ajenos al juego. Puedes hablar de ellos y mentir.
- No des la lista de Hombres Lobo a nadie que no lo sea, salvo a tu amante.
- Los Hombres Lobo no atacan todos juntos al mismo grupo.

## Combate y equipo

- **Fuerza I** añade un 30 % de daño y **Resistencia I** quita un 20 %. «Fuerza 0,5» o «Resistencia 0,5» valen la mitad.
- **Velocidad 0,5** te hace correr un 10 % más rápido.

| Encantamiento | Hierro | Diamante |
| --- | --- | --- |
| Protección | III | II |
| Filo | IV | III |

Los arcos están limitados a Poder III y Empuje (arco) I. Empuje y Agilidad acuática están desactivados. Algunos roles superan estos límites. `/ww enchantment` los muestra en el juego.

Los escenarios activos por defecto están en [Comandos y escenarios](commands.md#scenarios).

## Preparar una partida

UHC World recomienda de 19 a 30 jugadores, con cerca de la mitad de aldeanos, entre ellos dos o tres con información, un buen tercio de hombres lobo y el resto híbridos y solitarios. Es mejor activar solo unos pocos [eventos aleatorios](random-events.md) a la vez.
