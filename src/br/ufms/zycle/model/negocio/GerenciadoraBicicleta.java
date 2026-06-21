package br.ufms.zycle.model.negocio;

import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.dao.GerenciadorBD;

import java.util.List;

public class GerenciadoraBicicleta {
    private final GerenciadorBD gerenciadorBD = GerenciadorBD.getInstancia();

    public Bicicleta cadastrarBicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria) {
        Bicicleta bicicleta = new Bicicleta(codigo, modelo, marca, categoria, valorDiaria, Bicicleta.SITUACAO_DISPONIVEL);
        if (gerenciadorBD.obterBicicleta(bicicleta.getCodigo()) != null) {
            throw new IllegalArgumentException("Já existe bicicleta cadastrada com este código.");
        }
        gerenciadorBD.salvarBicicleta(bicicleta);
        return bicicleta;
    }

    public List<Bicicleta> listarBicicletas() {
        return gerenciadorBD.listarBicicletas();
    }

    public Bicicleta buscarPorCodigo(String codigo) {
        return gerenciadorBD.obterBicicleta(codigo);
    }

    public void alterarBicicleta(String codigo, String modelo, String marca, String categoria, double valorDiaria) {
        Bicicleta bicicleta = gerenciadorBD.obterBicicleta(codigo);
        if (bicicleta == null) {
            throw new IllegalArgumentException("Bicicleta não encontrada.");
        }
        bicicleta.alterarDados(modelo, marca, categoria, valorDiaria);
        gerenciadorBD.alterarBicicleta(bicicleta.getCodigo(), bicicleta.getModelo(), bicicleta.getMarca(),
                bicicleta.getCategoria(), bicicleta.getValorDiaria());
    }

    public void removerBicicleta(String codigo) {
        Bicicleta bicicleta = gerenciadorBD.obterBicicleta(codigo);
        if (bicicleta == null) {
            throw new IllegalArgumentException("Bicicleta não encontrada.");
        }
        if (Bicicleta.SITUACAO_LOCADA.equals(bicicleta.getSituacao())) {
            throw new IllegalArgumentException("Uma bicicleta locada não pode ser removida.");
        }
        if (Bicicleta.SITUACAO_EM_MANUTENCAO.equals(bicicleta.getSituacao())
                || gerenciadorBD.existeManutencaoEmAndamento(bicicleta.getCodigo())) {
            throw new IllegalArgumentException("Uma bicicleta em manutenção não pode ser removida.");
        }
        if (gerenciadorBD.bicicletaPossuiHistorico(bicicleta.getCodigo())) {
            throw new IllegalArgumentException("A bicicleta possui histórico e não pode ser removida.");
        }
        gerenciadorBD.removerBicicleta(bicicleta.getCodigo());
    }
}
