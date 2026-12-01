package com.fatec.livraria.controller;

import com.fatec.livraria.service.ClienteService;
import com.fatec.livraria.service.UsuarioAtual;
import com.fatec.livraria.service.ValidacaoException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class SessaoController {

    private final UsuarioAtual usuario;
    private final ClienteService clientes;

    public SessaoController(
            UsuarioAtual usuario,
            ClienteService clientes) {

        this.usuario = usuario;
        this.clientes = clientes;
    }

    @PostMapping("/sessao/perfil")
    public String alterarPerfil(
            @RequestParam String perfil) {

        try {
            usuario.simularPerfil(perfil);

        } catch (ValidacaoException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
            );
        }

        return "redirect:/";
    }

    // Troca o cliente que a sessão representa. O Controller só encaminha:
    // a validação de existência e de cliente ativo está no ClienteService.
    @PostMapping("/sessao/cliente")
    public String alterarCliente(
            @RequestParam Long clienteId) {

        try {
            clientes.assumirSessao(clienteId);

        } catch (ValidacaoException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                String.join(" ", e.getErros())
            );
        }

        return "redirect:/";
    }
}