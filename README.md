# Sistema de Cadastro de Alunos - Java Swing + SQLite/MySQL

## Requisitos atendidos
- Java Swing com `JTabbedPane` nas abas: Dados Pessoais, Curso, Notas e Faltas e Boletim.
- Campos CPF, Celular e Data de Nascimento em `JFormattedTextField`.
- Classes de modelo com Getters e Setters.
- Banco híbrido: tenta SQLite primeiro; se falhar, tenta MySQL.
- RGM como `PRIMARY KEY`, impedindo cadastro duplicado.
- Tabela de notas/faltas com `FOREIGN KEY` e `ON DELETE CASCADE`.
- Menus Aluno, Notas e Faltas e Ajuda conforme telas enviadas.

## Executar com Maven
```bash
mvn clean package
java -jar target/SistemaCadastroAluno-1.0.0.jar
```

## Banco
Por padrão, será criado o arquivo SQLite `cadastro_alunos.db` na pasta onde o programa for executado.

Caso queira forçar MySQL, configure em `src/util/Conexao.java`:
```java
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASS = "sua_senha";
```
O sistema cria automaticamente o banco/tabelas no MySQL se o servidor estiver ativo.
