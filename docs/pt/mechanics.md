# Mecânicas

As durações, distâncias e números são os das configurações padrão.

## Morte e ressurreição

Um jogador abatido não morre na hora: ele espera cerca de 10 segundos por uma possível ressurreição. Na ordem:

1. os poderes automáticos, como os do Guarda, do Ancião, do Idiota da Aldeia, do Servo, do Sedutor ou do Necromante, e a infecção do Infecto Pai dos Lobos;
2. as poções da Bruxa, se ninguém o trouxe de volta antes.

Um jogador ressuscitado é teletransportado para um lugar aleatório do mapa e sua aura passa a ser Neutra. Caso contrário, sua morte é anunciada e seu equipamento cai onde ele morreu.

O Eremita, o Lobisomem Medroso e um aldeão com -3 de Honra morrem sem anúncio e não podem ser ressuscitados. Nesse caso, o número de jogadores mostrado não diminui.

### Papel dos mortos { #role-of-the-dead }

O papel mostrado na morte pode estar embaralhado. A chance de lê-lo depende da **sua** Honra:

| Sua Honra | Chance |
| --- | --- |
| 3 | 80% |
| 2 | 70% |
| 1 | 60% |
| 0 | 50% |
| -1 | 40% |
| -2 | 30% |
| -3 | 20% |

Os solitários sempre têm 95% de chance. Após a morte de uma Sacerdotisa, a tabela se inverte: 3 de Honra dá só 20%.

## Honra { #honor }

A Honra vai de -3 a 3. Todos começam entre -1 e 1, ao acaso, sem saber seu nível.

### O que a muda

| Ação | Efeito |
| --- | --- |
| Votar contra um jogador | +1 |
| Ser designado pela votação | -2 |
| Não votar de jeito nenhum | -1 para a Aldeia, nada para os outros |
| Dar um voto em branco | nada |
| Dar um voto em branco em outra urna | -1 |
| Matar um Lobisomem | +1 |
| Matar um aldeão | -1 |
| Matar um solitário | +2 para a Aldeia, um passo em direção a 0 para os outros |
| Começar um episódio em um grupo grande demais, a menos de 30 blocos | -1 para a Aldeia, um passo em direção a 0 para os outros |
| Visitar os 4 santuários | +1 para a Aldeia, um passo mais longe de 0 para os outros |

Alguns papéis e eventos também a mudam.

### Efeitos para a Aldeia

| Honra | Efeitos |
| --- | --- |
| 3 | Voto contado em dobro, 1 ♥ permanente na primeira vez |
| 2 | Uma chance em duas de o voto contar em dobro |
| 1 | Uma chance em cinco de o voto contar em dobro |
| -1 | Uma chance em quatro de o nome ser embaralhado na morte |
| -2 | Uma chance em duas de o nome ser embaralhado, e 1 voto contra em cada votação |
| -3 | Morte sem anúncio nem ressurreição, 1 voto contra em cada votação, sem direito a voto, 1 ♥ permanente perdido na primeira vez |

### Efeitos para os Lobisomens

| Honra | Efeitos |
| --- | --- |
| 3 | Força reduzida em um quarto. A cada noite, lista dos jogadores a menos de 80 blocos |
| 2 | Força reduzida em um sexto |
| 1 | Força reduzida em um doze avos |
| 0, -1 | Nenhum |
| -2 | 1 ♥ curado no início de cada noite |
| -3 | 1 ♥ curado no início de cada noite, sem dano de queda, sem direito a voto |

### Efeitos para os solitários

| Honra | Efeitos |
| --- | --- |
| 3 | Parece um aldeão para os papéis de informação. A cada dia, lista dos jogadores a menos de 80 blocos. Mesmas vantagens do nível 2 |
| 2 | Descobre qual papel obteve informação sobre ele. Número de aldeões a cada episódio |
| 1 | Sabe quando um papel obtém informação sobre ele, sem saber qual |
| 0 | Nenhum |
| -1 | A cada abate, Velocidade I por 30 segundos e 1 ♥ de Absorção |
| -2 | A cada abate, Velocidade I e 2 ♥ de Absorção por 30 segundos. 1 ♥ curado por dia. Número de Lobisomens a cada episódio |
| -3 | Como o nível -2, mas por 1 minuto. Sem dano de queda, sem direito a voto |

O Lobisomem Branco segue a tabela dos Lobisomens. O [Ronin](solitary-roles.md#ronin) tem a sua própria.

## Votações

### Votação em urna

Três votações acontecem durante a partida, aos 30, 60 e 90 minutos. Cada uma dura 3 minutos e acontece nos [postos de votação](#buildings): um clique direito na urna abre o menu.

- Você pode votar **contra um jogador**, uma única vez, desde que já tenha passado a menos de 20 blocos dele.
- Você também pode dar um voto **em branco** e depois outros votos em branco em outras urnas para enchê-las, ao custo de Honra.
- Uma urna aceita 5 votos na primeira votação, 4 na segunda e 3 na terceira.

O jogador com mais votos é designado se tiver pelo menos 3. Em caso de empate, é o Bode Expiatório se estiver vivo; senão, é ao acaso. Não se pode mais votar contra um jogador já designado.

| Votação | Penalidades |
| --- | --- |
| Primeira | -2 de Honra, e Exposto |
| Segunda | -2 de Honra, 2 ♥ permanentes perdidos, e Exposto |
| Terceira | -2 de Honra, 2 ♥ permanentes perdidos, silêncio, e papel revelado a todos |

**Exposto** mostra no chat o nome do jogador ao lado de 4 papéis presentes na partida, incluindo o dele.

### Votação aberta

É o sistema antigo, que o anfitrião pode ativar no lugar das urnas. A partir dos 40 minutos de jogo, a cada dia, `/ww vote [Player]` permite votar por 3 minutos contra um jogador de quem você já passou a menos de 20 blocos. O resultado chega um minuto depois.

O jogador com mais votos, com no mínimo 3, recebe Veneno por 15 segundos, e todos ficam sabendo a que distância ele está, com precisão de 100 blocos. Essas votações param com menos de 8 jogadores.

## Construções { #buildings }

Elas são colocadas ao acaso a menos de 400 blocos do centro.

- **Postos de votação** (6): contêm uma urna.
- **Salas do conselho** (3): dois jogadores, cada um sobre uma placa de pressão, veem a Honra um do outro. Três vezes por jogador, com 10 minutos de espera.
- **Santuários** (4): aparecem um minuto após o fim da segunda votação. Os que você ainda não visitou soltam partículas. Ficar 10 segundos dá uma maçã dourada. Visitar os quatro muda sua Honra e devolve seus poderes se você tiver sido silenciado.
- **Casas decorativas** (10): não têm utilidade.

## Aura

Cada jogador tem uma aura Luminosa, Neutra ou Sombria, que no começo depende do seu papel. Depois ela muda:

- matar um jogador que não ressuscita a torna Sombria;
- ressuscitar a torna Neutra;
- ser protegido pelo Guarda ou pelo Protetor a torna Luminosa, enquanto durar a proteção.

Os casos próprios de um papel estão em sua descrição. A aura do Anjo e da Sacerdotisa é sempre Luminosa, e a do Lobo Mau, sempre Sombria.

## Casais { #lovers }

Os amantes são escolhidos pelo Cupido ou ao acaso, e se descobrem 4 minutos após o anúncio dos papéis.

- Se um morre, o outro também morre.
- Uma seta mostra a cada um onde está o outro.
- `/ww donate [%]` envia parte da sua vida ao outro. Ele precisa ter espaço suficiente para recebê-la.
- Eles vencem se forem os últimos vivos. O Cupido pode vencer com eles.

Se o [Rival](solitary-roles.md#rival) matar um dos amantes, o outro sobrevive e ainda vence com seu Cupido.

Existem outros dois tipos de casal:

- **Amantes Amnésicos**: os amantes só se descobrem a menos de 40 blocos. Antes disso, a morte de um não causa a do outro.
- **Amantes Amaldiçoados**: enquanto ambos estiverem vivos, cada um tem 1 ♥ extra e não sofre dano de queda. Eles não podem vencer juntos, mesmo do mesmo lado. Quando um morre, o outro perde o bônus.

## Nova matilha { #new-pack }

A Força de um Lobisomem diminui quando há outros Lobisomens a menos de 20 blocos:

| Lobisomens juntos | Força restante |
| --- | --- |
| 1 | 100% |
| 2 | 80% |
| 3 | 60% |
| 4 ou mais | 25% |

Um Lobisomem sem aliados a menos de 80 blocos tem toda a sua Força, qualquer que seja sua Honra.

## Chat dos Lobisomens { #werewolf-chat }

No início de cada noite, depois que a lista é revelada, os Lobisomens têm 30 segundos para escrever uma mensagem anônima com `/ww chatww [message]`. A Garotinha pode lê-la.

## Uivo { #howl }

Uma vez por partida, um Lobisomem pode uivar com `/ww howl`. Os outros Lobisomens ouvem o uivo e veem sua direção por 1 minuto. Quem uiva descobre quantos Lobisomens estão a menos de 50 blocos dele.

## Lobo Solitário

Com esta opção, desativada por padrão, um Lobisomem ao acaso deve trair os seus e vencer sozinho quando só restar parte dos jogadores (entre 65 e 90% do número inicial, ao acaso). Ele passa a 14 ♥.

## Eleições

Esta opção, desativada por padrão, elege um Prefeito. Aos 50 minutos de jogo, os jogadores têm 2 minutos para se candidatar com `/ww election [message]` e depois 1 minuto e 30 para votar com `/ww election`. O voto do Prefeito conta em dobro, e ele recebe um destes poderes:

- **Doutor**: ressuscita uma vez.
- **Fazendeiro**: não precisa mais comer e às vezes fabrica uma maçã dourada a mais.
- **Agente Funerário**: ganha uma maçã dourada a cada morte do seu lado.
- **Ferreiro**: sofre 10% menos dano.

## Silêncio { #silence }

Um jogador silenciado não pode mais usar seu papel: seus poderes e efeitos são cortados. Ele mantém seu lado, seu objetivo e a vida que já ganhou.

O silêncio da terceira votação dura até o fim, a menos que ele visite os 4 santuários. O do Lobisomem Silenciador ou do Ronin é temporário: termina mesmo que seu autor morra antes.

## Ações narráveis { #tellable }

São as ações vistas pela Contadora de Histórias e pelo Espião: matar um jogador, ressuscitar ou usar certos poderes, como espionar, infectar, amaldiçoar ou proteger. `/ww tellable` as lista para os papéis da partida.
