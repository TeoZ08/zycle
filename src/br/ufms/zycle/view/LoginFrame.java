package br.ufms.zycle.view;

import br.ufms.zycle.controller.ControladoraLogin;
import br.ufms.zycle.model.Funcionario;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final ControladoraLogin controladoraLogin = new ControladoraLogin();
    private final JTextField campoLogin = new JTextField(16);
    private final JPasswordField campoSenha = new JPasswordField(16);

    public LoginFrame() {
        super("Zycle - Login");
        configurarJanela();
        montarTela();
    }

    private void configurarJanela() {
        setSize(980, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 560));
        UITheme.prepareFrame(this);
    }

    private void montarTela() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(UITheme.BG);

        JPanel branding = new BrandingPanel();
        JPanel loginCard = montarLoginCard();

        root.add(branding);
        root.add(loginCard);
        setContentPane(root);
    }

    private JPanel montarLoginCard() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BG);

        JPanel card = UITheme.createSurfacePanel(new BorderLayout(0, 18));
        card.setPreferredSize(new Dimension(360, 420));

        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        JLabel title = UITheme.title("Entrar no sistema");
        JLabel subtitle = UITheme.body("Acesso administrativo para operação da locadora.");
        subtitle.setForeground(UITheme.MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        adicionarCampo(form, c, 0, "Usuário", campoLogin);
        adicionarCampo(form, c, 2, "Senha", campoSenha);
        UITheme.styleField(campoLogin);
        UITheme.styleField(campoSenha);

        JPanel help = new JPanel(new GridLayout(2, 1, 0, 4));
        help.setOpaque(false);
        JLabel cred1 = UITheme.body("Administrador: admin / 123");
        cred1.setForeground(UITheme.MUTED);
        JLabel cred2 = UITheme.body("Funcionário: func / 123");
        cred2.setForeground(UITheme.MUTED);
        help.add(cred1);
        help.add(cred2);

        JButton loginButton = UITheme.primaryButton("Entrar");
        loginButton.addActionListener(e -> autenticar());
        getRootPane().setDefaultButton(loginButton);

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.add(help, BorderLayout.NORTH);
        footer.add(loginButton, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        wrapper.add(card);
        return wrapper;
    }

    private void adicionarCampo(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(UITheme.body(label), c);
        c.gridy = row + 1;
        form.add(field, c);
    }

    private void autenticar() {
        try {
            Funcionario funcionario = controladoraLogin.autenticar(campoLogin.getText().trim(), new String(campoSenha.getPassword()));
            new MainFrame(funcionario).setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Falha no login", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class BrandingPanel extends JPanel {
        BrandingPanel() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
            montarConteudo();
        }

        private void montarConteudo() {
            JPanel inner = new JPanel();
            inner.setOpaque(false);
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

            ImageIcon logo = UITheme.loadLogo(300, 300);
            if (logo != null) {
                JLabel logoLabel = new JLabel(logo);
                logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                inner.add(logoLabel);
                inner.add(Box.createVerticalStrut(16));
            }

            JLabel title = new JLabel("Zycle");
            title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
            title.setForeground(Color.WHITE);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            inner.add(title);
            inner.add(Box.createVerticalStrut(8));

            JLabel text = new JLabel("Sistema desktop para locação de bicicletas.");
            text.setFont(UITheme.BODY);
            text.setForeground(new Color(235, 244, 255));
            text.setAlignmentX(Component.LEFT_ALIGNMENT);
            inner.add(text);
            inner.add(Box.createVerticalStrut(24));

            inner.add(feature("Atendimento interno"));
            inner.add(Box.createVerticalStrut(10));
            inner.add(feature("Locação e devolução"));
            inner.add(Box.createVerticalStrut(10));
            inner.add(feature("Frota acompanhada"));
            inner.add(Box.createVerticalStrut(10));
            inner.add(feature("Clientes cadastrados pelo operador"));

            add(inner, BorderLayout.CENTER);
        }

        private JLabel feature(String text) {
            JLabel label = new JLabel("• " + text);
            label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
            label.setForeground(new Color(235, 244, 255));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            return label;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.ACCENT);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
