package br.cesupa.armazem.model;

import java.time.LocalDate;

/**
 * Produto perecível do tipo alimento (grãos, laticínios, carnes etc.).
 */
public class Alimento extends ProdutoPerecivel {

    private static final long serialVersionUID = 1L;

    private String categoria;
    private boolean organico;

    public Alimento() {
        super();
        setCategoria("Grãos");
    }

    public Alimento(String nome, String descricao, double preco, double peso, int quantidade, int estoqueMinimo,
                    int tempoSeparacao, LocalDate validade, double temperatura, String categoria, boolean organico) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao, validade, temperatura);
        setCategoria(categoria);
        setOrganico(organico);
    }

    public String getCategoria() {
        return categoria;
    }

    public boolean isOrganico() {
        return organico;
    }

    public final void setCategoria(String categoria) {
        this.categoria = Validador.nome(categoria, "Categoria");
    }

    public final void setOrganico(boolean organico) {
        this.organico = organico;
    }

    /** RN05: alimento paga 2% do preço como taxa de manuseio. */
    @Override
    public double calcularTaxaManuseio() {
        return getPreco() * 0.02;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Categoria: " + categoria
                + " | Orgânico: " + (organico ? "sim" : "não");
    }

}
