package clinica.ui;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Sistema para Clínica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Pacientes", new PacientePanel());
        abas.addTab("Médicos", new MedicoPanel());
        add(abas);
        setSize(800, 560);
        setLocationRelativeTo(null);
    }
}
