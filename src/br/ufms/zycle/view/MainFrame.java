package br.ufms.zycle.view;

import br.ufms.zycle.dao.GerenciadorBD;
import br.ufms.zycle.model.Funcionario;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private static final String TELA_RESUMO = "resumo";
    private static final String TELA_CLIENTE = "cliente";
    private static final String TELA_LOCACAO = "locacao";
    private static final String TELA_DEVOLUCAO = "devolucao";

    private final Funcionario funcionario;
    private final LocacaoPanel locacaoPanel;
    private final DevolucaoPanel devolucaoPanel;
    private final DadosPanel dadosPanel;
    private final DashboardPanel dashboardPanel;
    private final CardLayout cardLayout = new CardLayout();
    private JPanel painelConteudo;
    private JButton navResumo;
    private JButton navCliente;
    private JButton navLocacao;
    private JButton navDevolucao;

    public MainFrame(Funcionario funcionario) {
        super("Zycle - Locadora de Bicicletas");
        this.funcionario = funcionario;
        this.dashboardPanel = new DashboardPanel(
                () -> selecionarTela(TELA_CLIENTE),
                () -> selecionarTela(TELA_LOCACAO),
                () -> selecionarTela(TELA_DEVOLUCAO));
        this.locacaoPanel = new LocacaoPanel(this::atualizarTudo);
        this.devolucaoPanel = new DevolucaoPanel(this::atualizarTudo);
        this.dadosPanel = new DadosPanel(this::atualizarTudo);
        configurarJanela();
        montarTela();
        atualizarTudo();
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
        painelConteudo.add(dashboardPanel, TELA_RESUMO);
        painelConteudo.add(dadosPanel, TELA_CLIENTE);
        painelConteudo.add(locacaoPanel, TELA_LOCACAO);
        painelConteudo.add(devolucaoPanel, TELA_DEVOLUCAO);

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
        JLabel subtitulo = UITheme.body("Login, locação, devolução e cadastro de clientes.");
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
        navResumo = criarBotaoNavegacao("Resumo", TELA_RESUMO);
        navCliente = criarBotaoNavegacao("Cliente", TELA_CLIENTE);
        navLocacao = criarBotaoNavegacao("Realizar locação", TELA_LOCACAO);
        navDevolucao = criarBotaoNavegacao("Realizar devolução", TELA_DEVOLUCAO);
        adicionarBotaoNav(botoes, navResumo);
        adicionarBotaoNav(botoes, navCliente);
        adicionarBotaoNav(botoes, navLocacao);
        adicionarBotaoNav(botoes, navDevolucao);

        JButton sair = UITheme.navButton("Trocar usuário");
        sair.setToolTipText("Encerrar a sessão atual e voltar para o login");
        sair.addActionListener(e -> trocarUsuario());

        nav.add(marca, BorderLayout.NORTH);
        nav.add(botoes, BorderLayout.CENTER);
        nav.add(sair, BorderLayout.SOUTH);
        return nav;
    }

    private JButton criarBotaoNavegacao(String texto, String tela) {
        JButton botao = UITheme.navButton(texto);
        botao.addActionListener(e -> selecionarTela(tela));
        return botao;
    }

    private void adicionarBotaoNav(JPanel painel, JButton botao) {
        painel.add(botao);
        painel.add(Box.createVerticalStrut(8));
    }

    private void trocarUsuario() {
        GerenciadorBD.getInstancia().encerrarSessao();
        new LoginFrame().setVisible(true);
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
    }

    private void atualizarTudo() {
        GerenciadorBD bd = GerenciadorBD.getInstancia();
        dashboardPanel.atualizar(bd);
        locacaoPanel.atualizarDados();
        devolucaoPanel.atualizarDados();
        dadosPanel.atualizarDados();
    }
}
