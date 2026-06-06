package br.ufms.zycle.view;

import br.ufms.zycle.controller.ControladoraDevolucao;
import br.ufms.zycle.model.Devolucao;
import br.ufms.zycle.model.Locacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;

public class DevolucaoPanel extends JPanel {
    private final ControladoraDevolucao controladora = new ControladoraDevolucao();
    private final Runnable aoAtualizar;

    private final JComboBox<Locacao> comboLocacao = new JComboBox<>();
    private final JTextField campoDataDevolucao = new JTextField(16);
    private final JComboBox<String> comboSituacao = new JComboBox<>(new String[]{"sem avarias", "com avaria", "necessita manutenção"});
    private final JLabel avisoDevolucao = new JLabel(" ");
    private JButton botaoRegistrar;
    private final DefaultTableModel modeloTabela = new DefaultTableModel(new Object[]{"Locação", "Cliente", "Bicicleta", "Data devolução", "Situação retorno", "Funcionário"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DevolucaoPanel(Runnable aoAtualizar) {
        this.aoAtualizar = aoAtualizar;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setBackground(UITheme.BG);
        montarTela();
    }

    private void montarTela() {
        campoDataDevolucao.setText(LocalDateTime.now().withSecond(0).withNano(0).format(Formatadores.DATA_HORA));
        UITheme.styleField(campoDataDevolucao);
        UITheme.styleComboBox(comboLocacao);
        UITheme.styleComboBox(comboSituacao);

        JPanel header = UITheme.createSurfacePanel(new BorderLayout(0, 8));
        header.add(UITheme.title("Realizar devolução"), BorderLayout.NORTH);
        JLabel descricao = UITheme.body("Finalize uma locação em andamento e informe a condição da bicicleta no retorno.");
        descricao.setForeground(UITheme.MUTED);
        header.add(descricao, BorderLayout.CENTER);

        JPanel formCard = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        JPanel formHeader = new JPanel(new BorderLayout(0, 4));
        formHeader.setOpaque(false);
        formHeader.add(UITheme.section("Dados da devolução"), BorderLayout.NORTH);
        avisoDevolucao.setFont(UITheme.BODY);
        avisoDevolucao.setForeground(UITheme.WARNING);
        formHeader.add(avisoDevolucao, BorderLayout.CENTER);
        formCard.add(formHeader, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(form, c, 0, "Locação em andamento", comboLocacao);
        adicionarCampo(form, c, 1, "Data da devolução", campoDataDevolucao);
        adicionarCampo(form, c, 2, "Situação da bicicleta", comboSituacao);

        botaoRegistrar = UITheme.primaryButton("Registrar devolução");
        botaoRegistrar.addActionListener(e -> registrarDevolucao());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.setOpaque(false);
        botoes.add(botaoRegistrar);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(botoes, BorderLayout.SOUTH);

        JTable tabela = new JTable(modeloTabela);
        UITheme.styleTable(tabela);
        tabela.setAutoCreateRowSorter(true);

        JPanel tableCard = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        tableCard.add(UITheme.section("Devoluções registradas"), BorderLayout.NORTH);
        tableCard.add(UITheme.createTableScrollPane(tabela, "Nenhuma devolução registrada."), BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout(16, 16));
        topo.setOpaque(false);
        topo.add(header, BorderLayout.NORTH);
        topo.add(formCard, BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void adicionarCampo(JPanel form, GridBagConstraints c, int linha, String label, JComponent campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 6));
        grupo.setOpaque(false);
        grupo.add(UITheme.body(label + ":"), BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);

        c.gridx = linha;
        c.gridy = 0;
        c.weightx = 1;
        form.add(grupo, c);
    }

    public void atualizarDados() {
        comboLocacao.removeAllItems();
        for (Locacao locacao : controladora.listarLocacoesEmAndamento()) {
            comboLocacao.addItem(locacao);
        }

        modeloTabela.setRowCount(0);
        for (Devolucao devolucao : controladora.listarDevolucoes()) {
            Locacao loc = devolucao.getLocacao();
            modeloTabela.addRow(new Object[]{
                    loc.getCodigo(),
                    loc.getCliente().getNome(),
                    loc.getBicicleta().getCodigo() + " - " + loc.getBicicleta().getModelo(),
                    Formatadores.dataHora(devolucao.getDataDevolucao()),
                    devolucao.getSituacaoBicicleta(),
                    devolucao.getFuncionario().getNome()
            });
        }

        boolean temLocacao = comboLocacao.getItemCount() > 0;
        avisoDevolucao.setText(temLocacao ? " " : "Nenhuma locação em andamento para devolver.");
        botaoRegistrar.setEnabled(temLocacao);
    }

    private void registrarDevolucao() {
        try {
            Locacao locacao = (Locacao) comboLocacao.getSelectedItem();
            if (locacao == null) throw new IllegalArgumentException("Não há locação em andamento selecionada.");
            LocalDateTime data = LocalDateTime.parse(campoDataDevolucao.getText().trim(), Formatadores.DATA_HORA);
            String situacao = String.valueOf(comboSituacao.getSelectedItem());
            Devolucao devolucao = controladora.registrarDevolucao(locacao.getCodigo(), data, situacao);
            JOptionPane.showMessageDialog(this, "Devolução da locação #" + devolucao.getLocacao().getCodigo() + " registrada com sucesso.");
            aoAtualizar.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar devolução: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }
}
