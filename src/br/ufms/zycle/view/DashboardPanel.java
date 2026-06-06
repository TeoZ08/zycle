package br.ufms.zycle.view;

import br.ufms.zycle.dao.GerenciadorBD;
import br.ufms.zycle.model.Bicicleta;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final Runnable abrirDados;
    private final Runnable abrirLocacao;
    private final Runnable abrirDevolucao;
    private final JLabel totalClientes = new JLabel("0");
    private final JLabel totalBikes = new JLabel("0");
    private final JLabel bikesDisponiveis = new JLabel("0");
    private final JLabel locacoesAtivas = new JLabel("0");
    private final JLabel clientesStatus = new JLabel();
    private final JLabel frotaStatus = new JLabel();
    private final JLabel locacaoStatus = new JLabel();

    public DashboardPanel(Runnable abrirDados, Runnable abrirLocacao, Runnable abrirDevolucao) {
        this.abrirDados = abrirDados;
        this.abrirLocacao = abrirLocacao;
        this.abrirDevolucao = abrirDevolucao;
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setBackground(UITheme.BG);
        montarTela();
    }

    private void montarTela() {
        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setOpaque(false);

        JPanel header = UITheme.createSurfacePanel(new BorderLayout(18, 8));
        ImageIcon logo = UITheme.loadLogo(94, 92);
        if (logo != null) {
            header.add(new JLabel(logo), BorderLayout.WEST);
        }
        JPanel textos = new JPanel(new BorderLayout(0, 8));
        textos.setOpaque(false);
        JLabel titulo = UITheme.title("Resumo operacional");
        JLabel descricao = UITheme.body("Acompanhe os dados cadastrados e o fluxo atual de locações da Zycle.");
        descricao.setForeground(UITheme.MUTED);
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(descricao, BorderLayout.CENTER);
        header.add(textos, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 16));
        cards.setOpaque(false);
        cards.add(UITheme.createMetricCard("Clientes", "Cadastros ativos", totalClientes, UITheme.PRIMARY_DARK));
        cards.add(UITheme.createMetricCard("Bicicletas", "Total cadastrado na frota", totalBikes, UITheme.PRIMARY));
        cards.add(UITheme.createMetricCard("Disponíveis", "Bicicletas prontas para locação", bikesDisponiveis, UITheme.ACCENT.darker()));
        cards.add(UITheme.createMetricCard("Locações ativas", "Fluxos em andamento", locacoesAtivas, UITheme.PRIMARY_DARK));

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 16));
        lower.setOpaque(false);
        lower.add(createStatusBox());
        lower.add(createActionsBox());

        content.add(header, BorderLayout.NORTH);
        content.add(cards, BorderLayout.CENTER);
        content.add(lower, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    private JPanel createStatusBox() {
        JPanel panel = UITheme.createSurfacePanel(new BorderLayout(0, 10));
        panel.add(UITheme.section("Situação atual"), BorderLayout.NORTH);

        JPanel linhas = new JPanel();
        linhas.setOpaque(false);
        linhas.setLayout(new BoxLayout(linhas, BoxLayout.Y_AXIS));
        linhas.add(createStatusLine("Clientes", clientesStatus));
        linhas.add(Box.createVerticalStrut(10));
        linhas.add(createStatusLine("Frota", frotaStatus));
        linhas.add(Box.createVerticalStrut(10));
        linhas.add(createStatusLine("Locações", locacaoStatus));
        panel.add(linhas, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatusLine(String titulo, JLabel valor) {
        JPanel linha = new JPanel(new BorderLayout(8, 2));
        linha.setOpaque(false);
        JLabel label = new JLabel(titulo);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        label.setForeground(UITheme.TEXT);
        valor.setFont(UITheme.BODY);
        valor.setForeground(UITheme.MUTED);
        linha.add(label, BorderLayout.NORTH);
        linha.add(valor, BorderLayout.CENTER);
        return linha;
    }

    private JPanel createActionsBox() {
        JPanel panel = UITheme.createSurfacePanel(new BorderLayout(0, 12));
        panel.add(UITheme.section("Atalhos"), BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(3, 1, 0, 10));
        botoes.setOpaque(false);
        JButton dados = UITheme.secondaryButton("Clientes e bicicletas");
        dados.addActionListener(e -> abrirDados.run());
        JButton locacao = UITheme.primaryButton("Nova locação");
        locacao.addActionListener(e -> abrirLocacao.run());
        JButton devolucao = UITheme.secondaryButton("Registrar devolução");
        devolucao.addActionListener(e -> abrirDevolucao.run());
        botoes.add(dados);
        botoes.add(locacao);
        botoes.add(devolucao);

        panel.add(botoes, BorderLayout.CENTER);
        return panel;
    }

    public void atualizar(GerenciadorBD bd) {
        int disponiveis = 0;
        for (Bicicleta bike : bd.listarBicicletas()) {
            if (bike.estaDisponivel()) disponiveis++;
        }
        int clientes = bd.listarClientes().size();
        int bicicletas = bd.listarBicicletas().size();
        int locacoes = bd.listarLocacoes().size();
        int ativas = bd.listarLocacoesEmAndamento().size();

        totalClientes.setText(String.valueOf(clientes));
        totalBikes.setText(String.valueOf(bicicletas));
        bikesDisponiveis.setText(String.valueOf(disponiveis));
        locacoesAtivas.setText(String.valueOf(ativas));

        clientesStatus.setText(clientes == 0 ? "Nenhum cliente cadastrado." : clientes + " cliente(s) cadastrado(s).");
        frotaStatus.setText(disponiveis + " de " + bicicletas + " bicicleta(s) disponíveis.");
        locacaoStatus.setText(locacoes == 0 ? "Nenhuma locação registrada." : ativas + " de " + locacoes + " locação(ões) em andamento.");
    }
}
