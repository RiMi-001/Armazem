package br.cesupa.armazem.model;

import java.time.LocalDate;

/**
 * Produto perecível líquido. Também é frágil (interface Fragil).
 */
public class Bebida extends ProdutoPerecivel implements Fragil {

    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private boolean alcoolica;

    public Bebida() {
        super();
        setVolumeMl(350);
    }

    public Bebida(String nome, String descricao, double preco, double peso, int quantidade, int estoqueMinimo,
                  int tempoSeparacao, LocalDate validade, double temperatura, int volumeMl, boolean alcoolica) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao, validade, temperatura);
        setVolumeMl(volumeMl);
        setAlcoolica(alcoolica);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public boolean isAlcoolica() {
        return alcoolica;
    }

    public final void setVolumeMl(int volumeMl) {
        this.volumeMl = Validador.positivo(volumeMl, "Volume (ml)");
    }

    public final void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }

    /** RN05: bebida paga 3% do preço como taxa de manuseio. */
    @Override
    public double calcularTaxaManuseio() {
        return getPreco() * 0.03;
    }

    /** RN06: taxa fixa de embalagem especial por unidade. */
    @Override
    public double getTaxaEmbalagemEspecial() {
        return TAXA_EMBALAGEM_PADRAO;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Frágil: transportar em posição vertical e manter a " + getTemperaturaConservacao() + "°C.";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Volume: " + volumeMl + " ml"
                + " | Alcoólica: " + (alcoolica ? "sim" : "não");
    }

}
