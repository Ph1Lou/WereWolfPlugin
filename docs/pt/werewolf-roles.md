# Papéis de Lobisomem

Eles vencem quando só restam Lobisomens.

## O que todos os Lobisomens têm em comum

- **Força I à noite**, que varia com a [Honra](mechanics.md#honor) e [o tamanho da matilha](mechanics.md#new-pack).
- **Velocidade I e 2 ♥ de Absorção por 1 minuto** após cada jogador abatido.
- A **lista de Lobisomens**, 30 minutos após o início da partida.
- O [chat dos Lobisomens](mechanics.md#werewolf-chat) e um [uivo](mechanics.md#howl) por partida.

As descrições abaixo só dizem o que difere dessas regras.

## Lobisomem Alertador

*Aura neutra*

Uma vez por episódio, `/ww alerte [Player]` mira um jogador. Após 3 minutos no total a menos de 20 blocos, o papel do alvo é revelado a outro Lobisomem ao acaso. Os dois Lobisomens descobrem o nome um do outro. O poder não tem efeito em um Lobisomem.

## Lobisomem Alfa

*Aura sombria*

No início de cada noite, ele recebe 2 ♥ de Absorção por 5 minutos. Seu nome é visível para os outros Lobisomens no chat.

## Lobisomem Amnésico

*Aura sombria*

Ele só aparece na lista de Lobisomens em um momento aleatório entre 70 e 90 minutos de jogo. Sua própria lista começa vazia: cada Lobisomem que passa a menos de 10 blocos é adicionado. Ele não tem acesso ao chat dos Lobisomens.

## Lobisomem Vingador

*Aura luminosa*

Ele começa com 7 ♥ e ganha 1 ♥ permanente cada vez que um Lobisomem morre, depois meio ♥ a partir de 12 ♥. Sua aura fica Sombria acima de 10 ♥.

## Lobo Mau

*Aura sombria*

Ele também tem Força I de dia. Quando outro Lobisomem morre, ele a perde e recupera metade após um ciclo sem morte de Lobisomem. Sua aura é sempre Sombria.

## Lobisomem Sanguinário

*Aura sombria*

Os jogadores feridos deixam rastros vermelhos no chão por 2 minutos, cada vez menos com o tempo. O Lobisomem Sanguinário os vê a menos de 40 blocos, por 1 minuto.

`/ww track [Player]` faz o ferimento e os rastros de um jogador durarem três vezes mais, e os destaca. Ele pode rastrear outra pessoa 15 minutos após a morte do alvo.

## Lobisomem Forjador

*Aura neutra*

Uma vez por episódio, `/ww fausser [Player]` dá a outro jogador um papel de fachada até o fim do episódio:

- um Lobisomem parece um aldeão ou um solitário, com uma aura Luminosa;
- os outros parecem um Lobisomem ou um solitário, com uma aura Sombria.

Se esse jogador morrer nesse meio-tempo, a fachada é anunciada, mas o Lobisomem Forjador perde 2 ♥ permanentes.

## Lobisomem Desleal

*Aura sombria*

Duas vezes por partida, `/ww nuire` tira 1 de Honra de todos os jogadores a menos de 30 blocos, exceto dele mesmo. Os Lobisomens atingidos são avisados e descobrem seu nome.

## Lobo Falsificador

*Aura sombria*

Uma vez por episódio, ele escolhe seu papel de fachada entre dois papéis vivos fora dos Lobisomens. O que ele recusa não é mais oferecido. Sem escolha, um dos dois é sorteado. Os papéis de informação veem esse papel, e ele assume a aura correspondente.

## Lobisomem Medroso

*Aura neutra*

Seus efeitos dependem do número de Lobisomens a menos de 20 blocos, incluindo ele:

| Lobisomens | Efeito |
| --- | --- |
| 5 ou mais | Fraqueza I, sem Força |
| 3 ou 4 | Nenhum |
| 2 ou menos | Resistência I de dia, Força I à noite |
| Sozinho | O mesmo, mais Velocidade 0,5 |

Ele só pode votar em branco e não pode uivar. Sua morte não é anunciada, e ele não pode ser ressuscitado nem infectado.

## Lobisomem Maquiador

*Aura luminosa*

O primeiro jogador que ele mata pode ser anunciado com o papel de um Lobisomem vivo. Quando o Lobisomem Maquiador morre, ele é então anunciado com o papel de sua vítima.

## Lobisomem Uivador

*Aura sombria*

Ele pode uivar 3 vezes por partida. Cada vez que outro Lobisomem uiva, ele recebe Regeneração II por 7 segundos e o nome de quem uivou.

## Infecto Pai dos Lobos

*Aura sombria*

Ele corrompe aos poucos os jogadores a menos de 20 blocos: 100% em 500 segundos sozinho, e mais rápido quando outros Lobisomens estão perto desses jogadores.

Uma vez por partida, quando um jogador 100% corrompido é morto por um Lobisomem, ele pode infectá-lo em até 5 segundos: o jogador ressuscita, mantém seus poderes e se junta aos Lobisomens.

## Lobisomem Pérfido

*Aura neutra*

À noite, ele só tem Força I tirando a armadura, o que também o torna invisível. Ele deixa então partículas vermelhas vistas pela Garotinha e pelo Fogo-Fátuo, e vê as deles em troca.

## Lobisomem Místico

*Aura luminosa*

Cada vez que um Lobisomem morre, ele descobre o nome e o papel de um jogador fora do seu lado. Ele não pode escrever no chat dos Lobisomens.

## Lobinho Travesso

*Aura sombria*

À noite, ele tem Força 0,5 em vez de Força I, e Velocidade 0,5.

## Lobisomem Mesquinho

*Aura sombria*

O menu de uma urna também permite que ele a fraude, a qualquer momento, mesmo cheia, e três vezes no total: os aldeões que votam nela contra um jogador não ganham mais Honra.

## Lobisomem Silenciador

*Aura sombria*

Uma vez por episódio, `/ww muzzle [Player]` mira um jogador. Ficando 5 minutos a menos de 20 blocos dele antes do fim do episódio, ele o [silencia](mechanics.md#silence) por todo o episódio seguinte. Cada outro Lobisomem perto do alvo acelera isso.

Os outros Lobisomens conhecem o alvo. Se o alvo não for da Aldeia, ele descobre quem o silenciou.

## Lobo Tenebroso

*Aura luminosa*

Uma vez por partida, à noite, `/ww darkness` cega por 15 segundos todos os jogadores a menos de 100 blocos que não são Lobisomens. Levar um golpe corpo a corpo de um jogador encerra o efeito. Sua aura fica então Sombria.

## Lobisomem

*Aura sombria*

Ele não tem nenhum poder especial.
