package com.fatec.livraria.controller;

import com.fatec.livraria.model.Cliente;
import com.fatec.livraria.service.ClienteService;
import com.fatec.livraria.service.UsuarioAtual;

import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class PerfilDaSessaoAdvice {

    private final UsuarioAtual usuario;
    private final ClienteService clientes;

    public PerfilDaSessaoAdvice(
            UsuarioAtual usuario,
            ClienteService clientes) {

        this.usuario = usuario;
        this.clientes = clientes;
    }

    @ModelAttribute("perfilAtual")
    public String perfilAtual() {
        return usuario.getPerfil();
    }

    // O PDF da entrega exige que a tela deixe claro quem está operando.
    // A consulta passa pelo Service: a camada de apresentação não acessa banco.
    @ModelAttribute("clienteSessaoId")
    public Long clienteSessaoId() {
        return clientes.clienteDaSessao();
    }

    @ModelAttribute("clientesDaSessao")
    public List<Cliente> clientesDaSessao() {
        return clientes.listarOperaveis();
    }
}
