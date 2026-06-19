package br.ufms.zycle.view;

import br.ufms.zycle.controller.ZycleController;
import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Manutencao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class ManutencaoPanel extends JPanel {
    private final ZycleController controller;
    private final JComboBox<Bicicleta> comboBicicleta = new JComboBox<>();
    private final JTextField campoMotivo = new JTextField(20);
    private final JTextField campoInicio = new JTextField(16);
    private final JTextField campoPrevisao = new JTextField(16);
    private final JLabel aviso = new JLabel(" ");
    private JButton botaoRegistrar;
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
            new Object[]{"Código", "Bicicleta", "Motivo", "Início", "Previsão", "Término", "Funcionário", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public ManutencaoPanel(ZycleController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setBackground(UITheme.BG);
        montarTela();
    }

    private void montarTela() {
        campoInicio.setText(agoraFormatado());
        campoPrevisao.setText(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).format(Formatadores.DATA_HORA));
        UITheme.styleComboBox(comboBicicleta);
        UITheme.styleField(campoMotivo);
        UITheme.styleField(campoInicio);
        UITheme.styleField(campoPrevisao);

        JPanel header = UITheme.createSurfacePanel(new BorderLayout(0, 8));
        header.add(UITheme.title("Manutenção"), BorderLayout.NORTH);
        JLabel descricao = UITheme.body("Registre reparos, acompanhe os prazos e libere a bicicleta após a conclusão.");
        descricao.setForeground(UITheme.MUTED);
        header.add(descricao, BorderLayout.CENTER);

        JPanel registro = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        JPanel tituloRegistro = new JPanel(new BorderLayout(0, 4));
        tituloRegistro.setOpaque(false);
        tituloRegistro.add(UITheme.section("Registrar manutenção"), BorderLayout.NORTH);
        aviso.setFont(UITheme.BODY);
        aviso.setForeground(UITheme.WARNING);
        tituloRegistro.add(aviso, BorderLayout.CENTER);
        registro.add(tituloRegistro, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        adicionarCampo(formulario, c, 0, 0, "Bicicleta", comboBicicleta);
        adicionarCampo(formulario, c, 1, 0, "Motivo", campoMotivo);
        adicionarCampo(formulario, c, 0, 1, "Início (dd/MM/aaaa HH:mm)", campoInicio);
        adicionarCampo(formulario, c, 1, 1, "Previsão de liberação", campoPrevisao);
        registro.add(formulario, BorderLayout.CENTER);

        botaoRegistrar = UITheme.primaryButton("Registrar manutenção");
        botaoRegistrar.addActionListener(e -> registrar());
        JPanel acoesRegistro = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acoesRegistro.setOpaque(false);
        acoesRegistro.add(botaoRegistrar);
        registro.add(acoesRegistro, BorderLayout.SOUTH);

        UITheme.styleTable(tabela);
        tabela.setAutoCreateRowSorter(true);
        JButton concluir = UITheme.secondaryButton("Concluir manutenção");
        concluir.addActionListener(e -> concluirSelecionada());
        JPanel acoesTabela = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acoesTabela.setOpaque(false);
        acoesTabela.add(concluir);

        JPanel lista = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        lista.add(UITheme.section("Manutenções registradas"), BorderLayout.NORTH);
        JPanel conteudoLista = new JPanel(new BorderLayout(0, 12));
        conteudoLista.setOpaque(false);
        conteudoLista.add(acoesTabela, BorderLayout.NORTH);
        conteudoLista.add(UITheme.createTableScrollPane(tabela, "Nenhuma manutenção registrada."), BorderLayout.CENTER);
        lista.add(conteudoLista, BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout(16, 16));
        topo.setOpaque(false);
        topo.add(header, BorderLayout.NORTH);
        topo.add(registro, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
        add(lista, BorderLayout.CENTER);
    }

    private void adicionarCampo(JPanel formulario, GridBagConstraints c, int coluna, int linha, String rotulo, JComponent campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 6));
        grupo.setOpaque(false);
        grupo.add(UITheme.body(rotulo + ":"), BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);
        c.gridx = coluna;
        c.gridy = linha;
        c.weightx = 1;
        formulario.add(grupo, c);
    }

    private void registrar() {
        try {
            Bicicleta bicicleta = (Bicicleta) comboBicicleta.getSelectedItem();
            if (bicicleta == null) {
                throw new IllegalArgumentException("Selecione uma bicicleta elegível.");
            }
            LocalDateTime inicio = LocalDateTime.parse(campoInicio.getText().trim(), Formatadores.DATA_HORA);
            LocalDateTime previsao = LocalDateTime.parse(campoPrevisao.getText().trim(), Formatadores.DATA_HORA);
            Manutencao manutencao = controller.registrarManutencao(bicicleta.getCodigo(), campoMotivo.getText(), inicio, previsao);
            campoMotivo.setText("");
            campoInicio.setText(agoraFormatado());
            campoPrevisao.setText(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).format(Formatadores.DATA_HORA));
            JOptionPane.showMessageDialog(this, "Manutenção #" + manutencao.getCodigo() + " registrada com sucesso.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar manutenção: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void concluirSelecionada() {
        Manutencao manutencao = manutencaoSelecionada();
        if (manutencao == null) {
            return;
        }
        if (!manutencao.estaEmAndamento()) {
            JOptionPane.showMessageDialog(this, "Somente manutenções em andamento podem ser concluídas.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField termino = new JTextField(agoraFormatado(), 16);
        UITheme.styleField(termino);
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(UITheme.body("Data de término:"));
        formulario.add(termino);
        int opcao = JOptionPane.showConfirmDialog(this, formulario, "Concluir manutenção #" + manutencao.getCodigo(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            controller.concluirManutencao(manutencao.getCodigo(),
                    LocalDateTime.parse(termino.getText().trim(), Formatadores.DATA_HORA));
            JOptionPane.showMessageDialog(this, "Manutenção concluída; a bicicleta foi liberada.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao concluir manutenção: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Manutencao manutencaoSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma manutenção na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int codigo = (Integer) modeloTabela.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        return controller.listarManutencoes().stream()
                .filter(manutencao -> manutencao.getCodigo() == codigo)
                .findFirst()
                .orElse(null);
    }

    private String agoraFormatado() {
        return LocalDateTime.now().withSecond(0).withNano(0).format(Formatadores.DATA_HORA);
    }

    public void atualizarDados() {
        Set<String> bicicletasComManutencaoAtiva = new HashSet<>();
        for (Manutencao manutencao : controller.listarManutencoesEmAndamento()) {
            bicicletasComManutencaoAtiva.add(manutencao.getBicicleta().getCodigo());
        }
        comboBicicleta.removeAllItems();
        for (Bicicleta bicicleta : controller.listarBicicletas()) {
            if (!Bicicleta.SITUACAO_LOCADA.equals(bicicleta.getSituacao())
                    && !bicicletasComManutencaoAtiva.contains(bicicleta.getCodigo())) {
                comboBicicleta.addItem(bicicleta);
            }
        }
        modeloTabela.setRowCount(0);
        for (Manutencao manutencao : controller.listarManutencoes()) {
            modeloTabela.addRow(new Object[]{manutencao.getCodigo(), manutencao.getBicicleta().getCodigo(),
                    manutencao.getMotivo(), Formatadores.dataHora(manutencao.getDataInicio()),
                    Formatadores.dataHora(manutencao.getDataPrevisaoLiberacao()),
                    Formatadores.dataHora(manutencao.getDataTermino()), manutencao.getFuncionario().getNome(),
                    manutencao.getStatus()});
        }
        boolean possuiBicicletaElegivel = comboBicicleta.getItemCount() > 0;
        aviso.setText(possuiBicicletaElegivel ? " " : "Não há bicicletas elegíveis para manutenção.");
        botaoRegistrar.setEnabled(possuiBicicletaElegivel);
    }
}
