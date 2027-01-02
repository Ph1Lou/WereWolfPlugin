# Papéis de aldeão

Eles vencem quando só restam membros da Aldeia. Os papéis híbridos desta página podem mudar de lado ou de objetivo durante a partida.

As durações e distâncias são as das configurações padrão. “Uma vez por episódio” corresponde ao ajuste “um dia a cada dois”, ativo por padrão.

## Analista

*Aura luminosa · Informação menor*

A partir dos 50 minutos de jogo, `/ww observe [Player]` diz se um jogador tem pelo menos um destes efeitos: Força, Resistência, Fraqueza, Velocidade, Invisibilidade ou Absorção. Cinco vezes por partida, com 5 minutos entre duas observações.

Uma vez por partida, `/ww analyse [Player]` dá a lista exata dos efeitos que um jogador tinha quando você o observou. Esse jogador é avisado e, se não for da Aldeia, descobre o nome do Analista. A aura do Analista fica então Sombria.

## Astrônomo

*Aura sombria · Informação menor*

Uma vez por noite, `/ww telescope` traça uma linha de partículas até um jogador ao acaso que não é da Aldeia e está a mais de 20 blocos. Ela dura 2 minutos e não acompanha os deslocamentos.

Sua aura é Luminosa à noite e Sombria de dia.

## Adestrador de Ursos

*Aura luminosa · Informação maior*

Uma vez por episódio, no início do dia, seu urso rosna no chat uma vez para cada Lobisomem a menos de 50 blocos.

Sua aura segue o número de rosnados: Luminosa com 0, Neutra com 1, Sombria a partir de 2.

## Benfeitor

*Aura luminosa*

Três vezes por partida, com 5 minutos de intervalo, `/ww conferer [Player]` dá a outro jogador 1 ♥ permanente, que chega 3 minutos depois. Feitos os três presentes, o Benfeitor cura 1 ♥ por minuto.

Itens: 2 livros de Proteção II.

## Cigana

*Aura luminosa · Informação maior*

Ela começa com 1 de Honra e sempre conhece seu nível. A cada 10 minutos, `/ww boheme [Player] [1-2-3]` troca Honra por informação sobre um jogador:

- **1**: seu nível de Honra;
- **2**: o número de comandos que o tiveram como alvo e a natureza do último;
- **3**: seu lado (Aldeia, Lobisomens ou outro).

## Curandeiro

*Aura luminosa*

`/ww guerir [Player]` protege até 3 jogadores por partida, sem avisá-los. Quando um jogador protegido fica abaixo de 4 ♥, ele cura 3 ♥, uma única vez. O Curandeiro sabe que houve uma cura, mas não de quem.

As maçãs douradas lhe curam 3 ♥ em vez de 2.

## Cidadão

*Aura luminosa · Informação menor*

- **Votação em urna**: perto de um posto de votação (15 blocos), `/ww annuler` anula os votos desse posto, uma vez por votação. No fim, se votou, ele recebe o número de votos não brancos e a lista dos jogadores votados.
- **Votação aberta**: três vezes por partida, ele vê os votos de todos 30 segundos antes do resultado. Uma vez por partida, `/ww detourner [Player]` muda quem é designado.

Se a composição estiver oculta, ele recebe 3 papéis a cada episódio, dos quais só um está na partida. Ele também vê quem escreveu cada mensagem do evento Rumores.

## Comediante

*Aura neutra*

Ele tem três máscaras: Força, Resistência e Velocidade. Toda manhã, pode usar uma até a manhã seguinte com `/ww mask`. Cada máscara só serve uma vez.

## Crupiê

*Aura neutra · Informação maior*

Uma vez por episódio, `/ww distribute [Player]` envia ao jogador escolhido o nome de um jogador ao acaso e 3 papéis, incluindo o dele. Um mesmo jogador só pode ser escolhido uma vez.

## Cupido

*Aura luminosa · Híbrido*

Em até 4 minutos após o anúncio dos papéis, ele forma o [casal](mechanics.md#lovers) com `/ww lovers [Player1] [Player2]`. Sem escolha, o casal é aleatório. Ele vence com seu casal ou, se este não existir mais, com a Aldeia.

Itens: um livro de Impacto I, 64 flechas e 3 linhas.

## Detetive

*Aura luminosa · Informação maior*

A partir do dia 5, uma vez por episódio, `/ww inspect [Player1] [Player2]` compara dois jogadores que ele já encontrou. Ele recebe uma cor, azul ou amarela: uma significa “mesmo lado”, a outra “lados diferentes”. O significado é fixo na partida, mas ele não o conhece.

A partir do dia 9, ele pode tentar adivinhá-lo após uma investigação com `/ww guess`. Se errar, perde seu poder.

## Criada Devotada

*Aura neutra*

Uma vez por partida, quando um membro da Aldeia é morto, ela pode tomar seu papel. A vítima é então anunciada como a Criada Devotada. Ela não pode fazer isso se for a assassina.

## Druida

*Aura sombria · Informação menor*

A partir do dia 5, uma vez por episódio, ao comer uma maçã dourada agachado, ele descobre quantos jogadores a menos de 50 blocos têm uma aura Sombria.

## Ancião

*Aura neutra*

Ele tem Resistência 0,5. Na primeira vez que um Lobisomem o mata, ele ressuscita, mas perde esse efeito. Se um membro da Aldeia o matar, ele morre e seu assassino perde os poderes.

## Raposa

*Aura luminosa · Informação menor*

Ela tem Velocidade 0,5 à noite. Três vezes por partida, e só uma vez por noite, `/ww smell [Player]` fareja um jogador: ela deve ficar a menos de 15 blocos por 90 segundos. Após o terceiro, descobre quantos Lobisomens há entre os farejados.

Sua aura fica Sombria se ela farejou um Lobisomem.

## Vendedora de Frutas

*Aura luminosa · Informação menor*

`/ww count` conta as maçãs douradas dos jogadores a menos de 50 blocos. Ela recebe esse número e o novo 10 minutos depois. O poder volta após 20 minutos. Se um jogador contado morrer nesse meio-tempo, ela é avisada.

Uma maçã dourada em quatro lhe cura 3 ♥ em vez de 2, e a comida a alimenta um pouco mais.

## Sedutor

*Aura luminosa · Híbrido*

Na primeira vez que é morto por um jogador, ele ressuscita formando um casal com seu assassino.

## Coveiro

*Aura sombria · Informação menor*

Ficando 10 segundos onde alguém morreu, ele descobre quais jogadores a vítima encontrou por último (6 no máximo). O corpo se degrada a cada 7 minutos:

| Estado | O que ele descobre |
| --- | --- |
| 0 | 2/3 dos jogadores e o verdadeiro papel da vítima |
| 1 | 2/3 dos jogadores |
| 2 | 1/3 dos jogadores |
| 3 | Nada |

Uma vez por episódio, `/ww dig` rastreia a próxima morte: partículas mostram sua direção, cada vez com mais precisão, e ele obtém mais um terço dos jogadores no local.

## Guarda

*Aura neutra*

A cada dia, `/ww garder [Player]` protege outro jogador por 10 minutos. Cada jogador só pode ser protegido uma vez. A proteção dá uma aura Luminosa.

Se o protegido for morto por um Lobisomem, ele ressuscita. O Guarda perde então seu poder, ganha Resistência 0,5 por 20 minutos e sua aura fica Sombria.

## Eremita

*Aura neutra*

Seus efeitos dependem do número de jogadores a menos de 20 blocos, incluindo ele:

| Jogadores | Efeito |
| --- | --- |
| 5 ou mais | Fraqueza I |
| 4 ou menos | Força I de dia, Resistência I à noite |
| Sozinho | O mesmo, mais Velocidade 0,5 |

Ele só pode votar em branco. Sua morte não é anunciada, e ele não pode ser ressuscitado nem infectado.

## Caçador

*Aura neutra*

Contra os Lobisomens, ele causa o equivalente a Força 0,5, mais 0,1 por Lobisomem morto, até Força I. Um Lobisomem que o mata não recebe os bônus habituais.

Ao morrer, ele tem 30 segundos para atirar com `/ww shot [Player]` em um jogador que não seja seu assassino: o alvo perde 6 ♥, sem ficar abaixo de 1 ♥ e sem morrer por isso.

Itens: 64 flechas e um livro de Força (arco) IV. Ele pode levar seu arco a Força (arco) IV.

## Ilusionista

*Aura neutra*

Uma vez por partida, ele ativa seu poder com `/ww activate`. Na próxima morte, um jogador ao acaso que não é Lobisomem aparece na lista de Lobisomens. Um minuto depois, esse jogador é avisado, e o Ilusionista recebe 3 nomes, incluindo o dele.

## Estalajadeiro

*Aura luminosa · Informação menor*

Ele tem 3 quartos. De dia, um clique direito em um jogador o hospeda para a noite. No dia seguinte, um novo clique direito nesse hóspede dá o número de jogadores que ele encontrou a menos de 10 blocos durante a noite e o nome de um deles.

- Se um hóspede matar alguém, o Estalajadeiro é avisado e todos os hóspedes são mandados embora.
- Se um hóspede morrer, o Estalajadeiro descobre o papel do assassino e perde o quarto.

Nos dois casos, sua aura fica Sombria.

## Inquisidor

*Aura neutra · Informação menor*

No início do dia, ele pode punir um jogador com `/ww punishment [Player]`. Um Lobisomem perde seus poderes e efeitos. Se o alvo não for um Lobisomem, é o Inquisidor quem perde seu poder.

## Intérprete

*Aura neutra*

Ele tem uma lista de 4 papéis da Aldeia que não estão na partida: um com informação maior, um com informação menor e outros dois. Antes de cada episódio, pode escolher um e jogá-lo durante todo o episódio.

Ele deve esperar 2 episódios antes de retomar o mesmo papel. Ele o recupera no estado em que o deixou.

## Advogado

*Aura luminosa*

`/ww defendre [Player]` impede que a Honra de um jogador diminua por 10 minutos. Ela ainda pode subir. Há 10 minutos de espera entre duas defesas, e nunca o mesmo jogador duas vezes seguidas.

No fim, o Advogado descobre quanta Honra seu cliente teria perdido ou, se nada mudou, seu nível exato. O cliente é avisado de que sua defesa terminou.

## Bibliotecária

*Aura luminosa · Informação menor*

Três vezes por partida, `/ww book [Player]` pede a um jogador que escreva em seu livro. Quando a Bibliotecária morre, o livro inteiro é publicado no chat.

Itens: 4 estantes.

## Garotinha

*Aura neutra*

À noite, ela fica invisível ao tirar a armadura. Deixa então partículas azuis vistas pelo Lobisomem Pérfido e pelo Fogo-Fátuo, e vê as deles em troca. Ela lê o chat dos Lobisomens e ouve seus uivos.

Itens: 3 TNT.

## Mira

*Aura neutra · Informação menor*

Ao comer uma maçã dourada, ela descobre qual jogador tem menos vida em relação ao seu máximo. É avisada quando um jogador a menos de 60 blocos fica abaixo de 3 ♥, e recebe 1 ♥ de Absorção quando isso acontece com ela.

## Ocultista

*Aura sombria · Informação menor*

Ele só vê o papel de um morto se este, ou seu assassino, tiver uma aura Sombria. Sua própria Honra não muda nada.

Após cada abate, o assassino é marcado com partículas pretas, que passam para os jogadores que ele encontra e depois para os que estes encontram. O Ocultista as vê de 1 a 5 minutos após a morte.

## Velho Sábio

*Aura luminosa · Informação menor*

A partir do dia 6, ele conta as auras ao seu redor: cada segundo a menos de 15 blocos de um jogador soma 1 ao contador da aura desse jogador. Ele recebe os três contadores a cada episódio, e depois eles voltam a zero.

## Oráculo

*Aura neutra · Informação menor*

A partir do dia 6, ele pode descobrir a aura de um jogador por dia com `/ww oracle [Player]`.

## Caçador Ilegal

*Aura neutra*

Ele sente os corpos dos Lobisomens por 15 minutos: a menos de 50 blocos, vê a direção e a distância de 10 em 10. Ficar 10 segundos a menos de 10 blocos lhe dá a pele.

A primeira pele dá Resistência 0,5, e cada uma das seguintes mais 0,1. A partir da primeira, sua aura fica Sombria e ele parece um Lobisomem para os papéis de informação.

## Sacerdotisa

*Aura luminosa · Informação maior*

De dia, `/ww consulter [Player]` espiona um jogador a menos de 10 blocos por 2 ♥ permanentes. Ela descobre o papel se for um Lobisomem, e nada caso contrário. Recupera 1 ♥ quando um jogador que espionou morre.

Ela sempre vê o verdadeiro papel dos mortos. Quando ela morre, as chances de ver o papel dos mortos [se invertem](mechanics.md#role-of-the-dead) para todos. Sua aura é sempre Luminosa.

Itens: 4 obsidianas.

## Profetisa

*Aura neutra · Informação menor*

No início de cada episódio, ela recebe a lista dos jogadores cuja aura não é mais a mesma do início do episódio anterior.

## Protetor

*Aura luminosa*

Uma vez por episódio, `/ww protect [Player]` dá a um jogador Resistência I, 50% menos dano de queda e uma aura Luminosa até o fim do episódio. O jogador não é avisado.

## Coelho

*Aura luminosa*

Os membros da Aldeia a menos de 15 blocos sofrem 10% menos dano, salvo se já tiverem Resistência. O Coelho corre 10% mais rápido, ou 20% abaixo de 3 ♥, mas tem Fraqueza I à noite.

## Corvo

*Aura sombria*

Ele vota à distância com `/ww vote [Player]`, mesmo contra alguém que nunca encontrou. Seu voto conta por três, mas ocupa só uma vaga na urna.

O alvo tem Fraqueza I por 10 minutos. Se for designado pela votação, seu próximo voto não será contado.

## Bode Expiatório

*Aura sombria · Informação menor*

Em uma votação em urna, é ele o designado em caso de empate. Ele não sofre nenhuma penalidade da votação e descobre quem votou contra ele.

Em uma votação aberta, ele escolhe quem é designado entre os empatados, e é designado ele mesmo se não escolher. Sem empate, descobre o papel de um jogador vivo que não seja o designado.

## Vidente

*Aura luminosa · Informação maior*

Uma vez por episódio, `/ww see [Player]` dá dois papéis: o do jogador e outro da composição. Pelo menos um dos dois é da Aldeia. Com o ajuste “Vidente Tagarela”, os dois papéis também são anunciados a todos.

Itens: 4 estantes e 4 obsidianas.

## Servo

*Aura luminosa*

A partir do dia 5, um mestre lhe é dado ao acaso a cada episódio, sem que o mestre saiba. A menos de 25 blocos dele, tem Força 0,5.

Se seu mestre o matar, ele ressuscita, uma única vez. Ele mantém então esse mestre e tem Fraqueza I perto dele.

## Xamã

*Aura neutra · Informação menor*

Quando um jogador é morto, ele pode abrir mão de 1 ♥ permanente em até 30 segundos para receber 4 nomes, incluindo o do assassino. Sua aura fica então Sombria.

Ele sempre vê o verdadeiro papel dos mortos, salvo se a morte estiver escondida: nesse caso, ele só sabe que alguém morreu e não pode procurar o assassino.

## Irmão Siamês

*Aura neutra*

São dois, cada um com 2 ♥ permanentes extras, e se descobrem com a lista de Lobisomens. Acima de 5 ♥, suas vidas estão ligadas: o dano em um diminui a vida do outro.

## Irmã

*Aura luminosa*

A menos de 20 blocos de outra Irmã, ela tem Resistência I. As Irmãs se descobrem após 50 minutos de jogo. Quando uma morre, cada sobrevivente escolhe descobrir o nome do assassino ou o papel dele.

## Espião

*Aura neutra · Informação menor*

A partir do dia 5, `/ww spy [Player1] [Player2]` espiona um ou dois jogadores por 10 minutos. Ele descobre então se pelo menos um deles fez uma [ação narrável](mechanics.md#tellable). Não pode espionar o mesmo jogador duas vezes seguidas.

## Contadora de Histórias

*Aura luminosa · Informação maior*

A partir do dia 5, uma vez por episódio, ela recebe de manhã a lista dos jogadores que fizeram uma [ação narrável](mechanics.md#tellable).

Itens: 2 estantes.

## Armadilheiro

*Aura luminosa*

A cada dia, `/ww track [Player]` lhe mostra a direção de um jogador, que é avisado.

## Encrenqueiro

*Aura neutra*

No anúncio dos papéis, ele descobre se vence com a Aldeia ou sozinho. No segundo caso, pode subir sua espada um nível a mais de Afiação. Cada um de seus poderes só pode ser usado uma vez:

- `/ww switch [Player1] [Player2]` troca os papéis de dois jogadores, antes da revelação da lista de Lobisomens;
- `/ww tp [Player]` teletransporta um jogador para um lugar aleatório do mapa;
- `/ww tpall` espalha todos os outros jogadores. Se não foi usado, isso acontece na sua morte.

## Gêmeo

*Aura luminosa*

São dois, e se descobrem aos 45 minutos de jogo. A partir do dia 6, no meio de cada episódio, se estiverem a mais de 100 blocos, um recebe o papel de um dos jogadores a menos de 50 blocos do seu gêmeo, e o outro um lado (Lobisomens ou solitários) ao qual um jogador perto do seu não pertence. As duas informações se alternam a cada episódio.

- Quando estão a mais de 50 blocos um do outro, uma maçã dourada comida por um também dá Absorção ao outro.
- Se um morrer, o outro tem Força 0,5 e Velocidade 0,5 por 5 minutos.

## Idiota da Aldeia

*Aura luminosa*

Na primeira vez que é morto por um jogador que não é Lobisomem, ele ressuscita com 2 ♥ permanentes a menos, e seu papel é anunciado a todos.

## Aldeão

*Aura luminosa*

Ele não tem nenhum poder.

## Vodu

*Aura sombria · Informação menor*

Após 2 minutos no total a menos de 20 blocos de um jogador, `/ww vaudou [Player]` cria seu boneco por 15 minutos (3 ao mesmo tempo no máximo). Ele é avisado de todo dano que esse jogador sofre.

Se esse jogador for morto, `/ww sacrifier` revela o papel do assassino por 1 ♥ permanente.

## Criança Selvagem

*Aura neutra · Híbrido*

Em até 4 minutos após o anúncio dos papéis, ela escolhe um modelo com `/ww choisir [Player]` (senão, ao acaso). Ela vence com a Aldeia, mas vira Lobisomem se seu modelo morrer.

Depois de transformada, cada uivo lhe dá uma informação: a distância até quem uivou se a Honra do seu modelo era positiva, ou então o número de Lobisomens ao redor de quem uivou.

## Bruxa

*Aura sombria*

A cada morte de um jogador que não é infectado, ela tem 5 segundos para usar uma de suas duas poções, cada uma só uma vez:

- **Poção da vida**: ressuscita a vítima. Por padrão, ela também ressuscita a si mesma.
- **Poção da morte**: enquanto a Bruxa estiver viva, cada maçã dourada dá ao assassino 1 ♥ a menos de Absorção.

Ela só sabe quem morreu se aconteceu a menos de 80 blocos.

## Testemunha

*Aura luminosa · Informação menor*

Com a lista de Lobisomens, ela descobre o nome de um Lobisomem, o culpado. Causa 30% menos dano a esse jogador e perde 2 ♥ permanentes se o culpado morrer.

## Cão Lobo

*Aura sombria · Híbrido*

Ele vence com a Aldeia, mas pode se juntar aos Lobisomens com `/ww change` antes da revelação da lista de Lobisomens.

- **Forma de aldeão**: os Lobisomens o veem na lista, mas ele não os conhece. Os papéis de informação o veem como um Lobisomem. Ele tem Força à noite.
- **Forma de Lobisomem**: ele conhece os Lobisomens, mas não está na lista deles. Os papéis de informação o veem na Aldeia. Ele não tem Força à noite e sua aura fica Luminosa.
