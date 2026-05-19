package view;

import dao.AlunoDAO;
import dao.NotaFaltaDAO;
import model.Aluno;
import model.NotaFalta;
import util.Conexao;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.List;

/**
 * Tela principal do sistema de cadastro estudantil.
 * Concentra as abas Dados Pessoais, Curso, Notas e Faltas e Boletim.
 */
public class SistemaCadastroAluno extends JFrame {

    // DAOs responsáveis por comunicar a tela com o banco de dados.
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final NotaFaltaDAO nfDAO = new NotaFaltaDAO();

    // Componente exigido no enunciado para organizar as telas em abas.
    private JTabbedPane abas;

    private JTextField txtRgm, txtNome, txtEmail, txtEnd, txtMunicipio;
    // Campos formatados exigidos no enunciado: Data de Nascimento, CPF e Celular.
    private JFormattedTextField txtData, txtCpf, txtCelular;
    // Combos usados para seleção de UF, curso e campus.
    private JComboBox<String> cbUf, cbCurso, cbCampus;
    // Botões de seleção do período do aluno.
    private JRadioButton rbMatutino, rbVespertino, rbNoturno;

    private JTextField txtRgmNF, txtNomeNF, txtCursoNF, txtFaltas;
    // Componentes da aba Notas e Faltas.
    private JComboBox<String> cbDisciplina, cbSemestre, cbNota;

    private JTextField txtRgmBol;
    // Componentes da tela de Boletim, alimentados pelas consultas do aluno e notas.
    private JLabel lblNomeBol, lblCursoBol, lblPeriodoBol, lblMediaBol, lblFaltasBol, lblSituacaoBol;
    private JTable tabelaBoletim;
    private DefaultTableModel modeloBoletim;

    /**
     * Construtor da janela principal.
     * Inicializa o banco, configura a janela, cria o menu e adiciona as abas.
     */
    public SistemaCadastroAluno() {
        super("");
        Conexao.criarTabelas();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(535, 430);
        setLocationRelativeTo(null);
        setResizable(false);
        setJMenuBar(menu());

        abas = new JTabbedPane();
        abas.addTab("Dados Pessoais", painelDados());
        abas.addTab("Curso", painelCurso());
        abas.addTab("Notas e Faltas", painelNotas());
        abas.addTab("Boletim", painelBoletim());
        add(abas);
    }

    /**
     * Cria o menu superior com as opções Aluno, Notas e Faltas e Ajuda.
     * As opções chamam as mesmas ações dos botões das telas.
     */
    private JMenuBar menu() {
        JMenuBar mb = new JMenuBar();

        JMenu aluno = new JMenu("Aluno");
        JMenu notas = new JMenu("Notas e Faltas");
        JMenu ajuda = new JMenu("Ajuda");

        String[] itensAluno = {"Salvar", "Alterar", "Consultar", "Excluir", "Sair"};
        for (String s : itensAluno) {
            JMenuItem item = new JMenuItem(s);
            item.addActionListener(e -> acaoAluno(s));
            aluno.add(item);
        }
        aluno.getItem(0).setAccelerator(KeyStroke.getKeyStroke("control S"));
        aluno.getItem(1).setAccelerator(KeyStroke.getKeyStroke("control A"));
        aluno.getItem(4).setAccelerator(KeyStroke.getKeyStroke("shift R"));

        String[] itensNotas = {"Salvar", "Alterar", "Excluir", "Consultar"};
        for (String s : itensNotas) {
            JMenuItem item = new JMenuItem(s);
            item.addActionListener(e -> acaoNotas(s));
            notas.add(item);
        }
        notas.getItem(1).setAccelerator(KeyStroke.getKeyStroke("control A"));

        JMenuItem sobre = new JMenuItem("Sobre");
        sobre.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Sistema de Cadastro de Alunos\nJava Swing + SQLite/MySQL\nBanco ativo: " + Conexao.getTipoBanco(),
                "Sobre",
                JOptionPane.INFORMATION_MESSAGE
        ));
        ajuda.add(sobre);

        mb.add(aluno);
        mb.add(notas);
        mb.add(ajuda);
        return mb;
    }

    /**
     * Cria um painel base com layout absoluto para manter fidelidade visual às telas do enunciado.
     */
    private JPanel base() {
        JPanel p = new JPanel(null);
        p.setBorder(new LineBorder(new Color(130, 170, 220), 2));
        p.setBackground(new Color(238, 238, 238));
        return p;
    }

    /**
     * Método auxiliar para criar labels padronizadas.
     */
    private JLabel lbl(String texto, int x, int y, int w) {
        JLabel l = new JLabel(texto);
        l.setBounds(x, y, w, 24);
        l.setFont(new Font("Arial", Font.PLAIN, 16));
        return l;
    }

    /**
     * Método auxiliar para criar campos de texto padronizados.
     */
    private JTextField tf(int x, int y, int w) {
        JTextField t = new JTextField();
        t.setBounds(x, y, w, 27);
        t.setFont(new Font("Arial", Font.PLAIN, 16));
        return t;
    }

    /**
     * Cria campos JFormattedTextField com máscara, conforme exigência para CPF, celular e data.
     */
    private JFormattedTextField mask(String mascara, int x, int y, int w) {
        try {
            MaskFormatter mf = new MaskFormatter(mascara);
            mf.setPlaceholderCharacter(' ');
            JFormattedTextField f = new JFormattedTextField(mf);
            f.setBounds(x, y, w, 27);
            f.setFont(new Font("Arial", Font.PLAIN, 16));
            return f;
        } catch (ParseException e) {
            return new JFormattedTextField();
        }
    }

    /**
     * Cria botões padronizados usados nas telas de cadastro e notas.
     */
    private JButton botaoTexto(String texto, int x, int y, int w) {
        JButton b = new JButton(texto);
        b.setBounds(x, y, w, 30);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        return b;
    }

    /**
     * Monta a aba Dados Pessoais.
     * Contém os campos do aluno e botões de salvar, alterar, consultar, excluir e limpar.
     */
    private JPanel painelDados() {
        JPanel p = base();

        p.add(lbl("RGM", 12, 13, 50));
        txtRgm = tf(75, 12, 110);
        p.add(txtRgm);

        p.add(lbl("Nome", 202, 13, 50));
        txtNome = tf(250, 12, 230);
        p.add(txtNome);

        p.add(lbl("Data de Nascimento", 12, 53, 160));
        txtData = mask("##/##/####", 172, 52, 105);
        p.add(txtData);

        p.add(lbl("CPF", 320, 53, 40));
        txtCpf = mask("###.###.###-##", 365, 52, 120);
        p.add(txtCpf);

        p.add(lbl("Email", 12, 93, 70));
        txtEmail = tf(75, 92, 410);
        p.add(txtEmail);

        p.add(lbl("End.", 12, 133, 70));
        txtEnd = tf(75, 132, 410);
        p.add(txtEnd);

        p.add(lbl("Município", 12, 181, 90));
        txtMunicipio = tf(95, 180, 110);
        p.add(txtMunicipio);

        p.add(lbl("UF", 215, 181, 28));
        cbUf = new JComboBox<>(new String[]{"", "SP", "RJ", "MG", "PR", "SC", "RS", "BA", "PE", "CE"});
        cbUf.setBounds(240, 180, 48, 28);
        p.add(cbUf);

        p.add(lbl("Celular", 298, 181, 70));
        txtCelular = mask("(##)#####-####", 365, 180, 120);
        p.add(txtCelular);

        JButton btnSalvar = botaoTexto("Salvar", 35, 245, 95);
        JButton btnAlterar = botaoTexto("Alterar", 150, 245, 95);
        JButton btnConsultar = botaoTexto("Consultar", 265, 245, 95);
        JButton btnExcluir = botaoTexto("Excluir", 380, 245, 95);

        btnSalvar.addActionListener(e -> acaoAluno("Salvar"));
        btnAlterar.addActionListener(e -> acaoAluno("Alterar"));
        btnConsultar.addActionListener(e -> acaoAluno("Consultar"));
        btnExcluir.addActionListener(e -> acaoAluno("Excluir"));

        p.add(btnSalvar);
        p.add(btnAlterar);
        p.add(btnConsultar);
        p.add(btnExcluir);

        return p;
    }

    /**
     * Monta a aba Curso.
     * Permite selecionar curso, campus e período do aluno.
     */
    private JPanel painelCurso() {
        JPanel p = base();

        p.add(lbl("Curso", 12, 18, 70));
        cbCurso = new JComboBox<>(new String[]{"Analise e Desenvolvimento de Sistemas", "Ciência da Computação", "Sistemas de Informação"});
        cbCurso.setBounds(98, 18, 370, 28);
        cbCurso.setFont(new Font("Arial", Font.PLAIN, 16));
        p.add(cbCurso);

        p.add(lbl("Campus", 12, 60, 80));
        cbCampus = new JComboBox<>(new String[]{"Tatuapé", "Liberdade", "Paulista", "Santo Amaro"});
        cbCampus.setBounds(98, 60, 370, 28);
        cbCampus.setFont(new Font("Arial", Font.PLAIN, 16));
        p.add(cbCampus);

        p.add(lbl("Período", 12, 105, 80));
        rbMatutino = new JRadioButton("Matutino");
        rbVespertino = new JRadioButton("Vespertino");
        rbNoturno = new JRadioButton("Noturno", true);

        ButtonGroup bg = new ButtonGroup();
        bg.add(rbMatutino);
        bg.add(rbVespertino);
        bg.add(rbNoturno);

        int x = 100;
        for (JRadioButton r : new JRadioButton[]{rbMatutino, rbVespertino, rbNoturno}) {
            r.setBounds(x, 105, 120, 28);
            r.setBackground(p.getBackground());
            r.setFont(new Font("Arial", Font.PLAIN, 16));
            p.add(r);
            x += 120;
        }

        JButton btnSalvar = botaoTexto("Salvar", 35, 245, 95);
        JButton btnAlterar = botaoTexto("Alterar", 150, 245, 95);
        JButton btnConsultar = botaoTexto("Consultar", 265, 245, 95);
        JButton btnExcluir = botaoTexto("Excluir", 380, 245, 95);

        btnSalvar.addActionListener(e -> acaoAluno("Salvar"));
        btnAlterar.addActionListener(e -> acaoAluno("Alterar"));
        btnConsultar.addActionListener(e -> acaoAluno("Consultar"));
        btnExcluir.addActionListener(e -> acaoAluno("Excluir"));

        p.add(btnSalvar);
        p.add(btnAlterar);
        p.add(btnConsultar);
        p.add(btnExcluir);

        return p;
    }

    /**
     * Monta a aba Notas e Faltas.
     * Permite registrar disciplina, semestre, nota e faltas de um aluno já cadastrado.
     */
    private JPanel painelNotas() {
        JPanel p = base();

        p.add(lbl("RGM", 18, 15, 50));
        txtRgmNF = tf(80, 14, 110);
        p.add(txtRgmNF);

        txtNomeNF = tf(200, 14, 300);
        txtNomeNF.setText("deverá mostrar o nome do aluno");
        txtNomeNF.setEditable(false);
        p.add(txtNomeNF);

        txtCursoNF = tf(18, 52, 482);
        txtCursoNF.setText("deverá mostrar o curso do aluno");
        txtCursoNF.setEditable(false);
        p.add(txtCursoNF);

        p.add(lbl("Disciplina", 28, 95, 90));
        cbDisciplina = new JComboBox<>(new String[]{"Programação Orientada a Objetos", "Banco de Dados", "Engenharia de Software", "Estrutura de Dados"});
        cbDisciplina.setBounds(105, 94, 400, 28);
        cbDisciplina.setFont(new Font("Arial", Font.PLAIN, 16));
        p.add(cbDisciplina);

        p.add(lbl("Semestre", 28, 136, 80));
        cbSemestre = new JComboBox<>(new String[]{"2020-1", "2020-2", "2021-1", "2021-2", "2024-1", "2024-2"});
        cbSemestre.setBounds(105, 135, 92, 28);
        cbSemestre.setFont(new Font("Arial", Font.PLAIN, 16));
        p.add(cbSemestre);

        p.add(lbl("Nota", 220, 136, 50));
        cbNota = new JComboBox<>(new String[]{"0,0", "0,5", "1,0", "2,0", "3,0", "4,0", "5,0", "6,0", "7,0", "8,0", "9,0", "10,0"});
        cbNota.setBounds(270, 135, 68, 28);
        cbNota.setFont(new Font("Arial", Font.PLAIN, 16));
        p.add(cbNota);

        p.add(lbl("Faltas", 362, 136, 60));
        txtFaltas = tf(420, 135, 88);
        p.add(txtFaltas);

        JButton btnSalvar = botaoTexto("Salvar", 35, 210, 95);
        JButton btnAlterar = botaoTexto("Alterar", 150, 210, 95);
        JButton btnConsultar = botaoTexto("Consultar", 265, 210, 95);
        JButton btnExcluir = botaoTexto("Excluir", 380, 210, 95);

        btnSalvar.addActionListener(e -> acaoNotas("Salvar"));
        btnAlterar.addActionListener(e -> acaoNotas("Alterar"));
        btnConsultar.addActionListener(e -> acaoNotas("Consultar"));
        btnExcluir.addActionListener(e -> acaoNotas("Excluir"));

        p.add(btnSalvar);
        p.add(btnAlterar);
        p.add(btnConsultar);
        p.add(btnExcluir);

        return p;
    }

    /**
     * Monta a aba Boletim.
     * Exibe dados do aluno, tabela de disciplinas e resumo de média, faltas e situação.
     */
    private JPanel painelBoletim() {
        JPanel p = base();

        JLabel titulo = new JLabel("BOLETIM ESCOLAR", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBounds(15, 8, 470, 26);
        p.add(titulo);

        p.add(lbl("RGM", 18, 42, 45));
        txtRgmBol = tf(65, 42, 105);
        p.add(txtRgmBol);

        JButton btnConsultar = botaoTexto("Consultar Boletim", 185, 40, 145);
        btnConsultar.addActionListener(e -> consultarBoletim());
        p.add(btnConsultar);

        lblNomeBol = new JLabel("Nome: ");
        lblNomeBol.setBounds(18, 75, 465, 20);
        lblNomeBol.setFont(new Font("Arial", Font.BOLD, 13));
        p.add(lblNomeBol);

        lblCursoBol = new JLabel("Curso: ");
        lblCursoBol.setBounds(18, 98, 465, 20);
        lblCursoBol.setFont(new Font("Arial", Font.PLAIN, 13));
        p.add(lblCursoBol);

        lblPeriodoBol = new JLabel("Período/Campus: ");
        lblPeriodoBol.setBounds(18, 121, 465, 20);
        lblPeriodoBol.setFont(new Font("Arial", Font.PLAIN, 13));
        p.add(lblPeriodoBol);

        modeloBoletim = new DefaultTableModel(new Object[]{"Disciplina", "Semestre", "Nota", "Faltas", "Situação"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaBoletim = new JTable(modeloBoletim);
        tabelaBoletim.setFont(new Font("Arial", Font.PLAIN, 12));
        tabelaBoletim.setRowHeight(22);

        JScrollPane sp = new JScrollPane(tabelaBoletim);
        sp.setBounds(18, 148, 480, 125);
        p.add(sp);

        lblMediaBol = new JLabel("Média: 0,0");
        lblMediaBol.setBounds(18, 282, 120, 22);
        lblMediaBol.setFont(new Font("Arial", Font.BOLD, 13));
        p.add(lblMediaBol);

        lblFaltasBol = new JLabel("Total de Faltas: 0");
        lblFaltasBol.setBounds(150, 282, 160, 22);
        lblFaltasBol.setFont(new Font("Arial", Font.BOLD, 13));
        p.add(lblFaltasBol);

        lblSituacaoBol = new JLabel("Situação Final: -");
        lblSituacaoBol.setBounds(320, 282, 180, 22);
        lblSituacaoBol.setFont(new Font("Arial", Font.BOLD, 13));
        p.add(lblSituacaoBol);

        return p;
    }

    /**
     * Lê os campos da interface e monta um objeto Aluno para salvar ou alterar no banco.
     */
    private Aluno pegarAluno() {
        Aluno a = new Aluno();
        a.setRgm(txtRgm.getText().trim());
        a.setNome(txtNome.getText().trim());
        a.setDataNascimento(txtData.getText().trim());
        a.setCpf(txtCpf.getText().trim());
        a.setEmail(txtEmail.getText().trim());
        a.setEndereco(txtEnd.getText().trim());
        a.setMunicipio(txtMunicipio.getText().trim());
        a.setUf((String) cbUf.getSelectedItem());
        a.setCelular(txtCelular.getText().trim());
        a.setCurso((String) cbCurso.getSelectedItem());
        a.setCampus((String) cbCampus.getSelectedItem());
        a.setPeriodo(rbMatutino.isSelected() ? "Matutino" : rbVespertino.isSelected() ? "Vespertino" : "Noturno");
        return a;
    }

    /**
     * Lê os campos da aba Notas e Faltas e monta um objeto NotaFalta.
     */
    private NotaFalta pegarNotaFalta() {
        NotaFalta n = new NotaFalta();
        n.setRgm(txtRgmNF.getText().trim());
        n.setDisciplina((String) cbDisciplina.getSelectedItem());
        n.setSemestre((String) cbSemestre.getSelectedItem());
        n.setNota(Double.parseDouble(((String) cbNota.getSelectedItem()).replace(',', '.')));
        n.setFaltas(Integer.parseInt(txtFaltas.getText().trim()));
        return n;
    }

    /**
     * Preenche a tela com os dados de um aluno consultado.
     */
    private void mostrarAluno(Aluno a) {
        txtRgm.setText(a.getRgm());
        txtNome.setText(a.getNome());
        txtData.setText(a.getDataNascimento());
        txtCpf.setText(a.getCpf());
        txtEmail.setText(a.getEmail());
        txtEnd.setText(a.getEndereco());
        txtMunicipio.setText(a.getMunicipio());
        cbUf.setSelectedItem(a.getUf());
        txtCelular.setText(a.getCelular());
        cbCurso.setSelectedItem(a.getCurso());
        cbCampus.setSelectedItem(a.getCampus());
        rbMatutino.setSelected("Matutino".equals(a.getPeriodo()));
        rbVespertino.setSelected("Vespertino".equals(a.getPeriodo()));
        rbNoturno.setSelected("Noturno".equals(a.getPeriodo()));
    }

    /**
     * Controla as ações de salvar, alterar, consultar e excluir aluno.
     * Também atualiza os dados exibidos nas demais abas quando necessário.
     */
    private void acaoAluno(String acao) {
        try {
            if (acao.equals("Salvar")) {
                validarAluno();
                alunoDAO.salvar(pegarAluno());
                msg("Aluno salvo com sucesso.");
            } else if (acao.equals("Alterar")) {
                validarAluno();
                alunoDAO.alterar(pegarAluno());
                msg("Aluno alterado com sucesso.");
            } else if (acao.equals("Consultar")) {
                Aluno a = alunoDAO.consultar(txtRgm.getText().trim());
                if (a == null) {
                    msg("Aluno não encontrado.");
                } else {
                    mostrarAluno(a);
                    carregarAlunoNaTelaNotas(a);
                    atualizarBoletim(a.getRgm());
                    txtRgmBol.setText(a.getRgm());
                }
            } else if (acao.equals("Excluir")) {
                if (txtRgm.getText().trim().isEmpty()) {
                    msg("Informe o RGM para excluir.");
                    return;
                }
                alunoDAO.excluir(txtRgm.getText().trim());
                limparTudo();
                msg("Aluno excluído. As notas e faltas foram removidas automaticamente pela FK ON DELETE CASCADE.");
            } else {
                dispose();
            }
        } catch (SQLException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("constraint")) {
                erro("Não foi possível salvar. O RGM informado já está cadastrado ou há violação de chave estrangeira.");
            } else {
                erro(ex.getMessage());
            }
        } catch (Exception ex) {
            erro(ex.getMessage());
        }
    }

    /**
     * Controla as ações de salvar, alterar, consultar e excluir notas/faltas.
     */
    private void acaoNotas(String acao) {
        try {
            if (txtRgmNF.getText().trim().isEmpty()) {
                msg("Informe o RGM do aluno.");
                return;
            }

            Aluno a = alunoDAO.consultar(txtRgmNF.getText().trim());
            if (a == null) {
                msg("Aluno não encontrado. Cadastre o aluno antes de salvar notas e faltas.");
                return;
            }
            carregarAlunoNaTelaNotas(a);

            if (acao.equals("Salvar")) {
                validarNota();
                nfDAO.salvar(pegarNotaFalta());
                atualizarBoletim(a.getRgm());
                msg("Nota e faltas salvas com sucesso.");
            } else if (acao.equals("Alterar")) {
                validarNota();
                nfDAO.alterar(pegarNotaFalta());
                atualizarBoletim(a.getRgm());
                msg("Nota e faltas alteradas com sucesso.");
            } else if (acao.equals("Consultar")) {
                NotaFalta n = nfDAO.consultar(
                        txtRgmNF.getText().trim(),
                        (String) cbDisciplina.getSelectedItem(),
                        (String) cbSemestre.getSelectedItem()
                );
                if (n == null) {
                    msg("Registro de nota/falta não encontrado para essa disciplina e semestre.");
                } else {
                    cbNota.setSelectedItem(String.format("%.1f", n.getNota()).replace('.', ','));
                    txtFaltas.setText(String.valueOf(n.getFaltas()));
                    atualizarBoletim(a.getRgm());
                    msg("Registro localizado.");
                }
            } else if (acao.equals("Excluir")) {
                nfDAO.excluir(
                        txtRgmNF.getText().trim(),
                        (String) cbDisciplina.getSelectedItem(),
                        (String) cbSemestre.getSelectedItem()
                );
                atualizarBoletim(a.getRgm());
                txtFaltas.setText("");
                msg("Nota/falta excluída com sucesso.");
            }
        } catch (SQLException ex) {
            erro(ex.getMessage());
        } catch (Exception ex) {
            erro(ex.getMessage());
        }
    }

    /**
     * Solicita o RGM do aluno e carrega o boletim correspondente.
     */
    private void consultarBoletim() {
        try {
            if (txtRgmBol.getText().trim().isEmpty()) {
                msg("Informe o RGM para consultar o boletim.");
                return;
            }
            atualizarBoletim(txtRgmBol.getText().trim());
        } catch (Exception ex) {
            erro(ex.getMessage());
        }
    }

    /**
     * Busca aluno e notas no banco, preenche a tabela do boletim e calcula média, faltas e situação.
     */
    private void atualizarBoletim(String rgm) throws SQLException {
        Aluno a = alunoDAO.consultar(rgm);
        modeloBoletim.setRowCount(0);

        if (a == null) {
            lblNomeBol.setText("Nome: aluno não encontrado");
            lblCursoBol.setText("Curso: ");
            lblPeriodoBol.setText("Período/Campus: ");
            lblMediaBol.setText("Média: 0,0");
            lblFaltasBol.setText("Total de Faltas: 0");
            lblSituacaoBol.setText("Situação Final: -");
            return;
        }

        txtRgmBol.setText(a.getRgm());
        lblNomeBol.setText("Nome: " + a.getNome() + "    |    RGM: " + a.getRgm());
        lblCursoBol.setText("Curso: " + a.getCurso());
        lblPeriodoBol.setText("Período/Campus: " + a.getPeriodo() + " / " + a.getCampus());

        List<NotaFalta> lista = nfDAO.listar(rgm);
        double soma = 0;
        int totalFaltas = 0;

        for (NotaFalta n : lista) {
            String situacaoDisciplina = n.getNota() >= 6.0 ? "Aprovado" : "Reprovado";
            modeloBoletim.addRow(new Object[]{
                    n.getDisciplina(),
                    n.getSemestre(),
                    String.format("%.1f", n.getNota()).replace('.', ','),
                    n.getFaltas(),
                    situacaoDisciplina
            });
            soma += n.getNota();
            totalFaltas += n.getFaltas();
        }

        double media = lista.isEmpty() ? 0 : soma / lista.size();
        String situacaoFinal = lista.isEmpty() ? "Sem notas" : media >= 6.0 ? "Aprovado" : "Reprovado";

        lblMediaBol.setText("Média: " + String.format("%.1f", media).replace('.', ','));
        lblFaltasBol.setText("Total de Faltas: " + totalFaltas);
        lblSituacaoBol.setText("Situação Final: " + situacaoFinal);
    }

    /**
     * Copia RGM, nome e curso do aluno para a aba Notas e Faltas.
     */
    private void carregarAlunoNaTelaNotas(Aluno a) {
        txtRgmNF.setText(a.getRgm());
        txtNomeNF.setText(a.getNome());
        txtCursoNF.setText(a.getCurso());
    }

    /**
     * Valida campos obrigatórios antes de salvar ou alterar aluno.
     */
    private void validarAluno() {
        if (txtRgm.getText().trim().isEmpty()) throw new IllegalArgumentException("Informe o RGM.");
        if (txtNome.getText().trim().isEmpty()) throw new IllegalArgumentException("Informe o nome do aluno.");
    }

    /**
     * Valida campos obrigatórios antes de salvar ou alterar nota/falta.
     */
    private void validarNota() {
        if (txtFaltas.getText().trim().isEmpty()) throw new IllegalArgumentException("Informe a quantidade de faltas.");
        Integer.parseInt(txtFaltas.getText().trim());
    }

    /**
     * Limpa os campos das telas, tabela do boletim e resumos exibidos.
     */
    private void limparTudo() {
        for (JTextField t : new JTextField[]{txtRgm, txtNome, txtEmail, txtEnd, txtMunicipio, txtRgmNF, txtNomeNF, txtCursoNF, txtFaltas, txtRgmBol}) {
            if (t != null) t.setText("");
        }
        txtData.setText("");
        txtCpf.setText("");
        txtCelular.setText("");
        modeloBoletim.setRowCount(0);
        lblNomeBol.setText("Nome: ");
        lblCursoBol.setText("Curso: ");
        lblPeriodoBol.setText("Período/Campus: ");
        lblMediaBol.setText("Média: 0,0");
        lblFaltasBol.setText("Total de Faltas: 0");
        lblSituacaoBol.setText("Situação Final: -");
    }

    /**
     * Exibe mensagens informativas ao usuário.
     */
    private void msg(String m) {
        JOptionPane.showMessageDialog(this, m);
    }

    /**
     * Exibe mensagens de erro ao usuário.
     */
    private void erro(String m) {
        JOptionPane.showMessageDialog(this, m, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Ponto de entrada da aplicação.
     * Inicia a tela principal usando a thread de eventos do Swing.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SistemaCadastroAluno().setVisible(true));
    }
}
