package br.com.contatos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ContatoDAOTest {
    @TempDir
    Path pasta;
    private ContatoDAO dao;

    @BeforeEach
    void preparar() {
        dao = new ContatoDAO(pasta.resolve("teste.db").toString());
    }

    @Test
    void inserirEListar() {
        Contato c = dao.inserir(new Contato("Ana", "ana@email.com", "31 99999-0000"));
        assertNotNull(c.getId());
        assertEquals(1, dao.listar().size());
    }

    @Test
    void buscarPorNome() {
        dao.inserir(new Contato("Ana Souza", "ana@email.com", ""));
        dao.inserir(new Contato("Bruno Lima", "bruno@email.com", ""));
        assertEquals(1, dao.buscarPorNome("souza").size());
    }

    @Test
    void atualizar() {
        Contato c = dao.inserir(new Contato("Ana", "ana@email.com", ""));
        c.setTelefone("31 98888-1111");
        assertTrue(dao.atualizar(c));
        assertEquals("31 98888-1111", dao.buscarPorId(c.getId()).orElseThrow().getTelefone());
    }

    @Test
    void excluir() {
        Contato c = dao.inserir(new Contato("Ana", "ana@email.com", ""));
        assertTrue(dao.excluir(c.getId()));
        assertTrue(dao.buscarPorId(c.getId()).isEmpty());
        assertFalse(dao.excluir(999));
    }

    @Test
    void emailDuplicadoGeraErro() {
        dao.inserir(new Contato("Ana", "ana@email.com", ""));
        assertThrows(RuntimeException.class,
                () -> dao.inserir(new Contato("Outra Ana", "ana@email.com", "")));
    }
}
