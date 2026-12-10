package dao;

import Conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Joia;

public class JoiaDAO {

    public int buscarIdPorNome(String nome) {
        String sql = "SELECT id FROM joia WHERE nome = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nome);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar ID da joia por nome: " + e.getMessage());
        }

        return -1;
    }

    // 1. INSERIR JOIA
    public boolean inserir(Joia joia) {
        String sql = "INSERT INTO joia (nome, material, tamanho, peso, estoque, preco) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, joia.getNome());
            stmt.setString(2, joia.getTipoPrata());
            stmt.setString(3, joia.getTamanho());
            stmt.setDouble(4, joia.getPesoGramas());
            stmt.setInt(5, joia.getEstoque());
            stmt.setDouble(6, joia.getPreco());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao salvar joia: " + e.getMessage());
            return false;
        }
    }

    // 2. ATUALIZAR DADOS COMPLETOS DA JOIA
    public boolean atualizar(Joia joia) {
        String sql = "UPDATE joia SET nome = ?, material = ?, tamanho = ?, peso = ?, estoque = ?, preco = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, joia.getNome());
            stmt.setString(2, joia.getTipoPrata());
            stmt.setString(3, joia.getTamanho());
            stmt.setDouble(4, joia.getPesoGramas());
            stmt.setInt(5, joia.getEstoque());
            stmt.setDouble(6, joia.getPreco());
            stmt.setInt(7, joia.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar joia: " + e.getMessage());
            return false;
        }
    }

    // 3. ATUALIZAR ESTOQUE DA JOIA
    public boolean atualizarEstoque(int idJoia, int novoEstoque) {
        String sql = "UPDATE joia SET estoque = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, novoEstoque);
            stmt.setInt(2, idJoia);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar estoque: " + e.getMessage());
            return false;
        }
    }

    // 4. LISTAR TODAS AS JOIAS
    public List<Joia> listar() {
        List<Joia> joias = new ArrayList<>();
        String sql = "SELECT id, nome, material, tamanho, peso, estoque, preco FROM joia ORDER BY id DESC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Joia joia = new Joia(
                    rs.getString("nome"),
                    rs.getString("material"),
                    rs.getString("tamanho"),
                    rs.getDouble("peso"),
                    rs.getDouble("preco"),
                    rs.getInt("estoque")
                );
                joia.setId(rs.getInt("id"));
                joias.add(joia);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar joias: " + e.getMessage());
        }

        return joias;
    }

    // 5. EXCLUIR JOIA POR ID
    public boolean excluir(int id) {
        String sql = "DELETE FROM joia WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao excluir joia: " + e.getMessage());
            return false;
        }
    }
}