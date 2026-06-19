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
        if (!locacao.estaEmAndamento()) {
            throw new IllegalArgumentException("A locação selecionada já está encerrada.");
        }
        if (dataDevolucao == null) {
            throw new IllegalArgumentException("Informe a data da devolução.");
        }
        if (situacaoBicicleta == null || situacaoBicicleta.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a situação da bicicleta na devolução.");
        }

        Devolucao devolucao = new Devolucao(dataDevolucao, situacaoBicicleta, locacao, funcionario);
        String situacaoNova = precisaManutencao(situacaoBicicleta)
                ? Bicicleta.SITUACAO_EM_MANUTENCAO : Bicicleta.SITUACAO_DISPONIVEL;
        return gerenciadorBD.registrarDevolucaoAtomica(devolucao, situacaoNova);
    }

    public List<Locacao> listarLocacoesEmAndamento() { return gerenciadorBD.listarLocacoesEmAndamento(); }
    public List<Devolucao> listarDevolucoes() { return gerenciadorBD.listarDevolucoes(); }

    private boolean precisaManutencao(String situacao) {
        String texto = java.text.Normalizer.normalize(situacao.toLowerCase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return texto.contains("manutencao") || texto.contains("avaria");
    }
}
