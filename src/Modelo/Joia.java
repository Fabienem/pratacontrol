package modelo;

public class Joia {
    private int id;
    private final String nome;
    private final String tipoPrata; // Prata 925 ou Prata 950
    private final String tamanho;
    private final double pesoGramas;
    private double preco;
    private int estoque;

    public Joia(String nome, String tipoPrata, String tamanho, double pesoGramas, double preco, int estoque) {
        this.nome = nome;
        this.tipoPrata = tipoPrata;
        this.tamanho = tamanho;
        this.pesoGramas = pesoGramas;
        this.preco = preco;
        this.estoque = estoque;
    }

    public Joia(String nome, String tipoPrata, String tamanho, double pesoGramas, int estoque) {
        this.nome = nome;
        this.tipoPrata = tipoPrata;
        this.tamanho = tamanho;
        this.pesoGramas = pesoGramas;
        this.preco = 0.0;
        this.estoque = estoque;
    }

    // REGRA DE NEGÓCIO: Preço = (Peso em Gramas * Preço da Grama) + Taxa de Feitio
    public void calcularPrecoPorPeso(double precoPorGrama, double taxaFeitio) {
        this.preco = (this.pesoGramas * precoPorGrama) + taxaFeitio;
    }

    public boolean baixarEstoque(int quantidade) {
        if (this.estoque >= quantidade) {
            this.estoque -= quantidade;
            return true;
        }
        return false;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public String getTipoPrata() { return tipoPrata; }
    public String getTamanho() { return tamanho; }
    public double getPesoGramas() { return pesoGramas; }
    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }
    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }

    @Override
    public String toString() {
        return nome + " (" + tipoPrata + ") | Peso: " + pesoGramas + "g | Preço: R$ "
                + String.format("%.2f", preco) + " | Estq: " + estoque;
    }
}