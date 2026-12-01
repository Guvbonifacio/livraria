package com.fatec.livraria.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

@Service
@SessionScope
public class UsuarioAtual {

    private String perfil = "CLIENTE";

    public synchronized String getPerfil() {
        return perfil;
    }

    public synchronized boolean isAdministrador() {
        return "ADMIN".equals(perfil);
    }

    public synchronized void simularPerfil(String perfil) {
        if (!List.of("CLIENTE", "ADMIN")
                .contains(perfil == null ? "" : perfil)) {

            throw new ValidacaoException(
                List.of(
                    "Perfil inválido. Selecione CLIENTE ou ADMIN."
                )
            );
        }

        // Lacuna: não há autenticação.
        // Esta troca é uma simulação explícita para demonstração,
        // assim como o retorno da OperadoraSimulada.
        // Não altera o perfil de nenhum cliente no banco.
        this.perfil = perfil;
    }

    public synchronized void exigirAdministrador() {
        if (!"ADMIN".equals(perfil)) {
            throw new AcessoAdministrativoException();
        }
    }

    public synchronized String getIdentificador() {
        return "usuario-teste (" + perfil + ")";
    }

    // Sem autenticação, o contexto comercial da sessão começa no cliente de
    // demonstração 1 e só muda por ação explícita: o cadastro recém-concluído
    // ou o seletor da barra superior. Esta classe guarda estado de sessão; a
    // validação de quem pode ser assumido fica no ClienteService, que tem o
    // repositório. Antes disto o valor era fixo em 1 e toda compra, troca,
    // cupom e conversa de qualquer visitante caía na conta do cliente 1.
    private Long clienteId = 1L;

    public synchronized Long getClienteId() {
        return clienteId;
    }

    public synchronized void definirCliente(Long clienteId) {
        if (clienteId == null) {
            throw new ValidacaoException(
                List.of("Informe o cliente da sessão.")
            );
        }

        this.clienteId = clienteId;
    }
}