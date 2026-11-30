package br.cesupa.armazem.model;

/**
 * Métodos de validação reutilizados pelos construtores e pelos métodos set (RN01).
 * Cada método devolve o valor validado ou lança IllegalArgumentException.
 */
final class Validador {

    // Classe utilitária: não deve ser instanciada
    private Validador() {
    }

    /** Exige um nome com no mínimo 3 caracteres. */
    static String nome(String valor, String campo) {
        if (valor == null || valor.trim().length() < 3) {
            throw new IllegalArgumentException(campo + " deve ter no mínimo 3 caracteres.");
        }
        return valor.trim();
    }

    /** Exige um número decimal maior que zero. */
    static double positivo(double valor, String campo) {
        if (!(valor > 0)) {
            throw new IllegalArgumentException(campo + " deve ser maior que zero.");
        }
        return valor;
    }

    /** Exige um número inteiro maior que zero. */
    static int positivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(campo + " deve ser maior que zero.");
        }
        return valor;
    }

    /** Exige um número inteiro maior ou igual a zero. */
    static int naoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        }
        return valor;
    }

}
