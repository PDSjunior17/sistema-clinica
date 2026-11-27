package clinica.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/** Janela principal: barra lateral de navegação + área de conteúdo com cabeçalho. */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel conteudo = new JPanel(cards);
    private final JLabel titulo = new JLabel();
    private final Map<String, JToggleButton> botoes = new LinkedHashMap<>();
    private final Map<String, Runnable> aoAbrir = new LinkedHashMap<>();
    private final ButtonGroup grupo = new ButtonGroup();
    private final JPanel menu = new JPanel();
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private final JLabel marca = new JLabel();
    private final JButton btnRecolher = new JButton();
    private boolean recolhido = false;

    private static final int LARGURA_ABERTO = 168;
    private static final int LARGURA_RECOLHIDO = 60;

    public MainFrame() {
        super("Sistema para Clínica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        PacientePanel pacientes = new PacientePanel();
        MedicoPanel medicos = new MedicoPanel();
        ConsultaPanel consultas = new ConsultaPanel();

        DashboardPanel dashboard = new DashboardPanel(this::irPara);

        montarSidebar();
        adicionarPagina("Dashboard", dashboard, dashboard::carregar);
        adicionarPagina("Pacientes", pacientes, pacientes::carregar);
        adicionarPagina("Médicos", medicos, medicos::carregar);
        adicionarPagina("Consultas", consultas, consultas::atualizar);

        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        titulo.setForeground(Tema.TEXTO);
        titulo.setBorder(BorderFactory.createEmptyBorder(18, 24, 6, 24));
        JPanel direita = new JPanel(new BorderLayout());
        direita.setBackground(Color.WHITE);
        direita.add(titulo, BorderLayout.NORTH);
        direita.add(conteudo, BorderLayout.CENTER);
        add(direita, BorderLayout.CENTER);

        irPara("Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    private void montarSidebar() {
        sidebar.setBackground(Tema.LATERAL);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDA));

        marca.setForeground(Tema.PRIMARIA);
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 18f));
        sidebar.add(marca, BorderLayout.NORTH);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        sidebar.add(menu, BorderLayout.CENTER);

        btnRecolher.setFocusPainted(false);
        btnRecolher.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRecolher.putClientProperty("FlatLaf.style",
                "background: #EAF5F3; foreground: #4B5563; borderWidth: 0; focusWidth: 0; arc: 10;"
                + " hoverBackground: #D3EBE7; margin: 6,10,6,10");
        btnRecolher.addActionListener(e -> definirRecolhido(!recolhido));
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 8, 10, 8));
        rodape.add(btnRecolher, BorderLayout.CENTER);
        sidebar.add(rodape, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
        definirRecolhido(false);
    }

    /** Alterna o menu entre largura normal (texto) e recolhido (apenas a inicial de cada item). */
    public final void definirRecolhido(boolean valor) {
        recolhido = valor;
        sidebar.setPreferredSize(new Dimension(valor ? LARGURA_RECOLHIDO : LARGURA_ABERTO, 0));
        marca.setText(valor ? "✚" : "✚  Clínica");
        marca.setHorizontalAlignment(valor ? SwingConstants.CENTER : SwingConstants.LEFT);
        marca.setBorder(BorderFactory.createEmptyBorder(16, valor ? 0 : 16, 16, valor ? 0 : 8));
        btnRecolher.setText(valor ? "»" : "«  Recolher");
        btnRecolher.setToolTipText(valor ? "Expandir menu" : "Recolher menu");
        for (Map.Entry<String, JToggleButton> e : botoes.entrySet()) {
            JToggleButton b = e.getValue();
            b.setText(valor ? e.getKey().substring(0, 1) : e.getKey());
            b.setHorizontalAlignment(valor ? SwingConstants.CENTER : SwingConstants.LEFT);
        }
        sidebar.revalidate();
        sidebar.repaint();
    }

    /** Registra uma página no menu lateral e no CardLayout. */
    protected final void adicionarPagina(String nome, JComponent painel, Runnable aoAbrirPagina) {
        JToggleButton b = new JToggleButton(nome);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(Tema.TEXTO);
        b.setFont(b.getFont().deriveFont(Font.PLAIN, 13f));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style",
                "background: #EAF5F3; selectedBackground: #0F766E; hoverBackground: #D3EBE7;"
                + " selectedForeground: #FFFFFF; borderWidth: 0; focusWidth: 0; arc: 10;"
                + " margin: 8,12,8,12");
        b.setToolTipText(nome + " (Ctrl+" + (botoes.size() + 1) + ")");
        int tecla = botoes.size() + 1;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_0 + tecla, InputEvent.CTRL_DOWN_MASK), "ir" + nome);
        getRootPane().getActionMap().put("ir" + nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                irPara(nome);
            }
        });
        b.addItemListener(e -> b.setForeground(b.isSelected() ? Color.WHITE : Tema.TEXTO));
        b.addActionListener(e -> irPara(nome));
        grupo.add(b);
        menu.add(b);
        menu.add(Box.createVerticalStrut(3));
        botoes.put(nome, b);
        if (recolhido) {
            b.setText(nome.substring(0, 1));
            b.setHorizontalAlignment(SwingConstants.CENTER);
        }
        aoAbrir.put(nome, aoAbrirPagina);
        conteudo.add(painel, nome);
    }

    /** Mostra a página indicada, atualizando seus dados. */
    public final void irPara(String nome) {
        botoes.get(nome).setSelected(true);
        titulo.setText(nome);
        cards.show(conteudo, nome);
        aoAbrir.get(nome).run();
    }
}
