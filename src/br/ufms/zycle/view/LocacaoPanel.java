package br.ufms.zycle.view;

import br.ufms.zycle.controller.ControladoraLocacao;
import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Cliente;
import br.ufms.zycle.model.Locacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;

public class LocacaoPanel extends JPanel {
    private final ControladoraLocacao controladora = new ControladoraLocacao();
    private final Runnable aoAtualizar;

    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JComboBox<Bicicleta> comboBicicleta = new JComboBox<>();
    private final JTextField campoInicio = new JTextField(16);
    private final JTextField campoPrevisao = new JTextField(16);
    private final JComboBox<String> comboPagamento = new JComboBox<>(new String[]{"Pix", "Cartão de crédito", "Cartão de débito", "Dinheiro"});
    private final JLabel labelValor = new JLabel("R$ 0,00");
    private final JLabel avisoCadastro = new JLabel(" ");
    private JButton botaoCalcular;
    private JButton botaoRegistrar;
    private double valorCalculado = 0.0;
    private final DefaultTableModel modeloTabela = new DefaultTableModel(new Object[]{"Código", "Cliente", "Bicicleta", "Período", "Valor", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public LocacaoPanel(Runnable aoAtualizar) {
        this.aoAtualizar = aoAtualizar;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setBackground(UITheme.BG);
        montarTela();
    }

    private void montarTela() {
        campoInicio.setText(LocalDateTime.now().withSecond(0).withNano(0).format(Formatadores.DATA_HORA));
        campoPrevisao.setText(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).format(Formatadores.DATA_HORA));
        UITheme.styleField(campoInicio);
        UITheme.styleField(campoPrevisao);
        UITheme.styleComboBox(comboCliente);
        UITheme.styleComboBox(comboBicicleta);
        UITheme.styleComboBox(comboPagamento);

        JPanel header = UITheme.createSurfacePanel(new BorderLayout(0, 8));
        header.add(UITheme.title("Realizar locação"), BorderLayout.NORTH);
        JLabel descricao = UITheme.body("Selecione o cliente, escolha uma bicicleta disponível e registre o pagamento da locação.");
        descricao.setForeground(UITheme.MUTED);
        header.add(descricao, BorderLayout.CENTER);

        JPanel formCard = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        JPanel formHeader = new JPanel(new BorderLayout(0, 4));
        formHeader.setOpaque(false);
        formHeader.add(UITheme.section("Dados da locação"), BorderLayout.NORTH);
        avisoCadastro.setFont(UITheme.BODY);
        avisoCadastro.setForeground(UITheme.WARNING);
        formHeader.add(avisoCadastro, BorderLayout.CENTER);
        formCard.add(formHeader, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(form, c, 0, 0, "Cliente", comboCliente);
        adicionarCampo(form, c, 1, 0, "Bicicleta", comboBicicleta);
        adicionarCampo(form, c, 0, 1, "Início (dd/MM/aaaa HH:mm)", campoInicio);
        adicionarCampo(form, c, 1, 1, "Previsão de término", campoPrevisao);
        adicionarCampo(form, c, 0, 2, "Forma de pagamento", comboPagamento);

        botaoCalcular = UITheme.secondaryButton("Calcular valor");
        botaoCalcular.addActionListener(e -> calcularValor());
        botaoRegistrar = UITheme.primaryButton("Registrar locação");
        botaoRegistrar.addActionListener(e -> registrarLocacao());

        JPanel linhaValor = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        linhaValor.setOpaque(false);
        labelValor.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        labelValor.setForeground(UITheme.PRIMARY_DARK);
        JLabel valorTxt = UITheme.body("Valor total:");
        valorTxt.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        linhaValor.add(valorTxt);
        linhaValor.add(labelValor);
        linhaValor.add(botaoCalcular);
        linhaValor.add(botaoRegistrar);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(linhaValor, BorderLayout.SOUTH);

        JTable tabela = new JTable(modeloTabela);
        UITheme.styleTable(tabela);
        tabela.setAutoCreateRowSorter(true);

        JPanel tableCard = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        tableCard.add(UITheme.section("Locações registradas"), BorderLayout.NORTH);
        tableCard.add(UITheme.createTableScrollPane(tabela, "Nenhuma locação registrada."), BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout(16, 16));
        topo.setOpaque(false);
        topo.add(header, BorderLayout.NORTH);
        topo.add(formCard, BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void adicionarCampo(JPanel form, GridBagConstraints c, int coluna, int linha, String label, JComponent campo) {
        JPanel grupo = new JPanel(new BorderLayout(0, 6));
        grupo.setOpaque(false);
        grupo.add(UITheme.body(label + ":"), BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);

        c.gridx = coluna;
        c.gridy = linha;
        c.weightx = 1;
        form.add(grupo, c);
    }

    public void atualizarDados() {
        comboCliente.removeAllItems();
        for (Cliente cliente : controladora.listarClientes()) comboCliente.addItem(cliente);

        comboBicicleta.removeAllItems();
        for (Bicicleta bicicleta : controladora.listarBicicletasDisponiveis()) comboBicicleta.addItem(bicicleta);

        modeloTabela.setRowCount(0);
        for (Locacao locacao : controladora.listarLocacoes()) {
            modeloTabela.addRow(new Object[]{
                    locacao.getCodigo(),
                    locacao.getCliente().getNome(),
                    locacao.getBicicleta().getCodigo() + " - " + locacao.getBicicleta().getModelo(),
                    Formatadores.dataHora(locacao.getDataHoraInicio()) + " até " + Formatadores.dataHora(locacao.getDataHoraPrevisaoTermino()),
                    Formatadores.dinheiro(locacao.getValorTotal()),
                    locacao.getStatus()
            });
        }

        boolean temCliente = comboCliente.getItemCount() > 0;
        boolean temBicicleta = comboBicicleta.getItemCount() > 0;
        if (!temCliente) {
            avisoCadastro.setText("Cadastre um cliente na aba Cliente antes de registrar uma locação.");
        } else if (!temBicicleta) {
            avisoCadastro.setText("Nenhuma bicicleta disponível para locação no momento.");
        } else {
            avisoCadastro.setText(" ");
        }
        boolean podeOperar = temCliente && temBicicleta;
        botaoCalcular.setEnabled(podeOperar);
        botaoRegistrar.setEnabled(podeOperar);
    }

    private void calcularValor() {
        try {
            Bicicleta bicicleta = (Bicicleta) comboBicicleta.getSelectedItem();
            if (bicicleta == null) throw new IllegalArgumentException("Selecione uma bicicleta disponível.");
            LocalDateTime inicio = LocalDateTime.parse(campoInicio.getText().trim(), Formatadores.DATA_HORA);
            LocalDateTime previsao = LocalDateTime.parse(campoPrevisao.getText().trim(), Formatadores.DATA_HORA);
            valorCalculado = controladora.calcularValorTotal(bicicleta.getCodigo(), inicio, previsao);
            labelValor.setText(Formatadores.dinheiro(valorCalculado));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao calcular: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void registrarLocacao() {
        try {
            Cliente cliente = (Cliente) comboCliente.getSelectedItem();
            Bicicleta bicicleta = (Bicicleta) comboBicicleta.getSelectedItem();
            if (cliente == null) throw new IllegalArgumentException("Selecione um cliente.");
            if (bicicleta == null) throw new IllegalArgumentException("Selecione uma bicicleta disponível.");

            LocalDateTime inicio = LocalDateTime.parse(campoInicio.getText().trim(), Formatadores.DATA_HORA);
            LocalDateTime previsao = LocalDateTime.parse(campoPrevisao.getText().trim(), Formatadores.DATA_HORA);
            if (valorCalculado <= 0) {
                valorCalculado = controladora.calcularValorTotal(bicicleta.getCodigo(), inicio, previsao);
            }

            Locacao locacao = controladora.registrarLocacao(
                    cliente.getCpf(), bicicleta.getCodigo(), inicio, previsao, valorCalculado,
                    String.valueOf(comboPagamento.getSelectedItem())
            );
            JOptionPane.showMessageDialog(this, "Locação #" + locacao.getCodigo() + " registrada com sucesso.");
            valorCalculado = 0;
            labelValor.setText("R$ 0,00");
            aoAtualizar.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar locação: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }
}
