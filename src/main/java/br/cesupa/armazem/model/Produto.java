package br.cesupa.armazem.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * Superclasse abstrata de todos os produtos do armazém.
 * Cada tipo concreto define sua taxa de manuseio e seus detalhes (polimorfismo).
 */
public abstract class Produto implements Serializable {

    private static final long serialVersionUID = 1L;

    private int codigo; // gerado pelo Armazem (RN02)
    private String nome;
    private String descricao;
    private double preco;
    private double peso; // em kg
    private int quantidade;
    private int estoqueMinimo;
    private int tempoSeparacao; // minutos por unidade

    /** Construtor padrão com valores iniciais válidos. */
    protected Produto() {
        this("Produto", "Sem descrição", 1.0, 1.0, 0, 0, 1);
    }

    /** Construtor parametrizado: aplica as mesmas validações dos métodos set. */
    protected Produto(String nome, String descricao, double preco, double peso,
                      int quantidade, int estoqueMinimo, int tempoSeparacao) {
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setPeso(peso);
        setQuantidade(quantidade);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacao(tempoSeparacao);
    }

    // ---------- Métodos de acesso ----------

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPreco() {
        return preco;
    }

    public double getPeso() {
        return peso;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public int getTempoSeparacao() {
        return tempoSeparacao;
    }

    // Visibilidade de pacote: somente o Armazem define o código do produto
    void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    // ---------- Métodos de alteração (com validação, RN01) ----------

    public final void setNome(String nome) {
        this.nome = Validador.nome(nome, "Nome");
    }

    public final void setDescricao(String descricao) {
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    public final void setPreco(double preco) {
        this.preco = Validador.positivo(preco, "Preço unitário");
    }

    // Visibilidade de pacote: alterar o peso muda o espaço ocupado, então só o modelo (Armazem) faz isso (RN03)
    final void setPeso(double peso) {
        this.peso = Validador.positivo(peso, "Peso");
    }

    // Visibilidade de pacote: a quantidade só muda por Armazem (reabastecer) ou Pedido (baixa), garantindo RN03
    final void setQuantidade(int quantidade) {
        this.quantidade = Validador.naoNegativo(quantidade, "Quantidade em estoque");
    }

    public final void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = Validador.naoNegativo(estoqueMinimo, "Estoque mínimo");
    }

    public final void setTempoSeparacao(int tempoSeparacao) {
        this.tempoSeparacao = Validador.positivo(tempoSeparacao, "Tempo de separação");
    }

    // ---------- Operações de estoque ----------

    /**
     * Reabastecimento simples (a sobrecarga com validade está em ProdutoPerecivel).
     * Visibilidade de pacote: quem chama é o Armazem, que antes confere a capacidade (RN03).
     */
    void reabastecer(int quantidade) {
        Validador.positivo(quantidade, "Quantidade");
        this.quantidade += quantidade;
    }

    /** Reduz o estoque; usado pelo Pedido ao finalizar (visibilidade de pacote). */
    void baixarEstoque(int quantidade) {
        Validador.positivo(quantidade, "Quantidade");
        if (quantidade > this.quantidade) {
            throw new IllegalArgumentException("Estoque insuficiente de " + nome + ".");
        }
        this.quantidade -= quantidade;
    }

    /** Peso ocupado no armazém por este produto (peso × quantidade). */
    public double getPesoTotal() {
        return peso * quantidade;
    }

    /** RN04: estoque baixo quando a quantidade é menor ou igual ao mínimo. */
    public boolean estoqueBaixo() {
        return quantidade <= estoqueMinimo;
    }

    /** Produtos duráveis nunca vencem; os perecíveis sobrescrevem este método. */
    public boolean estaVencido() {
        return false;
    }

    // ---------- Comportamentos definidos por cada tipo ----------

    /** RN05: taxa de manuseio por unidade, calculada por cada tipo de produto. */
    public abstract double calcularTaxaManuseio();

    /** Texto com os detalhes do produto, complementado por cada subclasse. */
    public abstract String exibirDetalhes();

    /** Detalhes comuns a todos os produtos, reaproveitados pelas subclasses. */
    protected String detalhesBasicos() {
        return String.format(Locale.forLanguageTag("pt-BR"),
                "[%d] %s - %s | R$ %.2f | %.2f kg | Estoque: %d (mín. %d) | Separação: %d min/un",
                codigo, nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao);
    }

    @Override
    public String toString() {
        return nome;
    }

}
