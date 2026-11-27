package clinica;

import clinica.db.Conexao;
import clinica.ui.MainFrame;
import clinica.ui.Tema;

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
        Tema.aplicar();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
