# Regras do LG UHC

O Werewolf UHC mistura o UHC do Minecraft com o jogo do Lobisomem. Cada jogador recebe um papel secreto, a vida não se regenera sozinha, e é preciso descobrir quem está de qual lado para sobreviver.

!!! info "De onde vêm estas regras"
    Elas descrevem o que o [WereWolfPlugin](https://github.com/Ph1Lou/WereWolfPlugin) faz com suas configurações padrão. O anfitrião pode mudar quase tudo: `/ww configurations`, `/ww configroles` e `/ww timers` mostram os ajustes da partida atual. Muitas mecânicas seguem as da [documentação do UHC World](https://doc.uhcworld.fr/loup-garou/) (em francês), cujos ajustes podem ser diferentes.

!!! note "Comandos"
    Os comandos são em inglês. Alguns ainda têm um nome francês, como no jogo.

## Objetivo

- A **Aldeia** vence quando só restam membros da Aldeia.
- Os **Lobisomens** vencem quando só restam Lobisomens.
- Cada **solitário** vence sendo o último vivo, salvo se seu papel disser o contrário.
- Um **casal** vence se os amantes forem os últimos vivos, quaisquer que sejam seus lados.

O objetivo pode mudar durante a partida: infecção, morte de um modelo, papel roubado, evento aleatório…

Os papéis são descritos por lado: [aldeões](villager-roles.md), [lobisomens](werewolf-roles.md) e [solitários](solitary-roles.md).

## Andamento de uma partida

Um dia e uma noite duram 5 minutos cada. Um **episódio** dura 20 minutos, ou seja, dois dias e duas noites. O dia 1 começa com a partida, o dia 3 aos 20 minutos e o dia 5 aos 40 minutos.

| Tempo de jogo | O que acontece |
| --- | --- |
| 0 min | Os jogadores são espalhados pelo mapa, invulneráveis por 30 segundos |
| 20 min | Todos descobrem seu papel |
| 24 min | Os casais são revelados |
| 25 min | O PvP é ativado |
| 30 min | Os Lobisomens recebem sua lista, e a primeira votação começa |
| 60 min | Segunda votação, e a borda começa a encolher |
| 64 min | Os santuários aparecem |
| 70 min | A mineração é desativada |
| 90 min | Terceira e última votação |

A borda passa de um tamanho de 2000 para 300 blocos.

## Tamanho dos grupos

É proibido jogar em um grupo maior que o tamanho anunciado, somando todos os lados. Ele diminui com o número de jogadores vivos.

| Jogadores vivos | Tamanho máximo |
| --- | --- |
| 19 ou mais | 5 |
| 12 a 18 | 4 |
| 11 ou menos | 3 |

## Código de conduta

- Nunca prove seu papel nem seus efeitos por meios externos ao jogo. Você pode falar sobre eles e mentir.
- Não dê a lista de Lobisomens a quem não é um, exceto ao seu amante.
- Os Lobisomens não atacam todos juntos o mesmo grupo.

## Combate e equipamento

- **Força I** adiciona 30% de dano, **Resistência I** retira 20%. “Força 0,5” ou “Resistência 0,5” valem a metade.
- **Velocidade 0,5** faz você correr 10% mais rápido.

| Encantamento | Ferro | Diamante |
| --- | --- | --- |
| Proteção | III | II |
| Afiação | IV | III |

Os arcos são limitados a Força (arco) III e Impacto I. Repulsão e Passos profundos estão desativados. Alguns papéis ultrapassam esses limites. `/ww enchantment` os mostra no jogo.

Os cenários ativos por padrão estão em [Comandos e cenários](commands.md#scenarios).

## Preparar uma partida

O UHC World recomenda de 19 a 30 jogadores, com cerca de metade de aldeões, incluindo dois ou três com informação, um bom terço de lobisomens e o resto de híbridos e solitários. É melhor ativar só alguns [eventos aleatórios](random-events.md) por vez.
