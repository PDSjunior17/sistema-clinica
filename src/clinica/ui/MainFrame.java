package clinica.ui;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Sistema para Clínica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        PacientePanel pacientes = new PacientePanel();
        MedicoPanel medicos = new MedicoPanel();
        ConsultaPanel consultas = new ConsultaPanel();
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Pacientes", pacientes);
        abas.addTab("Médicos", medicos);
        abas.addTab("Consultas", consultas);
        // Ao trocar de aba, recarrega os dados para refletir cadastros/exclusões feitos em outras abas
        abas.addChangeListener(e -> {
            switch (abas.getSelectedIndex()) {
                case 0 -> pacientes.carregar();
                case 1 -> medicos.carregar();
                case 2 -> consultas.atualizar();
                default -> { }
            }
        });
        add(abas);
        setSize(850, 580);
        setLocationRelativeTo(null);
    }
}
