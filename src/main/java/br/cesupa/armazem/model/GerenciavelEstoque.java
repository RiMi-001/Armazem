package br.cesupa.armazem.model;

import java.util.List;

/**
 * Contrato de gerenciamento dos produtos de um estoque.
 * É implementada por Armazem.
 */
public interface GerenciavelEstoque {

    /** Adiciona um produto ao estoque. */
    void adicionarProduto(Produto produto);

    /** Substitui o produto de código informado pelos dados do novo produto. */
    void atualizarProduto(int codigo, Produto novo);

    /** Remove o produto de código informado; devolve true se removeu. */
    boolean removerProduto(int codigo);

    /** Busca um produto pelo código; devolve null se não existir. */
    Produto buscarProduto(int codigo);

    /** Lista todos os produtos do estoque. */
    List<Produto> listarProdutos();

}
