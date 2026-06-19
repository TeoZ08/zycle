package br.ufms.zycle.view;

import br.ufms.zycle.controller.ZycleController;
import br.ufms.zycle.model.Bicicleta;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final ZycleController controller;
    private final JLabel totalClientes = new JLabel("0");
    private final JLabel totalBikes = new JLabel("0");
    private final JLabel bikesDisponiveis = new JLabel("0");
    private final JLabel locacoesAtivas = new JLabel("0");
    private final JLabel bikesEmManutencao = new JLabel("0");
    private final JLabel manutencoesAtivas = new JLabel("0");
    private final JLabel clientesStatus = new JLabel();
    private final JLabel frotaStatus = new JLabel();
    private final JLabel locacaoStatus = new JLabel();

    public DashboardPanel(ZycleController controller) {
        this.controller = controller;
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

        JPanel cards = new JPanel(new GridLayout(2, 3, 16, 16));
        cards.setOpaque(false);
        cards.add(UITheme.createMetricCard("Clientes", "Cadastros ativos", totalClientes, UITheme.PRIMARY_DARK));
        cards.add(UITheme.createMetricCard("Bicicletas", "Total cadastrado na frota", totalBikes, UITheme.PRIMARY));
        cards.add(UITheme.createMetricCard("Disponíveis", "Bicicletas prontas para locação", bikesDisponiveis, UITheme.ACCENT.darker()));
        cards.add(UITheme.createMetricCard("Locações ativas", "Fluxos em andamento", locacoesAtivas, UITheme.PRIMARY_DARK));
        cards.add(UITheme.createMetricCard("Em manutenção", "Bicicletas indisponíveis", bikesEmManutencao, UITheme.WARNING));
        cards.add(UITheme.createMetricCard("Manutenções ativas", "Reparos aguardando conclusão", manutencoesAtivas, UITheme.WARNING));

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

        JPanel botoes = new JPanel(new GridLayout(2, 2, 10, 10));
        botoes.setOpaque(false);
        JButton dados = UITheme.secondaryButton("Clientes");
        dados.addActionListener(e -> controller.abrirCliente());
        JButton bicicletas = UITheme.secondaryButton("Bicicletas");
        bicicletas.addActionListener(e -> controller.abrirBicicletas());
        JButton locacao = UITheme.primaryButton("Nova locação");
        locacao.addActionListener(e -> controller.abrirLocacao());
        JButton manutencao = UITheme.secondaryButton("Manutenção");
        manutencao.addActionListener(e -> controller.abrirManutencoes());
        botoes.add(dados);
        botoes.add(bicicletas);
        botoes.add(locacao);
        botoes.add(manutencao);

        panel.add(botoes, BorderLayout.CENTER);
        return panel;
    }

    public void atualizarDados() {
        int disponiveis = 0;
        int emManutencao = 0;
        for (Bicicleta bike : controller.listarBicicletas()) {
            if (bike.estaDisponivel()) disponiveis++;
            if (Bicicleta.SITUACAO_EM_MANUTENCAO.equals(bike.getSituacao())) emManutencao++;
        }
        int clientes = controller.listarClientes().size();
        int bicicletas = controller.listarBicicletas().size();
        int locacoes = controller.listarLocacoes().size();
        int ativas = controller.listarLocacoesEmAndamento().size();

        totalClientes.setText(String.valueOf(clientes));
        totalBikes.setText(String.valueOf(bicicletas));
        bikesDisponiveis.setText(String.valueOf(disponiveis));
        locacoesAtivas.setText(String.valueOf(ativas));
        bikesEmManutencao.setText(String.valueOf(emManutencao));
        manutencoesAtivas.setText(String.valueOf(controller.listarManutencoesEmAndamento().size()));

        clientesStatus.setText(clientes == 0 ? "Nenhum cliente cadastrado." : clientes + " cliente(s) cadastrado(s).");
        frotaStatus.setText(disponiveis + " de " + bicicletas + " bicicleta(s) disponíveis; " + emManutencao + " em manutenção.");
        locacaoStatus.setText(locacoes == 0 ? "Nenhuma locação registrada." : ativas + " de " + locacoes + " locação(ões) em andamento.");
    }
}
