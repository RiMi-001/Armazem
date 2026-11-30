package br.cesupa.armazem.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de um cliente em um armazém.
 */
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Cliente cliente; // agregação
    private final Armazem armazem; // agregação
    private final ArrayList<ItemPedido> itens = new ArrayList<>(); // composição
    private StatusPedido status = StatusPedido.ABERTO;
    private final LocalDateTime criadoEm = LocalDateTime.now();

    /** Cria um pedido já com o primeiro item (útil para pedidos de um produto só). */
    public Pedido(Cliente cliente, Armazem armazem, Produto primeiroProduto, int quantidade) {
        this(cliente, armazem);
        adicionarItem(primeiroProduto, quantidade);
    }

    /** Cria um pedido aberto e vazio para o cliente no armazém escolhido. */
    public Pedido(Cliente cliente, Armazem armazem) {
        if (cliente == null || armazem == null) {
            throw new IllegalArgumentException("Cliente e armazém são obrigatórios.");
        }
        this.cliente = cliente;
        this.armazem = armazem;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    /** Devolve uma cópia da lista para que ninguém altere os itens por fora. */
    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }

    /** RN09: pedido finalizado não pode mais ser alterado. */
    private void exigirAberto() {
        if (status == StatusPedido.FINALIZADO) {
            throw new IllegalArgumentException("Pedido finalizado não pode ser alterado.");
        }
    }

    /** RN07: se o produto já está no pedido, a quantidade é somada ao item existente. */
    public void adicionarItem(Produto produto, int quantidade) {
        exigirAberto();
        if (produto == null || produto.estaVencido()) {
            throw new IllegalArgumentException("Produto indisponível.");
        }
        for (ItemPedido item : itens) {
            if (item.getProduto() == produto) {
                item.setQuantidade(item.getQuantidade() + quantidade);
                return;
            }
        }
        itens.add(new ItemPedido(produto, quantidade));
    }

    public void removerItem(ItemPedido item) {
        exigirAberto();
        itens.remove(item);
    }

    /** RN08: total do pedido = soma dos valores dos itens. */
    public double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total += item.calcularValor();
        }
        return total;
    }

    /** RN08: tempo estimado de espera, em minutos. */
    public int calcularTempoEspera() {
        int minutos = 0;
        for (ItemPedido item : itens) {
            minutos += item.calcularTempoSeparacao();
        }
        return minutos;
    }

    /** RN09: confere o estoque, dá baixa nos produtos e muda o status para FINALIZADO. */
    public void finalizar() {
        exigirAberto();
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item.");
        }

        // Primeiro confere todos os itens, para não finalizar o pedido pela metade
        for (ItemPedido item : itens) {
            Produto produto = item.getProduto();
            if (produto.estaVencido() || item.getQuantidade() > produto.getQuantidade()) {
                throw new IllegalArgumentException("Estoque insuficiente para o item: " + produto.getNome()
                        + " (disponível: " + produto.getQuantidade() + ").");
            }
        }

        // Só depois dá a baixa no estoque
        for (ItemPedido item : itens) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }
        status = StatusPedido.FINALIZADO;
    }

}
