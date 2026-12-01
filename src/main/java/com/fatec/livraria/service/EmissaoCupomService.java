package com.fatec.livraria.service;

import com.fatec.livraria.model.Cliente;
import com.fatec.livraria.repository.ClienteRepository;
import com.fatec.livraria.repository.PedidoRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Emissão administrativa de cupom de troca.
 *
 * O RF0045 gera cupom somente depois do recebimento de uma troca, e a RN0036
 * somente a partir do excedente de cupons em uma compra. Nenhum dos dois serve
 * para um cliente recém-cadastrado, que ainda não comprou nada — e é esse o
 * cenário exigido na demonstração da entrega final. Esta é a terceira origem
 * possível de um cupom de troca, feita por ação explícita do administrador e
 * registrada no log de transações.
 */
@Service
public class EmissaoCupomService {

    private static final String VALOR_INVALIDO =
        "Informe um valor monetário válido, com até duas casas decimais.";

    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final AuditoriaService auditoria;
    private final UsuarioAtual usuario;
    private final Clock relogio;
    private final int validadeDias;

    public EmissaoCupomService(
            PedidoRepository pedidos,
            ClienteRepository clientes,
            AuditoriaService auditoria,
            UsuarioAtual usuario,
            Clock relogio,

            @Value("${livraria.cupom-troca.validade-dias:30}")
            int validadeDias) {

        this.pedidos = pedidos;
        this.clientes = clientes;
        this.auditoria = auditoria;
        this.usuario = usuario;
        this.relogio = relogio;
        this.validadeDias = validadeDias;
    }

    @Transactional
    public Long emitirCupomDeTroca(Long clienteId, String valorInformado) {
        usuario.exigirAdministrador();

        List<String> erros = new ArrayList<>();

        if (clienteId == null) {
            erros.add("Informe o cliente que receberá o cupom.");
            rejeitar(erros);
        }

        Cliente cliente = clientes.buscarPorId(clienteId);

        if (cliente == null) {
            erros.add("Cliente não encontrado.");
        } else if (!cliente.isAtivo()) {
            erros.add("Cliente inativo não pode receber cupom.");
        }

        BigDecimal valor = valor(valorInformado, erros);

        rejeitar(erros);

        LocalDate validade = hoje().plusDays(validadeDias);

        // O prefixo distingue a origem administrativa das demais no relatório
        // de cupons, sem precisar inspecionar pedido_origem_id.
        String codigo = "TROCA-ADM-" + UUID.randomUUID();

        Long cupomId = pedidos.salvarCupomTrocaAdministrativo(
            codigo,
            clienteId,
            valor,
            validade
        );

        // RNF0012: depois do INSERT, porque o registro_id só existe agora.
        auditoria.registrar(
            "INSERT",
            "cupom",
            cupomId,
            Map.of(
                "tipo", "TROCA",
                "origem", "EMISSAO ADMINISTRATIVA",
                "codigo", codigo,
                "clienteId", clienteId,
                "valor", valor,
                "validade", validade.toString()
            )
        );

        return cupomId;
    }

    private BigDecimal valor(String informado, List<String> erros) {
        if (informado == null
                || !informado.trim().matches(
                    "[0-9]+(?:[.,][0-9]{1,2})?")) {

            erros.add(VALOR_INVALIDO);
            return null;
        }

        BigDecimal valor = new BigDecimal(
            informado.trim().replace(',', '.')
        );

        if (valor.signum() <= 0) {
            erros.add("O valor do cupom deve ser maior que zero.");
            return null;
        }

        return valor;
    }

    private LocalDate hoje() {
        return LocalDate.ofInstant(
            relogio.instant(),
            ZoneId.systemDefault()
        );
    }

    private void rejeitar(List<String> erros) {
        if (!erros.isEmpty()) {
            throw new ValidacaoException(erros);
        }
    }
}
