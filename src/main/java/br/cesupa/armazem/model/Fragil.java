package br.cesupa.armazem.model;

/**
 * Contrato dos produtos frágeis. É implementada por Eletronico e Bebida,
 * que pertencem a ramos diferentes da hierarquia de Produto.
 */
public interface Fragil {

    // RN06: valor fixo cobrado por unidade para embalagem especial
    double TAXA_EMBALAGEM_PADRAO = 4.0;

    /** Taxa de embalagem especial cobrada por unidade. */
    double getTaxaEmbalagemEspecial();

    /** Instruções de manuseio do produto. */
    String getInstrucoesManuseio();

}
