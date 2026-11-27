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
            e.printStackTrace(); // detalhe técnico apenas no console
            JOptionPane.showMessageDialog(null, "Não foi possível abrir o banco de dados (clinica.db).\n"
                    + "Verifique se a pasta permite gravação e tente novamente.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Tema.aplicar();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
