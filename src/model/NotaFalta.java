package model;

/**
 * Representa a entidade NotaFalta. Armazena disciplina, semestre, nota e faltas de um aluno.
 * Os métodos getters e setters permitem acessar e alterar os dados com encapsulamento.
 */
public class NotaFalta {
    private int id, faltas;
    private String rgm, disciplina, semestre;
    private double nota;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRgm() { return rgm; }
    public void setRgm(String rgm) { this.rgm = rgm; }
    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public double getNota() { return nota; }
    public void setNota(double nota) { this.nota = nota; }
    public int getFaltas() { return faltas; }
    public void setFaltas(int faltas) { this.faltas = faltas; }
}
