package clinica.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gráfico de barras em Swing puro.
 * <ul>
 *   <li>Vertical (séries no tempo, ex.: dias): categorias curtas no eixo X.</li>
 *   <li>Horizontal (categorias com nomes longos, ex.: especialidades): rótulos legíveis à esquerda.</li>
 * </ul>
 * Princípios aplicados: dado rotulado diretamente na barra (menos busca visual), eixo com números
 * inteiros, pouca tinta (grade discreta), contraste mínimo de 3:1 nas barras e destaque ao passar o mouse.
 */
class BarChart extends JComponent {

    private static final Color BARRA = new Color(0x0D9488);
    private static final Color BARRA_DESTAQUE = Tema.PRIMARIA_ESCURA;
    private static final Color GRADE = new Color(0xE5EFEC);

    private Map<String, Integer> dados = new LinkedHashMap<>();
    private boolean horizontal;
    private int hover = -1;
    private Rectangle[] areas = new Rectangle[0];

    BarChart() {
        setPreferredSize(new Dimension(360, 260));
        ToolTipManager.sharedInstance().registerComponent(this);
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int novo = -1;
                for (int i = 0; i < areas.length; i++) {
                    if (areas[i] != null && areas[i].contains(e.getPoint())) {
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

    /** @param horizontal true para barras horizontais (rótulos longos) */
    void setDados(Map<String, Integer> novos, boolean horizontal) {
        this.dados = novos;
        this.horizontal = horizontal;
        this.hover = -1;
        this.areas = new Rectangle[0];
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (hover < 0 || hover >= dados.size()) {
            return null;
        }
        String chave = (String) dados.keySet().toArray()[hover];
        int v = dados.get(chave);
        return chave.replace('\n', ' ') + ": " + v + (v == 1 ? " consulta" : " consultas");
    }

    /** Passo "redondo" do eixo, com só números inteiros e no máximo 5 marcas. */
    private static int passo(int max) {
        int p = 1;
        while ((max + p - 1) / p > 5) {
            p = p < 5 ? (p == 1 ? 2 : 5) : p * 2;
        }
        return p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont().deriveFont(Tema.FONTE_LEGENDA));
        int w = getWidth(), h = getHeight();

        if (dados.isEmpty() || dados.values().stream().allMatch(v -> v == 0)) {
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Tema.TEXTO_SUAVE);
            String m1 = "Sem consultas no período";
            String m2 = "Agende consultas para ver o gráfico.";
            g2.drawString(m1, (w - fm.stringWidth(m1)) / 2, h / 2 - 4);
            g2.drawString(m2, (w - fm.stringWidth(m2)) / 2, h / 2 + 14);
            g2.dispose();
            return;
        }
        if (horizontal) {
            pintarHorizontal(g2, w, h);
        } else {
            pintarVertical(g2, w, h);
        }
        g2.dispose();
    }

    private void pintarVertical(Graphics2D g2, int w, int h) {
        FontMetrics fm = g2.getFontMetrics();
        int maxV = dados.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int passo = passo(maxV);
        int topoEixo = ((maxV + passo - 1) / passo) * passo;
        int margemEsq = 32, margemDir = 8, margemTopo = 24, margemBase = 38;
        int areaH = h - margemBase - margemTopo;
        int areaW = w - margemEsq - margemDir;

        for (int v = 0; v <= topoEixo; v += passo) {
            int y = margemTopo + areaH - areaH * v / topoEixo;
            g2.setColor(GRADE);
            g2.drawLine(margemEsq, y, w - margemDir, y);
            g2.setColor(Tema.TEXTO_SUAVE);
            String r = String.valueOf(v);
            g2.drawString(r, margemEsq - 8 - fm.stringWidth(r), y + 4);
        }

        int n = dados.size();
        areas = new Rectangle[n];
        int slot = areaW / n;
        int larg = Math.max(6, Math.min(48, slot * 6 / 10));
        int i = 0;
        for (Map.Entry<String, Integer> en : dados.entrySet()) {
            int v = en.getValue();
            int altura = (int) Math.round((double) v / topoEixo * areaH);
            int x = margemEsq + i * slot + (slot - larg) / 2;
            int y = margemTopo + areaH - altura;
            areas[i] = new Rectangle(margemEsq + i * slot, margemTopo, slot, areaH + margemBase);

            if (v > 0) {
                g2.setColor(i == hover ? BARRA_DESTAQUE : BARRA);
                g2.fill(new RoundRectangle2D.Float(x, y, larg, altura, 6, 6));
                g2.fillRect(x, y + Math.max(0, altura - 6), larg, Math.min(6, altura)); // base reta
                // valor direto na barra (omitido quando as barras são estreitas demais para o número)
                String t = String.valueOf(v);
                if (fm.stringWidth(t) <= slot - 2) {
                    g2.setColor(Tema.TEXTO);
                    g2.drawString(t, margemEsq + i * slot + (slot - fm.stringWidth(t)) / 2, y - 5);
                }
            }
            // rótulo em duas linhas: "27" / "nov"
            g2.setColor(i == hover ? Tema.TEXTO : Tema.TEXTO_SUAVE);
            String[] linhas = en.getKey().split(" ", 2);
            for (int l = 0; l < linhas.length; l++) {
                String rot = linhas[l];
                g2.drawString(rot, margemEsq + i * slot + (slot - fm.stringWidth(rot)) / 2,
                        margemTopo + areaH + 16 + l * 14);
            }
            i++;
        }
    }

    private void pintarHorizontal(Graphics2D g2, int w, int h) {
        FontMetrics fm = g2.getFontMetrics();
        int maxV = dados.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int passo = passo(maxV);
        int topoEixo = ((maxV + passo - 1) / passo) * passo;

        int maxRotulo = 0;
        for (String k : dados.keySet()) {
            maxRotulo = Math.max(maxRotulo, fm.stringWidth(k));
        }
        int margemEsq = Math.min(maxRotulo, w * 2 / 5) + 16;
        int margemDir = 32, margemTopo = 4, margemBase = 24;
        int areaW = w - margemEsq - margemDir;
        int areaH = h - margemTopo - margemBase;

        for (int v = 0; v <= topoEixo; v += passo) {
            int x = margemEsq + areaW * v / topoEixo;
            g2.setColor(GRADE);
            g2.drawLine(x, margemTopo, x, margemTopo + areaH);
            g2.setColor(Tema.TEXTO_SUAVE);
            String r = String.valueOf(v);
            g2.drawString(r, x - fm.stringWidth(r) / 2, h - 6);
        }

        int n = dados.size();
        areas = new Rectangle[n];
        int linha = Math.min(34, areaH / n);
        int espessura = Math.max(8, linha * 6 / 10);
        int i = 0;
        for (Map.Entry<String, Integer> en : dados.entrySet()) {
            int v = en.getValue();
            int comprimento = (int) Math.round((double) v / topoEixo * areaW);
            int y = margemTopo + i * linha + (linha - espessura) / 2;
            areas[i] = new Rectangle(0, margemTopo + i * linha, w, linha);

            g2.setColor(i == hover ? Tema.TEXTO : Tema.TEXTO_SUAVE);
            String rot = en.getKey();
            while (rot.length() > 3 && fm.stringWidth(rot) > margemEsq - 16) {
                rot = rot.substring(0, rot.length() - 2) + "…";
            }
            g2.drawString(rot, margemEsq - 10 - fm.stringWidth(rot), y + espessura / 2 + 4);
            if (v > 0) {
                g2.setColor(i == hover ? BARRA_DESTAQUE : BARRA);
                g2.fill(new RoundRectangle2D.Float(margemEsq, y, comprimento, espessura, 6, 6));
                g2.fillRect(margemEsq, y, Math.min(6, comprimento), espessura);
                g2.setColor(Tema.TEXTO);
                g2.drawString(String.valueOf(v), margemEsq + comprimento + 6, y + espessura / 2 + 4);
            }
            i++;
        }
    }
}
