package com.fatec.livraria.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Emissão administrativa de cupom de troca.
 *
 * O RF0045 emite cupom somente depois do recebimento de uma troca e a RN0036
 * somente a partir do excedente de cupons numa compra. Nenhuma das duas serve
 * ao cliente recém-cadastrado que a entrega final manda usar na primeira
 * compra, e é essa a lacuna que esta emissão cobre.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite::memory:",
    "spring.datasource.hikari.maximum-pool-size=1",
    "livraria.carrinho.agendamento-ativo=false",
    "livraria.cupom-troca.validade-dias=30"
})
@Sql("/cenario-checkout.sql")
class EmissaoCupomTest extends TesteComSessao {

    @Autowired EmissaoCupomService emissao;
    @Autowired CupomClienteService cupons;
    @Autowired ClienteService clientes;
    @Autowired UsuarioAtual usuario;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void prepararCenario() {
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
    void clienteNaoEmiteCupomNemQuandoChamaOServicoDireto() {
        assertThrows(
            AcessoAdministrativoException.class,
            () -> emissao.emitirCupomDeTroca(90L, "50,00")
        );

        assertEquals(
            0,
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM cupom WHERE tipo = 'TROCA'",
                Integer.class
            )
        );
    }

    @Test
    void administradorEmiteCupomDeTrocaSemPedidoDeOrigem() {
        usuario.simularPerfil("ADMIN");

        Long cupomId = emissao.emitirCupomDeTroca(90L, "50,00");

        assertNotNull(cupomId);

        assertEquals(
            "TROCA",
            jdbc.queryForObject(
                "SELECT tipo FROM cupom WHERE id = ?",
                String.class, cupomId
            )
        );

        assertEquals(
            5000,
            jdbc.queryForObject(
                "SELECT valor_centavos FROM cupom WHERE id = ?",
                Integer.class, cupomId
            )
        );

        assertEquals(
            90,
            jdbc.queryForObject(
                "SELECT cliente_id FROM cupom WHERE id = ?",
                Integer.class, cupomId
            )
        );

        // Não há compra anterior que o tenha gerado.
        assertNull(
            jdbc.queryForObject(
                "SELECT pedido_origem_id FROM cupom WHERE id = ?",
                Integer.class, cupomId
            )
        );

        assertEquals(
            1,
            jdbc.queryForObject(
                "SELECT ativo FROM cupom WHERE id = ?",
                Integer.class, cupomId
            )
        );
    }

    @Test
    void emissaoRegistraLogDeTransacao() {
        usuario.simularPerfil("ADMIN");

        Long cupomId = emissao.emitirCupomDeTroca(90L, "50,00");

        // RNF0012: o log existe, aponta para o registro criado e diz a origem.
        assertEquals(
            1,
            jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM log_transacao
                WHERE tabela = 'cupom'
                  AND registro_id = ?
                  AND operacao = 'INSERT'
                """,
                Integer.class, cupomId
            )
        );

        assertTrue(
            jdbc.queryForObject("""
                SELECT dados
                FROM log_transacao
                WHERE tabela = 'cupom' AND registro_id = ?
                """,
                String.class, cupomId
            ).contains("EMISSAO ADMINISTRATIVA")
        );
    }

    @Test
    void valorInvalidoOuNaoPositivoNaoGravaCupom() {
        usuario.simularPerfil("ADMIN");

        for (String valor : new String[] {
                null, "", "abc", "10,", "1,234", "-5,00", "0", "0,00"}) {

            assertThrows(
                ValidacaoException.class,
                () -> emissao.emitirCupomDeTroca(90L, valor),
                "deveria recusar o valor: " + valor
            );
        }

        assertEquals(
            0,
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM cupom WHERE tipo = 'TROCA'",
                Integer.class
            )
        );
    }

    @Test
    void clienteInexistenteOuInativoNaoRecebeCupom() {
        usuario.simularPerfil("ADMIN");

        assertThrows(
            ValidacaoException.class,
            () -> emissao.emitirCupomDeTroca(4242L, "50,00")
        );

        assertThrows(
            ValidacaoException.class,
            () -> emissao.emitirCupomDeTroca(91L, "50,00")
        );

        assertThrows(
            ValidacaoException.class,
            () -> emissao.emitirCupomDeTroca(null, "50,00")
        );

        assertEquals(
            0,
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM cupom WHERE tipo = 'TROCA'",
                Integer.class
            )
        );
    }

    @Test
    void cupomEmitidoApareceSomenteParaOSeuDono() {
        usuario.simularPerfil("ADMIN");
        emissao.emitirCupomDeTroca(90L, "50,00");
        usuario.simularPerfil("CLIENTE");

        assertTrue(
            cupons.listar().stream()
                .noneMatch(c -> "TROCA".equals(c.tipo())),
            "o cliente 1 não deve ver o cupom do cliente 90"
        );

        clientes.assumirSessao(90L);

        var doNovo = cupons.listar().stream()
            .filter(c -> "TROCA".equals(c.tipo()))
            .toList();

        assertEquals(1, doNovo.size());
        assertEquals("DISPONÍVEL", doNovo.get(0).situacao());
        assertEquals(0, doNovo.get(0).valor().compareTo(new java.math.BigDecimal("50.00")));
    }
}
