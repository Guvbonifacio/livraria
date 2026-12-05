# Checklist de requisitos — DRS v0.7

Fonte: `DRS_LES_2_2026.docx` v0.7. Identificadores exatamente como o DRS os escreve.
Cada situação foi **verificada contra o código**, não declarada de memória.

| | Implementado | Parcial | Não implementado | Total |
|---|---|---|---|---|
| **RF** | 29 | 1 | 7 | **37** |
| **RN** | 25 | 6 | 8 | **39** |
| **RNF** | 13 | 3 | 0 | **16 linhas · 15 códigos** |
| **Total** | **67** | **10** | **15** | **92 linhas · 91 códigos** |

São **91 códigos distintos em 92 linhas**: o `RNF0044` aparece duas vezes porque o
DRS usa esse mesmo identificador para dois requisitos diferentes. Contar 91 linhas
seria esconder um dos dois.

> Três observações sobre o próprio DRS, registradas e não resolvidas por suposição:
> o identificador `RNF0044` nomeia **dois requisitos distintos** (formatação monetária
> do gráfico e recomendação com IA generativa); o `RNF0064` está na tabela de regras
> de negócio; e a `RN0074` cita o status "EM TRÂNSITO", que não existe no DRS.

---

## Requisitos Funcionais

### Cadastro de Livros

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF0011 | Cadastrar livro | Não implementado | Não há tela nem serviço de cadastro. O catálogo é populado pelo script de carga `data.sql`. O escopo priorizou os CDUs avaliados no semestre: cliente, vendas, análise e recomendação |
| RF0012 | Inativar cadastro de livro | Não implementado | A coluna `livro.ativo` existe e é respeitada na consulta, mas não há ação que a altere |
| RF0013 | Inativar livro automaticamente | Não implementado | Depende do RF0012 e do parâmetro de valor mínimo, que não existe |
| RF0014 | Alterar cadastro de livro | Não implementado | Nenhum `UPDATE livro` no código |
| RF0015 | Consulta de livros | **Parcial** | `CatalogoController` filtra por busca textual e categoria, combináveis. O DRS pede todos os campos de identificação como filtro |
| RF0016 | Ativar cadastro de livros | Não implementado | Depende do RF0012 |

### Cadastro de Clientes

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF0021 | Cadastrar cliente | Implementado | `ClienteService.cadastrar` |
| RF0022 | Alterar cliente | Implementado | O `UPDATE` nunca toca `senha_hash` |
| RF0023 | Inativar cadastro de cliente | Implementado | `POST /admin/clientes/{id}/inativar` |
| RF0024 | Consulta de clientes | Implementado | Filtro por nome, CPF e e-mail, isolados ou combinados |
| RF0025 | Consulta de transações | Implementado | Log de transações no detalhe do cliente |
| RF0026 | Cadastro de endereços de entrega | Implementado | Vários endereços, cada um com apelido |
| RF0027 | Cadastro de cartões de crédito | Implementado | Vários cartões, com preferencial (`definirCartaoPreferencial`) |
| RF0028 | Alteração apenas de senha | Implementado | `ClienteService.alterarSenha`, exige a senha atual |

### Gerenciar Vendas Eletrônicas

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF0031 | Gerenciar carrinho de compra | Implementado | Adicionar, alterar, excluir e visualizar |
| RF0032 | Definir quantidade de itens | Implementado | Editável na adição e na visualização |
| RF0033 | Realizar compra | Implementado | |
| RF0034 | Calcular frete | Implementado | `FreteService`: base por UF mais valor por unidade |
| RF0035 | Selecionar endereço de entrega | Implementado | Endereço existente ou novo, com incorporação ao perfil |
| RF0036 | Selecionar forma de pagamento | Implementado | Cartão existente ou novo, mais cupons |
| RF0037 | Uso de cupom para pagamento | Implementado | Cupons de troca e promocionais com cartão |
| RF0038 | Finalizar compra | Implementado | Status resultante: EM PROCESSAMENTO |
| RF0039 | Despachar produtos para entrega | Implementado | Status: EM TRANSPORTE |
| RF0040 | Produtos entregues | Implementado | Status: ENTREGUE |
| RF0041 | Solicitar troca | Implementado | A partir da visualização de compras do cliente |
| RF0042 | Autorizar trocas | Implementado | Status: TROCA AUTORIZADA |
| RF0043 | Visualização de trocas | Implementado | `/admin/trocas` |
| RF0044 | Confirmar recebimento de itens | Implementado | Com decisão de retorno ao estoque |
| RF0045 | Gerar cupom de troca após recebimento | Implementado | Cupom disponibilizado ao cliente |

### Controle de estoque

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF0051 | Realizar entrada em estoque | Não implementado | Não há tela nem serviço de entrada. A carga inicial vem do `data.sql`; a única escrita em `item_estoque` no código é a reentrada por troca |
| RF0052 | Calcular valor de venda | Não implementado | A coluna `grupo_precificacao_id` existe no schema, mas não há cálculo de margem no código. Os preços vêm fixos do script de carga |
| RF0053 | Dar baixa em estoque | Implementado | `EstoqueRepository.baixar`, consumindo o lote mais antigo |
| RF0054 | Realizar reentrada em estoque | Implementado | `TrocaRepository`, no recebimento da troca |

### Análise

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF0055 | Analisar histórico de vendas | Implementado | Por categoria, com data de início e fim |
| RF0056 | Filtrar período de análise | Implementado | Validação de data de fim anterior à de início |
| RF0057 | Selecionar categorias para comparação | Implementado | Caixas de seleção múltipla no formulário |
| RF0058 | Exportar dados do gráfico | Implementado | CSV com BOM (`período;categoria;valor de venda`), abre direto no Excel |

---

## Requisitos Não Funcionais

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RNF0011 | Tempo de resposta até 1 s | **Parcial** | Atendido na prática — a suíte completa de 62 testes roda em 2 min 17 s — mas **não há medição formal por consulta**, que é o que o requisito pede |
| RNF0012 | Log de transação | **Parcial** | Data, hora e dados alterados são gravados em toda escrita, a partir do Service e dentro da transação. O **usuário responsável é um valor fixo**: o cliente dispensou autenticação, então não há usuário real a registrar. Lacuna registrada no CDU02 |
| RNF0013 | Script de cadastro de domínios | Implementado | `data.sql` insere categorias, bandeiras, grupos de precificação e demais domínios |
| RNF0021 | Código único de livro | Implementado | Chave primária mais `ISBN` único no schema |
| RNF0031 | Senha forte | Implementado | Mínimo 8 caracteres, maiúscula, minúscula e caractere especial |
| RNF0032 | Confirmação de senha | Implementado | Validada no cadastro e na alteração |
| RNF0033 | Senha criptografada | Implementado | BCrypt (`spring-security-crypto`) |
| RNF0034 | Alteração apenas de endereços | Implementado | Endereços alterados sem editar os demais dados |
| RNF0035 | Código único de cliente | Implementado | Chave primária mais CPF e e-mail únicos |
| RNF0042 | Apresentar itens retirados do carrinho | Implementado | Bloco "Produtos removidos por prazo expirado" no carrinho |
| RNF0043 | Gráfico de linhas | Implementado | Chart.js `type: 'line'`, X em mês/ano, Y em reais, uma linha por categoria |
| RNF0044 | Formatação monetária do eixo | Implementado | `toLocaleString('pt-BR', currency: 'BRL')` |
| RNF0044 | Recomendação com IA generativa | Implementado | *Mesmo identificador, requisito diferente.* Chatbot com `claude-opus-5-5`, três ferramentas sobre o catálogo e modelo de regressão logística treinado com vendas e votos |
| RNF0045 | Legenda do gráfico | Implementado | `legend: { position: 'bottom' }` |
| RNF0046 | Interatividade do gráfico | Implementado | Tooltip com o valor exato do ponto |
| RNF0064 | Data de entrada em estoque | **Parcial** | `item_estoque.data_entrada` é `NOT NULL` no schema, mas sem tela de entrada (RF0051) não há validação equivalente no Service |

---

## Regras de Negócio

### Cadastro de Livros

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RN0011 | Dados obrigatórios do livro | **Parcial** | Todos os campos existem e são `NOT NULL` no schema, e o `data.sql` os preenche. Sem tela de cadastro (RF0011), não há validação equivalente no Service |
| RN0012 | Associação com várias categorias | Implementado | Tabela `livro_categoria`; Duna e 1984 pertencem a duas categorias |
| RN0013 | Definir valor de venda pelo grupo | Não implementado | Depende do RF0052 |
| RN0014 | Validar margem de lucro | Não implementado | Depende do RF0052 e do RF0014 |
| RN0015 | Motivo de inativação | Não implementado | Depende do RF0012 |
| RN0016 | Motivo de inativação automática | Não implementado | Depende do RF0013 |
| RN0017 | Motivo de ativação | Não implementado | Depende do RF0016 |

### Cadastro de Clientes

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RN0021 | Ao menos um endereço de cobrança | **Parcial** | O Service exige ao menos **um** endereço, mas não exige que exista um do tipo cobrança |
| RN0022 | Ao menos um endereço de entrega | **Parcial** | Mesma causa da RN0021: falta a exigência por tipo |
| RN0023 | Composição do registro de endereços | Implementado | Tipo de residência, tipo de logradouro, logradouro, número, bairro, CEP, cidade, estado e país, todos obrigatórios; observações opcional |
| RN0024 | Composição do registro de cartões | Implementado | Número, nome impresso, bandeira e código de segurança. O **CVV é capturado e não persistido** (PCI DSS) |
| RN0025 | Bandeiras permitidas | Implementado | Validado contra as bandeiras registradas |
| RN0026 | Dados obrigatórios do cliente | **Parcial** | Todos presentes, menos a composição do telefone: o sistema guarda **um campo único**, e o DRS pede tipo, DDD e número separados |
| RN0027 | Ranking de cliente | Não implementado | Nenhum cálculo de ranking no código |
| RN0028 | Validar retorno da operadora | Implementado | A baixa só ocorre em compra efetivada; compra reprovada mantém e desbloqueia o item |

### Gerenciar Vendas Eletrônicas

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RN0031 | Validar estoque na adição | Implementado | Recusa quantidade acima do disponível |
| RN0032 | Validar estoque na compra | Implementado | Revalidação no checkout, com notificação e ajuste |
| RN0033 | Um cupom promocional por compra | Implementado | `PagamentoService` |
| RN0034 | Mínimo de R$ 10,00 por cartão | Implementado | Mensagem única, no Service |
| RN0035 | Cupons junto a cartão | Implementado | Exceção ao mínimo: um só cartão, saldo entre zero e R$ 10,00, com cupom aplicado |
| RN0036 | Gerar cupom de troca do excedente | Implementado | Inclui a recusa de cupom desnecessário |
| RN0037 | Validar forma de pagamento | Implementado | Cupons e operadora simulada |
| RN0038 | Status conforme aprovação | Implementado | APROVADA ou REPROVADA |
| RN0039 | Status para transporte | Implementado | EM TRANSPORTE |
| RN0040 | Status após entrega | Implementado | ENTREGUE |
| RN0041 | Gerar pedido de troca | Implementado | EM TROCA |
| RN0042 | Status após recebimento da troca | Implementado | TROCADO |
| RN0043 | Validação para solicitar troca | Implementado | Só pedidos ENTREGUE |
| RN0044 | Bloqueio de produtos | Implementado | Bloqueio na adição, prazo parametrizado (30 min) contado do último item, remoção e desbloqueio na expiração. O **aviso 5 minutos antes** existe: `ReservaCarrinhoService.processar` seleciona as reservas com `expiraEm().minusSeconds(300)` já alcançado e ainda não avisadas, grava a notificação e marca a flag `avisado` para não repetir |
| RN0045 | Retirar item do carrinho | Implementado | Todos os itens do produto desbloqueado saem do carrinho |
| RN0046 | Notificação de autorização de troca | Implementado | `AutorizacaoTrocaService` grava a notificação ao cliente |

### Controle de estoque

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RN0050 | Validar dados de entrada em estoque | Não implementado | Depende do RF0051 |
| RN0051 | Valor de item com custos diferentes | Não implementado | Depende do RF0052 |
| RN0061 | Quantidade de itens maior que zero | **Parcial** | Garantido por `CHECK` no schema; sem tela de entrada, não há regra equivalente no Service |
| RN0062 | Valor de custo obrigatório | **Parcial** | Garantido por `NOT NULL` no schema; mesma ressalva da RN0061 |

### Análise

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RN0071 | Granularidade mensal | Implementado | `strftime('%Y-%m', ...)` agrupando por mês e categoria |
| RN0072 | Período de 1 a 24 meses | Implementado | Validado no `AnaliseVendasService` |
| RN0073 | Categorias sem vendas valem R$ 0,00 | Implementado | A linha permanece contínua; visível em Autoajuda em 12/2025 |
| RN0074 | Status considerados no cálculo | Implementado | APROVADA, EM TRANSPORTE e ENTREGUE. O DRS cita "EM TRÂNSITO", status que não existe na sua própria lista — adotado EM TRANSPORTE |

---

## Resumo honesto para a apresentação

**O que não foi implementado, e por quê.** Quinze requisitos, concentrados em dois
grupos: **cadastro de livros** (RF0011 a RF0016 e RN0013 a RN0017) e **entrada em
estoque** (RF0051, RF0052, RN0050, RN0051). Nenhum dos dois foi objeto de CDU
avaliado no semestre; o esforço foi para cliente, vendas, análise e recomendação.
Os dados que esses cadastros produziriam vêm do script de carga, que é artefato
entregue. O único item isolado é a **RN0027 (ranking de cliente)**.

**Os dez parciais são de três tipos:**

1. **Regra garantida só no banco** — RN0011, RN0061, RN0062, RNF0064. A restrição
   existe no schema, mas a regra equivalente no Service não, porque a tela que a
   acionaria não foi construída.
2. **Regra implementada em grau menor que o pedido** — RF0015 (filtro parcial),
   RN0021 e RN0022 (exige endereço, não exige o tipo) e RN0026 (telefone em campo
   único).
3. **Impossível de cumprir integralmente pela decisão do cliente** — RNF0012: sem
   autenticação não existe usuário responsável a registrar.

**RNF0011** é o único caso em que o sistema provavelmente atende e falta **a prova**:
não houve medição formal de tempo de resposta por consulta.
