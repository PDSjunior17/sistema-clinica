package clinica.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Cartão de indicador: título, valor grande e legenda. Clicável (destaca ao passar o mouse). */
class StatCard extends JPanel {

    private final JLabel lblValor = new JLabel("0");
    private final JLabel lblLegenda = new JLabel(" ");
    private final Color cor;
    private boolean hover;

    StatCard(String titulo, Color cor, Runnable aoClicar) {
        this.cor = cor;
        setOpaque(false);
        setLayout(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(Tema.ESP_2, Tema.ESP_3, Tema.ESP_2, Tema.ESP_3));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(Util.TEXTO_SUAVE);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, Tema.FONTE_CORPO));
        lblValor.setFont(lblValor.getFont().deriveFont(Font.BOLD, 32f));
        lblValor.setForeground(cor);
        lblLegenda.setForeground(Util.TEXTO_SUAVE);
        lblLegenda.setFont(lblLegenda.getFont().deriveFont(Tema.FONTE_LEGENDA));
        add(lblTitulo, BorderLayout.NORTH);
        add(lblValor, BorderLayout.CENTER);
        add(lblLegenda, BorderLayout.SOUTH);

        if (aoClicar != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    aoClicar.run();
                }
            });
        }
    }

    void setDados(int valor, String legenda) {
        lblValor.setText(String.valueOf(valor));
        lblLegenda.setText(legenda);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(hover ? new Color(0xF0FDFA) : Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(hover ? cor : Tema.BORDA);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(cor);
        g2.fillRoundRect(0, 14, 4, getHeight() - 28, 4, 4);
        g2.dispose();
        super.paintComponent(g);
    }
}
