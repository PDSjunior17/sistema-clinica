package clinica.ui;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Janela principal: barra lateral de navegação + área de conteúdo com cabeçalho. */
public class MainFrame extends JFrame {

    private static final Color SIDEBAR = new Color(0x111827);
    private static final Color SIDEBAR_HOVER = new Color(0x1F2937);

    private final CardLayout cards = new CardLayout();
    private final JPanel conteudo = new JPanel(cards);
    private final JLabel titulo = new JLabel();
    private final Map<String, JToggleButton> botoes = new LinkedHashMap<>();
    private final Map<String, Runnable> aoAbrir = new LinkedHashMap<>();
    private final ButtonGroup grupo = new ButtonGroup();
    private final JPanel menu = new JPanel();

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

        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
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
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel marca = new JLabel("  ✚  Clínica");
        marca.setForeground(Color.WHITE);
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 20f));
        marca.setBorder(BorderFactory.createEmptyBorder(24, 12, 24, 12));
        sidebar.add(marca, BorderLayout.NORTH);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        sidebar.add(menu, BorderLayout.CENTER);

        JLabel rodape = new JLabel("Sistema para Clínica v2");
        rodape.setForeground(new Color(0x6B7280));
        rodape.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 12));
        sidebar.add(rodape, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
    }

    /** Registra uma página no menu lateral e no CardLayout. */
    protected final void adicionarPagina(String nome, JComponent painel, Runnable aoAbrirPagina) {
        JToggleButton b = new JToggleButton(nome);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(new Color(0xD1D5DB));
        b.setFont(b.getFont().deriveFont(Font.PLAIN, 14f));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style",
                "background: #111827; selectedBackground: #2563EB; hoverBackground: #1F2937;"
                + " selectedForeground: #FFFFFF; borderWidth: 0; focusWidth: 0; arc: 10;"
                + " margin: 8,16,8,16; toolbar.hoverBackground: #1F2937");
        b.addActionListener(e -> irPara(nome));
        grupo.add(b);
        menu.add(b);
        menu.add(Box.createVerticalStrut(4));
        botoes.put(nome, b);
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
