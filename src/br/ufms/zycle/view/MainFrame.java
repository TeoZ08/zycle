package br.ufms.zycle.view;

import br.ufms.zycle.controller.ZycleController;
import br.ufms.zycle.model.Funcionario;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private static final String TELA_RESUMO = "resumo";
    private static final String TELA_CLIENTE = "cliente";
    private static final String TELA_LOCACAO = "locacao";
    private static final String TELA_DEVOLUCAO = "devolucao";
    private static final String TELA_BICICLETAS = "bicicletas";
    private static final String TELA_MANUTENCAO = "manutencao";

    private final ZycleController controller;
    private final Funcionario funcionario;
    private final LocacaoPanel locacaoPanel;
    private final DevolucaoPanel devolucaoPanel;
    private final DadosPanel dadosPanel;
    private final DashboardPanel dashboardPanel;
    private final BicicletaPanel bicicletaPanel;
    private final ManutencaoPanel manutencaoPanel;
    private final CardLayout cardLayout = new CardLayout();
    private JPanel painelConteudo;
    private JButton navResumo;
    private JButton navCliente;
    private JButton navLocacao;
    private JButton navDevolucao;
    private JButton navBicicletas;
    private JButton navManutencao;

    public MainFrame(ZycleController controller, Funcionario funcionario) {
        super("Zycle - Locadora de Bicicletas");
        this.controller = controller;
        this.funcionario = funcionario;
        this.dashboardPanel = new DashboardPanel(controller);
        this.locacaoPanel = new LocacaoPanel(controller);
        this.devolucaoPanel = new DevolucaoPanel(controller);
        this.dadosPanel = new DadosPanel(controller);
        this.bicicletaPanel = new BicicletaPanel(controller);
        this.manutencaoPanel = new ManutencaoPanel(controller);
        configurarJanela();
        montarTela();
        atualizarTelas();
    }

    private void configurarJanela() {
        setSize(1280, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        UITheme.prepareFrame(this);
    }

    private void montarTela() {
        JPanel painel = new JPanel(new BorderLayout(16, 16));
        painel.setBackground(UITheme.BG);
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        painel.add(criarBarraTopo(), BorderLayout.NORTH);

        painelConteudo = new JPanel(cardLayout);
        painelConteudo.setOpaque(false);
        painelConteudo.add(comRolagem(dashboardPanel), TELA_RESUMO);
        painelConteudo.add(comRolagem(dadosPanel), TELA_CLIENTE);
        painelConteudo.add(comRolagem(locacaoPanel), TELA_LOCACAO);
        painelConteudo.add(comRolagem(devolucaoPanel), TELA_DEVOLUCAO);
        painelConteudo.add(comRolagem(bicicletaPanel), TELA_BICICLETAS);
        painelConteudo.add(comRolagem(manutencaoPanel), TELA_MANUTENCAO);

        JPanel corpo = new JPanel(new BorderLayout(16, 0));
        corpo.setOpaque(false);
        corpo.add(criarNavegacao(), BorderLayout.WEST);
        corpo.add(painelConteudo, BorderLayout.CENTER);
        painel.add(corpo, BorderLayout.CENTER);

        setContentPane(painel);
        selecionarTela(TELA_RESUMO);
    }

    private JPanel criarBarraTopo() {
        JPanel topo = new JPanel(new BorderLayout(16, 16));
        topo.setBorder(UITheme.createCardBorder(14));
        topo.setBackground(UITheme.SURFACE);

        JPanel left = new JPanel(new BorderLayout(0, 4));
        left.setOpaque(false);
        JLabel titulo = UITheme.section("Zycle | Sistema para Locadora de Bicicletas");
        JLabel subtitulo = UITheme.body("Login, clientes, frota, locação, devolução e manutenção.");
        subtitulo.setForeground(UITheme.MUTED);
        left.add(titulo, BorderLayout.NORTH);
        left.add(subtitulo, BorderLayout.CENTER);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 4));
        right.setOpaque(false);
        JLabel usuario = new JLabel("Usuário: " + funcionario.getNome(), SwingConstants.RIGHT);
        usuario.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        usuario.setForeground(UITheme.TEXT);
        JLabel perfil = new JLabel("Perfil: " + funcionario.getTipoPermissao(), SwingConstants.RIGHT);
        perfil.setFont(UITheme.BODY);
        perfil.setForeground(UITheme.MUTED);
        right.add(usuario);
        right.add(perfil);

        topo.add(left, BorderLayout.WEST);
        topo.add(right, BorderLayout.EAST);
        return topo;
    }

    private JPanel criarNavegacao() {
        JPanel nav = UITheme.createSurfacePanel(new BorderLayout(0, 16));
        nav.setPreferredSize(new Dimension(220, 0));

        JPanel marca = new JPanel(new BorderLayout(0, 8));
        marca.setOpaque(false);
        ImageIcon logo = UITheme.loadLogo(132, 104);
        if (logo != null) {
            JLabel logoLabel = new JLabel(logo);
            logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            marca.add(logoLabel, BorderLayout.NORTH);
        }
        JLabel nome = new JLabel("Zycle", SwingConstants.CENTER);
        nome.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        nome.setForeground(UITheme.PRIMARY_DARK);
        marca.add(nome, BorderLayout.CENTER);

        JPanel botoes = new JPanel();
        botoes.setOpaque(false);
        botoes.setLayout(new BoxLayout(botoes, BoxLayout.Y_AXIS));
        navResumo = criarBotaoNavegacao("Resumo", controller::abrirResumo);
        navCliente = criarBotaoNavegacao("Cliente", controller::abrirCliente);
        navBicicletas = criarBotaoNavegacao("Bicicletas", controller::abrirBicicletas);
        navLocacao = criarBotaoNavegacao("Realizar locação", controller::abrirLocacao);
        navDevolucao = criarBotaoNavegacao("Realizar devolução", controller::abrirDevolucao);
        navManutencao = criarBotaoNavegacao("Manutenção", controller::abrirManutencoes);
        adicionarBotaoNav(botoes, navResumo);
        adicionarBotaoNav(botoes, navCliente);
        adicionarBotaoNav(botoes, navBicicletas);
        adicionarBotaoNav(botoes, navLocacao);
        adicionarBotaoNav(botoes, navDevolucao);
        adicionarBotaoNav(botoes, navManutencao);

        JButton sair = UITheme.navButton("Trocar usuário");
        sair.setToolTipText("Encerrar a sessão atual e voltar para o login");
        sair.addActionListener(e -> controller.trocarUsuario());

        nav.add(marca, BorderLayout.NORTH);
        nav.add(botoes, BorderLayout.CENTER);
        nav.add(sair, BorderLayout.SOUTH);
        return nav;
    }

    private JScrollPane comRolagem(JComponent conteudo) {
        JScrollPane scroll = new JScrollPane(conteudo);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JButton criarBotaoNavegacao(String texto, Runnable acao) {
        JButton botao = UITheme.navButton(texto);
        botao.addActionListener(e -> acao.run());
        return botao;
    }

    private void adicionarBotaoNav(JPanel painel, JButton botao) {
        painel.add(botao);
        painel.add(Box.createVerticalStrut(8));
    }

    public void exibirResumo() {
        selecionarTela(TELA_RESUMO);
    }

    public void exibirCliente() {
        selecionarTela(TELA_CLIENTE);
    }

    public void exibirLocacao() {
        selecionarTela(TELA_LOCACAO);
    }

    public void exibirDevolucao() {
        selecionarTela(TELA_DEVOLUCAO);
    }

    public void exibirBicicletas() {
        selecionarTela(TELA_BICICLETAS);
    }

    public void exibirManutencoes() {
        selecionarTela(TELA_MANUTENCAO);
    }

    public void fechar() {
        dispose();
    }

    private void selecionarTela(String tela) {
        if (painelConteudo != null) {
            cardLayout.show(painelConteudo, tela);
        }
        UITheme.styleNavButton(navResumo, TELA_RESUMO.equals(tela));
        UITheme.styleNavButton(navCliente, TELA_CLIENTE.equals(tela));
        UITheme.styleNavButton(navLocacao, TELA_LOCACAO.equals(tela));
        UITheme.styleNavButton(navDevolucao, TELA_DEVOLUCAO.equals(tela));
        UITheme.styleNavButton(navBicicletas, TELA_BICICLETAS.equals(tela));
        UITheme.styleNavButton(navManutencao, TELA_MANUTENCAO.equals(tela));
    }

    public void atualizarTelas() {
        dashboardPanel.atualizarDados();
        locacaoPanel.atualizarDados();
        devolucaoPanel.atualizarDados();
        dadosPanel.atualizarDados();
        bicicletaPanel.atualizarDados();
        manutencaoPanel.atualizarDados();
    }
}
