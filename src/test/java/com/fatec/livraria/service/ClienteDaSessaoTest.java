package com.fatec.livraria.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

/**
 * O contexto comercial da sessão. Antes destas correções
 * UsuarioAtual.getClienteId() devolvia 1 fixo, de modo que carrinho,
 * checkout, pedidos, cupons e conversas de qualquer visitante caíam na conta
 * do cliente 1 — e a demonstração exigida na entrega final, que começa com o
 * cadastro de um cliente novo, era impossível de fazer pela interface.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite::memory:",
    "spring.datasource.hikari.maximum-pool-size=1",
    "livraria.carrinho.agendamento-ativo=false"
})
@Sql("/cenario-checkout.sql")
class ClienteDaSessaoTest extends TesteComSessao {

    @Autowired UsuarioAtual usuario;
    @Autowired ClienteService clientes;
    @Autowired CupomClienteService cupons;
    @Autowired JdbcTemplate jdbc;
    @Autowired WebApplicationContext contexto;

    private MockMvc mvc;

    @BeforeEach
    void prepararCenario() {
        mvc = webAppContextSetup(contexto).build();

        jdbc.update("""
            INSERT INTO cliente (
                id, nome, genero, data_nascimento, cpf,
                telefone, email, senha_hash, ativo, perfil
            )
            VALUES
                (90, 'Cliente Novo', 'Outro', '1995-05-05',
                 '11144477735', '11988887777',
                 'novo@exemplo.test', 'hash', 1, 'CLIENTE'),
                (91, 'Cliente Desligado', 'Outro', '1990-01-01',
                 '12345678909', '11977776666',
                 'desligado@exemplo.test', 'hash', 0, 'CLIENTE')
            """);
    }

    @Test
    void sessaoNovaComecaNoClienteDeDemonstracao() {
        assertEquals(1L, usuario.getClienteId());
    }

    @Test
    void trocaPorHttpMudaOContextoComercialDaSessao() throws Exception {
        mvc.perform(
                post("/sessao/cliente")
                    .session(sessao)
                    .param("clienteId", "90")
            )
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));

        assertEquals(90L, usuario.getClienteId());
    }

    @Test
    void clienteInexistenteEInativoSaoRecusadosSemMudarASessao()
            throws Exception {

        mvc.perform(
                post("/sessao/cliente")
                    .session(sessao)
                    .param("clienteId", "4242")
            )
            .andExpect(status().isBadRequest());

        assertEquals(1L, usuario.getClienteId());

        mvc.perform(
                post("/sessao/cliente")
                    .session(sessao)
                    .param("clienteId", "91")
            )
            .andExpect(status().isBadRequest());

        assertEquals(1L, usuario.getClienteId());
    }

    @Test
    void servicoRejeitaClienteInvalidoComMensagemDeNegocio() {
        assertThrows(
            ValidacaoException.class,
            () -> clientes.assumirSessao(null)
        );

        assertThrows(
            ValidacaoException.class,
            () -> clientes.assumirSessao(4242L)
        );

        assertThrows(
            ValidacaoException.class,
            () -> clientes.assumirSessao(91L)
        );

        assertEquals(1L, usuario.getClienteId());
    }

    /**
     * A prova de que a troca alcança os serviços comerciais, e não só o
     * campo da sessão: o mesmo método passa a ler os cupons de outro dono.
     */
    @Test
    void contextoComercialSegueASessaoNaoOClienteUm() {
        jdbc.update("""
            INSERT INTO cupom (
                codigo, tipo, cliente_id, pedido_origem_id,
                valor_centavos, validade, ativo
            )
            VALUES ('TROCA-DO-CLIENTE-90', 'TROCA', 90, NULL,
                    5000, '2099-12-31', 1)
            """);

        assertTrue(
            cupons.listar().stream()
                .noneMatch(c -> "TROCA-DO-CLIENTE-90".equals(c.codigo())),
            "o cupom do cliente 90 não deve aparecer para o cliente 1"
        );

        clientes.assumirSessao(90L);

        assertTrue(
            cupons.listar().stream()
                .anyMatch(c -> "TROCA-DO-CLIENTE-90".equals(c.codigo())),
            "depois da troca, o cupom do cliente 90 deve aparecer"
        );
    }

    @Test
    void duasSessoesNaoCompartilhamOCliente() throws Exception {
        mvc.perform(
                post("/sessao/cliente")
                    .session(sessao)
                    .param("clienteId", "90")
            )
            .andExpect(status().is3xxRedirection());

        var outra = new MockHttpSession(contexto.getServletContext());

        // A outra sessão continua no cliente de demonstração: a página do
        // cadastro aponta para 1, não para 90.
        mvc.perform(get("/").session(outra))
            .andExpect(status().isOk())
            .andExpect(content().string(
                org.hamcrest.Matchers.containsString("/clientes/1\"")
            ));
    }
}
