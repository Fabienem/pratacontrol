package modelo;

import java.util.UUID;

public class Venda {
    private final Cliente cliente;
    private final Joia joia;
    private final int quantidade;
    private double valorTotal;
    private String codigoGarantia;

    public Venda(Cliente cliente, Joia joia, int quantidade) {
        this.cliente = cliente;
        this.joia = joia;
        this.quantidade = quantidade;
        this.valorTotal = 0.0;
        this.codigoGarantia = "";
    }

    // REGRA DE NEGÓCIO: Baixa estoque, calcula total e gera o certificado de garantia
    public boolean realizarVenda() {
        boolean baixou = joia.baixarEstoque(quantidade);
        if (baixou) {
            this.valorTotal = joia.getPreco() * quantidade;
            this.codigoGarantia = gerarCodigoGarantia();
            return true;
        }
        return false;
    }

    // Método privado para criar o hash único da garantia da prata
    private String gerarCodigoGarantia() {
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "GAR-PRATA-" + uuid;
    }

    public Cliente getCliente() { return cliente; }
    public Joia getJoia() { return joia; }
    public int getQuantidade() { return quantidade; }
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }
    public String getCodigoGarantia() { return codigoGarantia; }
    public void setCodigoGarantia(String codigoGarantia) { this.codigoGarantia = codigoGarantia; }

    @Override
    public String toString() {
        return "Cliente: " + cliente.getNome()
                + " | Joia: " + joia.getNome()
                + " | Qtd: " + quantidade
                + " | Total: R$ " + String.format("%.2f", valorTotal)
                + " | Cód. Garantia: " + codigoGarantia;
    }
}