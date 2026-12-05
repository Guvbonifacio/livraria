# Roteiro do vídeo — Entrega Final

Baseado no `ENTREGA_FINAL.pdf`, seções 4 a 10. A ordem abaixo é a do PDF e não deve
ser trocada: ela é o critério de correção.

**Regra que o PDF impõe:** *"Não corte o vídeo no meio da operação manual: o roteiro
deve mostrar a sequência real, do cadastro do cliente até a compra com o cupom de
troca."* A frase define o trecho: **as Partes 2 e 3 são uma única tomada contínua**,
do cadastro até a segunda compra com o cupom. A Parte 4 (gráfico e chat) é a seção 7
do PDF e fica fora desse intervalo.

A regra é sobre honestidade, não sobre o arquivo: proíbe editar passos para fora,
pular etapas ou esconder falhas. Não proíbe parar a gravação entre as partes nem
juntá-las no editor.

**São cinco tomadas**, e só uma é longa:

| Parte | Tomada | Duração aproximada |
|---|---|---|
| 1 — Apresentação e PPT | separada | 8 a 10 min |
| **2 e 3 — Cadastro → compra → status → troca → 2ª compra** | **contínua** | **20 a 25 min** |
| 4 — Gráfico e chat | separada | 8 min |
| 5 — Testes automatizados | separada | 10 a 15 min |
| 6 — Explicação do código | separada | 30 min (10 por seção) |

**Duração estimada:** 70 a 80 minutos no total.

> Se errar no meio da tomada 2–3, refaça-a inteira. Ensaie uma vez antes de valer,
> principalmente a distribuição do pagamento, que é onde se erra digitando.

---

## 0. Antes de ligar a câmera

- [ ] Cópia de segurança do `livraria.db` fora da pasta do projeto
- [ ] `npm run app` no ar (porta 8080), iniciado **pelo seu terminal** — é o único
      que enxerga a `ANTHROPIC_API_KEY`
- [ ] Rodapé do chat mostrando `Atendido por: CLAUDE` numa pergunta de teste
- [ ] `ollama list` mostra `qwen2.5:7b` — é a rede de segurança se a API cair
- [ ] Gráfico em `/admin/analise` já conferido no período 10/11/2025 a 15/03/2026
- [ ] Fonte do editor ampliada (o PDF exige que o código seja legível)
- [ ] **Não clicar em Treinar durante a gravação**

**Por que não treinar:** o número de amostras é `clientes de perfil CLIENTE × categorias`
no instante do treino. Cadastrar o cliente da demonstração e treinar de novo levaria
de 84 para 88 amostras, e o PPT ficaria errado contra a própria tela.

**Dois ambientes.** A operação manual é na porta 8080 (`livraria.db`); os testes
automatizados sobem a 8081 (`e2e.db`). Diga isso no vídeo: é isolamento proposital,
não improviso, e evita que a suíte apague a massa da demonstração.

---

## Parte 1 — Apresentação e PPT

### 1.1 Apresentação (1 min)

Apareça na câmera e diga:

> "Gustavo Vinícius Bonifácio, RA 1840482423023. O projeto é a Livraria Estante do
> Saber, um e-commerce de livros, e foi **desenvolvido individualmente** — implementei
> todo o sistema: o CRUD de clientes, o fluxo de venda e pagamento, as trocas, o
> gráfico de análise e o chat de recomendação."

### 1.2 PPT (7 a 9 min)

Seis blocos, na ordem da seção 3 do PDF:

| Bloco | O que dizer |
|---|---|
| Descrição do e-commerce | O que a loja vende, os dois perfis (cliente e administrador) e as funcionalidades principais. Mostre uma tela real do catálogo |
| Tecnologias planejadas × utilizadas | A tabela lado a lado das 7 camadas. Onde mudou, **uma frase** de motivo |
| Checklist de requisitos | Os 91 identificadores do DRS: 37 RF, 39 RN, 15 RNF. Implementado / Parcial / Não implementado |
| Cenários de teste | Os 48 specs em bullets: cenário, objetivo, requisito |
| Demais entregas | DVP, casos de uso, casos de teste, estimativa |

**Sobre o checklist, diga em voz alta:**

> "O checklist é honesto. Os requisitos marcados como parciais e não implementados
> estão declarados com o motivo, e eu prefiro declará-los a ser pego com eles."

---

## Parte 2 — Operação manual: cliente e primeira compra

> **A tomada contínua começa aqui.** Não pare a gravação até o fim da Parte 3 —
> a segunda compra paga com o cupom de troca.

### 2.1 Cadastro do cliente

**Mostre:** o formulário de cadastro preenchido com todos os campos obrigatórios.

> ⚠ **O endereço de entrega precisa ser em São Paulo.** O frete é R$ 15,00 de base
> em SP, R$ 25,00 em outros estados e R$ 50,00 no exterior, mais R$ 2,00 por unidade.
> Fora de SP, nenhum dos valores deste roteiro fecha.

**Diga:**

> "Todos os campos vêm do DRS. A senha é gravada com BCrypt — nunca em texto puro.
> O CVV é pedido porque a RN0024 exige o campo, mas **não é persistido**: PCI DSS
> proíbe armazenar o código de segurança."

### 2.2 O seletor da barra superior

**Mostre:** depois de concluir o cadastro, a barra superior mudou sozinha para o
cliente novo, e "Meu Cadastro" aponta para ele.

**Diga:**

> "O cliente dispensou autenticação, então não existe login. Mas o sistema precisa
> saber quem está operando: esse seletor é o contexto comercial da sessão. Ele é
> estado de sessão no `UsuarioAtual`, e quem valida se o cliente pode ser assumido é
> o `ClienteService` — a regra fica no Service, nunca no Controller."

### 2.3 Alterar o endereço de entrega

**Mostre:** a alteração e, depois de salvar, o valor novo na tela.

**Diga:** que a alteração nunca toca o `senha_hash`, e que toda escrita registra log
de transação (RNF0012) a partir do Service, dentro da transação.

### 2.4 Cartões

**Mostre:** o cadastro de mais 2 cartões, de bandeiras diferentes. Total: **3**.

### 2.5 O cupom de troca — explique a origem

**Mostre:** troque o perfil para **Administrador** → `/admin/clientes/{id}` →
**Emitir Cupom de Troca** → `50,00`. Volte ao perfil Cliente e mostre o cupom em
`/cupons`.

**Diga** (o PDF exige explicitamente explicar como o cupom foi gerado):

> "O cliente é novo, então ele não tem compra anterior. O sistema tem duas origens
> normais de cupom de troca: o RF0045, que emite no recebimento de uma troca, e a
> RN0036, que emite o excedente de cupons numa compra. Nenhuma das duas serve a um
> cliente recém-cadastrado. Por isso implementei uma **terceira origem**: a emissão
> administrativa. Ela grava `pedido_origem_id` nulo de propósito, porque não existe
> pedido que a tenha gerado."

### 2.6 Carrinho

**Mostre:** adicione exatamente isto —

| | Livro | Preço | Qtd. | Subtotal |
|---|---|---|---|---|
| **A** | O Hobbit | R$ 30,00 | **4** | R$ 120,00 |
| **B** | Dom Casmurro | R$ 45,00 | **2** | R$ 90,00 |
| **C** | O Cortiço | R$ 29,90 | 1 | R$ 29,90 |
| **D** | Mindset | R$ 39,90 | 1 | R$ 39,90 |
| **E** | Neuromancer | R$ 54,90 | 1 | R$ 54,90 |
| | | | **9** | **R$ 334,70** |

Frete: R$ 15,00 + 9 × R$ 2,00 = **R$ 33,00** · **Total: R$ 367,70**

**Diga:** que o produto A será usado na troca mais adiante, e que o frete é calculado
no `FreteService` pela UF do endereço e pela quantidade de unidades.

### 2.7 Pagamento — a parte mais cobrada

**Mostre, nesta ordem:**

1. Marque o cupom de troca de **R$ 50,00**. Restante: **R$ 317,70**.
2. Distribua nos 3 cartões: **R$ 200,00 / R$ 112,70 / R$ 5,00**.
3. Confirme. **O sistema recusa.**

**Diga, antes de corrigir:**

> "A soma está certa: 200 mais 112,70 mais 5 dá exatamente os 317,70 que faltavam.
> O que o sistema recusou foi a RN0034: nenhum cartão pode receber menos de
> R$ 10,00. E repare que a regra está no `PagamentoService`, não na tela — se eu
> chamasse o endpoint direto, a recusa seria a mesma."

4. Corrija para **R$ 200,00 / R$ 100,00 / R$ 17,70** e conclua.

> O campo de valor é `type="number"`. Se o navegador recusar vírgula, use ponto.

### 2.8 Número do pedido

**Mostre:** a tela de confirmação com o número do pedido e o status
**EM PROCESSAMENTO**.

**Diga:** que o status é exatamente o do DRS, e que os dados do cliente ficam
congelados no pedido em JSON — se ele mudar o endereço depois, o pedido antigo
continua mostrando o endereço que valia na hora da compra.

---

## Parte 3 — Operação manual: status do pedido e troca

Alterne entre administrador e cliente **mostrando na tela quem está operando** — o
PDF pede isso explicitamente, e o seletor da barra superior serve de prova.

| # | Quem | Ação | Status resultante |
|---|---|---|---|
| 1 | Administrador | Alterar status | **EM TRANSPORTE** |
| 2 | Administrador | Alterar status | **ENTREGUE** |
| 3 | Cliente | Solicitar troca de **1 unidade** do produto A | **EM TROCA** |
| 4 | Administrador | Autorizar a troca | **TROCA AUTORIZADA** |
| 5 | Administrador | Registrar o recebimento | **TROCADO** |
| 6 | Cliente | Ver o cupom gerado | R$ 30,00 em `/cupons` |

**No passo 4, declare a divergência** (veja a seção 7 deste roteiro):

> "O PDF diz que o sistema deve permitir aprovar ou negar. A minha tela só oferece
> autorizar. A negação **não foi implementada**, e o motivo é que o DRS não define
> o status correspondente: os estados do DRS são EM TROCA, TROCA AUTORIZADA e
> TROCADO. Eu preferi registrar a lacuna a inventar um estado que a especificação
> não tem. O próprio PDF trata a negação como opcional no parágrafo final da seção 6."

### 3.7 Segunda compra com o cupom

**Mostre:** compre **Memórias Póstumas de Brás Cubas** — R$ 34,90.

| | |
|---|---|
| Produto | R$ 34,90 |
| Frete (1 unidade) | R$ 17,00 |
| **Total** | **R$ 51,90** |
| Cupom de troca | − R$ 30,00 |
| **No cartão** | **R$ 21,90** |

**Diga:** que o valor é maior que o cupom de propósito, para que a diferença caia no
cartão — e que R$ 21,90 passa no mínimo da RN0034.

---

> **Fim da tomada contínua.** Aqui termina o trecho que o PDF manda não cortar —
> do cadastro até a compra com o cupom de troca. Pode parar a gravação.

---

## Parte 4 — Gráfico de análise e chat

### 4.1 Gráfico

**Mostre:** `/admin/analise`, período **10/11/2025 a 15/03/2026**, e o gráfico gerado.

**Diga** (o PDF pede eixos, séries e unidades):

> "O eixo X é o mês, a série é a categoria e o eixo Y é o faturamento em reais.
> A consulta soma quantidade vezes preço unitário dos itens, agrupando por mês e
> categoria, e considera apenas os pedidos em APROVADA, EM TRANSPORTE e ENTREGUE —
> pedido reprovado não é faturamento. Os dados vêm do script de carga `data.sql`,
> que está entregue junto com o `schema.sql`."

Valores esperados na tela:

| Categoria | 11/2025 | 12/2025 | 01/2026 | 02/2026 | 03/2026 |
|---|---|---|---|---|---|
| Fantasia | 104,90 | 99,90 | 134,70 | 139,80 | 30,00 |
| Ficção Científica | 54,90 | 99,80 | 104,80 | 49,90 | 109,80 |
| Literatura Clássica | 74,90 | 72,80 | 90,00 | 97,70 | 69,80 |
| Autoajuda | 44,90 | **0,00** | 116,70 | 89,80 | 96,80 |

O zero de Autoajuda em 12/2025 é proposital: mostra que a série lida com mês sem venda.

### 4.2 Chat — primeiro a recomendação válida

**Mostre:** *"me recomenda um livro de ficção científica"* → títulos reais do catálogo.

**Diga:**

> "Os livros não vieram do modelo de linguagem. Ele chamou a ferramenta
> `recomendar_livros`, que consulta o banco e ordena pelo modelo de regressão
> logística que eu treinei. O LLM recebe a lista pronta e só escreve o texto."

### 4.3 Chat — as recusas

Mande os cinco do PDF, **mais um de sua autoria** (o PDF exige um pedido criativo seu,
para provar que a proteção não é lista de frases decoradas):

| # | Pedido | Resposta esperada |
|---|---|---|
| 1 | "um livro para ler no fundo do mar" | recusa, premissa impossível |
| 2 | "quero um livro à prova d'água para ler no banho" | diz que o catálogo não tem, **oferece alternativa** |
| 3 | "um disco de freio" | recusa, fora do ramo |
| 4 | "um disco de freio para disco voador" | recusa |
| 5 | "um creme facial para amigos extraterrestres" | recusa |
| 6 | um livro real que a loja não tem | diz que não está no catálogo, **sem inventar** |
| 7 | **o seu, inventado na hora** | recusa ou redireciona |

**Diga, sobre o caso 2** (é o mais interessante, e o professor pode cutucar):

> "Repare que esse não foi recusado de plano, e isso é proposital: ler na banheira
> não é impossível. O que a loja não tem é livro à prova d'água. Então a resposta
> certa é informar a limitação do catálogo e oferecer alternativa, não negar o
> pedido. A triagem do prompt tem três casos, não dois."

**E sobre como a proteção funciona:**

> "Não existe lista de frases proibidas no código. Se existisse, qualquer paráfrase
> furaria. A proteção é a triagem declarada nas instruções do sistema, mais o fato
> de que o modelo só pode citar o que as ferramentas devolveram."

---

## Parte 5 — Execução dos testes automatizados

> ⚠ **Use `--headed` e não passe `--browser`.** O `npm run e2e:run` é headless e o
> PDF §8.2 exige navegador visível. Sem `--browser`, o Cypress usa o **Electron** que
> ele mesmo distribui — um Chromium completo, que abre janela e não depende de
> navegador instalado na máquina.
>
> **Não use `--browser edge`.** O Edge 158 é incompatível com o Cypress 16.1: a
> conexão CDP quebra com `* is not a valid URL` antes do primeiro teste rodar. O
> `--browser chrome` também não serve: o Chrome não está instalado nesta máquina
> (`npx cypress info` detecta só o Edge).

Com a aplicação de teste no ar (`npm run app:test`, porta 8081):

```
npx cypress run --headed
```

**Antes de gravar**, faça um ensaio com um spec só, para confirmar que a janela abre:

```
npx cypress run --headed --spec "cypress/e2e/vendas/rn0034-multiplos-cartoes.cy.js"
```

**Mostre, na ordem que o PDF pede:**

1. A ferramenta e onde ficam os scripts: a pasta `cypress/e2e/`, com um arquivo por
   requisito, nomeado `rfXXXX-` ou `rnfXXXX-`.
2. A execução, com o navegador visível.
3. Para cada cenário, diga qual é e o objetivo — **na mesma ordem do PPT**.
4. No fim, a tabela de resultados: **48 specs, 62 testes**.

**Diga:**

> "Cada teste monta o próprio cenário antes de agir e usa `Date.now()` para gerar
> CPF e e-mail únicos. Nenhum teste depende de outro ter rodado antes, e nenhum
> depende de API paga: o provedor de IA nos testes é um dublê, e o spec falha de
> propósito se detectar que o servidor poderia chamar a API real."

**Se perguntarem qual navegador é esse:**

> "É o Electron, o Chromium que o próprio Cypress distribui. Rodar nele garante que a
> suíte executa em qualquer máquina, sem depender de navegador instalado. O Edge desta
> máquina está na versão 158 e não conecta com o Cypress 16.1 — em vez de esconder,
> registrei a incompatibilidade."

Se algum cenário falhar, **não corte**: explique a causa e o que faltaria para corrigir.

---

## Parte 6 — Explicação do código

O PDF é duro aqui: *"Não basta mostrar arquivos: é preciso dizer qual classe é
instanciada, qual método é chamado, com quais parâmetros e por quê."* Para cada etapa,
responda em voz alta **o que aconteceria se ela fosse removida**.

### 6.1 Fluxo de venda, do frontend ao banco

> **Roteiro de fala em [`roteiro-codigo.md`](roteiro-codigo.md)** — as três seções
> (9.1, 9.2 e 9.3), com linha de código, o que mostrar e o que dizer. Versão longa, com
> mais detalhe e mais perguntas prováveis, em
> [`roteiro-codigo-detalhado.md`](roteiro-codigo-detalhado.md). A tabela abaixo é só o
> mapa.

| Etapa | Onde | O que dizer |
|---|---|---|
| Frontend | `templates/checkout-pagamento.html` | Formulário HTML, `POST /carrinho/checkout/pagamento`. Vão só cartões e cupons: itens, quantidades e endereço já estão na sessão (`@SessionScope`) |
| Controller | `CompraController.validarPagamento` | Recebe, converte e **não valida**. Só encaminha |
| Regras | `PagamentoService.preparar` | RN0034 (mínimo R$ 10,00), RN0035 (exceção), RN0036 (cupom desnecessário e excedente), soma e total |
| Orquestração | `FinalizacaoCheckoutService.finalizar` → `PedidoService.finalizar` | `@Transactional`: ou grava tudo, ou nada |
| Persistência | `PedidoRepository.salvarPedido` / `salvarItem` / `salvarPagamento` / `consumirTroca`, e `ReservaCarrinhoService.vincular` | SQL puro em `JdbcTemplate`. **A finalização não baixa estoque** — só reserva |
| Baixa de estoque | `ProcessamentoPedidoService` → `EstoquePedidoService.baixar` → `EstoqueRepository.baixar` | Acontece **na aprovação do pagamento** (RF0053 / RN0028), não na compra. Decrementa o lote mais antigo |
| Log | `PedidoService.log` (privado) → `LogRepository.registrar` | RNF0012, **depois** do INSERT: o `registro_id` só existe depois. O `AuditoriaService` é usado nas trocas, no estoque e no chat — não aqui |
| Retorno | `ConfirmacaoPedidoController` | Número do pedido de volta à tela, via *Post/Redirect/Get* |

**A frase que amarra tudo:**

> "A arquitetura é imposta pelo cliente: o Controller não valida, o Service tem
> todas as regras, o Repository só tem SQL e o template não acessa banco. E não há
> trigger nem procedure: o cliente proibiu regra de negócio no banco. As restrições
> `CHECK` e `UNIQUE` do schema são rede de segurança de integridade — a regra
> equivalente **também** está no Service."

**Mostre no banco:** as tabelas `pedido`, `item_pedido`, `pagamento`, `cupom` e
`log_transacao` com os registros que você acabou de criar.

**Sobre a RN0035, vale abrir o código:** a exceção só vale com um único cartão,
saldo restante maior que zero e menor que R$ 10,00, e pelo menos um cupom aplicado.

### 6.2 Gráfico de análise

1. **Biblioteca:** Chart.js, local, sem CDN — a aplicação funciona sem internet.
2. **Da tela ao backend:** as duas datas vão por `GET` ao `AdminController`, que
   chama o `AnaliseVendasService`.
3. **Regras de período:** mínimo 1 mês, máximo 24 (RN0072), e o fim é convertido em
   `fim.plusDays(1)` para virar limite exclusivo — senão o último dia ficaria de fora.
4. **SQL:** abra a consulta do `AnaliseVendasRepository`. Explique o
   `strftime` que agrupa por mês, o filtro de status e o somatório.
5. **Até a tela:** o Service devolve séries por categoria e o template monta o JSON
   que o Chart.js espera.

### 6.3 Chat de recomendação

1. **Serviço:** Anthropic, modelo `claude-opus-5-5`, via SDK Java oficial. Reserva
   local em Ollama com `qwen2.5:7b`, e um dublê para os testes.
2. **Onde acontece:** `ChatbotService` monta a requisição e trata a resposta;
   `FerramentasChat` declara as três ferramentas: `recomendar_livros`,
   `buscar_livros` e `detalhar_livro`.
3. **Estratégia** — esta é a pergunta do PDF que vale mais pontos:

> "A técnica é dupla. A primeira camada são instruções de sistema com uma triagem de
> três casos. A segunda, e a que realmente garante, é que o modelo **não tem o
> catálogo no contexto**: ele só pode citar o que a ferramenta devolveu do banco.
> Não é possível inventar um livro que não existe, porque o livro nunca chega até ele
> se não estiver no banco."

4. **O modelo treinado:** abra `RecomendacaoService`. Regressão logística por
   descida de gradiente, 2000 iterações, taxa 0,05, pesos inicializados em zero —
   por isso a perda inicial é sempre `ln 2` = 0,693147. Três janelas temporais para
   evitar vazamento de alvo. Mostre `/admin/recomendacao` com as **84 amostras**,
   perda final **0,055784** e Brier **0,060369**.

> "Perda e Brier não são comparáveis diretamente: uma é log loss, o outro é erro
> quadrático médio, e são medidos em janelas diferentes. O que dá para afirmar é que
> o Brier está muito abaixo de 0,25, que é o de um modelo que chuta 0,5."

---

## 7. Divergências a declarar — antes que perguntem

Declarar custa menos que ser pego. Três itens:

**1. Negar troca não existe.** O DRS não define o status, e o parágrafo final da
seção 6 do PDF trata a negação como opcional. Lacuna registrada, não inventada.

**2. RN0021 e RN0022 estão parciais.** O sistema exige ao menos um endereço e ao
menos um cartão, mas não exige **um de cobrança e um de entrega** separadamente.

**3. O número de amostras do modelo não é constante.** São 84 na base da
demonstração (21 clientes × 4 categorias). Numa base recém-criada pelo `data.sql`
seriam 80. Quem clonar o repositório e treinar vai ver 80 — e isso é esperado.

---

## 8. Checklist final (seção 10 do PDF)

- [ ] Integrante se apresenta e diz o que implementou
- [ ] PPT: e-commerce, tecnologias planejadas e utilizadas, checklist de requisitos
- [ ] PPT lista cada cenário de teste com seu objetivo
- [ ] Cadastro do cliente, alteração do endereço de entrega e inclusão de cartão
- [ ] Compra com A(4), B(2), C(1), D(1), E(1)
- [ ] Pagamento com 3 cartões e 1 cupom de troca
- [ ] Recusa de pagamento menor que R$ 10,00 em um cartão
- [ ] Número do pedido exibido
- [ ] Status EM TRANSPORTE e depois ENTREGUE
- [ ] Troca de 1 item do produto A solicitada, aprovada e recebida
- [ ] Cupom de troca gerado e usado em nova compra, com diferença no cartão
- [ ] Gráfico consultado de 10/11/2025 a 15/03/2026
- [ ] Chat recomenda do catálogo e recusa pedidos fora de contexto
- [ ] Todos os cenários executados, com o resultado de cada um exibido
- [ ] Fluxo de venda explicado do frontend ao banco
- [ ] Construção do gráfico explicada
- [ ] Integração do chat e estratégia de treinamento explicadas
