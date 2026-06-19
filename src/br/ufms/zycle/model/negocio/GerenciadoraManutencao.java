package br.ufms.zycle.model.negocio;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Funcionario;
import br.ufms.zycle.model.Manutencao;
import br.ufms.zycle.model.dao.GerenciadorBD;

import java.time.LocalDateTime;
import java.util.List;

public class GerenciadoraManutencao {
    private final GerenciadorBD gerenciadorBD = GerenciadorBD.getInstancia();

    public Manutencao registrarManutencao(String codigoBicicleta, String motivo, LocalDateTime dataInicio,
                                          LocalDateTime previsaoLiberacao) {
        Funcionario funcionario = gerenciadorBD.obterFuncionarioAutenticado();
        if (funcionario == null) {
            throw new IllegalStateException("Nenhum funcionário autenticado.");
        }
        Bicicleta bicicleta = gerenciadorBD.obterBicicleta(codigoBicicleta);
        if (bicicleta == null) {
            throw new IllegalArgumentException("Bicicleta não encontrada.");
        }
        if (Bicicleta.SITUACAO_LOCADA.equals(bicicleta.getSituacao())) {
            throw new IllegalArgumentException("Uma bicicleta locada não pode entrar em manutenção.");
        }
        if (gerenciadorBD.existeManutencaoEmAndamento(bicicleta.getCodigo())) {
            throw new IllegalArgumentException("Já existe uma manutenção em andamento para esta bicicleta.");
        }
        Manutencao manutencao = new Manutencao(motivo, dataInicio, previsaoLiberacao, bicicleta, funcionario);
        return gerenciadorBD.registrarManutencaoAtomica(manutencao);
    }

    public void concluirManutencao(int codigoManutencao, LocalDateTime dataTermino) {
        Manutencao manutencao = gerenciadorBD.obterManutencao(codigoManutencao);
        if (manutencao == null) {
            throw new IllegalArgumentException("Manutenção não encontrada.");
        }
        manutencao.concluir(dataTermino);
        gerenciadorBD.concluirManutencaoAtomica(manutencao);
    }

    public List<Manutencao> listarManutencoes() {
        return gerenciadorBD.listarManutencoes();
    }

    public List<Manutencao> listarManutencoesEmAndamento() {
        return gerenciadorBD.listarManutencoesEmAndamento();
    }
}
