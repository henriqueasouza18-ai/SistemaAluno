package dao;

import model.NotaFalta;
import util.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Camada DAO responsável pelas notas e faltas do aluno.
 * Cada registro fica relacionado ao aluno por meio do RGM.
 */
public class NotaFaltaDAO {

    /**
     * Salva uma disciplina com semestre, nota e quantidade de faltas.
     */
    public void salvar(NotaFalta n) throws SQLException {
        String sql = "INSERT INTO notas_faltas(rgm, disciplina, semestre, nota, faltas) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getRgm());
            ps.setString(2, n.getDisciplina());
            ps.setString(3, n.getSemestre());
            ps.setDouble(4, n.getNota());
            ps.setInt(5, n.getFaltas());
            ps.executeUpdate();
        }
    }

    /**
     * Altera os dados de uma nota/falta já cadastrada.
     */
    public void alterar(NotaFalta n) throws SQLException {
        String sql = "UPDATE notas_faltas SET nota = ?, faltas = ? WHERE rgm = ? AND disciplina = ? AND semestre = ?";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, n.getNota());
            ps.setInt(2, n.getFaltas());
            ps.setString(3, n.getRgm());
            ps.setString(4, n.getDisciplina());
            ps.setString(5, n.getSemestre());
            ps.executeUpdate();
        }
    }

    public NotaFalta consultar(String rgm, String disciplina, String semestre) throws SQLException {
        String sql = "SELECT * FROM notas_faltas WHERE rgm = ? AND disciplina = ? AND semestre = ? LIMIT 1";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rgm);
            ps.setString(2, disciplina);
            ps.setString(3, semestre);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;

            NotaFalta n = new NotaFalta();
            n.setId(rs.getInt("id"));
            n.setRgm(rs.getString("rgm"));
            n.setDisciplina(rs.getString("disciplina"));
            n.setSemestre(rs.getString("semestre"));
            n.setNota(rs.getDouble("nota"));
            n.setFaltas(rs.getInt("faltas"));
            return n;
        }
    }

    public List<NotaFalta> listar(String rgm) throws SQLException {
        List<NotaFalta> lista = new ArrayList<>();
        String sql = "SELECT * FROM notas_faltas WHERE rgm = ? ORDER BY semestre, disciplina";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rgm);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                NotaFalta n = new NotaFalta();
                n.setId(rs.getInt("id"));
                n.setRgm(rs.getString("rgm"));
                n.setDisciplina(rs.getString("disciplina"));
                n.setSemestre(rs.getString("semestre"));
                n.setNota(rs.getDouble("nota"));
                n.setFaltas(rs.getInt("faltas"));
                lista.add(n);
            }
        }
        return lista;
    }

    public void excluir(String rgm, String disciplina, String semestre) throws SQLException {
        String sql = "DELETE FROM notas_faltas WHERE rgm = ? AND disciplina = ? AND semestre = ?";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rgm);
            ps.setString(2, disciplina);
            ps.setString(3, semestre);
            ps.executeUpdate();
        }
    }

    public void excluirPorRgm(String rgm) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement("DELETE FROM notas_faltas WHERE rgm = ?")) {
            ps.setString(1, rgm);
            ps.executeUpdate();
        }
    }
}
