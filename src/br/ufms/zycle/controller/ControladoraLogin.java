package br.ufms.zycle.controller;

import br.ufms.zycle.dao.GerenciadorBD;
import br.ufms.zycle.model.Funcionario;

public class ControladoraLogin {
    private final GerenciadorBD gerenciadorBD = GerenciadorBD.getInstancia();

    public Funcionario autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o usuário.");
        }
        if (senha == null || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a senha.");
        }
        Funcionario funcionario = gerenciadorBD.autenticar(login.trim(), senha.trim());
        if (funcionario == null) {
            throw new IllegalArgumentException("Usuário ou senha inválidos.");
        }
        return funcionario;
    }
}
