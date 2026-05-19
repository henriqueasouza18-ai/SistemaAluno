package util;

import java.sql.*;

/**
 * Classe utilitária responsável pela conexão híbrida com banco de dados.
 * Primeiro tenta usar SQLite; caso não consiga, tenta usar MySQL.
 */
public class Conexao {
    private static final String SQLITE_URL = "jdbc:sqlite:cadastro_alunos.db";
    private static final String MYSQL_URL  = "jdbc:mysql://localhost:3306/cadastro_alunos?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASS = ""; // altere se necessário
    private static String tipoBanco = "SQLite";

    /**
     * Abre uma conexão com o banco configurado.
     * O SQLite é a primeira opção; se ocorrer erro, o MySQL é usado como alternativa.
     */
    public static Connection conectar() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection c = DriverManager.getConnection(SQLITE_URL);
            tipoBanco = "SQLite";
            c.createStatement().execute("PRAGMA foreign_keys = ON");
            return c;
        } catch (Exception e) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                tipoBanco = "MySQL";
                return DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASS);
            } catch (Exception ex) {
                throw new SQLException("Falha ao conectar no SQLite e no MySQL: " + ex.getMessage(), ex);
            }
        }
    }

    public static String getTipoBanco() { return tipoBanco; }

    /**
     * Cria as tabelas necessárias para o sistema funcionar.
     * Também define PK, FK e exclusão em cascata das notas/faltas ao excluir aluno.
     */
    public static void criarTabelas() {
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            String auto = tipoBanco.equals("MySQL") ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";
            st.executeUpdate("CREATE TABLE IF NOT EXISTS alunos (" +
                    "rgm VARCHAR(20) PRIMARY KEY, nome VARCHAR(120) NOT NULL, data_nascimento VARCHAR(10), cpf VARCHAR(14)," +
                    "email VARCHAR(120), endereco VARCHAR(180), municipio VARCHAR(80), uf VARCHAR(2), celular VARCHAR(15)," +
                    "curso VARCHAR(120), campus VARCHAR(80), periodo VARCHAR(20))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS notas_faltas (" +
                    "id " + auto + ", rgm VARCHAR(20) NOT NULL, disciplina VARCHAR(120) NOT NULL, semestre VARCHAR(10) NOT NULL," +
                    "nota DOUBLE, faltas INT, CONSTRAINT fk_aluno_nf FOREIGN KEY (rgm) REFERENCES alunos(rgm) ON DELETE CASCADE)");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
