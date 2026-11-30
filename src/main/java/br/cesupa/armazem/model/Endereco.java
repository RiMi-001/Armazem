package br.cesupa.armazem.model;

import java.io.Serializable;

/**
 * Endereço de um armazém.
 * Composição: é criado pelo próprio Armazem e não existe sem ele.
 */
public class Endereco implements Serializable {

    private static final long serialVersionUID = 1L;

    private String rua;
    private int numero;
    private String cidade;

    /** Construtor padrão com valores iniciais válidos. */
    public Endereco() {
        this("Rua não informada", 1, "Cidade não informada");
    }

    /** Construtor parametrizado: aplica as mesmas validações dos métodos set. */
    public Endereco(String rua, int numero, String cidade) {
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public String getRua() {
        return rua;
    }

    public int getNumero() {
        return numero;
    }

    public String getCidade() {
        return cidade;
    }

    public final void setRua(String rua) {
        this.rua = Validador.nome(rua, "Rua");
    }

    public final void setNumero(int numero) {
        this.numero = Validador.positivo(numero, "Número");
    }

    public final void setCidade(String cidade) {
        this.cidade = Validador.nome(cidade, "Cidade");
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade;
    }

}
