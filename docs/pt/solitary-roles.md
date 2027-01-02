# Papéis solitários

Salvo indicação contrária, um papel solitário vence sozinho. Os papéis híbridos desta página se juntam a um lado durante a partida.

As durações e distâncias são as das configurações padrão. “Uma vez por episódio” corresponde ao ajuste “um dia a cada dois”, ativo por padrão.

## Anjo

*Aura luminosa*

Ele tem 12 ♥. Em até 4 minutos após o anúncio dos papéis, ele se torna Anjo da Guarda (`/ww guardian`) ou Anjo Caído (`/ww fallen`). Sem escolha, é decidido ao acaso. Sua aura é sempre Luminosa.

## Assassino

*Aura sombria*

Ele tem Força I de dia. Duas vezes por partida, pode apagar a morte de um jogador que acabou de matar: ela não é anunciada e só ele conhece o papel.

Itens: livros de Afiação III, Proteção III e Força (arco) III. Ele pode passar um nível acima dos limites de Afiação, Força (arco) e Proteção em diamante.

## Bárbaro

*Aura neutra*

Seu primeiro golpe em cada jogador causa o dobro de dano. Uma vez por partida, ele pode esconder o papel de alguém morto a menos de 25 blocos.

Item: um livro de Afiação III.

## Encantadora

*Aura luminosa*

`/ww charm [Player]` faz um jogador acreditar que forma um casal com ela, mas a Encantadora deve vencer sem ele. Sem escolha, o alvo é sorteado na revelação dos casais.

- Se o encantado morrer antes de 2 horas de jogo, ela perde 3 ♥ permanentes.
- Se o verdadeiro casal morrer, ela ganha Velocidade I e 10 ♥ de Absorção.
- Quando ela morre, o encantado descobre a verdade.

## Anjo Caído

*Aura luminosa*

Ele tem 12 ♥ e descobre o nome do seu alvo, sorteado. Se o matar ou participar de sua morte, passa a 15 ♥. Ele vence sozinho.

## Anjo da Guarda

*Aura luminosa*

Ele tem 15 ♥ e deve vencer com um protegido sorteado, cuja direção ele vê. Uma vez por partida, quando o protegido tem menos de 4 ♥, `/ww regen` lhe dá Regeneração I por 1 minuto.

Se o protegido morrer, o Anjo da Guarda cai para 12 ♥ com Fraqueza I permanente e deve vencer sozinho. Um ajuste faz com que ele vença com a Aldeia.

## Imitador

*Aura neutra*

Ele tem Força I até o meio do episódio 6, ou até sua primeira imitação.

Após cada abate, ele tem 10 segundos para escolher imitar sua vítima, com uma mensagem clicável. Ele assume então o papel e a aura dela, mas ainda deve vencer sozinho. Ele imita só um papel por vez.

## Mastermind

*Aura neutra*

`/ww guess [Player]` tenta adivinhar o papel de um jogador, uma vez por jogador: 1 ♥ permanente ganho se estiver certo, perdido caso contrário. Por 1 ♥ permanente, `/ww mindsilence [Player]` desativa o papel de um jogador que ele adivinhou.

## Necromante

*Aura sombria*

Por 5 minutos, ele marca os jogadores que passaram a menos de 20 blocos. Uma vez por partida, quando um jogador marcado morre, ele ressuscita amaldiçoado: o Necromante lhe rouba aos poucos corações permanentes (7 no máximo), mais rápido de perto.

Se outro jogador matar o amaldiçoado, é o assassino que passa a ser amaldiçoado.

## Flautista

*Aura luminosa*

Depois de fabricar sua flauta (um graveto cercado de 8 barras de ouro), ele encanta os jogadores a menos de 20 blocos, 1% a cada 6 segundos. O primeiro golpe em um jogador adiciona 10%.

Ele pode fabricar outras flautas e passar uma a um jogador com um clique direito, uma vez por episódio. Esse jogador encanta então os que estão ao redor, três vezes mais devagar, e não pode se livrar dela. Ele é avisado no episódio seguinte.

| Encantados vivos | Bônus |
| --- | --- |
| 3 | 2 ♥ permanentes |
| 6 | Força 0,5 |
| 9 | Força I e Velocidade 0,5 |
| 12 | 1 ♥ permanente e Velocidade I |
| Todos (pelo menos 6) | Resistência I |

## Piromaníaco

*Aura luminosa*

- `/ww recouvrir [Player1] [Player2]` cobre de gasolina dois jogadores que ele já encontrou, e os avisa. A cada 10 minutos.
- `/ww enflammer`, uma vez por episódio, incendeia todos os jogadores cobertos: eles perdem 2 ♥ por 10 minutos. Também sofrem 15% mais dano do Piromaníaco, mais 5% a cada nova vez, até 30%.
- `/ww trap`, uma vez por episódio, arma uma armadilha na construção em que ele está por 20 minutos. Ela pega fogo assim que um jogador entra e não pode mais ser usada. Os jogadores a menos de 15 blocos ficam cobertos de gasolina. Após o incêndio, a urna de um posto de votação tem metade das vagas.

## Renegado

*Aura neutra*

Cada jogador recebe em segredo uma cor, azul ou vermelha. Uma representa a Aldeia, a outra os Lobisomens, sem relação com os lados reais dos jogadores. O Renegado descobre a cor de um jogador ficando a menos de 20 blocos dele por 10 segundos. Uma vez por episódio, `/ww swap [Player]` troca então as duas cores.

Seu medidor começa com 50% de cada cor e pende para a do jogador mais próximo. Em 100%, ou no dia 11 conforme a cor majoritária, ele se junta ao lado correspondente. Descobre então quantos jogadores descobertos dessa cor pertencem na verdade ao lado oposto.

Ele tem então Resistência 0,5: à noite se entrou para a Aldeia, de dia se entrou para os Lobisomens.

## Rival { #rival }

*Aura sombria*

Ele deve matar um dos dois amantes. Uma bússola lhe mostra o Cupido e, depois que o casal é adivinhado, os amantes.

- `/ww analyser [Player1] [Player2] [Player3]`: quantos dos três fazem parte do casal (a cada 15 minutos).
- `/ww deviner [Player1] [Player2]`: adivinhar o casal (a cada 30 minutos). Depois de encontrá-lo, ele sofre 30% menos dano do casal.
- `/ww isoler`: por 3 minutos, impede o amante mais próximo (15 blocos) de dar ou receber vida. Duas vezes, depois que o casal é adivinhado.

Se ele matar um amante, o outro sobrevive e ainda vence com seu Cupido. O Rival escolhe então um bônus permanente com `/ww bonus <1-4>`: 25 maçãs douradas, Velocidade II, Força I ou Regeneração I.

Se o casal morrer sem ele, ele perde 5 ♥ permanentes e depois recupera 1 a cada 5 minutos até ter todos.

## Rômulo ou Remo

*Aura neutra · Híbrido*

Estes dois irmãos podem primeiro vencer a três, com sua mãe adotiva: um Lobisomem de quem só conhecem o papel. Eles têm Resistência I quando estão a mais de 50 blocos um do outro. Se um passa perto da mãe, ela fica sabendo 2 minutos depois.

Se a mãe morrer, eles descobrem quem são: Rômulo continua solitário, Remo se junta aos Lobisomens. Quem matar o irmão ganha Força I. Os Lobisomens só veem Remo na lista depois que seu irmão é morto.

## Ronin { #ronin }

*Aura sombria*

Ele tem sua própria Honra, de -4 a 4, e começa em -4. Seus ganhos são maiores, e ele mantém as vantagens do nível mais alto que já atingiu:

| Nível | Vida | Outros efeitos |
| --- | --- | --- |
| 4 | 13 ♥ | Resistência I e Velocidade I |
| 3 | 12 ♥ | Resistência I |
| 2 | 11 ♥ | Resistência 0,5 |
| 1 | 10 ♥ | Resistência 0,5 |
| 0 | 10 ♥ | – |
| -1, -2 | 9 ♥ | – |
| -3 | 8 ♥ | – |
| -4 | 8 ♥ | 10% mais dano sofrido |

Ele ganha 2 ao matar um Lobisomem ou um solitário, ao votar contra um jogador e ao visitar os 4 santuários. Perde 1 ao matar um aldeão, ao votar em branco em mais uma urna ou ao ficar em um grupo grande demais, e 2 quando a votação o designa. Não votar não lhe custa nada.

Acima dos jogadores, ele vê partículas brancas (Honra positiva) ou vermelhas (negativa). Uma vez por episódio, `/ww duel [Player]` desafia um jogador, por mais tempo se seu próprio nível for alto:

- **Hemorragia** (Honra positiva): o alvo fica lento, sofre mais dano, e cada golpe do Ronin tira mais meio coração 5 segundos depois;
- **Silêncio** (Honra negativa): os poderes do alvo são desativados, por 4 a 20 minutos.

Depois de atingir o nível 0, ele não pode mais ser silenciado.

## Golpista

*Aura neutra · Híbrido*

Ele engana aos poucos os jogadores a menos de 20 blocos, 1% a cada 9 segundos. Ele toma definitivamente o papel do primeiro jogador a 100%, que se torna um simples Lobisomem se estava com os Lobisomens, e um simples Aldeão caso contrário.

## Assassino em Série

*Aura sombria*

Ele tem Força I até seu primeiro abate. Cada jogador morto lhe dá 1 ♥ permanente e uma maçã dourada.

Itens: livros de Afiação III, Proteção III e Força (arco) III. Ele pode passar um nível acima de todos os limites de Afiação, Proteção e Força (arco).

## Súcubo

*Aura sombria*

`/ww charm [Player]` enfeitiça um jogador: ela deve ficar a menos de 20 blocos por 3 minutos no total. Esse jogador vence então com ela. Se o Súcubo morrer, o enfeitiçado morre em seu lugar. Se o enfeitiçado morrer, ela pode enfeitiçar outra pessoa.

## Ladrão

*Aura neutra · Híbrido*

Ele tem Resistência I até seu primeiro abate. Ele assume então o papel e a aura de sua vítima, e vence com esse lado.

## Valentão

*Aura neutra*

`/ww mask [Player]` esconde o nome acima da cabeça de um jogador por 10 minutos, uma vez por jogador.

- Após seu primeiro abate, ele tem Resistência conforme o número de jogadores que sua vítima havia matado: 0,5 para 1 ou menos, 0,75 para 2, I para 3, 1,25 para 4 ou mais.
- Ele ganha 1 ♥ permanente por vítima que havia matado alguém.
- A menos de 25 blocos de uma morte, ele pega metade das maçãs douradas da vítima.
- A cada abate, ele tem 10% de chance de ser revelado na mensagem de morte, mais 10% cada vez que pega maçãs douradas.

## Lobisomem Branco

*Aura sombria*

Os Lobisomens o veem como um dos seus, e ele tem os mesmos efeitos e o mesmo chat, mas deve vencer sozinho. Ele tem 15 ♥.

## Fogo-Fátuo

*Aura luminosa*

De dia ou de noite, ao tirar a armadura, ele fica invisível. Volta a ser visível quando recoloca uma peça, ou após 10 minutos: 5 se for o último a impedir o fim da partida. Enquanto está invisível, ele vê as partículas dos outros jogadores invisíveis, e pegadas o levam ao jogador mais próximo na direção em que olha.

Uma vez por noite, um clique direito em um jogador enquanto está invisível dá o papel dele.

- **Pena**: um clique direito o teletransporta 50 blocos na direção em que olha. 10 minutos de recarga.
- **Loucura incendiária** (`/ww madness`): por 1 minuto, ele tem Velocidade I e seus golpes e flechas incendeiam os jogadores por 8 segundos. 10 minutos de recarga.
