package br.cesupa.armazem.model;

/**
 * Situação de um pedido: começa ABERTO e, depois de finalizado, não pode mais ser alterado (RN09).
 */
public enum StatusPedido {
    ABERTO,
    FINALIZADO
}
