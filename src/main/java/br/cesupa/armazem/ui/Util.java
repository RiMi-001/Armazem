package br.cesupa.armazem.ui;

import br.cesupa.armazem.model.Fragil;
import br.cesupa.armazem.model.Produto;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;

/**
 * Utilitários da interface: janelas de alerta, formatação de moeda e criação de colunas de tabela.
 */
final class Util {

    // Formatador de moeda no padrão brasileiro (R$ 1.234,56)
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    // Classe utilitária: não deve ser instanciada
    private Util() {
    }

    /** Exibe uma mensagem de erro. */
    static void erro(String mensagem) {
        new Alert(Alert.AlertType.ERROR, mensagem).showAndWait();
    }

    /** Exibe uma mensagem de aviso. */
    static void aviso(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }

    /** Exibe uma mensagem de confirmação ou informação. */
    static void info(String mensagem) {
        new Alert(Alert.AlertType.INFORMATION, mensagem).showAndWait();
    }

    /** Pergunta Sim/Não ao usuário; devolve true se ele escolheu Sim. */
    static boolean confirmar(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Formata um valor como moeda. */
    static String moeda(double valor) {
        return MOEDA.format(valor);
    }

    /**
     * Detalhes do produto para exibir na tela. Produtos frágeis também mostram a taxa de
     * embalagem especial e as instruções de manuseio, consultadas pela interface Fragil.
     */
    static String detalhes(Produto produto) {
        String texto = produto.exibirDetalhes();
        if (produto instanceof Fragil fragil) {
            texto += "\n" + fragil.getInstrucoesManuseio()
                    + " Embalagem especial: " + moeda(fragil.getTaxaEmbalagemEspecial()) + " por unidade.";
        }
        return texto;
    }

    /** Cria uma coluna de tabela cujo texto vem da função informada. */
    static <T> TableColumn<T, String> coluna(String titulo, Function<T, String> extrator) {
        TableColumn<T, String> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(dados -> new SimpleStringProperty(extrator.apply(dados.getValue())));
        return coluna;
    }

}
