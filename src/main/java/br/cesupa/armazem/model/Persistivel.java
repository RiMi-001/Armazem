package br.cesupa.armazem.model;

import java.io.IOException;

/**
 * Contrato dos objetos que podem ser gravados em arquivo (RN10).
 */
public interface Persistivel {

    /** Grava o objeto no arquivo indicado. */
    void salvar(String caminho) throws IOException;

}
