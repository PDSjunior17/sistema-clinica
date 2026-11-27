package clinica.ui;

import clinica.dao.DashboardDAO;
import clinica.model.Consulta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Consumer;

/** Tela inicial: indicadores clicáveis, gráfico interativo e próximas consultas. */
public class DashboardPanel extends JPanel {

    private final DashboardDAO dao = new DashboardDAO();
    private final StatCard cardPacientes;
    private final StatCard cardMedicos;
    private final StatCard cardHoje;
    private final StatCard cardFuturas;
    private final BarChart grafico = new BarChart();
    private final JComboBox<String> cmbVisao =
            new JComboBox<>(new String[]{"Por especialidade", "Próximos 7 dias", "Próximos 14 dias"});
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Data/Hora", "Status", "Paciente", "Médico"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = Util.tabela(modelo, "Nenhuma consulta agendada");
    private final JLabel lblSaudacao = new JLabel();

    /** @param navegar chamado com o nome da página destino (usado pelos cartões e atalhos). */
    public DashboardPanel(Consumer<String> navegar) {
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));

        lblSaudacao.setForeground(Util.TEXTO_SUAVE);
        JButton btnAtualizar = Util.secundario(new JButton("Atualizar"));
        btnAtualizar.addActionListener(e -> carregar(true));
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(lblSaudacao, BorderLayout.WEST);
        topo.add(btnAtualizar, BorderLayout.EAST);

        cardPacientes = new StatCard("PACIENTES", Tema.PRIMARIA, () -> navegar.accept("Pacientes"));
        cardMedicos = new StatCard("MÉDICOS", new Color(0x1D4ED8), () -> navegar.accept("Médicos"));
        cardHoje = new StatCard("CONSULTAS HOJE", Tema.STATUS_HOJE, () -> navegar.accept("Consultas"));
        cardFuturas = new StatCard("CONSULTAS FUTURAS", new Color(0x6D28D9), () -> navegar.accept("Consultas"));
        JPanel cartoes = new JPanel(new GridLayout(1, 4, 16, 0));
        cartoes.add(cardPacientes);
        cartoes.add(cardMedicos);
        cartoes.add(cardHoje);
        cartoes.add(cardFuturas);

        // Gráfico
        cmbVisao.addActionListener(e -> carregarGrafico());
        JLabel tg = new JLabel("Consultas");
        tg.setFont(tg.getFont().deriveFont(Font.BOLD, 15f));
        JPanel cabGrafico = new JPanel(new BorderLayout());
        cabGrafico.add(tg, BorderLayout.WEST);
        cabGrafico.add(cmbVisao, BorderLayout.EAST);
        JPanel painelGrafico = cartao();
        painelGrafico.add(cabGrafico, BorderLayout.NORTH);
        painelGrafico.add(grafico, BorderLayout.CENTER);

        // Próximas consultas + ações rápidas
        JLabel tp = new JLabel("Próximas consultas");
        tp.setFont(tp.getFont().deriveFont(Font.BOLD, 15f));
        Util.aplicarRenderizadorStatus(tabela, 1);
        // Data/Hora e Status com largura fixa; Paciente e Médico dividem o restante
        var cm = tabela.getColumnModel();
        cm.getColumn(0).setMinWidth(112);
        cm.getColumn(0).setMaxWidth(112);
        cm.getColumn(1).setMinWidth(105);
        cm.getColumn(1).setMaxWidth(105);
        JPanel painelProximas = cartao();
        painelProximas.add(tp, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tabela);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        painelProximas.add(sp, BorderLayout.CENTER);

        JButton b1 = Util.primario(new JButton("+ Paciente"));
        b1.addActionListener(e -> navegar.accept("Pacientes"));
        JButton b2 = Util.secundario(new JButton("+ Médico"));
        b2.addActionListener(e -> navegar.accept("Médicos"));
        JButton b3 = Util.secundario(new JButton("+ Consulta"));
        b3.addActionListener(e -> navegar.accept("Consultas"));
        JPanel atalhos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atalhos.add(b1);
        atalhos.add(b2);
        atalhos.add(b3);
        painelProximas.add(atalhos, BorderLayout.SOUTH);

        // Gráfico ocupa ~40% e a lista de consultas ~60% da largura
        JPanel meio = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridx = 0;
        gc.weightx = 0.4;
        gc.insets = new Insets(0, 0, 0, 8);
        meio.add(painelGrafico, gc);
        gc.gridx = 1;
        gc.weightx = 0.6;
        gc.insets = new Insets(0, 8, 0, 0);
        meio.add(painelProximas, gc);

        JPanel norte = new JPanel(new BorderLayout(0, 14));
        norte.add(topo, BorderLayout.NORTH);
        norte.add(cartoes, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);
        add(meio, BorderLayout.CENTER);
    }

    private JPanel cartao() {
        JPanel p = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(Tema.BORDA);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }

    /** Recarrega todos os indicadores, o gráfico e a lista. */
    public void carregar() {
        carregar(false);
    }

    /** @param manual true quando o usuário clicou em Atualizar (mostra confirmação visual). */
    private void carregar(boolean manual) {
        try {
            int hojeQtd = dao.consultasNoDia(LocalDate.now());
            int pac = dao.contarPacientes();
            int med = dao.contarMedicos();
            int total = dao.contarConsultas();
            int fut = dao.consultasFuturas();
            cardPacientes.setDados(pac, "cadastrados");
            cardMedicos.setDados(med, "cadastrados");
            cardHoje.setDados(hojeQtd, hojeQtd == 1 ? "agendada para hoje" : "agendadas para hoje");
            cardFuturas.setDados(fut, "de " + total + " no total");

            modelo.setRowCount(0);
            List<Consulta> prox = dao.proximas(8);
            for (Consulta k : prox) {
                modelo.addRow(new Object[]{Util.dataCurta(k.getDataHora()), Util.status(k.getDataHora()), k.getNomePaciente(), k.getNomeMedico()});
            }
            carregarGrafico();
            lblSaudacao.setText(saudacao() + "! Atualizado às "
                    + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + ".");
            repaint();
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    private void carregarGrafico() {
        try {
            switch (cmbVisao.getSelectedIndex()) {
                case 0 -> grafico.setDados(dao.porEspecialidade());
                case 1 -> grafico.setDados(dao.porDia(7));
                default -> grafico.setDados(dao.porDia(14));
            }
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    private String saudacao() {
        int h = LocalTime.now().getHour();
        return h < 12 ? "Bom dia" : h < 18 ? "Boa tarde" : "Boa noite";
    }
}
