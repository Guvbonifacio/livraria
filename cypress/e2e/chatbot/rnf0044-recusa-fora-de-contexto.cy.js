// RNF0044 - Pedido fora do contexto da loja.
//
// O que este teste prova: a aplicacao nunca anexa livros do catalogo a uma
// resposta que nao veio da ferramenta de recomendacao. A triagem semantica
// (recusar "ler no fundo do mar") e julgamento do LLM e esta declarada no
// INSTRUCOES do ChatbotService; o provedor falso usado nos testes nao julga
// semantica, e por isso NAO e aqui que ela e verificada. O que esta coberto
// aqui e o caminho da linha 87 do ChatbotService: resposta final sem chamada
// de ferramenta, gravada e exibida sem recomendacao vinculada.
describe('RNF0044 - Recusa de pedido fora de contexto', () => {
  beforeEach(() => {
    cy.task('chatbot:preparar');
    cy.request({ method: 'POST', url: '/sessao/perfil', form: true, body: { perfil: 'ADMIN' } });
    cy.request('POST', '/admin/recomendacao/treinar');
    cy.request({ method: 'POST', url: '/sessao/perfil', form: true, body: { perfil: 'CLIENTE' } });
    cy.visit('/');
    // Falha ANTES de enviar mensagens se o servidor puder chamar uma API real.
    cy.get('[data-cy="chat-configuracao"]').should('have.attr', 'data-modo', 'falso');
    cy.get('[data-cy="abrir-chat"]').click();
    cy.get('[data-cy="painel-chat"]').should('have.class', 'show').and('not.have.class', 'collapsing');
  });

  it('nao vincula livros do catalogo a um pedido que a loja nao atende', () => {
    cy.get('[data-cy="texto-chat"]').type('quero um disco de freio para disco voador');
    cy.get('[data-cy="enviar-chat"]').click();

    cy.get('[data-cy="mensagem-chat"][data-papel="ASSISTENTE"]').last()
      .find('[data-cy="livro-recomendado"]').should('not.exist');

    cy.get('[data-cy="livro-recomendado"]').should('not.exist');
  });

  it('resposta sem recomendacao nao oferece voto de preferencia indevido', () => {
    cy.get('[data-cy="texto-chat"]').type('um creme facial para amigos extraterrestres');
    cy.get('[data-cy="enviar-chat"]').click();

    // A resposta existe, foi gravada e esta atribuida a um provedor.
    cy.get('[data-cy="mensagem-chat"][data-papel="ASSISTENTE"]').last()
      .should('exist');

    cy.get('[data-cy="provedor-chat"]').last().should('contain.text', 'FALSO');

    // Sem livro vinculado, o voto e so qualidade da resposta: nao ha
    // preferencia de categoria para alimentar o treinamento (RN da letra d).
    cy.get('[data-cy="livro-recomendado"]').should('not.exist');
  });
});
