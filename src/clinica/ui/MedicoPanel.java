package clinica.ui;

import clinica.dao.MedicoDAO;
import clinica.model.Medico;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MedicoPanel extends JPanel {

    private final MedicoDAO dao = new MedicoDAO();
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtCrm = new JTextField(12);
    private final JTextField txtEspecialidade = new JTextField(20);
    private final JTextField txtBusca = new JTextField(24);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nome", "CRM", "Especialidade"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = Util.tabela(modelo, "Nenhum médico encontrado");

    public MedicoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(Tema.ESP_1, Tema.ESP_3, Tema.ESP_3, Tema.ESP_3));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(Util.secao("Novo médico"));
        Util.linha(form, 0, "Nome*", txtNome);
        Util.linha(form, 1, "CRM*", txtCrm);
        Util.linha(form, 2, "Especialidade*", txtEspecialidade);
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
        g.gridy = 3;
        g.gridx = 1;
        g.anchor = GridBagConstraints.WEST;
        form.add(botoes, g);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar:"));
        txtBusca.putClientProperty("JTextField.placeholderText", "Nome, CRM ou especialidade");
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
        String crm = txtCrm.getText().trim();
        String esp = txtEspecialidade.getText().trim();
        if (nome.isEmpty() || crm.isEmpty() || esp.isEmpty()) {
            Util.erro(this, "Preencha nome, CRM e especialidade.");
            return;
        }
        try {
            dao.inserir(new Medico(nome, crm, esp));
            limpar();
            carregar();
            Util.info(this, "Médico cadastrado com sucesso.");
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        } catch (IllegalArgumentException e) {
            Util.erro(this, e.getMessage());
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Util.erro(this, "Selecione um médico na tabela.");
            return;
        }
        int id = (int) modelo.getValueAt(linha, 0);
        String nome = (String) modelo.getValueAt(linha, 1);
        if (!Util.confirmar(this, "Excluir o médico \"" + nome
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

    public void carregar() {
        try {
            List<Medico> lista = dao.buscar(txtBusca.getText().trim());
            modelo.setRowCount(0);
            for (Medico m : lista) {
                modelo.addRow(new Object[]{m.getId(), m.getNome(), m.getCrm(), m.getEspecialidade()});
            }
        } catch (SQLException e) {
            Util.erro(this, Util.mensagemSql(e));
        }
    }

    private void limpar() {
        txtNome.setText("");
        txtCrm.setText("");
        txtEspecialidade.setText("");
        txtNome.requestFocus();
    }
}
