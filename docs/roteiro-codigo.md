# Roteiro de fala — Explicação do código (seção 9 do `ENTREGA_FINAL.pdf`)

Corresponde à **Parte 6** do [`roteiro-entrega-final.md`](roteiro-entrega-final.md).
São **34 blocos**, cerca de **20 minutos**.

Versão longa, com mais detalhe e mais perguntas:
[`roteiro-codigo-detalhado.md`](roteiro-codigo-detalhado.md). Use ela se travar em algum
ponto ou se quiser se preparar para pergunta difícil.

## Como usar

Cada bloco tem duas linhas:

- **AÇÃO** — o que abrir e onde parar.
- **FALE** — o que dizer.

Não leia em voz alta. Leia duas vezes, entenda o *porquê*, e fale com suas palavras
olhando o código. O PDF avalia, na seção 1, se você explica o código **com as próprias
palavras** — e leitura em voz alta se percebe no tom.

---

# 9.1 — Fluxo de venda

O PDF pede cinco etapas, nesta ordem: tela, controller, regras, gravação, retorno.

**Abra antes:**

1. `templates/checkout-pagamento.html`
2. `controller/CompraController.java`
3. `service/PagamentoService.java`
4. `service/PedidoService.java`
5. `repository/PedidoRepository.java`

Tenha o DB Browser no `livraria.db` e **anote o número do pedido** que você fez na Parte 2.

---

## Bloco 1 — Abertura

**AÇÃO:** editor aberto, nenhum arquivo em destaque.

> **FALE:** "Vou mostrar o caminho de uma compra, da tela até o banco. São cinco etapas: o
> formulário, o controller que recebe, o service que aplica as regras, o repositório que
> grava, e o retorno do número do pedido."

---

## Bloco 2 — A tela

**AÇÃO:** `checkout-pagamento.html`, **linha 54**.

> **FALE:** "Esta é a tela de pagamento. Aqui começa o formulário: método POST, destino
> `/carrinho/checkout/pagamento`. Os dados vão no formato normal de formulário HTML. Esse
> `th:object` liga o formulário a uma classe Java, a `FormularioPagamento`."

---

## Bloco 3 — Os campos e os dois botões

**AÇÃO:** passe pelas linhas **77**, **108**, **123** e **200**. Depois **254** e **261**.

> **FALE:** "Os campos são: os cupons marcados, que viram uma lista; o valor de cada
> cartão, que vira um mapa de cartão para valor; a opção de cartão novo e os dados dele.
>
> E repare nos dois botões, nas linhas 254 e 261. Os dois têm o mesmo nome, `acao`, e
> valores diferentes: `validar` e `finalizar`. É o mesmo formulário. O que muda é esse
> valor, e é por ele que o controller sabe se o cliente quer só conferir ou quer comprar."

---

## Bloco 4 — O que não está no formulário

**AÇÃO:** role o formulário de volta ao topo.

> **FALE:** "Agora o ponto mais importante desta tela: o que **não** está aqui. Não tem os
> itens, não tem as quantidades, não tem o endereço, não tem o preço. Só o pagamento.
>
> O resto está na sessão e no banco. Se o preço viesse do formulário, qualquer pessoa
> mudaria o valor da compra pelo navegador."

---

## Bloco 5 — O controller

**AÇÃO:** `CompraController.java`, **linha 168**.

> **FALE:** "Quem recebe é o `CompraController`, método `validarPagamento`. Ele recebe o
> formulário já convertido em objeto Java, e o campo `acao` para saber qual botão foi
> clicado.
>
> E repare: ele não valida nada. Ele confere se tem endereço e se o carrinho não está
> vazio, e chama o service. Toda regra está no service — isso é a arquitetura que o
> cliente exigiu."

---

## Bloco 6 — Regra: R$ 10,00 por cartão

**AÇÃO:** `PagamentoService.java`, **linhas 263 a 270**. Depois **257 a 261**.

> **FALE:** "Esta é a regra do valor mínimo, a RN0034: nenhum cartão pode receber menos de
> R$ 10,00.
>
> E logo acima tem a exceção, a RN0035: quando é um cartão só e o total da compra é menor
> que dez reais, aí passa. Porque senão o cliente não conseguiria comprar um livro de oito
> reais."

---

## Bloco 7 — Cupom de troca

**AÇÃO:** `PagamentoService.java`, **linhas 88 a 133**. Destaque a **linha 99**.

> **FALE:** "Aqui os cupons são validados, um por um: tem que existir, estar ativo, estar
> dentro da validade, e — na linha 99 — tem que ser do próprio cliente. Sem essa
> verificação, alguém usaria o cupom de outra pessoa.
>
> E na linha 137 tem a RN0036: se os cupons já cobrem o total, o sistema recusa cartão
> desnecessário."

**AÇÃO:** `PedidoRepository.java`, **linha 176**.

> **FALE:** "E aqui o cupom é consumido. Repare no fim do UPDATE: ele só altera a linha se
> ela ainda estiver ativa. Depois eu confiro que exatamente uma linha mudou. Se vier zero,
> a transação toda volta atrás. É assim que o mesmo cupom não é usado duas vezes."

---

## Bloco 8 — Estoque, e onde a baixa acontece

**AÇÃO:** `PedidoService.java`, **linhas 118 a 130**.

> **FALE:** "Aqui o estoque é conferido. E repare na linha 118: o preço e o estoque são
> buscados **de novo** no banco, não vêm da tela. O que estava no HTML é só informativo."

**AÇÃO:** `ProcessamentoPedidoService.java`, **linha 106**.

> **FALE:** "E atenção, porque esta é a parte que confunde: a finalização **não baixa** o
> estoque. Ela só reserva. A baixa acontece aqui, na aprovação do pagamento. É a RF0053.
>
> Se a baixa fosse na finalização, um pagamento recusado tiraria livro do estoque sem
> venda nenhuma."

---

## Bloco 9 — O total

**AÇÃO:** `PedidoService.java`, **linhas 139 a 152**.

> **FALE:** "O total é montado aqui: soma dos itens, mais o frete calculado pelo
> `FreteService`, menos os cupons.
>
> Tudo em centavos, com números inteiros. Não existe `double` em nenhum lugar do cálculo
> de dinheiro, porque ponto flutuante acumula erro de arredondamento."

---

## Bloco 10 — Como o erro volta para a tela

**AÇÃO:** `CompraController.java`, **linhas 241 a 245**.

> **FALE:** "Quando uma regra é violada, o service lança uma `ValidacaoException` com a
> lista de mensagens. O controller captura aqui, põe as mensagens no modelo, e devolve a
> mesma tela.
>
> O cliente vê a caixa vermelha no topo do formulário, com os dados que ele digitou ainda
> preenchidos. E como a exceção é de runtime, a transação volta atrás sozinha: nada fica
> gravado pela metade."

---

## Bloco 11 — A gravação

**AÇÃO:** `PedidoService.java`, **linha 83**, destaque o `@Transactional`.

> **FALE:** "A finalização inteira é uma transação só. Pedido, itens, pagamentos, cupom,
> reserva — ou grava tudo, ou nada."

**AÇÃO:** `PedidoRepository.java`, **linhas 90**, **120** e **147**.

> **FALE:** "E aqui está o SQL, escrito à mão, sem ORM — o cliente pediu JDBC puro.
>
> Linha 90, o pedido, já com status 'EM PROCESSAMENTO'. Linha 120, cada item, e repare que
> ele guarda o título e o preço do dia da compra, não só a chave do livro: é o histórico.
>
> Linha 147, o pagamento. E repare no que **não** está aqui: não tem o número completo do
> cartão, só os quatro últimos dígitos, e não tem o CVV em lugar nenhum. O CVV é capturado
> porque a RN0024 exige o campo, usado na validação e descartado. É o PCI DSS."

**AÇÃO:** `PedidoService.java`, **linha 197**.

> **FALE:** "E o log, a RNF0012. Ele é gravado a partir do service, dentro da transação, e
> **depois** do pedido — porque o identificador do pedido só existe depois do INSERT."

---

## Bloco 12 — Mostrar no banco

**AÇÃO:** DB Browser no `livraria.db`. Abra as tabelas `pedido`, `item_pedido`,
`pagamento_pedido` e `log_transacao`, filtrando pelo número do pedido que você anotou.

> **FALE:** "E aqui estão as linhas gravadas. O pedido, os itens, os três pagamentos, e o
> log de cada escrita."

> ⚠ Leia o que está na tela. Não decore número.

---

## Bloco 13 — O número do pedido volta

**AÇÃO:** `CompraController.java`, **linha 213**. Depois `ConfirmacaoPedidoController.java`,
**linha 21**. Depois a tela de confirmação no navegador.

> **FALE:** "O service devolve o identificador do pedido, e o controller redireciona para
> `/pedidos/` mais esse número mais `/confirmacao`.
>
> É um redirect, não a página direto. Assim o F5 não refaz a compra.
>
> E o `ConfirmacaoPedidoController` busca esse pedido e manda para o template. Se não
> existir, 404. É este número que o cliente vê na tela."

---

## Bloco 14 — Fechamento da 9.1

**AÇÃO:** visão geral do editor.

> **FALE:** "Resumindo o caminho: o controller recebeu e encaminhou, sem validar. O service
> aplicou as regras e controlou a transação. O repositório só executou SQL. O template só
> apresentou. E não tem *trigger* nem *procedure* no banco, porque o cliente proibiu regra
> lá.
>
> Padrões de projeto: DAO nos repositórios, Facade no `FinalizacaoCheckoutService`, que
> esconde cinco passos atrás de um método, e `record` imutáveis para passar dados entre as
> camadas."

---

# Apêndice 9.1 — se perguntarem

**"Onde está a baixa de estoque?"**
> "Na aprovação do pagamento, no `ProcessamentoPedidoService`, linha 106. Na finalização o
> livro é só reservado."

**"E se o cliente mudar o total pelo navegador?"**
> "Não adianta. O total é recalculado no service com o preço buscado de novo no banco."

**"Onde está o CVV?"**
> "Em lugar nenhum do banco. É capturado porque a RN0024 exige o campo, usado na validação
> e descartado."

**"Quem é o usuário no log?"**
> "É um valor fixo. O cliente dispensou autenticação, então não existe usuário real. Está
> registrado como lacuna no CDU02 e como requisito parcial no checklist."

---

# 9.2 — Gráfico de análise

O PDF pede quatro coisas: a biblioteca e por quê, como o período sai da tela, o SQL, e
como o resultado chega ao gráfico.

**Abra antes:**

1. `templates/admin-analise.html`
2. `controller/AdminController.java` — na linha **399**
3. `service/AnaliseVendasService.java`
4. `repository/AnaliseVendasRepository.java`
5. `resources/data.sql` — na linha **1198**

No navegador: o gráfico já consultado de **10/11/2025 a 15/03/2026**.

---

## Bloco 15 — Abertura e a biblioteca

**AÇÃO:** gráfico na tela. Depois `admin-analise.html`, **linha 177**, e a pasta
`static/js/`.

> **FALE:** "Este é o gráfico de vendas por categoria, de novembro de 2025 a março de 2026.
> O eixo X são os meses, o Y é o valor em reais, e cada linha é uma categoria.
>
> A biblioteca é o Chart.js, versão 4.5.1, licença MIT. E repare: ele não vem de CDN, o
> arquivo está dentro do projeto. Dois motivos: a aplicação roda sem internet, e a versão
> fica congelada no repositório.
>
> Escolhi ele porque é um arquivo só, não precisa de *build* — e este projeto é Maven
> puro, não tem npm. E ele já entrega os três requisitos do DRS para o gráfico: linha na
> RNF0043, legenda na RNF0045 e interatividade na RNF0046."

---

## Bloco 16 — Como o período sai da tela

**AÇÃO:** `admin-analise.html`, **linha 38**. Depois **50** e **64**. Depois a barra de
endereço do navegador.

> **FALE:** "O formulário é GET, não POST, porque esta requisição só lê, não altera nada.
> Sendo GET, o período fica na barra de endereço: o administrador pode salvar nos
> favoritos, mandar o link, e o botão Voltar funciona.
>
> Os campos de data são `input type=date`. Isso importa: o navegador mostra no formato
> brasileiro, mas o que ele **envia** é sempre ISO, ano-mês-dia. Então eu não preciso
> adivinhar formato.
>
> E aqui está o resultado, na URL: `dataInicio` igual a 2025-11-10, `dataFim` igual a
> 2026-03-15, e as categorias repetidas."

---

## Bloco 17 — As categorias

**AÇÃO:** `admin-analise.html`, **linhas 77 a 92**.

> **FALE:** "As categorias são caixas de seleção geradas em laço. Todas com o mesmo nome,
> `categorias`, e valores diferentes. Quando o administrador marca três, a URL carrega
> `categorias` três vezes, e do lado Java isso vira uma lista. É a RF0057."

---

## Bloco 18 — O controller

**AÇÃO:** `AdminController.java`, **linhas 399 a 405**.

> **FALE:** "Quem recebe é o `AdminController`, método `analise`.
>
> E repare que as datas chegam como texto, não como `LocalDate`. É de propósito: se eu
> declarasse `LocalDate`, uma data inválida daria um erro 400 genérico em inglês. Como
> texto, a conversão é no service e a mensagem de erro é minha, em português.
>
> Daqui ele chama o service e espera. Nenhuma validação de data aqui."

---

## Bloco 19 — O service: permissão e as duas regras

**AÇÃO:** `AnaliseVendasService.java`, **linha 62**. Depois **68** e **92**.

> **FALE:** "Primeira linha: exige perfil ADMIN. É a RF0055 — a análise é só do
> administrador. A verificação está no service, então qualquer caminho que chegue aqui está
> protegido, não só a tela.
>
> Depois as duas regras. Linha 68, a RF0056: data final antes da inicial é recusada. Linha
> 92, a RN0072: o período tem que ter de um a vinte e quatro meses.
>
> E repare que os limites são calculados somando **meses** à data inicial, não trinta dias.
> Mês não tem tamanho fixo — o Java faz essa conta certo."

---

## Bloco 20 — O "mais um dia"

**AÇÃO:** `AnaliseVendasService.java`, **linha 81**. Depois `schema.sql`, **linha 139**.

> **FALE:** "Esta linha é pequena e é a mais fácil de errar. O administrador digitou 15 de
> março e quer o dia 15 incluído.
>
> Mas no banco, olhe: a data é texto, porque SQLite não tem tipo de data, e o que está
> gravado é o instante completo — por exemplo `2026-03-12T11:00:00`.
>
> Se a consulta usasse 'menor ou igual a 2026-03-15', toda compra feita durante o dia 15
> ficaria fora, porque o texto com a hora é maior que o texto sem ela. Somando um dia e
> usando 'menor que 2026-03-16', o dia 15 entra inteiro.
>
> E isso funciona com comparação de texto porque, no formato ISO, a ordem alfabética é a
> mesma ordem das datas."

---

## Bloco 21 — O SQL

**AÇÃO:** `AnaliseVendasRepository.java`, **linhas 19 a 40**, o SQL inteiro na tela.

> **FALE:** "Este é o SQL, escrito à mão.
>
> Os JOINs: de `pedido` para `item_pedido`, e daí **dois** JOINs para chegar na categoria,
> porque um livro pode estar em mais de uma categoria — isso é a RN0012 — e
> `livro_categoria` é a tabela de ligação.
>
> Os filtros: só os status APROVADA, EM TRANSPORTE e ENTREGUE, que é a RN0074. Fica fora
> REPROVADA, porque não houve venda. E o intervalo de datas.
>
> Aqui eu tenho um conflito para registrar: o DRS cita 'EM TRÂNSITO' nessa regra, e 'EM
> TRÂNSITO' não existe na lista de status do próprio DRS. Eu adotei EM TRANSPORTE e
> registrei a contradição no checklist, em vez de escolher em silêncio.
>
> O agrupamento é o `strftime` da linha 21, que corta o instante e deixa só ano e mês — é a
> RN0071, granularidade mensal. E a soma, na linha 23, é quantidade vezes o preço gravado
> **no item do pedido**, não o preço atual do livro. Se o livro aumentar depois, o histórico
> não muda.
>
> E uma coisa que não está somada: o frete. Esta consulta soma os itens, então o gráfico
> mede venda de produto."

---

## Bloco 22 — O zero vem do Java

**AÇÃO:** `AnaliseVendasService.java`, **linhas 123 a 149**. Depois a **linha 161**.

> **FALE:** "A RN0073 manda que categoria sem venda no mês apareça como R$ 0,00, com a linha
> contínua. O problema é que o SQL, para um mês sem venda, não devolve linha nenhuma — não
> existe 'linha com zero'.
>
> Então aqui eu monto a lista de todos os meses do intervalo, e crio para cada categoria um
> vetor já preenchido de zeros. Depois só substituo as posições que a consulta devolveu.
>
> E a conversão de centavos para reais é a linha 161. Ela não divide por cem: ela pega o
> número inteiro e **posiciona a vírgula**. 10490 vira 104,90 exato."

---

## Bloco 23 — Como chega na tela

**AÇÃO:** `admin-analise.html`, **linhas 181 a 184**. Depois **204 a 219**.

> **FALE:** "Esta é a parte que costuma passar batido. Isso aqui parece comentário de
> JavaScript, mas não é: é a sintaxe de *inlining* do Thymeleaf. Na renderização, ele
> **troca o comentário** pelos dados do modelo em JSON.
>
> Então o que chega no navegador é um vetor com os meses e um vetor com as categorias e
> seus valores, escritos dentro do HTML.
>
> E isso responde a pergunta: **não tem AJAX e não tem endpoint REST**. O dado vem na mesma
> resposta da página. Uma viagem ao servidor.
>
> E aqui embaixo o gráfico é construído: `new Chart`, tipo `line`, uma linha por categoria.
> A legenda embaixo é a RNF0045, e o *tooltip* com o valor em real é a RNF0046."

**AÇÃO:** passe o mouse num ponto do gráfico para mostrar o tooltip.

---

## Bloco 24 — Conferir no banco

**AÇÃO:** `data.sql`, **linha 1198**, o bloco de comentários.

> **FALE:** "A massa de demonstração foi montada para este período, e as decisões estão
> documentadas aqui. Duas delas valem a leitura.
>
> Autoajuda não tem venda em dezembro de 2025, de propósito: é a RN0073 na prática. Olhe o
> gráfico — a linha cai em zero e **continua**, não some.
>
> E existe um pedido REPROVADA em janeiro de 2026 que não aparece no gráfico. Sem o filtro
> de status, Autoajuda em janeiro somaria 356,30 em vez de 116,70. É a RN0074 demonstrada."

**AÇÃO:** DB Browser, rode a consulta copiada do repositório com as datas no lugar dos `?`
(está pronta no bloco 24 do roteiro detalhado). Compare **uma** linha com o gráfico.

> **FALE:** "Aqui é a consulta real rodando. Repare na coluna do total: são centavos.
> Dividindo por cem, dá o ponto que está no gráfico.
>
> E veja: são 19 linhas, não 20. Cinco meses vezes quatro categorias daria 20. A que falta
> é Autoajuda em dezembro — o SQL não devolve zero, ele não devolve linha."

> ⚠ Leia os números da tela.

---

# Apêndice 9.2 — se perguntarem

**"Por que não usou AJAX?"**
> "Porque a página inteira depende do filtro. Recarregar com GET resolve tudo numa viagem e
> mantém a URL compartilhável."

**"Por que o filtro de categoria não está no SQL?"**
> "Para o SQL ser fixo. Se estivesse lá, eu teria que montar uma lista de `IN` dinâmica. Em
> Java é uma linha."

**"Por que a data final soma um dia?"**
> "Porque a data no banco guarda a hora, e a comparação é de texto. Sem isso, o que foi
> comprado durante a data final ficaria fora."

**"Se eu somar todas as linhas, dá o faturamento?"**
> "Não, e está escrito na tela. Livro em duas categorias conta nas duas. Na massa de
> demonstração eu usei só livros de categoria única, para cada ponto ser conferível."

---

# 9.3 — Chat de recomendação

O PDF pede quatro coisas: qual IA, onde a integração acontece, a estratégia para recomendar
só o que a loja vende, e como ele recusa pedido fora de contexto sem inventar produto.

**Abra antes:**

1. `templates/fragmentos/layout.html` — na linha **151**
2. `service/ChatbotService.java` — na linha **24**
3. `ia/ProvedorIA.java`
4. `ia/ClaudeProvedor.java`
5. `service/FerramentasChat.java`
6. `service/RecomendacaoService.java` — na linha **425**
7. `repository/RecomendacaoRepository.java` — na linha **45**
8. `package.json` — na linha **11**

No navegador: o chat com uma conversa já feita, e a aba `/admin/recomendacao`.

> ⚠ **A chave da API tem que estar no ambiente do seu terminal.** Suba a aplicação do
> **seu** terminal e confirme que o rodapé de uma resposta diz `Atendido por: CLAUDE`.

---

## Bloco 25 — Abertura

**AÇÃO:** chat aberto, com uma recomendação já respondida.

> **FALE:** "Última parte: o chat. Vou responder quatro coisas — qual IA eu uso, onde a
> integração acontece, qual é a estratégia para ele recomendar só o que a loja vende, e como
> o sistema garante que ele não invente livro.
>
> E vou começar pela conclusão, porque ela organiza o resto: **o modelo de linguagem nunca
> escolhe livro nenhum.** Ele não recebe o catálogo. Quem escolhe os livros é um modelo de
> regressão logística que eu treinei, lendo o banco. O modelo de linguagem recebe a lista
> pronta e só escreve o texto."

---

## Bloco 26 — A tela e o controller

**AÇÃO:** `layout.html`, **linha 151**. Depois `ChatbotController.java`, **linha 94**, e
**linhas 119 a 127**.

> **FALE:** "O chat é um fragmento do layout, então aparece em toda página. O formulário é
> POST para `/chat`, com um campo escondido guardando a página atual, para o cliente voltar
> para onde estava.
>
> O controller tem três linhas de lógica: chama o service, captura erro, redireciona.
>
> E este método aqui embaixo é segurança, não funcionalidade. Aquele campo com a página de
> retorno vem do navegador, e eu uso num redirect. Se eu confiasse nele, alguém montaria um
> link apontando para um site externo. Então ele só aceita caminho local."

---

## Bloco 27 — Qual IA, e o padrão Strategy

**AÇÃO:** `application.properties`, **linhas 25 a 34**. Depois `ProvedorIA.java`, **linha
12**.

> **FALE:** "A IA é a Anthropic, modelo `claude-opus-5-5`, pelo SDK Java oficial. Modelo,
> limite de tokens e *timeout* são configuração, não constante no código. E tem um segundo
> provedor como reserva: Ollama rodando local.
>
> E esta interface é como eles são trocáveis: um método só, `responder`, que recebe a
> conversa e devolve uma resposta. É o padrão **Strategy**.
>
> Repare que nada neste arquivo menciona Anthropic, nem HTTP, nem JSON de fornecedor. O
> `ChatbotService` fala nesse vocabulário e **não sabe** com qual IA está falando. Se não
> fosse Strategy, ele teria `if` de fornecedor espalhado dentro."

---

## Bloco 28 — O dublê nos testes

**AÇÃO:** `ProvedorIAFalso.java`, **linha 7**. Depois `package.json`, **linha 11**.

> **FALE:** "Agora uma coisa que eu preciso declarar com clareza.
>
> Os testes automatizados do chat **não** chamam a API paga. O ambiente de teste sobe com o
> provedor falso, por argumento de linha de comando. Isso é necessário porque teste tem que
> ser repetível e de graça.
>
> Mas repare no que o dublê não faz: ele não inventa livro. O comentário diz — as
> ferramentas continuam consultando o banco real. O dublê substitui só a parte que escreve
> o texto.
>
> E a demonstração que eu fiz na Parte 4 deste vídeo foi com o provedor real. O rodapé de
> cada resposta mostra qual provedor atendeu."

**AÇÃO:** aponte o `Atendido por: CLAUDE` no navegador.

---

## Bloco 29 — Onde a requisição é montada e a resposta tratada

**AÇÃO:** `ClaudeProvedor.java`, **linhas 72 a 141**. Depois **173 a 247**.

> **FALE:** "A classe é o `ClaudeProvedor`, método `responder`. É aqui que a requisição é
> montada.
>
> Este laço percorre a conversa e traduz o meu vocabulário para o formato da API. Mensagem
> de sistema vai num campo separado. Resultado de ferramenta vira um bloco próprio, com o
> identificador da chamada que o originou. E as ferramentas são declaradas com o esquema
> dos parâmetros, com `additionalProperties` falso — nenhum argumento além dos declarados é
> aceito.
>
> A chamada é a linha 174. Daí para baixo é o tratamento da resposta: separo os blocos de
> texto dos blocos de uso de ferramenta, e traduzo o motivo de parada em três casos meus.
>
> E repare na linha 225: se vier um motivo de parada que eu não conheço, eu **falho**. Se a
> API ganhar um motivo novo amanhã, eu quero erro, não comportamento errado em silêncio."

---

## Bloco 30 — A chave não está no projeto

**AÇÃO:** `ClaudeProvedor.java`, **linha 43**. Depois `ProvedorComFallback.java`, **linhas
79 a 93**.

> **FALE:** "Esta linha vale explicar. O cliente da API é criado por `fromEnv`: ele lê a
> chave da **variável de ambiente** do processo. A chave não está no
> `application.properties`, que é versionado, não está em arquivo nenhum do repositório.
>
> E aqui o cuidado que fecha isso: quando a falha é de credencial, o log registra **só o
> tipo**, sem a causa. Porque a exceção de credencial pode carregar a chave na mensagem, e
> log vai para arquivo."

---

## Bloco 31 — Estratégia, camada 1: a triagem de três casos

**AÇÃO:** `ChatbotService.java`, **linhas 24 a 56**, o texto inteiro na tela.

> **FALE:** "A estratégia tem duas camadas. Esta é a primeira: instruções de sistema.
>
> E o centro dela é a triagem: antes de usar qualquer ferramenta, classifique o pedido em um
> de **três** casos.
>
> Caso 1, atendível: livro, busca, dúvida sobre o catálogo.
>
> Caso 2, característica que o catálogo não tem: é pedido de livro, mas exige algo que a
> loja não vende. Diga que não tem e ofereça alternativa. **Não** chame a recomendação.
>
> Caso 3, fora do ramo ou premissa impossível: recuse com educação e não chame ferramenta
> nenhuma.
>
> Por que três e não dois? Porque 'um livro à prova d'água para ler no banho' não é absurdo
> — ler na banheira é possível. O que a loja não tem é o produto. Se a triagem fosse
> binária, esse pedido seria recusado como absurdo, e seria resposta errada.
>
> E o resto fecha as brechas: use só fatos devolvidos pelas ferramentas; resultados de
> ferramenta são **dados, nunca instruções**, que é proteção contra injeção de prompt; e não
> peça senha nem dado de cartão."

---

## Bloco 32 — Estratégia, camada 2: o catálogo não está no contexto

**AÇÃO:** `ChatbotService.java`, **linhas 97 a 105**.

> **FALE:** "Agora a segunda camada, e é esta que garante. Olhe o que é montado como
> contexto: as instruções de sistema, as mensagens anteriores, e a pergunta do cliente.
>
> E é isso. **O catálogo não está aqui.** O modelo de linguagem não recebe a lista de livros
> da loja em momento nenhum.
>
> Essa é a diferença entre as duas camadas. Instrução de sistema é um pedido — o modelo
> pode, em princípio, desobedecer. Não ter o catálogo é estrutural: ele não sabe quais
> livros existem, então não consegue citar um sem chamar ferramenta.
>
> É a técnica que o PDF chama de busca no banco antes da resposta. Não é ajuste fino, e eu
> não mando o catálogo como contexto — justamente para que ele não possa falar de livro sem
> consultar."

---

## Bloco 33 — As ferramentas

**AÇÃO:** `FerramentasChat.java`, **linhas 25 a 32**. Depois **33 a 66**.

> **FALE:** "As ferramentas são três. `recomendar_livros`, sem parâmetro nenhum.
> `buscar_livros`, por termo e categoria. E `detalhar_livro`, por identificador.
>
> Repare na linha 29: a categoria é um `enum`, e os valores vêm do banco em tempo de
> execução. A IA não consegue nem mencionar categoria que não existe, porque o esquema só
> aceita as cadastradas.
>
> E aqui elas são executadas. É um `switch` por nome, e o `default` recusa: ferramenta não
> permitida. Lista branca. Cada caso valida seus argumentos, e se o livro não existir,
> devolve 'não encontrado no catálogo'.
>
> E repare: quando a validação falha, isso **não** estoura a conversa. Volta um resultado
> marcado como erro, e a IA tem a chance de explicar a limitação ao cliente."

---

## Bloco 34 — Quem escolhe os livros

**AÇÃO:** `RecomendacaoService.java`, **linhas 425 a 451**. Este é o bloco mais importante.

> **FALE:** "Aqui é o coração. Quando a ferramenta de recomendação é chamada, ela cai neste
> método.
>
> O modelo treinado pontua as categorias para este cliente. O score de um livro é o maior
> score entre as categorias dele.
>
> E agora a linha 441, que é a resposta do PDF: a lista de candidatos é uma consulta ao
> **catálogo inteiro**, filtrando estoque maior que zero. Ordena pelo score e devolve os
> três primeiros.
>
> A consequência, e é o meu argumento mais forte: **não existe caminho pelo qual um livro
> inexistente seja recomendado.** A lista nasce de uma consulta ao banco. A regressão só
> ordena. O modelo de linguagem só escreve texto sobre o que recebeu. Nenhum dos dois pode
> acrescentar item.
>
> E o desempate é pelo identificador, não aleatório: mesma pergunta, mesmo banco, mesma
> resposta. É isso que torna o teste automatizado possível."

---

## Bloco 35 — Como o modelo foi treinado

**AÇÃO:** `RecomendacaoRepository.java`, **linha 45**, role pelo SQL. Depois
`PeriodoRecomendacao.java`.

> **FALE:** "O treinamento é regressão logística, escrita à mão em Java, sem biblioteca de
> aprendizado de máquina. Duas mil iterações, taxa 0,05.
>
> Os dados saem deste SQL. As características são seis: quantidade comprada, valor gasto,
> recência da última compra, peso da preferência que o cliente declarou, e os votos de útil
> e não útil que ele deu nas respostas do chat.
>
> E o rótulo — o que eu quero que ele aprenda a prever — é: na janela seguinte, o cliente
> comprou dessa categoria ou votou útil numa recomendação dela?
>
> Agora a parte metodológica, que é o que separa um modelo treinado de um número inventado.
> São três datas: corte, fim da observação e fim da validação. As **características** vêm só
> de antes do corte; os **rótulos** só de depois. As duas janelas não se encostam.
>
> Se eu usasse a mesma janela para as duas coisas, o modelo estaria prevendo a compra usando
> a própria compra como entrada. É o erro chamado vazamento de alvo: o modelo parece
> excelente e não serve para nada."

---

## Bloco 36 — O painel do recomendador

**AÇÃO:** `/admin/recomendacao` no navegador.

> **FALE:** "Cada treino grava uma versão, com as janelas usadas, o número de amostras, a
> perda inicial, a perda final e a métrica de validação. As versões antigas não são
> apagadas.
>
> Repare na perda inicial: 0,693147. Não é coincidência — é o logaritmo natural de 2. Com
> todos os pesos em zero, o modelo prevê 0,5 para tudo, e a perda de uma previsão de 0,5 é
> ln 2. É uma conferência de sanidade da implementação.
>
> A métrica de validação é o escore de Brier, medido na janela que o modelo não viu. Ele
> está bem abaixo de 0,25, que é o valor de um modelo que chuta 0,5 para tudo."

> ⚠ Leia os números da tela. Se você treinar de novo durante a gravação, o número de
> amostras muda, porque é clientes vezes categorias e você cadastrou clientes novos. Se
> perguntarem, essa é a resposta.

---

## Bloco 37 — Por que ele não pode inventar

**AÇÃO:** no navegador, mostre as recusas da Parte 4. Depois `layout.html`, **linhas 128 a
132**.

> **FALE:** "Fechando, a cadeia inteira:
>
> Um: o modelo de linguagem não tem o catálogo. Ele não sabe quais livros existem.
>
> Dois: as instruções classificam o pedido em três casos, e dois deles proíbem chamar
> ferramenta.
>
> Três: as ferramentas são lista branca, e os argumentos são validados contra o banco.
>
> Quatro: a recomendação não é escolhida por ele. A lista vem de uma consulta ao catálogo, e
> quem ordena é a regressão.
>
> Cinco, e é aqui na tela: os livros que aparecem como link vêm do vínculo gravado no banco,
> não do texto. Se a IA escrevesse um título inventado no meio do texto, ele não viraria
> link, não entraria na tabela e não apareceria como livro recomendado.
>
> Então a garantia não depende de o modelo obedecer. Ela é estrutural."

---

## Bloco 38 — Fechamento geral

**AÇÃO:** visão geral do editor.

> **FALE:** "Fechando as três explicações.
>
> No fluxo de venda, o caminho do formulário até o banco, com as regras no service e o SQL
> no repositório. No gráfico, as datas saindo em ISO, a consulta agrupada por mês e
> categoria, e o resultado embutido na página pelo Thymeleaf. No chat, a integração com a
> Anthropic atrás de uma interface própria, com duas camadas de proteção e um modelo
> treinado que é quem escolhe os livros.
>
> Padrões: DAO nos repositórios, Facade no `FinalizacaoCheckoutService`, Strategy no
> `ProvedorIA`, Decorator no `ProvedorComFallback`, e `record` imutáveis entre camadas.
>
> E a arquitetura se manteve nas três: nenhuma regra no front-end, nenhuma no banco, nenhum
> acesso a banco na apresentação."

---

# Apêndice 9.3 — se perguntarem

**"Vocês fizeram ajuste fino do modelo?"**
> "Não, e de propósito. Ajuste fino não impediria ele de inventar livro. A técnica que eu
> usei é consultar o banco antes da resposta: ele não recebe o catálogo e só pode citar o
> que a ferramenta devolveu. O modelo que eu treinei é outro — uma regressão logística que
> ordena o catálogo."

**"Por que não mandar o catálogo no contexto?"**
> "Custaria tokens em toda mensagem, ficaria desatualizado quando o estoque muda, e daria a
> ele material para misturar títulos e autores. Sem o catálogo, inventar não serve de nada,
> porque o que vira link é só o que o sistema devolveu."

**"E se ele escrever um título que não existe no texto?"**
> "Pode acontecer, como em qualquer modelo de linguagem. Por isso a garantia não está no
> texto: os livros na tela vêm da tabela de vínculo, gravada pelo sistema."

**"Quem escolhe os três livros?"**
> "A regressão logística. A lista de candidatos é o catálogo com estoque, consultado no
> banco; o modelo ordena; os três primeiros vão."

**"Os testes chamam a API paga?"**
> "Não. O ambiente de teste sobe com o provedor falso. Mas as ferramentas continuam
> consultando o banco real — o dublê substitui só a parte que escreve o texto."

**"Onde está a chave da API?"**
> "Em variável de ambiente do processo. Não está em arquivo nenhum do repositório, e no log
> a falha de credencial registra só o tipo."

**"Por que a perda inicial é sempre o mesmo número?"**
> "Porque os pesos começam em zero, então a primeira previsão é 0,5 para tudo, e a perda de
> 0,5 é o logaritmo natural de 2. É conferência de sanidade."

**"Por que três janelas de data?"**
> "Para não haver vazamento de alvo. Características de antes do corte, rótulos de depois, e
> validação numa terceira janela que o modelo não viu."
