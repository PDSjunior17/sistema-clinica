package clinica.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Responsável pela conexão JDBC com o banco SQLite e pela criação das tabelas.
 */
public final class Conexao {

    private static final String URL = "jdbc:sqlite:clinica.db";

    private Conexao() {
    }

    /** Abre uma nova conexão (com chaves estrangeiras habilitadas). */
    public static Connection abrir() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    /** Cria as tabelas caso ainda não existam. */
    public static void criarTabelas() throws SQLException {
        restringirArquivo();
        try (Connection c = abrir(); Statement st = c.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS paciente (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    cpf TEXT NOT NULL UNIQUE,
                    data_nascimento TEXT,
                    telefone TEXT
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS medico (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    crm TEXT NOT NULL UNIQUE,
                    especialidade TEXT NOT NULL
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS consulta (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    paciente_id INTEGER NOT NULL,
                    medico_id INTEGER NOT NULL,
                    data_hora TEXT NOT NULL,
                    observacoes TEXT,
                    FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE,
                    FOREIGN KEY (medico_id) REFERENCES medico(id) ON DELETE CASCADE,
                    UNIQUE (medico_id, data_hora)
                )""");
        }
        restringirArquivo();
    }

    /** Em sistemas POSIX (Linux/macOS), deixa o arquivo do banco legível só pelo dono. */
    private static void restringirArquivo() {
        try {
            java.nio.file.Path p = java.nio.file.Paths.get("clinica.db");
            if (java.nio.file.Files.exists(p)) {
                java.nio.file.Files.setPosixFilePermissions(p,
                        java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
            }
        } catch (UnsupportedOperationException | java.io.IOException ignored) {
            // Windows: as permissões do usuário já restringem o acesso
        }
    }
}
