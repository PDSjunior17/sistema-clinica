package clinica.dao;

import clinica.db.Conexao;
import clinica.model.Medico;
import clinica.model.Validacao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicoDAO {

    public void inserir(Medico m) throws SQLException {
        Validacao.validar(m);
        String sql = "INSERT INTO medico (nome, crm, especialidade) VALUES (?, ?, ?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNome());
            ps.setString(2, m.getCrm());
            ps.setString(3, m.getEspecialidade());
            ps.executeUpdate();
        }
    }

    /** Lista médicos cujo nome, CRM ou especialidade contenha o filtro (vazio = todos). */
    public List<Medico> buscar(String filtro) throws SQLException {
        String sql = "SELECT * FROM medico WHERE nome LIKE ? ESCAPE '\\' OR crm LIKE ? ESCAPE '\\' OR especialidade LIKE ? ESCAPE '\\' ORDER BY nome";
        List<Medico> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = Sql.like(filtro);
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Medico m = new Medico(rs.getString("nome"), rs.getString("crm"),
                            rs.getString("especialidade"));
                    m.setId(rs.getInt("id"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM medico WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
