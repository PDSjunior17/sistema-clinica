package clinica;

import clinica.db.Conexao;
import clinica.ui.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco de dados:\n"
                    + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Tema moderno (FlatLaf) idêntico em Linux e Windows
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Panel.background", java.awt.Color.WHITE);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("defaultFont", new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 13));
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
