package clinica.dao;

import clinica.db.Conexao;
import clinica.model.Consulta;
import clinica.model.Validacao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConsultaDAO {

    public void inserir(Consulta k) throws SQLException {
        Validacao.validar(k);
        String sql = "INSERT INTO consulta (paciente_id, medico_id, data_hora, observacoes) VALUES (?, ?, ?, ?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, k.getPacienteId());
            ps.setInt(2, k.getMedicoId());
            ps.setString(3, k.getDataHora());
            ps.setString(4, k.getObservacoes());
            ps.executeUpdate();
        }
    }

    /** Lista consultas cujo paciente, médico ou data/hora contenha o filtro (vazio = todas). */
    public List<Consulta> buscar(String filtro) throws SQLException {
        String sql = """
            SELECT c.id, c.paciente_id, c.medico_id, c.data_hora, c.observacoes,
                   p.nome AS nome_paciente, m.nome AS nome_medico
            FROM consulta c
            JOIN paciente p ON p.id = c.paciente_id
            JOIN medico m ON m.id = c.medico_id
            WHERE p.nome LIKE ? ESCAPE '\\' OR m.nome LIKE ? ESCAPE '\\' OR c.data_hora LIKE ? ESCAPE '\\'
            ORDER BY substr(c.data_hora, 7, 4) || substr(c.data_hora, 4, 2) || substr(c.data_hora, 1, 2)
                     || substr(c.data_hora, 12)
            """;
        List<Consulta> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = Sql.like(filtro);
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Consulta k = new Consulta(rs.getInt("paciente_id"), rs.getInt("medico_id"),
                            rs.getString("data_hora"), rs.getString("observacoes"));
                    k.setId(rs.getInt("id"));
                    k.setNomePaciente(rs.getString("nome_paciente"));
                    k.setNomeMedico(rs.getString("nome_medico"));
                    lista.add(k);
                }
            }
        }
        return lista;
    }

    public void excluir(int id) throws SQLException {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM consulta WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
