package br.ufms.zycle.view;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public final class UITheme {
    public static final Color BG = new Color(242, 245, 249);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(22, 104, 220);
    public static final Color PRIMARY_DARK = new Color(24, 67, 156);
    public static final Color PRIMARY_SOFT = new Color(232, 241, 255);
    public static final Color ACCENT = new Color(85, 210, 88);
    public static final Color SUCCESS = new Color(35, 166, 112);
    public static final Color WARNING = new Color(230, 147, 41);
    public static final Color TEXT = new Color(32, 39, 54);
    public static final Color MUTED = new Color(107, 118, 134);
    public static final Color BORDER = new Color(225, 230, 238);
    public static final Color ROW_ALT = new Color(248, 250, 253);
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    public static final Font SUBTITLE = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font SECTION = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private UITheme() {}

    public static void prepareFrame(Window window) {
        if (window instanceof JFrame frame) {
            frame.getContentPane().setBackground(BG);
        }
    }

    public static JPanel createSurfacePanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(createCardBorder(18));
        return panel;
    }

    public static Border createCardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                new RoundedLineBorder(BORDER, 18),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel body(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(TEXT);
        return label;
    }

    public static JButton primaryButton(String text) {
        JButton button = new RoundedButton(text);
        styleButton(button, PRIMARY, Color.WHITE);
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new RoundedButton(text);
        styleButton(button, new Color(236, 242, 249), TEXT);
        return button;
    }

    public static JButton navButton(String text) {
        JButton button = new RoundedButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setPreferredSize(new Dimension(188, 44));
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        styleNavButton(button, false);
        return button;
    }

    public static void styleNavButton(JButton button, boolean selected) {
        if (button == null) {
            return;
        }
        Color background = selected ? PRIMARY_SOFT : SURFACE;
        Color foreground = selected ? PRIMARY_DARK : MUTED;
        button.setFont(new Font(Font.SANS_SERIF, selected ? Font.BOLD : Font.PLAIN, 14));
        button.setForeground(foreground);
        if (button instanceof RoundedButton rounded) {
            rounded.setButtonColors(background, selected ? new Color(221, 235, 255) : new Color(247, 249, 252));
        } else {
            button.setBackground(background);
        }
    }

    private static void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(BODY);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        if (button instanceof RoundedButton rounded) {
            rounded.setButtonColors(bg, bg.brighter());
        }
    }

    public static void styleField(JComponent component) {
        component.setFont(BODY);
        component.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(BORDER, 12),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        component.setBackground(Color.WHITE);
        component.setForeground(TEXT);
        component.putClientProperty("JComponent.roundRect", true);
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        styleField(comboBox);
        comboBox.setMaximumRowCount(8);
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                label.setFont(BODY);
                if (isSelected) {
                    label.setBackground(PRIMARY);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(SURFACE);
                    label.setForeground(TEXT);
                }
                return label;
            }
        });
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(231, 242, 255));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setGridColor(BORDER);
        table.setBorder(BorderFactory.createEmptyBorder());
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                label.setForeground(TEXT);
                if (isSelected) {
                    label.setBackground(new Color(225, 239, 255));
                } else {
                    label.setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                }
                return label;
            }
        });
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        header.setBackground(new Color(246, 249, 253));
        header.setForeground(TEXT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                label.setForeground(TEXT);
                label.setBackground(new Color(246, 249, 253));
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                return label;
            }
        });
    }

    public static JScrollPane createTableScrollPane(JTable table, String emptyText) {
        JScrollPane scrollPane = new JScrollPane(table) {
            @Override
            public void paint(Graphics g) {
                super.paint(g);
                if (table.getModel().getRowCount() > 0) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(BODY);
                g2.setColor(MUTED);
                FontMetrics fm = g2.getFontMetrics();
                Rectangle viewport = getViewport().getBounds();
                int x = viewport.x + Math.max(16, (viewport.width - fm.stringWidth(emptyText)) / 2);
                int y = viewport.y + (viewport.height + fm.getAscent()) / 2;
                g2.drawString(emptyText, x, y);
                g2.dispose();
            }
        };
        scrollPane.setBorder(new RoundedLineBorder(BORDER, 14));
        scrollPane.getViewport().setBackground(SURFACE);
        table.getModel().addTableModelListener(e -> scrollPane.repaint());
        return scrollPane;
    }

    public static JPanel createMetricCard(String title, String subtitle, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(SURFACE);
        card.setBorder(createCardBorder(16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        titleLabel.setForeground(TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(SMALL);
        subtitleLabel.setForeground(MUTED);
        top.add(titleLabel, BorderLayout.NORTH);
        top.add(subtitleLabel, BorderLayout.SOUTH);

        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public static ImageIcon loadLogo(int width, int height) {
        String[] resourceCandidates = {
                "/br/ufms/zycle/view/assets/zycle_logo_sem_fundo.png",
                "/br/ufms/zycle/view/assets/zycle_logo.png",
                "/br/ufms/zycle/view/assets/zycle_logo.jpg"
        };
        for (String path : resourceCandidates) {
            try (InputStream stream = UITheme.class.getResourceAsStream(path)) {
                if (stream != null) {
                    BufferedImage image = ImageIO.read(stream);
                    return scaleLogo(image, width, height);
                }
            } catch (IOException ignored) {
            }
        }

        String[] fileCandidates = {
                "src/br/ufms/zycle/view/assets/zycle_logo_sem_fundo.png",
                "src/br/ufms/zycle/view/assets/zycle_logo.png",
                "src/br/ufms/zycle/view/assets/zycle_logo.jpg",
                "out/br/ufms/zycle/view/assets/zycle_logo_sem_fundo.png",
                "out/br/ufms/zycle/view/assets/zycle_logo.png",
                "out/br/ufms/zycle/view/assets/zycle_logo.jpg"
        };
        for (String path : fileCandidates) {
            File file = new File(path);
            if (file.exists()) {
                try {
                    BufferedImage image = ImageIO.read(file);
                    return scaleLogo(image, width, height);
                } catch (IOException ignored) {
                }
            }
        }
        return null;
    }

    private static ImageIcon scaleLogo(BufferedImage image, int maxWidth, int maxHeight) {
        if (image == null) {
            return null;
        }
        double ratio = Math.min((double) maxWidth / image.getWidth(), (double) maxHeight / image.getHeight());
        if (ratio <= 0) {
            return new ImageIcon(image);
        }
        int targetWidth = Math.max(1, (int) Math.round(image.getWidth() * ratio));
        int targetHeight = Math.max(1, (int) Math.round(image.getHeight() * ratio));
        BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(image, 0, 0, targetWidth, targetHeight, null);
        g2.dispose();
        return new ImageIcon(scaled);
    }

    private static class RoundedButton extends JButton {
        private Color normalBackground = PRIMARY;
        private Color hoverBackground = PRIMARY.brighter();
        private boolean hovering;

        RoundedButton(String text) {
            super(text);
            setRolloverEnabled(true);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        void setButtonColors(Color normalBackground, Color hoverBackground) {
            this.normalBackground = normalBackground;
            this.hoverBackground = hoverBackground;
            setBackground(normalBackground);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = isEnabled() ? (hovering ? hoverBackground : normalBackground) : new Color(229, 234, 240);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int arc;

        RoundedLineBorder(Color color, int arc) {
            this.color = color;
            this.arc = arc;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.top = insets.bottom = 1;
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            Shape shape = new RoundRectangle2D.Float(x, y, width - 1, height - 1, arc, arc);
            g2.draw(shape);
            g2.dispose();
        }
    }
}
