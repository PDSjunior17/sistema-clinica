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
            new String[]{"Data e hora", "Status", "Paciente", "Médico"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = Util.tabela(modelo, "Nenhuma consulta agendada");
    private final JLabel lblSaudacao = new JLabel();
    private final JLabel tituloGrafico = new JLabel("Consultas por especialidade");
    private final JLabel subtituloGrafico = new JLabel(" ");

    /** @param navegar chamado com o nome da página destino (usado pelos cartões e atalhos). */
    public DashboardPanel(Consumer<String> navegar) {
        setLayout(new BorderLayout(0, Tema.ESP_2));
        setBorder(BorderFactory.createEmptyBorder(Tema.ESP_1, Tema.ESP_3, Tema.ESP_3, Tema.ESP_3));

        lblSaudacao.setForeground(Util.TEXTO_SUAVE);
        JButton btnAtualizar = Util.secundario(new JButton("Atualizar"));
        btnAtualizar.addActionListener(e -> carregar(true));
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(lblSaudacao, BorderLayout.WEST);
        topo.add(btnAtualizar, BorderLayout.EAST);

        cardPacientes = new StatCard("Pacientes", Tema.PRIMARIA, () -> navegar.accept("Pacientes"));
        cardMedicos = new StatCard("Médicos", new Color(0x1D4ED8), () -> navegar.accept("Médicos"));
        cardHoje = new StatCard("Consultas hoje", Tema.STATUS_HOJE, () -> navegar.accept("Consultas"));
        cardFuturas = new StatCard("Consultas futuras", new Color(0x6D28D9), () -> navegar.accept("Consultas"));
        JPanel cartoes = new JPanel(new GridLayout(1, 4, Tema.ESP_2, 0));
        cartoes.add(cardPacientes);
        cartoes.add(cardMedicos);
        cartoes.add(cardHoje);
        cartoes.add(cardFuturas);

        // Gráfico
        cmbVisao.setPreferredSize(new Dimension(150, 32)); // largura fixa: o layout não "pula" ao trocar a visão
        cmbVisao.addActionListener(e -> carregarGrafico());
        tituloGrafico.setFont(tituloGrafico.getFont().deriveFont(Font.BOLD, Tema.FONTE_TITULO_SECAO));
        subtituloGrafico.setFont(subtituloGrafico.getFont().deriveFont(Tema.FONTE_LEGENDA));
        subtituloGrafico.setForeground(Tema.TEXTO_SUAVE);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.add(tituloGrafico);
        textos.add(subtituloGrafico);
        JPanel cabGrafico = new JPanel(new BorderLayout());
        cabGrafico.add(textos, BorderLayout.WEST);
        cabGrafico.add(cmbVisao, BorderLayout.EAST);
        JPanel painelGrafico = cartao();
        painelGrafico.add(cabGrafico, BorderLayout.NORTH);
        painelGrafico.add(grafico, BorderLayout.CENTER);

        // Próximas consultas + ações rápidas
        JLabel tp = new JLabel("Próximas consultas");
        tp.setFont(tp.getFont().deriveFont(Font.BOLD, Tema.FONTE_TITULO_SECAO));
        JLabel tpSub = new JLabel("Em ordem de data");
        tpSub.setFont(tpSub.getFont().deriveFont(Tema.FONTE_LEGENDA));
        tpSub.setForeground(Tema.TEXTO_SUAVE);
        JPanel textosProx = new JPanel(new GridLayout(2, 1, 0, 2));
        textosProx.add(tp);
        textosProx.add(tpSub);
        Util.aplicarRenderizadorStatus(tabela, 1);
        // Data/Hora e Status com largura fixa; Paciente e Médico dividem o restante
        var cm = tabela.getColumnModel();
        cm.getColumn(0).setMinWidth(112);
        cm.getColumn(0).setMaxWidth(112);
        cm.getColumn(1).setMinWidth(105);
        cm.getColumn(1).setMaxWidth(105);
        JPanel painelProximas = cartao();
        painelProximas.add(textosProx, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tabela);
        sp.setBorder(BorderFactory.createEmptyBorder(Tema.ESP_1, 0, Tema.ESP_1, 0));
        painelProximas.add(sp, BorderLayout.CENTER);

        JButton b1 = Util.primario(new JButton("Novo paciente"));
        b1.addActionListener(e -> navegar.accept("Pacientes"));
        JButton b2 = Util.secundario(new JButton("Novo médico"));
        b2.addActionListener(e -> navegar.accept("Médicos"));
        JButton b3 = Util.secundario(new JButton("Nova consulta"));
        b3.addActionListener(e -> navegar.accept("Consultas"));
        JPanel atalhos = new JPanel(new FlowLayout(FlowLayout.LEFT, Tema.ESP_1, 0));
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
        gc.weightx = 0.42;
        gc.insets = new Insets(0, 0, 0, Tema.ESP_1);
        meio.add(painelGrafico, gc);
        gc.gridx = 1;
        gc.weightx = 0.58;
        gc.insets = new Insets(0, Tema.ESP_1, 0, 0);
        meio.add(painelProximas, gc);

        JPanel norte = new JPanel(new BorderLayout(0, Tema.ESP_2));
        norte.add(topo, BorderLayout.NORTH);
        norte.add(cartoes, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);
        add(meio, BorderLayout.CENTER);
    }

    private JPanel cartao() {
        JPanel p = new JPanel(new BorderLayout(0, Tema.ESP_1)) {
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
        p.setBorder(BorderFactory.createEmptyBorder(Tema.ESP_2, Tema.ESP_2, Tema.ESP_2, Tema.ESP_2));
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
            cardPacientes.setDados(pac, pac == 1 ? "cadastrado" : "cadastrados");
            cardMedicos.setDados(med, med == 1 ? "cadastrado" : "cadastrados");
            cardHoje.setDados(hojeQtd, hojeQtd == 1 ? "agendada" : "agendadas");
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
            java.util.Map<String, Integer> dados;
            boolean horizontal;
            switch (cmbVisao.getSelectedIndex()) {
                case 0 -> {
                    dados = dao.porEspecialidade();
                    horizontal = true;
                    tituloGrafico.setText("Consultas por especialidade");
                }
                case 1 -> {
                    dados = dao.porDia(7);
                    horizontal = false;
                    tituloGrafico.setText("Consultas por dia");
                }
                default -> {
                    dados = dao.porDia(14);
                    horizontal = false;
                    tituloGrafico.setText("Consultas por dia");
                }
            }
            int total = dados.values().stream().mapToInt(Integer::intValue).sum();
            String periodo = cmbVisao.getSelectedIndex() == 0 ? "todas as datas"
                    : "próximos " + (cmbVisao.getSelectedIndex() == 1 ? 7 : 14) + " dias";
            subtituloGrafico.setText(total + (total == 1 ? " consulta" : " consultas") + " · " + periodo);
            grafico.setDados(dados, horizontal);
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    private String saudacao() {
        int h = LocalTime.now().getHour();
        return h < 12 ? "Bom dia" : h < 18 ? "Boa tarde" : "Boa noite";
    }
}
