package br.ufms.zycle.model.negocio;

import br.ufms.zycle.model.*;
import br.ufms.zycle.model.dao.GerenciadorBD;

import java.time.LocalDateTime;
import java.util.List;

public class GerenciadoraDevolucao {
    private final GerenciadorBD gerenciadorBD = GerenciadorBD.getInstancia();

    public Devolucao registrarDevolucao(int codigoLocacao, LocalDateTime dataDevolucao, String situacaoBicicleta) {
        Locacao locacao = gerenciadorBD.obterLocacao(codigoLocacao);
        Funcionario funcionario = gerenciadorBD.obterFuncionarioAutenticado();

        if (funcionario == null) {
            throw new IllegalStateException("Nenhum funcionário autenticado.");
        }
        if (locacao == null) {
            throw new IllegalArgumentException("Locação não encontrada.");
        }
        if (!"Em andamento".equalsIgnoreCase(locacao.getStatus())) {
            throw new IllegalArgumentException("A locação selecionada já está encerrada.");
        }

        Devolucao devolucao = new Devolucao(dataDevolucao, situacaoBicicleta, locacao, funcionario);
        locacao.encerrar();

        if (situacaoBicicleta.toLowerCase().contains("manutenção") || situacaoBicicleta.toLowerCase().contains("avaria")) {
            locacao.getBicicleta().mudarSituacao("em manutenção");
        } else {
            locacao.getBicicleta().mudarSituacao("disponivel");
        }

        gerenciadorBD.salvarDevolucao(devolucao);
        return devolucao;
    }

    public List<Locacao> listarLocacoesEmAndamento() { return gerenciadorBD.listarLocacoesEmAndamento(); }
    public List<Devolucao> listarDevolucoes() { return gerenciadorBD.listarDevolucoes(); }
}
