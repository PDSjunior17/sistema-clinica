package clinica.ui;

import clinica.dao.PacienteDAO;
import clinica.model.Paciente;

import com.github.lgooddatepicker.components.DatePicker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PacientePanel extends JPanel {

    private final PacienteDAO dao = new PacienteDAO();
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtCpf = new JTextField(14);
    private final DatePicker seletorNascimento = Util.seletorData(false);
    private final JTextField txtTelefone = new JTextField(15);
    private final JTextField txtBusca = new JTextField(24);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nome", "CPF", "Nascimento", "Idade", "Telefone"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = Util.tabela(modelo, "Nenhum paciente encontrado");

    public PacientePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(Tema.ESP_1, Tema.ESP_3, Tema.ESP_3, Tema.ESP_3));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(Util.secao("Novo paciente"));
        Util.linha(form, 0, "Nome*", txtNome);
        txtCpf.putClientProperty("JTextField.placeholderText", "Somente números");
        Util.linha(form, 1, "CPF*", txtCpf);
        Util.linha(form, 2, "Nascimento", compacto(seletorNascimento));
        Util.linha(form, 3, "Telefone", txtTelefone);
        JButton btnSalvar = new JButton("Salvar");
        Util.primario(btnSalvar);
        btnSalvar.addActionListener(e -> salvar());
        JButton btnLimpar = new JButton("Limpar");
        Util.secundario(btnLimpar);
        btnLimpar.addActionListener(e -> limpar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnSalvar);
        botoes.add(btnLimpar);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 4;
        g.gridx = 1;
        g.anchor = GridBagConstraints.WEST;
        form.add(botoes, g);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar:"));
        txtBusca.putClientProperty("JTextField.placeholderText", "Nome ou CPF");
        busca.add(txtBusca);
        JButton btnBuscar = new JButton("Buscar");
        Util.secundario(btnBuscar);
        btnBuscar.addActionListener(e -> carregar());
        txtBusca.addActionListener(e -> carregar());
        JButton btnExcluir = new JButton("Excluir selecionado");
        Util.perigo(btnExcluir);
        btnExcluir.addActionListener(e -> excluir());
        busca.add(btnBuscar);
        busca.add(btnExcluir);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(busca, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        add(form, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        carregar();
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().replaceAll("\\D", "");
        java.time.LocalDate dn = seletorNascimento.getDate();
        String nasc = dn == null ? "" : dn.format(clinica.model.Validacao.DATA);
        String tel = txtTelefone.getText().trim();
        if (nome.isEmpty()) {
            Util.erro(this, "Informe o nome do paciente.");
            return;
        }
        if (cpf.length() != 11) {
            Util.erro(this, "O CPF deve ter 11 dígitos.");
            return;
        }
        if (!nasc.isEmpty() && !Util.dataValida(nasc)) {
            Util.erro(this, "Data de nascimento inválida. Use dd/mm/aaaa (não pode ser futura).");
            return;
        }
        try {
            dao.inserir(new Paciente(nome, cpf, nasc, tel));
            limpar();
            carregar();
            Util.info(this, "Paciente cadastrado com sucesso.");
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        } catch (IllegalArgumentException e) {
            Util.erro(this, e.getMessage());
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Util.erro(this, "Selecione um paciente na tabela.");
            return;
        }
        int id = (int) modelo.getValueAt(linha, 0);
        String nome = (String) modelo.getValueAt(linha, 1);
        if (!Util.confirmar(this, "Excluir o paciente \"" + nome
                + "\"?\nAs consultas dele também serão excluídas.")) {
            return;
        }
        try {
            dao.excluir(id);
            carregar();
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    /** Recarrega a tabela conforme o filtro de busca. */
    public void carregar() {
        try {
            List<Paciente> lista = dao.buscar(txtBusca.getText().trim());
            modelo.setRowCount(0);
            for (Paciente p : lista) {
                modelo.addRow(new Object[]{p.getId(), p.getNome(), p.getCpf(),
                        p.getDataNascimento(), Util.idade(p.getDataNascimento()), p.getTelefone()});
            }
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    private void limpar() {
        txtNome.setText("");
        txtCpf.setText("");
        seletorNascimento.clear();
        txtTelefone.setText("");
        txtNome.requestFocus();
    }

    private static JPanel compacto(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.add(c);
        return p;
    }
}
