package clinica.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/** Gráfico de barras desenhado em Swing puro, com destaque e dica ao passar o mouse. */
class BarChart extends JComponent {

    private Map<String, Integer> dados = new LinkedHashMap<>();
    private int hover = -1;
    private Rectangle[] areas = new Rectangle[0];

    BarChart() {
        setPreferredSize(new Dimension(400, 260));
        ToolTipManager.sharedInstance().registerComponent(this);
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int novo = -1;
                for (int i = 0; i < areas.length; i++) {
                    if (areas[i].contains(e.getPoint())) {
                        novo = i;
                    }
                }
                if (novo != hover) {
                    hover = novo;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        });
    }

    void setDados(Map<String, Integer> novos) {
        this.dados = novos;
        this.hover = -1;
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (hover < 0 || hover >= dados.size()) {
            return null;
        }
        String chave = (String) dados.keySet().toArray()[hover];
        int v = dados.get(chave);
        return chave + ": " + v + (v == 1 ? " consulta" : " consultas");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        FontMetrics fm = g2.getFontMetrics();

        if (dados.isEmpty() || dados.values().stream().allMatch(v -> v == 0)) {
            g2.setColor(Util.TEXTO_SUAVE);
            String msg = "Sem consultas para exibir";
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int max = Math.max(4, dados.values().stream().mapToInt(Integer::intValue).max().orElse(1));
        int margemEsq = 32, margemBase = 40, margemTopo = 22;
        int areaH = h - margemBase - margemTopo;
        int areaW = w - margemEsq - 8;

        // Linhas de grade e eixo Y
        g2.setColor(new Color(0xE2EFEC));
        int passos = Math.min(max, 4);
        for (int i = 0; i <= passos; i++) {
            int y = margemTopo + areaH - areaH * i / passos;
            g2.drawLine(margemEsq, y, w - 8, y);
            g2.setColor(Util.TEXTO_SUAVE);
            String r = String.valueOf(Math.round((double) max * i / passos));
            g2.drawString(r, margemEsq - 8 - fm.stringWidth(r), y + 4);
            g2.setColor(new Color(0xE2EFEC));
        }

        int n = dados.size();
        areas = new Rectangle[n];
        int slot = areaW / n;
        int larg = Math.min(56, slot - 14);
        int i = 0;
        for (Map.Entry<String, Integer> en : dados.entrySet()) {
            int v = en.getValue();
            int altura = (int) ((double) v / max * areaH);
            int x = margemEsq + i * slot + (slot - larg) / 2;
            int y = margemTopo + areaH - altura;
            areas[i] = new Rectangle(margemEsq + i * slot, margemTopo, slot, areaH + margemBase);

            g2.setColor(i == hover ? Tema.PRIMARIA : new Color(0x2DD4BF));
            if (v > 0) {
                g2.fill(new RoundRectangle2D.Float(x, y, larg, altura, 8, 8));
                g2.fillRect(x, Math.max(y + altura - 8, y), larg, Math.min(8, altura)); // base reta
            }
            if (i == hover && v > 0) {
                g2.setColor(new Color(0x111827));
                g2.setFont(g2.getFont().deriveFont(Font.BOLD));
                String t = String.valueOf(v);
                g2.drawString(t, x + (larg - fm.stringWidth(t)) / 2 - 2, y - 6);
                g2.setFont(g2.getFont().deriveFont(Font.PLAIN));
            }
            // rótulo em até duas linhas (ex.: "27" / "nov"), truncado se necessário
            g2.setColor(i == hover ? new Color(0x111827) : Util.TEXTO_SUAVE);
            g2.setFont(g2.getFont().deriveFont(11f));
            FontMetrics fmr = g2.getFontMetrics();
            String[] linhas = en.getKey().split(" ", 2);
            for (int l = 0; l < linhas.length; l++) {
                String rot = linhas[l];
                while (rot.length() > 3 && fmr.stringWidth(rot) > slot - 2) {
                    rot = rot.substring(0, rot.length() - 2) + "…";
                }
                g2.drawString(rot, margemEsq + i * slot + (slot - fmr.stringWidth(rot)) / 2, h - 22 + l * 14);
            }
            i++;
        }
        g2.dispose();
    }
}
