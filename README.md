# Agenda de Contatos — CRUD em Java com SQLite

Aplicação de terminal para cadastrar, listar, buscar, editar e excluir contatos, salvando tudo em um banco SQLite. Projeto de estudo para praticar Java, JDBC e SQL.

## O que o projeto mostra

- **CRUD completo**: criar, ler, atualizar e excluir registros
- **Padrão DAO**: a lógica de banco fica separada da interface (`ContatoDAO`)
- **JDBC com `PreparedStatement`**: consultas parametrizadas, protegidas contra SQL injection
- **Validação de entrada**: campos obrigatórios, e-mail válido e e-mail único no banco
- **Testes automatizados** com JUnit 5, usando um banco temporário

## Estrutura

```
src/main/java/br/com/contatos/
  App.java          # menu no terminal
  Contato.java      # modelo
  ContatoDAO.java   # acesso ao banco (SQLite)
src/test/java/br/com/contatos/
  ContatoDAOTest.java
```

## Como rodar

Precisa de Java 17+ e Maven.

```bash
mvn test                 # roda os testes
mvn compile exec:java    # abre a agenda no terminal
```

O banco `contatos.db` é criado automaticamente na primeira execução.

## Tecnologias

Java 17, JDBC, SQLite, Maven, JUnit 5.
