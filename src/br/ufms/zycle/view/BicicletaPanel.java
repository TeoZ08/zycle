package br.ufms.zycle.view;

import br.ufms.zycle.controller.ZycleController;
import br.ufms.zycle.model.Bicicleta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BicicletaPanel extends JPanel {
    private final ZycleController controller;
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"Código", "Modelo", "Marca", "Categoria", "Diária", "Situação"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public BicicletaPanel(ZycleController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setBackground(UITheme.BG);
        montarTela();
    }

    private void montarTela() {
        JPanel header = UITheme.createSurfacePanel(new BorderLayout(0, 8));
        header.add(UITheme.title("Bicicletas"), BorderLayout.NORTH);
        JLabel descricao = UITheme.body("Cadastre e atualize os dados da frota. A situação operacional é controlada por locações e manutenções.");
        descricao.setForeground(UITheme.MUTED);
        header.add(descricao, BorderLayout.CENTER);

        UITheme.styleTable(tabela);
        tabela.setAutoCreateRowSorter(true);

        JButton cadastrar = UITheme.primaryButton("Cadastrar bicicleta");
        cadastrar.addActionListener(e -> abrirFormulario(null));
        JButton editar = UITheme.secondaryButton("Editar bicicleta");
        editar.addActionListener(e -> editarSelecionada());
        JButton remover = UITheme.secondaryButton("Remover bicicleta");
        remover.addActionListener(e -> removerSelecionada());

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoes.setOpaque(false);
        acoes.add(cadastrar);
        acoes.add(editar);
        acoes.add(remover);

        JPanel tabelaCard = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        tabelaCard.add(UITheme.section("Frota cadastrada"), BorderLayout.NORTH);
        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setOpaque(false);
        conteudo.add(acoes, BorderLayout.NORTH);
        conteudo.add(UITheme.createTableScrollPane(tabela, "Nenhuma bicicleta cadastrada."), BorderLayout.CENTER);
        tabelaCard.add(conteudo, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(tabelaCard, BorderLayout.CENTER);
    }

    private void abrirFormulario(Bicicleta bicicleta) {
        boolean edicao = bicicleta != null;
        JTextField codigo = new JTextField(edicao ? bicicleta.getCodigo() : "");
        JTextField modelo = new JTextField(edicao ? bicicleta.getModelo() : "");
        JTextField marca = new JTextField(edicao ? bicicleta.getMarca() : "");
        JTextField categoria = new JTextField(edicao ? bicicleta.getCategoria() : "");
        JTextField diaria = new JTextField(edicao ? String.valueOf(bicicleta.getValorDiaria()) : "");
        JTextField situacao = new JTextField(edicao ? bicicleta.getSituacaoExibicao() : "Disponível ao cadastrar");
        for (JTextField campo : new JTextField[]{codigo, modelo, marca, categoria, diaria, situacao}) {
            UITheme.styleField(campo);
        }
        codigo.setEditable(!edicao);
        situacao.setEditable(false);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        adicionarCampo(formulario, "Código", codigo);
        adicionarCampo(formulario, "Modelo", modelo);
        adicionarCampo(formulario, "Marca", marca);
        adicionarCampo(formulario, "Categoria", categoria);
        adicionarCampo(formulario, "Valor da diária", diaria);
        adicionarCampo(formulario, "Situação", situacao);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                edicao ? "Editar bicicleta" : "Cadastrar bicicleta", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double valor = parseValor(diaria.getText());
            if (edicao) {
                controller.alterarBicicleta(bicicleta.getCodigo(), modelo.getText(), marca.getText(), categoria.getText(), valor);
                JOptionPane.showMessageDialog(this, "Bicicleta atualizada com sucesso.");
            } else {
                controller.cadastrarBicicleta(codigo.getText(), modelo.getText(), marca.getText(), categoria.getText(), valor);
                JOptionPane.showMessageDialog(this, "Bicicleta cadastrada com sucesso.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar bicicleta: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarSelecionada() {
        Bicicleta bicicleta = bicicletaSelecionada();
        if (bicicleta != null) {
            abrirFormulario(bicicleta);
        }
    }

    private void removerSelecionada() {
        Bicicleta bicicleta = bicicletaSelecionada();
        if (bicicleta == null) {
            return;
        }
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Remover a bicicleta " + bicicleta.getCodigo() + "? Esta ação só é permitida sem histórico.",
                "Confirmar remoção", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.removerBicicleta(bicicleta.getCodigo());
            JOptionPane.showMessageDialog(this, "Bicicleta removida com sucesso.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível remover a bicicleta: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Bicicleta bicicletaSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma bicicleta na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String codigo = String.valueOf(modeloTabela.getValueAt(tabela.convertRowIndexToModel(linha), 0));
        return controller.listarBicicletas().stream()
                .filter(bicicleta -> bicicleta.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElse(null);
    }

    private void adicionarCampo(JPanel formulario, String rotulo, JComponent campo) {
        formulario.add(UITheme.body(rotulo + ":"));
        formulario.add(campo);
    }

    private double parseValor(String texto) {
        try {
            String normalizado = texto.trim().replaceAll("[R$\\s]", "");
            if (normalizado.contains(",")) {
                normalizado = normalizado.replace(".", "").replace(',', '.');
            }
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um valor de diária válido.");
        }
    }

    public void atualizarDados() {
        modeloTabela.setRowCount(0);
        for (Bicicleta bicicleta : controller.listarBicicletas()) {
            modeloTabela.addRow(new Object[]{bicicleta.getCodigo(), bicicleta.getModelo(), bicicleta.getMarca(),
                    bicicleta.getCategoria(), Formatadores.dinheiro(bicicleta.getValorDiaria()), bicicleta.getSituacaoExibicao()});
        }
    }
}
