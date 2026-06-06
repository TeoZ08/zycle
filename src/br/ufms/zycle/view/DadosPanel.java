package br.ufms.zycle.view;

import br.ufms.zycle.dao.GerenciadorBD;
import br.ufms.zycle.model.Bicicleta;
import br.ufms.zycle.model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DadosPanel extends JPanel {
    private final Runnable aoAtualizar;
    private final DefaultTableModel modeloClientes = new DefaultTableModel(new Object[]{"CPF", "Nome", "Telefone", "E-mail"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel modeloBicicletas = new DefaultTableModel(new Object[]{"Código", "Modelo", "Marca", "Categoria", "Diária", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DadosPanel(Runnable aoAtualizar) {
        this.aoAtualizar = aoAtualizar;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setBackground(UITheme.BG);
        montarTela();
    }

    private void montarTela() {
        JPanel header = UITheme.createSurfacePanel(new BorderLayout(0, 8));
        header.add(UITheme.title("Clientes"), BorderLayout.NORTH);
        JLabel desc = UITheme.body("Cadastre clientes antes de iniciar uma locação e acompanhe a frota disponível.");
        desc.setForeground(UITheme.MUTED);
        header.add(desc, BorderLayout.CENTER);

        JTable tabelaClientes = new JTable(modeloClientes);
        UITheme.styleTable(tabelaClientes);
        tabelaClientes.setAutoCreateRowSorter(true);

        JTable tabelaBicicletas = new JTable(modeloBicicletas);
        UITheme.styleTable(tabelaBicicletas);
        tabelaBicicletas.setAutoCreateRowSorter(true);

        JButton botaoCadastrarCliente = UITheme.primaryButton("Cadastrar cliente");
        botaoCadastrarCliente.addActionListener(e -> cadastrarCliente());

        JPanel barraClientes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barraClientes.setOpaque(false);
        barraClientes.add(botaoCadastrarCliente);

        JPanel painelClientes = UITheme.createSurfacePanel(new BorderLayout(12, 12));
        painelClientes.add(UITheme.section("Clientes cadastrados"), BorderLayout.NORTH);
        JPanel areaClientes = new JPanel(new BorderLayout(0, 10));
        areaClientes.setOpaque(false);
        areaClientes.add(barraClientes, BorderLayout.NORTH);
        areaClientes.add(UITheme.createTableScrollPane(tabelaClientes, "Nenhum cliente cadastrado."), BorderLayout.CENTER);
        painelClientes.add(areaClientes, BorderLayout.CENTER);

        JPanel painelBicicletas = UITheme.createSurfacePanel(new BorderLayout(12, 12));
        painelBicicletas.add(UITheme.section("Frota de bicicletas"), BorderLayout.NORTH);
        painelBicicletas.add(UITheme.createTableScrollPane(tabelaBicicletas, "Nenhuma bicicleta cadastrada."), BorderLayout.CENTER);

        JPanel listas = new JPanel(new GridLayout(2, 1, 0, 16));
        listas.setOpaque(false);
        listas.add(painelClientes);
        listas.add(painelBicicletas);

        add(header, BorderLayout.NORTH);
        add(listas, BorderLayout.CENTER);
    }

    private void cadastrarCliente() {
        JTextField cpf = new JTextField();
        JTextField nome = new JTextField();
        JTextField endereco = new JTextField();
        JTextField telefone = new JTextField();
        JTextField email = new JTextField();
        UITheme.styleField(cpf);
        UITheme.styleField(nome);
        UITheme.styleField(endereco);
        UITheme.styleField(telefone);
        UITheme.styleField(email);

        JPanel painel = new JPanel(new GridLayout(0, 2, 8, 8));
        painel.add(new JLabel("CPF:"));
        painel.add(cpf);
        painel.add(new JLabel("Nome completo:"));
        painel.add(nome);
        painel.add(new JLabel("Endereço:"));
        painel.add(endereco);
        painel.add(new JLabel("Telefone:"));
        painel.add(telefone);
        painel.add(new JLabel("E-mail:"));
        painel.add(email);

        int opcao = JOptionPane.showConfirmDialog(this, painel, "Cadastrar cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (cpf.getText().trim().isEmpty() || nome.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("CPF e nome são obrigatórios.");
            }
            Cliente cliente = new Cliente(
                    cpf.getText().trim(),
                    nome.getText().trim(),
                    endereco.getText().trim(),
                    telefone.getText().trim(),
                    email.getText().trim()
            );
            GerenciadorBD.getInstancia().salvarCliente(cliente);
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso.");
            aoAtualizar.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar cliente: " + ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void atualizarDados() {
        GerenciadorBD bd = GerenciadorBD.getInstancia();
        modeloClientes.setRowCount(0);
        for (Cliente cliente : bd.listarClientes()) {
            modeloClientes.addRow(new Object[]{cliente.getCpf(), cliente.getNome(), cliente.getTelefone(), cliente.getEmail()});
        }

        modeloBicicletas.setRowCount(0);
        for (Bicicleta bicicleta : bd.listarBicicletas()) {
            modeloBicicletas.addRow(new Object[]{
                    bicicleta.getCodigo(), bicicleta.getModelo(), bicicleta.getMarca(), bicicleta.getCategoria(),
                    Formatadores.dinheiro(bicicleta.getValorDiaria()), bicicleta.getSituacao()
            });
        }
    }
}
