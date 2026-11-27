package clinica.ui;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.github.lgooddatepicker.optionalusertools.DateVetoPolicy;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Utilitários de interface e validação. */
final class Util {

    static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private Util() {
    }

    static boolean dataValida(String s) {
        try {
            LocalDate d = LocalDate.parse(s, DATA);
            return !d.isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    static boolean dataHoraValida(String s) {
        try {
            LocalDateTime.parse(s, DATA_HORA);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    static final Color ACENTO = Tema.PRIMARIA;
    static final Color PERIGO = Tema.PERIGO;
    static final Color FUNDO = new Color(0xF3F4F6);
    static final Color TEXTO_SUAVE = Tema.TEXTO_SUAVE;

    /** Estilo moderno para tabelas: linhas altas, sem grade, cabeçalho em destaque. */
    static void estilizarTabela(JTable t) {
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(Tema.PRIMARIA_CLARA);
        t.setSelectionForeground(Tema.TEXTO);
        t.getTableHeader().setReorderingAllowed(false);
        // cabeçalho alinhado à esquerda, igual ao conteúdo das células (princípio do alinhamento)
        if (t.getTableHeader().getDefaultRenderer() instanceof DefaultTableCellRenderer h) {
            h.setHorizontalAlignment(SwingConstants.LEFT);
        }
        t.getTableHeader().putClientProperty("FlatLaf.style", "font: bold; height: 34");
        t.putClientProperty("FlatLaf.style", "showHorizontalLines: true; intercellSpacing: 0,1");
    }

    /** Botão de ação principal (azul). */
    static JButton primario(JButton b) {
        b.putClientProperty("FlatLaf.style",
                "background: #0F766E; foreground: #FFFFFF; arc: 10; borderWidth: 0; focusWidth: 0;"
                + " hoverBackground: #115E59; pressedBackground: #134E4A; margin: 8,18,8,18");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Botão de ação destrutiva (vermelho). */
    static JButton perigo(JButton b) {
        b.putClientProperty("FlatLaf.style",
                "background: #B91C1C; foreground: #FFFFFF; arc: 10; borderWidth: 0; focusWidth: 0;"
                + " hoverBackground: #991B1B; pressedBackground: #7F1D1D; margin: 8,18,8,18");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Botão secundário (contorno arredondado). */
    static JButton secundario(JButton b) {
        b.putClientProperty("FlatLaf.style", "arc: 10; margin: 8,18,8,18");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Borda de seção: título em negrito sobre cartão branco. */
    static javax.swing.border.Border secao(String titulo) {
        javax.swing.border.TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true), " " + titulo + " ");
        tb.setTitleFont(tb.getTitleFont().deriveFont(Font.BOLD, 13f));
        return BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    /** Tabela que exibe uma mensagem amigável quando não há registros (estado vazio). */
    static JTable tabela(TableModel modelo, String mensagemVazia) {
        JTable t = new JTable(modelo) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Tema.TEXTO_SUAVE);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(mensagemVazia, (getWidth() - fm.stringWidth(mensagemVazia)) / 2, 60);
                    g2.dispose();
                }
            }
        };
        t.setFillsViewportHeight(true);
        estilizarTabela(t);
        return t;
    }

    private static final String[] MES = {"jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"};

    /** Abreviação do mês com as 3 primeiras letras, em português (ex.: "nov"). */
    static String mes3(LocalDate d) {
        return MES[d.getMonthValue() - 1];
    }

    /** "27 nov 14:30" (o ano só aparece quando não é o ano atual: "05 jan 2027 09:00"). */
    static String dataCurta(String dataHora) {
        try {
            LocalDateTime dt = LocalDateTime.parse(dataHora, DATA_HORA);
            String ano = dt.getYear() == LocalDate.now().getYear() ? "" : " " + dt.getYear();
            return String.format("%02d %s%s %02d:%02d", dt.getDayOfMonth(), mes3(dt.toLocalDate()), ano,
                    dt.getHour(), dt.getMinute());
        } catch (DateTimeParseException e) {
            return dataHora;
        }
    }

    /** Situação de uma consulta: "Hoje", "Agendada" ou "Realizada". */
    static String status(String dataHora) {
        try {
            LocalDateTime dt = LocalDateTime.parse(dataHora, DATA_HORA);
            if (dt.isBefore(LocalDateTime.now())) {
                return "Realizada";
            }
            return dt.toLocalDate().equals(LocalDate.now()) ? "Hoje" : "Agendada";
        } catch (DateTimeParseException e) {
            return "";
        }
    }

    /** Exibe o status com um marcador, texto e cor (a cor nunca é a única informação). */
    static void aplicarRenderizadorStatus(JTable t, int coluna) {
        t.getColumnModel().getColumn(coluna).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                                                           boolean foco, int l, int c) {
                super.getTableCellRendererComponent(tb, v, sel, foco, l, c);
                String s = String.valueOf(v);
                setText("● " + s);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(switch (s) {
                    case "Hoje" -> Tema.STATUS_HOJE;
                    case "Agendada" -> Tema.STATUS_AGENDADA;
                    default -> Tema.STATUS_REALIZADA;
                });
                return this;
            }
        });
    }

    /** Idade em anos a partir de "dd/mm/aaaa"; "—" quando não informada. */
    static String idade(String nascimento) {
        try {
            return java.time.Period.between(LocalDate.parse(nascimento, DATA), LocalDate.now()).getYears() + " anos";
        } catch (DateTimeParseException | NullPointerException e) {
            return "—";
        }
    }

    /**
     * Calendário em português; o usuário escolhe a data clicando (digitação desativada).
     * Para datas de nascimento o clique no mês/ano permite navegar rapidamente.
     *
     * @param futuras true para consultas (bloqueia passado); false para nascimento (bloqueia futuro)
     */
    static DatePicker seletorData(boolean futuras) {
        DatePickerSettings cfg = new DatePickerSettings(new java.util.Locale("pt", "BR"));
        cfg.setFormatForDatesCommonEra("dd/MM/yyyy");
        cfg.setAllowKeyboardEditing(false);
        cfg.setAllowEmptyDates(true);
        cfg.setSizeTextFieldMinimumWidthDefaultOverride(true);
        cfg.setSizeTextFieldMinimumWidth(130);
        DatePicker dp = new DatePicker(cfg);
        cfg.setVetoPolicy(new DateVetoPolicy() {
            @Override
            public boolean isDateAllowed(LocalDate d) {
                return futuras ? !d.isBefore(LocalDate.now()) : !d.isAfter(LocalDate.now());
            }
        });
        dp.getComponentDateTextField().setFont(dp.getComponentDateTextField().getFont().deriveFont(Font.BOLD, 14f));
        dp.getComponentToggleCalendarButton().setToolTipText("Abrir calendário");
        dp.getComponentDateTextField().putClientProperty("JTextField.placeholderText", "dd/mm/aaaa");
        return dp;
    }

    static void erro(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmar(Component pai, String msg) {
        return JOptionPane.showConfirmDialog(pai, msg, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Mensagem amigável; detalhes internos do banco não são exibidos ao usuário. */
    static String mensagemSql(java.sql.SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        if (m.contains("UNIQUE")) {
            return "Já existe um registro com esse valor único (CPF, CRM ou horário do médico).";
        }
        e.printStackTrace(); // detalhe técnico apenas no console
        return "Não foi possível concluir a operação no banco de dados.";
    }

    /** Adiciona um rótulo + campo em um painel GridBagLayout. */
    static void linha(JPanel p, int y, String rotulo, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.gridy = y;
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(rotulo), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(campo, g);
    }
}
