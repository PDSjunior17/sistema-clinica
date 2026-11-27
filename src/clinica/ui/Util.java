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

    /** Mensagem amigável para erros comuns do SQLite. */
    static String mensagemSql(java.sql.SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        if (m.contains("UNIQUE")) {
            return "Já existe um registro com esse valor único (CPF, CRM ou horário do médico).";
        }
        return "Erro no banco de dados: " + m;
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
