package br.com.contatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso a dados (DAO) dos contatos usando JDBC e SQLite.
 * Todas as consultas usam PreparedStatement para evitar SQL injection.
 */
public class ContatoDAO {
    private final String url;

    public ContatoDAO(String caminhoBanco) {
        this.url = "jdbc:sqlite:" + caminhoBanco;
        criarTabela();
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void criarTabela() {
        String sql = """
                CREATE TABLE IF NOT EXISTS contatos (
                    id       INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome     TEXT NOT NULL,
                    email    TEXT NOT NULL UNIQUE,
                    telefone TEXT
                )""";
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar tabela: " + e.getMessage(), e);
        }
    }

    public Contato inserir(Contato contato) {
        String sql = "INSERT INTO contatos (nome, email, telefone) VALUES (?, ?, ?)";
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, contato.getNome());
            ps.setString(2, contato.getEmail());
            ps.setString(3, contato.getTelefone());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    contato.setId(chaves.getInt(1));
                }
            }
            return contato;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir contato: " + e.getMessage(), e);
        }
    }

    public List<Contato> listar() {
        return buscar("SELECT * FROM contatos ORDER BY nome", null);
    }

    public List<Contato> buscarPorNome(String trecho) {
        return buscar("SELECT * FROM contatos WHERE nome LIKE ? ORDER BY nome", "%" + trecho + "%");
    }

    public Optional<Contato> buscarPorId(int id) {
        String sql = "SELECT * FROM contatos WHERE id = ?";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar contato: " + e.getMessage(), e);
        }
    }

    public boolean atualizar(Contato contato) {
        String sql = "UPDATE contatos SET nome = ?, email = ?, telefone = ? WHERE id = ?";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, contato.getNome());
            ps.setString(2, contato.getEmail());
            ps.setString(3, contato.getTelefone());
            ps.setInt(4, contato.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar contato: " + e.getMessage(), e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM contatos WHERE id = ?";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir contato: " + e.getMessage(), e);
        }
    }

    private List<Contato> buscar(String sql, String parametro) {
        List<Contato> lista = new ArrayList<>();
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar contatos: " + e.getMessage(), e);
        }
    }

    private Contato mapear(ResultSet rs) throws SQLException {
        return new Contato(rs.getInt("id"), rs.getString("nome"),
                rs.getString("email"), rs.getString("telefone"));
    }
}
