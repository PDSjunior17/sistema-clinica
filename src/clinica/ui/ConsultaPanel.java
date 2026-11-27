package clinica.ui;

import clinica.dao.ConsultaDAO;
import clinica.dao.MedicoDAO;
import clinica.dao.PacienteDAO;
import clinica.model.Consulta;
import clinica.model.Medico;
import clinica.model.Paciente;

import com.github.lgooddatepicker.components.DatePicker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ConsultaPanel extends JPanel {

    private final ConsultaDAO dao = new ConsultaDAO();
    private final PacienteDAO pacienteDao = new PacienteDAO();
    private final MedicoDAO medicoDao = new MedicoDAO();
    private final JComboBox<Paciente> cmbPaciente = new JComboBox<>();
    private final JComboBox<Medico> cmbMedico = new JComboBox<>();
    private final DatePicker seletorData = Util.seletorData(true);
    private final JSpinner relogio = criarRelogio();
    private final JTextField txtObs = new JTextField(30);
    private final JTextField txtBusca = new JTextField(24);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Data/Hora", "Status", "Paciente", "Médico", "Observações"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = Util.tabela(modelo, "Nenhuma consulta encontrada");

    public ConsultaPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(Tema.ESP_1, Tema.ESP_3, Tema.ESP_3, Tema.ESP_3));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(Util.secao("Agendar consulta"));
        Util.linha(form, 0, "Paciente*", cmbPaciente);
        Util.linha(form, 1, "Médico*", cmbMedico);
        Util.linha(form, 2, "Data*", compacto(seletorData));
        Util.linha(form, 3, "Horário*", compacto(relogio));
        Util.linha(form, 4, "Observações", txtObs);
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
        g.gridy = 5;
        g.gridx = 1;
        g.anchor = GridBagConstraints.WEST;
        form.add(botoes, g);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar:"));
        txtBusca.putClientProperty("JTextField.placeholderText", "Paciente, médico ou data");
        busca.add(txtBusca);
        JButton btnBuscar = new JButton("Buscar");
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

        Util.aplicarRenderizadorStatus(tabela, 2);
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
        if (p == null || m == null) {
            Util.erro(this, "Cadastre ao menos um paciente e um médico antes de agendar.");
            return;
        }
        LocalDate data = seletorData.getDate();
        if (data == null) {
            Util.erro(this, "Escolha a data da consulta no calendário.");
            return;
        }
        LocalTime hora;
        try {
            relogio.commitEdit();
            hora = LocalTime.ofInstant(((Date) relogio.getValue()).toInstant(), java.time.ZoneId.systemDefault());
        } catch (java.text.ParseException e) {
            Util.erro(this, "Horário inválido. Digite no formato hh:mm (ex.: 14:30).");
            return;
        }
        if (LocalDateTime.of(data, hora.withSecond(0).withNano(0)).isBefore(LocalDateTime.now())) {
            Util.erro(this, "A consulta não pode ser agendada no passado.");
            return;
        }
        String dh = data.format(clinica.model.Validacao.DATA) + " "
                + hora.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        try {
            dao.inserir(new Consulta(p.getId(), m.getId(), dh, txtObs.getText().trim()));
            seletorData.clear();
            relogio.setValue(horaPadrao());
            txtObs.setText("");
            carregar();
            Util.info(this, "Consulta agendada com sucesso.");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                Util.erro(this, "Este médico já possui consulta nesse horário.");
            } else {
                Util.erro(this, Util.mensagemSql(e));
            }
        } catch (IllegalArgumentException e) {
            Util.erro(this, e.getMessage());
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
                modelo.addRow(new Object[]{k.getId(), k.getDataHora(), Util.status(k.getDataHora()), k.getNomePaciente(),
                        k.getNomeMedico(), k.getObservacoes()});
            }
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    /** Mantém o componente com tamanho natural, alinhado à esquerda. */
    private static JPanel compacto(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.add(c);
        return p;
    }

    private static Date horaPadrao() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 8);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        return c.getTime();
    }

    /** Relógio digital: campo hh:mm onde se digita o horário (ou ajusta com as setas). */
    private static JSpinner criarRelogio() {
        SpinnerDateModel modelo = new SpinnerDateModel(horaPadrao(), null, null, Calendar.MINUTE);
        JSpinner sp = new JSpinner(modelo);
        JSpinner.DateEditor ed = new JSpinner.DateEditor(sp, "HH:mm");
        sp.setEditor(ed);
        JTextField campo = ed.getTextField();
        campo.setHorizontalAlignment(JTextField.CENTER);
        campo.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        campo.setForeground(Tema.TEXTO);
        campo.setColumns(5);
        sp.setPreferredSize(new Dimension(120, 42));
        return sp;
    }
}
