package clinica.dao;

import clinica.db.Conexao;
import clinica.model.Paciente;
import clinica.model.Validacao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    public void inserir(Paciente p) throws SQLException {
        Validacao.validar(p);
        String sql = "INSERT INTO paciente (nome, cpf, data_nascimento, telefone) VALUES (?, ?, ?, ?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCpf());
            ps.setString(3, p.getDataNascimento());
            ps.setString(4, p.getTelefone());
            ps.executeUpdate();
        }
    }

    /** Lista pacientes cujo nome ou CPF contenha o filtro (vazio = todos). */
    public List<Paciente> buscar(String filtro) throws SQLException {
        String sql = "SELECT * FROM paciente WHERE nome LIKE ? ESCAPE '\\' OR cpf LIKE ? ESCAPE '\\' ORDER BY nome";
        List<Paciente> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = Sql.like(filtro);
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Paciente p = new Paciente(rs.getString("nome"), rs.getString("cpf"),
                            rs.getString("data_nascimento"), rs.getString("telefone"));
                    p.setId(rs.getInt("id"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM paciente WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
