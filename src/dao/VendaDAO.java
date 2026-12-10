package dao;

import Conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;
import modelo.Joia;
import modelo.Venda;

public class VendaDAO {

    public boolean registrarVenda(Venda venda) {
        String sqlVenda = "INSERT INTO venda (id_cliente, id_joia, quantidade, valor_total, garantia) VALUES (?, ?, ?, ?, ?)";
        String sqlEstoque = "UPDATE joia SET estoque = ? WHERE id = ?";

        ClienteDAO clienteDAO = new ClienteDAO();
        JoiaDAO joiaDAO = new JoiaDAO();

        int idCliente = clienteDAO.buscarIdPorCpf(venda.getCliente().getCpf());
        int idJoia = venda.getJoia().getId() > 0
                ? venda.getJoia().getId()
                : joiaDAO.buscarIdPorNome(venda.getJoia().getNome());

        if (idCliente <= 0 || idJoia <= 0) {
            System.out.println("Erro: ID de cliente ou joia não encontrado no banco.");
            return false;
        }

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtVenda = conn.prepareStatement(sqlVenda);
                 PreparedStatement stmtEstoque = conn.prepareStatement(sqlEstoque)) {

                stmtVenda.setInt(1, idCliente);
                stmtVenda.setInt(2, idJoia);
                stmtVenda.setInt(3, venda.getQuantidade());
                stmtVenda.setDouble(4, venda.getValorTotal());
                stmtVenda.setString(5, venda.getCodigoGarantia());
                stmtVenda.executeUpdate();

                stmtEstoque.setInt(1, venda.getJoia().getEstoque());
                stmtEstoque.setInt(2, idJoia);
                stmtEstoque.executeUpdate();

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Erro ao registrar venda no banco: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Erro de conexão ao registrar venda: " + e.getMessage());
            return false;
        }
    }

    public List<Venda> listar() {
        List<Venda> vendas = new ArrayList<>();
        String sql = "SELECT v.id, v.quantidade, v.valor_total, v.garantia, "
                + "c.nome AS nome_cliente, c.cpf, c.telefone, "
                + "j.id AS id_joia, j.nome AS nome_joia, j.material, j.tamanho, j.peso, j.estoque, j.preco "
                + "FROM venda v "
                + "INNER JOIN cliente c ON v.id_cliente = c.id "
                + "INNER JOIN joia j ON v.id_joia = j.id "
                + "ORDER BY v.id DESC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("nome_cliente"),
                        rs.getString("cpf"),
                        rs.getString("telefone")
                );

                Joia joia = new Joia(
                        rs.getString("nome_joia"),
                        rs.getString("material"),
                        rs.getString("tamanho"),
                        rs.getDouble("peso"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                );
                joia.setId(rs.getInt("id_joia"));

                Venda venda = new Venda(cliente, joia, rs.getInt("quantidade"));
                venda.setValorTotal(rs.getDouble("valor_total"));
                venda.setCodigoGarantia(rs.getString("garantia"));
                vendas.add(venda);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar vendas: " + e.getMessage());
        }

        return vendas;
    }
}