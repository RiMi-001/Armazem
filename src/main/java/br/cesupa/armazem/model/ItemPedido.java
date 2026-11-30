package br.cesupa.armazem.model;

import java.io.Serializable;

/**
 * Item de um pedido: um produto e a quantidade pedida.
 */
public class ItemPedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Produto produto; // agregação: o produto existe independentemente do item
    private int quantidade;

    /** Cria o item com quantidade 1. */
    public ItemPedido(Produto produto) {
        this(produto, 1);
    }

    /** Cria o item com a quantidade informada; a validação acontece no método set. */
    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        this.produto = produto;
        setQuantidade(quantidade);
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    /** RN07: a quantidade deve ser maior que zero e menor ou igual ao estoque disponível. */
    public final void setQuantidade(int quantidade) {
        Validador.positivo(quantidade, "Quantidade do item");
        if (quantidade > produto.getQuantidade()) {
            throw new IllegalArgumentException("Estoque insuficiente de " + produto.getNome()
                    + ". Disponível: " + produto.getQuantidade() + ".");
        }
        this.quantidade = quantidade;
    }

    /** RN07: valor = (preço + taxa de manuseio + embalagem especial, se houver) × quantidade. */
    public double calcularValor() {
        double embalagem = 0;

        // Consulta a interface Fragil, sem depender das classes concretas
        if (produto instanceof Fragil fragil) {
            embalagem = fragil.getTaxaEmbalagemEspecial();
        }
        return (produto.getPreco() + produto.calcularTaxaManuseio() + embalagem) * quantidade;
    }

    /** Tempo de separação deste item, em minutos (tempo por unidade × quantidade). */
    public int calcularTempoSeparacao() {
        return produto.getTempoSeparacao() * quantidade;
    }

}
