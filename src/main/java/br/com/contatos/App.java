package br.com.contatos;

import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/** Agenda de contatos no terminal: cadastrar, listar, buscar, editar e excluir. */
public class App {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final ContatoDAO dao;
    private final Scanner entrada = new Scanner(System.in);

    public App(ContatoDAO dao) {
        this.dao = dao;
    }

    public static void main(String[] args) {
        new App(new ContatoDAO("contatos.db")).executar();
    }

    private void executar() {
        while (true) {
            System.out.println("""

                    ===== AGENDA DE CONTATOS =====
                    1 - Cadastrar
                    2 - Listar todos
                    3 - Buscar por nome
                    4 - Editar
                    5 - Excluir
                    0 - Sair""");
            String opcao = ler("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case "1" -> cadastrar();
                    case "2" -> mostrar(dao.listar());
                    case "3" -> mostrar(dao.buscarPorNome(ler("Nome (ou parte): ")));
                    case "4" -> editar();
                    case "5" -> excluir();
                    case "0" -> {
                        System.out.println("Até mais!");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RuntimeException e) {
                System.out.println("Ops: " + e.getMessage());
            }
        }
    }

    private void cadastrar() {
        String nome = lerObrigatorio("Nome: ");
        String email = lerEmail("E-mail: ");
        String telefone = ler("Telefone: ");
        Contato salvo = dao.inserir(new Contato(nome, email, telefone));
        System.out.println("Contato cadastrado com id " + salvo.getId() + ".");
    }

    private void editar() {
        int id = lerId();
        dao.buscarPorId(id).ifPresentOrElse(contato -> {
            System.out.println("Deixe em branco para manter o valor atual.");
            String nome = ler("Nome [" + contato.getNome() + "]: ");
            String email = ler("E-mail [" + contato.getEmail() + "]: ");
            String telefone = ler("Telefone [" + contato.getTelefone() + "]: ");
            if (!nome.isBlank()) contato.setNome(nome);
            if (!email.isBlank()) {
                if (!EMAIL.matcher(email).matches()) {
                    System.out.println("E-mail inválido, mantendo o anterior.");
                } else {
                    contato.setEmail(email);
                }
            }
            if (!telefone.isBlank()) contato.setTelefone(telefone);
            dao.atualizar(contato);
            System.out.println("Contato atualizado.");
        }, () -> System.out.println("Contato não encontrado."));
    }

    private void excluir() {
        int id = lerId();
        if (ler("Tem certeza? (s/n): ").equalsIgnoreCase("s")) {
            System.out.println(dao.excluir(id) ? "Contato excluído." : "Contato não encontrado.");
        }
    }

    private void mostrar(List<Contato> contatos) {
        if (contatos.isEmpty()) {
            System.out.println("Nenhum contato encontrado.");
            return;
        }
        contatos.forEach(System.out::println);
    }

    private String ler(String rotulo) {
        System.out.print(rotulo);
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "0";
    }

    private String lerObrigatorio(String rotulo) {
        String valor;
        while ((valor = ler(rotulo)).isBlank()) {
            System.out.println("Campo obrigatório.");
        }
        return valor;
    }

    private String lerEmail(String rotulo) {
        String valor;
        while (!EMAIL.matcher(valor = ler(rotulo)).matches()) {
            System.out.println("E-mail inválido.");
        }
        return valor;
    }

    private int lerId() {
        while (true) {
            try {
                return Integer.parseInt(ler("Id do contato: "));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número.");
            }
        }
    }
}
