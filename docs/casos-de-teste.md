# Casos de teste automatizados

**48 arquivos · 62 cenários · 0 falhas.** Ferramenta: Cypress, contra a aplicação
real na porta 8081 (banco `e2e.db`), isolada do banco da demonstração.

Os cenários estão **na ordem em que o Cypress os executa** (alfabética pelo caminho
do arquivo). É a mesma ordem que deve constar no PPT e ser narrada no vídeo.

Cada arquivo cobre um requisito e é nomeado por ele. Cada cenário monta o próprio
cenário antes de agir e usa `Date.now()` para gerar CPF e e-mail únicos — nenhum
teste depende de outro ter rodado antes.

---

## Análise de vendas — 11 cenários

1. **Cenário:** acessar a tela de análise alternando entre os perfis ADMIN e CLIENTE.
   **Objetivo:** verificar que a autorização está no Service e que o perfil CLIENTE é
   recusado mesmo em acesso direto (RF0055).
2. **Cenário:** alterar as datas no formulário e consultar de novo.
   **Objetivo:** verificar que o período informado altera o resultado (RF0056).
3. **Cenário:** informar data final anterior à inicial.
   **Objetivo:** verificar que o sistema recusa e preserva os campos preenchidos (RF0056).
4. **Cenário:** selecionar Fantasia e Ficção Científica simultaneamente.
   **Objetivo:** verificar a comparação entre categorias e seus totais (RF0057).
5. **Cenário:** selecionar apenas Literatura Clássica.
   **Objetivo:** verificar o total de uma única categoria isolada (RF0057).
6. **Cenário:** informar intervalo menor que 1 mês e depois maior que 24 meses.
   **Objetivo:** verificar os limites mínimo e máximo do período (RN0072).
7. **Cenário:** consultar um período em que Autoajuda não vendeu em fevereiro.
   **Objetivo:** verificar que o mês sem venda vale R$ 0,00 e a linha permanece
   contínua (RN0073).
8. **Cenário:** incluir uma compra REPROVADA no período consultado.
   **Objetivo:** verificar que ela fica fora dos totais (RN0074).
9. **Cenário:** aprovar, despachar e entregar uma compra, conferindo o acréscimo.
   **Objetivo:** verificar que os três status contabilizam no gráfico (RN0074).
10. **Cenário:** medir o tempo até a tela de análise ficar pronta.
    **Objetivo:** verificar resposta em até 1 segundo (RNF0011).
11. **Cenário:** renderizar o gráfico do período.
    **Objetivo:** verificar linhas, etiquetas mensais e valores em reais (RNF0043).

## Administração — 11 cenários

12. **Cenário:** cliente tenta acessar a administração e inativar por POST direto.
    **Objetivo:** verificar que a autorização não depende da tela (RF0023).
13. **Cenário:** administrar e voltar ao perfil cliente.
    **Objetivo:** verificar que o perfil é estado de sessão e não altera o banco (RF0023).
14. **Cenário:** enviar perfil inválido e abrir nova sessão.
    **Objetivo:** verificar que perfil inválido é rejeitado e que a administração não
    vaza para outra sessão (RF0023).
15. **Cenário:** abrir a tela de análise antes da primeira consulta.
    **Objetivo:** verificar que nenhum dado é inventado antes de filtrar (RF0055).
16. **Cenário:** consultar um período com vendas.
    **Objetivo:** verificar que os valores exibidos são os reais do banco (RF0055).
17. **Cenário:** consultar um período sem vendas.
    **Objetivo:** verificar que a ausência é informada e os zeros reais preservados (RF0055).
18. **Cenário:** enviar filtros inválidos.
    **Objetivo:** verificar que a validação aparece sem substituir os dados (RF0055).
19. **Cenário:** filtrar uma só categoria.
    **Objetivo:** verificar que ela mantém a cor da série (RF0055).
20. **Cenário:** desmarcar todas as categorias.
    **Objetivo:** verificar que "nenhuma" não é tratado como "todas" (RF0055).
21. **Cenário:** exportar os dados do gráfico com filtros aplicados.
    **Objetivo:** verificar que o CSV traz os mesmos valores, com BOM e formato
    brasileiro (RF0058).
22. **Cenário:** exportar um período sem vendas.
    **Objetivo:** verificar que o zero real é exportado (RF0058).
23. **Cenário:** tentar exportar antes de aplicar filtros válidos.
    **Objetivo:** verificar que o download não é oferecido (RF0058).
24. **Cenário:** tentar exportar com o perfil CLIENTE.
    **Objetivo:** verificar a recusa por autorização (RF0058).
25. **Cenário:** medir cinco respostas HTTP completas da consulta.
    **Objetivo:** verificar que cada uma responde em até 1000 ms (RNF0011).

## Chatbot de recomendação — 6 cenários

26. **Cenário:** buscar livros pelo chat, incluindo um título sem estoque.
    **Objetivo:** verificar que o catálogo real é consultado e que a indisponibilidade
    é informada em vez de recomendada (RNF0044).
27. **Cenário:** perguntar o autor de um livro do catálogo.
    **Objetivo:** verificar que a resposta vem da ferramenta de detalhe e traz o autor
    correto, sem invenção (RNF0044).
28. **Cenário:** marcar e desmarcar preferências de categoria.
    **Objetivo:** verificar que cada mudança grava um evento novo sem alterar os
    anteriores — o histórico é a base do treinamento (RNF0044).
29. **Cenário:** pedir uma recomendação e votar na resposta.
    **Objetivo:** verificar que o modelo treinado é usado, o histórico é preservado e
    o voto é registrado uma única vez (RNF0044).
30. **Cenário:** pedir um produto que a loja não vende.
    **Objetivo:** verificar que nenhum livro do catálogo é vinculado a uma resposta que
    não veio da ferramenta de recomendação (RNF0044).
31. **Cenário:** receber resposta sem recomendação vinculada.
    **Objetivo:** verificar que não é oferecido voto de preferência indevido, que
    contaminaria o treinamento (RNF0044).

## Cadastro de clientes — 11 cenários

32. **Cenário:** cadastrar um cliente com todos os dados válidos.
    **Objetivo:** verificar que o cadastro é gravado e aparece na consulta (RF0021).
33. **Cenário:** alterar os dados pessoais de um cliente existente.
    **Objetivo:** verificar que a alteração é gravada sem afetar a senha (RF0022).
34. **Cenário:** inativar um cliente.
    **Objetivo:** verificar que ele é inativado e não excluído (RF0023).
35. **Cenário:** consultar cliente por filtro de nome.
    **Objetivo:** verificar a consulta por campo de identificação (RF0024).
36. **Cenário:** trocar o cartão preferencial, remover o preferencial e tentar remover
    o último cartão.
    **Objetivo:** verificar que a preferência migra e que o último cartão é protegido
    (RF0027).
37. **Cenário:** alterar apenas a senha.
    **Objetivo:** verificar que a senha muda sem exigir a edição dos demais dados (RF0028).
38. **Cenário:** informar a senha atual incorreta.
    **Objetivo:** verificar que a senha existente não é alterada (RF0028).
39. **Cenário:** cadastrar um cliente e abrir o histórico administrativo.
    **Objetivo:** verificar que o INSERT foi registrado no log de transação (RNF0012).
40. **Cenário:** tentar cadastrar com senha fraca.
    **Objetivo:** verificar a exigência de 8 caracteres, maiúscula, minúscula e
    caractere especial (RNF0031).
41. **Cenário:** digitar confirmação diferente da senha.
    **Objetivo:** verificar que o cadastro é recusado (RNF0032).
42. **Cenário:** adicionar um segundo endereço e tentar remover o último.
    **Objetivo:** verificar que endereços são alterados sem editar os demais dados e
    que o último é protegido (RNF0034 e RF0026).

## Vendas, pagamento e troca — 23 cenários

43. **Cenário:** adicionar dois livros ao carrinho e alterar a quantidade.
    **Objetivo:** verificar que os totais são recalculados (RF0031).
44. **Cenário:** cadastrar endereço e cartão novos durante a compra.
    **Objetivo:** verificar que ambos são incorporados ao perfil e usados no pedido
    (RF0035 e RF0036).
45. **Cenário:** comprar com endereço e cartão já cadastrados.
    **Objetivo:** verificar o fluxo completo até o pedido EM PROCESSAMENTO (RF0038).
46. **Cenário:** despachar uma compra aprovada.
    **Objetivo:** verificar o status EM TRANSPORTE sem nova baixa de estoque (RF0039).
47. **Cenário:** confirmar a entrega.
    **Objetivo:** verificar o status ENTREGUE sem alterar estoque ou pagamentos (RF0040).
48. **Cenário:** solicitar a troca de um item da compra.
    **Objetivo:** verificar que o pedido de troca é gerado com status EM TROCA
    (RF0041 e RN0041).
49. **Cenário:** solicitar a troca da compra inteira.
    **Objetivo:** verificar que a compra integral também gera status EM TROCA
    (RF0041 e RN0041).
50. **Cenário:** autorizar uma troca integral.
    **Objetivo:** verificar o status TROCA AUTORIZADA e que o cliente é notificado uma
    única vez (RF0042, RF0043 e RN0046).
51. **Cenário:** registrar o recebimento com reentrada em estoque, duas vezes.
    **Objetivo:** verificar o status TROCADO, a reentrada e o bloqueio de duplicidade
    (RF0044, RN0042 e RF0054).
52. **Cenário:** registrar o recebimento sem reentrada.
    **Objetivo:** verificar que o cupom de troca é emitido e disponibilizado ao cliente
    (RF0045).
53. **Cenário:** ter o pagamento reprovado pela operadora.
    **Objetivo:** verificar que o estoque é preservado e os itens desbloqueados (RN0028).
54. **Cenário:** adicionar e depois alterar a quantidade acima do estoque.
    **Objetivo:** verificar a recusa nos dois momentos (RN0031).
55. **Cenário:** reduzir o estoque entre a adição ao carrinho e a finalização.
    **Objetivo:** verificar que a quantidade é ajustada, o cliente notificado e o pedido
    só gravado após nova confirmação (RN0032).
56. **Cenário:** esgotar o estoque de um item do carrinho.
    **Objetivo:** verificar que o item é removido, o alerta exibido e nenhum pedido é
    criado com o carrinho vazio (RN0032).
57. **Cenário:** pagar com dois cartões, um deles abaixo de R$ 10,00.
    **Objetivo:** verificar a recusa e, em seguida, o aceite de R$ 10,00 mais R$ 37,00
    (RN0034).
58. **Cenário:** pagar R$ 47,00 com um cupom de R$ 42,00 e R$ 5,00 no cartão.
    **Objetivo:** verificar a exceção ao mínimo quando há cupom aplicado (RN0035).
59. **Cenário:** aplicar R$ 55,00 em cupons numa compra de R$ 47,00.
    **Objetivo:** verificar que o excedente gera um cupom de troca de R$ 8,00 (RN0036).
60. **Cenário:** aprovar o pagamento com um cartão.
    **Objetivo:** verificar o status APROVADA, a baixa no estoque e a liberação do
    bloqueio (RN0038).
61. **Cenário:** tentar solicitar troca de uma compra ainda EM PROCESSAMENTO.
    **Objetivo:** verificar que a tela e o POST direto são bloqueados (RN0043).
62. **Cenário:** deixar a reserva do carrinho expirar.
    **Objetivo:** verificar que todos os prazos são renovados pelo último item, que o
    cliente é avisado 5 minutos antes, que os itens expirados são removidos e
    desbloqueados e que precisam ser readicionados (RN0044, RN0045 e RNF0042).

---

## Cobertura por requisito

| Requisito | Cenários |
|---|---|
| RF0021, RF0022, RF0023, RF0024, RF0026, RF0027, RF0028 | 32–38, 42 e 12–14 |
| RF0031, RF0035, RF0036, RF0038 | 43–45 |
| RF0039, RF0040 | 46, 47 |
| RF0041 a RF0045, RF0054 | 48–52 |
| RF0055 a RF0058 | 1–5, 15–24 |
| RN0028, RN0031, RN0032 | 53–56 |
| RN0034, RN0035, RN0036, RN0038 | 57–60 |
| RN0041, RN0042, RN0043, RN0046 | 48–51, 61 |
| RN0044, RN0045 | 62 |
| RN0072, RN0073, RN0074 | 6–9 |
| RNF0011, RNF0012 | 10, 25, 39 |
| RNF0031, RNF0032, RNF0034 | 40–42 |
| RNF0042, RNF0043 | 62, 11 |
| RNF0044 (recomendação) | 26–31 |

**Requisitos sem cenário automatizado.** Os de cadastro de livros e entrada em
estoque, que não foram implementados (ver `checklist-requisitos.md`), e os que não
têm comportamento observável pela interface: RNF0013 (script de domínios), RNF0021 e
RNF0035 (códigos únicos, garantidos por restrição de schema) e RNF0033 (senha
criptografada, verificada por teste JUnit e não por Cypress).

Além destes 62 cenários Cypress, a suíte JUnit tem **129 testes** cobrindo as regras
em nível de Service, inclusive as que não têm tela: autorização administrativa,
emissão de cupom, contexto de sessão e o treinamento do modelo de recomendação.
