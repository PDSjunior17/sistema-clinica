package clinica.dao;

import clinica.db.Conexao;
import clinica.model.Consulta;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Consultas agregadas usadas pelo dashboard. */
public class DashboardDAO {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] MES = {"jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"};
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Expressão SQL que converte "dd/MM/yyyy HH:mm" em "yyyy-MM-dd HH:mm" (ordenável). */
    private static final String DATA_ISO =
            "(substr(c.data_hora,7,4) || '-' || substr(c.data_hora,4,2) || '-' || substr(c.data_hora,1,2)"
            + " || ' ' || substr(c.data_hora,12))";

    public int contarPacientes() throws SQLException {
        return contar("SELECT COUNT(*) FROM paciente");
    }

    public int contarMedicos() throws SQLException {
        return contar("SELECT COUNT(*) FROM medico");
    }

    public int contarConsultas() throws SQLException {
        return contar("SELECT COUNT(*) FROM consulta");
    }

    private int contar(String sqlFixo) throws SQLException {
        try (Connection c = Conexao.abrir(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sqlFixo)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int consultasNoDia(LocalDate dia) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consulta WHERE data_hora LIKE ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, DIA.format(dia) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Consultas futuras ainda não realizadas. */
    public int consultasFuturas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM consulta c WHERE " + DATA_ISO + " >= ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ISO.format(LocalDateTime.now()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Número de consultas por especialidade médica (maior primeiro). */
    public Map<String, Integer> porEspecialidade() throws SQLException {
        String sql = """
            SELECT m.especialidade, COUNT(*) AS total
            FROM consulta c JOIN medico m ON m.id = c.medico_id
            GROUP BY m.especialidade ORDER BY total DESC, m.especialidade LIMIT 8
            """;
        Map<String, Integer> mapa = new LinkedHashMap<>();
        try (Connection c = Conexao.abrir(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mapa.put(rs.getString(1), rs.getInt(2));
            }
        }
        return mapa;
    }

    /** Consultas por dia a partir de hoje, por {@code dias} dias. */
    public Map<String, Integer> porDia(int dias) throws SQLException {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        LocalDate hoje = LocalDate.now();
        for (int i = 0; i < dias; i++) {
            LocalDate d = hoje.plusDays(i);
            mapa.put(String.format("%02d %s", d.getDayOfMonth(), MES[d.getMonthValue() - 1]), consultasNoDia(d));
        }
        return mapa;
    }

    /** Próximas consultas (a partir de agora), em ordem cronológica. */
    public List<Consulta> proximas(int limite) throws SQLException {
        String sql = "SELECT c.id, c.paciente_id, c.medico_id, c.data_hora, c.observacoes,"
                + " p.nome AS nome_paciente, m.nome AS nome_medico"
                + " FROM consulta c JOIN paciente p ON p.id = c.paciente_id"
                + " JOIN medico m ON m.id = c.medico_id"
                + " WHERE " + DATA_ISO + " >= ? ORDER BY " + DATA_ISO + " LIMIT ?";
        List<Consulta> lista = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ISO.format(LocalDateTime.now()));
            ps.setInt(2, limite);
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
}
