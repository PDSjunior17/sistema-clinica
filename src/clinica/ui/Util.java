package clinica.ui;

import javax.swing.*;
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

    static final Color ACENTO = new Color(0x2563EB);
    static final Color PERIGO = new Color(0xDC2626);
    static final Color FUNDO = new Color(0xF3F4F6);
    static final Color TEXTO_SUAVE = new Color(0x6B7280);

    /** Estilo moderno para tabelas: linhas altas, sem grade, cabeçalho em destaque. */
    static void estilizarTabela(JTable t) {
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(0xDBEAFE));
        t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().putClientProperty("FlatLaf.style", "font: bold; height: 34");
        t.putClientProperty("FlatLaf.style", "showHorizontalLines: true; intercellSpacing: 0,1");
    }

    /** Botão de ação principal (azul). */
    static JButton primario(JButton b) {
        b.putClientProperty("FlatLaf.style",
                "background: #2563EB; foreground: #FFFFFF; arc: 10; borderWidth: 0; focusWidth: 0;"
                + " hoverBackground: #1D4ED8; pressedBackground: #1E40AF; margin: 6,16,6,16");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Botão de ação destrutiva (vermelho). */
    static JButton perigo(JButton b) {
        b.putClientProperty("FlatLaf.style",
                "background: #DC2626; foreground: #FFFFFF; arc: 10; borderWidth: 0; focusWidth: 0;"
                + " hoverBackground: #B91C1C; pressedBackground: #991B1B; margin: 6,16,6,16");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Botão secundário (contorno arredondado). */
    static JButton secundario(JButton b) {
        b.putClientProperty("FlatLaf.style", "arc: 10; margin: 6,16,6,16");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Borda de seção: título em negrito sobre cartão branco. */
    static javax.swing.border.Border secao(String titulo) {
        javax.swing.border.TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB), 1, true), " " + titulo + " ");
        tb.setTitleFont(tb.getTitleFont().deriveFont(Font.BOLD, 13f));
        return BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(6, 8, 6, 8));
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
