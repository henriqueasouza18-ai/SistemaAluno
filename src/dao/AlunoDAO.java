package dao;

import model.Aluno;
import util.Conexao;
import java.sql.*;

/**
 * Camada DAO responsável por executar as operações de banco de dados
 * relacionadas ao cadastro do aluno.
 */
public class AlunoDAO {
    /**
     * Insere um novo aluno no banco de dados.
     * O RGM é usado como chave primária, impedindo alunos duplicados.
     */
    public void salvar(Aluno a) throws SQLException {
        String sql = "INSERT INTO alunos VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, a); ps.executeUpdate();
        }
    }
    /**
     * Atualiza os dados pessoais e acadêmicos de um aluno já cadastrado.
     */
    public void alterar(Aluno a) throws SQLException {
        String sql = "UPDATE alunos SET nome=?, data_nascimento=?, cpf=?, email=?, endereco=?, municipio=?, uf=?, celular=?, curso=?, campus=?, periodo=? WHERE rgm=?";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,a.getNome()); ps.setString(2,a.getDataNascimento()); ps.setString(3,a.getCpf()); ps.setString(4,a.getEmail());
            ps.setString(5,a.getEndereco()); ps.setString(6,a.getMunicipio()); ps.setString(7,a.getUf()); ps.setString(8,a.getCelular());
            ps.setString(9,a.getCurso()); ps.setString(10,a.getCampus()); ps.setString(11,a.getPeriodo()); ps.setString(12,a.getRgm()); ps.executeUpdate();
        }
    }
    /**
     * Consulta um aluno pelo RGM e devolve um objeto Aluno preenchido.
     */
    public Aluno consultar(String rgm) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement("SELECT * FROM alunos WHERE rgm=?")) {
            ps.setString(1, rgm); ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            Aluno a = new Aluno(); a.setRgm(rs.getString("rgm")); a.setNome(rs.getString("nome")); a.setDataNascimento(rs.getString("data_nascimento"));
            a.setCpf(rs.getString("cpf")); a.setEmail(rs.getString("email")); a.setEndereco(rs.getString("endereco")); a.setMunicipio(rs.getString("municipio"));
            a.setUf(rs.getString("uf")); a.setCelular(rs.getString("celular")); a.setCurso(rs.getString("curso")); a.setCampus(rs.getString("campus")); a.setPeriodo(rs.getString("periodo")); return a;
        }
    }
    /**
     * Exclui o aluno pelo RGM.
     * As notas e faltas vinculadas são removidas automaticamente pela FK com ON DELETE CASCADE.
     */
    public void excluir(String rgm) throws SQLException {
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement("DELETE FROM alunos WHERE rgm=?")) { ps.setString(1, rgm); ps.executeUpdate(); }
    }
    /**
     * Centraliza o preenchimento dos parâmetros do PreparedStatement
     * para evitar repetição nas operações de INSERT e UPDATE.
     */
    private void preencher(PreparedStatement ps, Aluno a) throws SQLException {
        ps.setString(1,a.getRgm()); ps.setString(2,a.getNome()); ps.setString(3,a.getDataNascimento()); ps.setString(4,a.getCpf());
        ps.setString(5,a.getEmail()); ps.setString(6,a.getEndereco()); ps.setString(7,a.getMunicipio()); ps.setString(8,a.getUf());
        ps.setString(9,a.getCelular()); ps.setString(10,a.getCurso()); ps.setString(11,a.getCampus()); ps.setString(12,a.getPeriodo());
    }
}
