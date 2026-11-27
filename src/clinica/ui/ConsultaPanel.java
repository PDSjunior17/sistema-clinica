package clinica.ui;

import clinica.dao.ConsultaDAO;
import clinica.dao.MedicoDAO;
import clinica.dao.PacienteDAO;
import clinica.model.Consulta;
import clinica.model.Medico;
import clinica.model.Paciente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ConsultaPanel extends JPanel {

    private final ConsultaDAO dao = new ConsultaDAO();
    private final PacienteDAO pacienteDao = new PacienteDAO();
    private final MedicoDAO medicoDao = new MedicoDAO();
    private final JComboBox<Paciente> cmbPaciente = new JComboBox<>();
    private final JComboBox<Medico> cmbMedico = new JComboBox<>();
    private final JTextField txtDataHora = new JTextField(16);
    private final JTextField txtObs = new JTextField(30);
    private final JTextField txtBusca = new JTextField(20);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Data/Hora", "Paciente", "Médico", "Observações"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public ConsultaPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(Util.secao("Agendar consulta"));
        Util.linha(form, 0, "Paciente*", cmbPaciente);
        Util.linha(form, 1, "Médico*", cmbMedico);
        Util.linha(form, 2, "Data/Hora* (dd/mm/aaaa hh:mm)", txtDataHora);
        Util.linha(form, 3, "Observações", txtObs);
        JButton btnSalvar = new JButton("Agendar");
        Util.primario(btnSalvar);
        btnSalvar.addActionListener(e -> salvar());
        JButton btnAtualizar = new JButton("Atualizar listas");
        Util.secundario(btnAtualizar);
        btnAtualizar.addActionListener(e -> atualizar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnAtualizar);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 4;
        g.gridx = 1;
        g.anchor = GridBagConstraints.WEST;
        form.add(botoes, g);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar (paciente, médico ou data):"));
        busca.add(txtBusca);
        JButton btnBuscar = new JButton("Consultar");
        Util.secundario(btnBuscar);
        btnBuscar.addActionListener(e -> carregar());
        txtBusca.addActionListener(e -> carregar());
        JButton btnExcluir = new JButton("Excluir selecionada");
        Util.perigo(btnExcluir);
        btnExcluir.addActionListener(e -> excluir());
        busca.add(btnBuscar);
        busca.add(btnExcluir);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(busca, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        Util.estilizarTabela(tabela);
        add(form, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        atualizar();
    }

    /** Recarrega as listas de pacientes/médicos e a tabela (chamado ao abrir a aba). */
    public void atualizar() {
        try {
            cmbPaciente.removeAllItems();
            for (Paciente p : pacienteDao.buscar("")) {
                cmbPaciente.addItem(p);
            }
            cmbMedico.removeAllItems();
            for (Medico m : medicoDao.buscar("")) {
                cmbMedico.addItem(m);
            }
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
        carregar();
    }

    private void salvar() {
        Paciente p = (Paciente) cmbPaciente.getSelectedItem();
        Medico m = (Medico) cmbMedico.getSelectedItem();
        String dh = txtDataHora.getText().trim();
        if (p == null || m == null) {
            Util.erro(this, "Cadastre ao menos um paciente e um médico antes de agendar.");
            return;
        }
        if (!Util.dataHoraValida(dh)) {
            Util.erro(this, "Data/hora inválida. Use dd/mm/aaaa hh:mm (ex.: 10/12/2026 14:30).");
            return;
        }
        try {
            dao.inserir(new Consulta(p.getId(), m.getId(), dh, txtObs.getText().trim()));
            txtDataHora.setText("");
            txtObs.setText("");
            carregar();
            Util.info(this, "Consulta agendada com sucesso.");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                Util.erro(this, "Este médico já possui consulta nesse horário.");
            } else {
                Util.erro(this, Util.mensagemSql(e));
            }
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Util.erro(this, "Selecione uma consulta na tabela.");
            return;
        }
        int id = (int) modelo.getValueAt(linha, 0);
        if (!Util.confirmar(this, "Excluir a consulta selecionada?")) {
            return;
        }
        try {
            dao.excluir(id);
            carregar();
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    public void carregar() {
        try {
            List<Consulta> lista = dao.buscar(txtBusca.getText().trim());
            modelo.setRowCount(0);
            for (Consulta k : lista) {
                modelo.addRow(new Object[]{k.getId(), k.getDataHora(), k.getNomePaciente(),
                        k.getNomeMedico(), k.getObservacoes()});
            }
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }
}
