package br.cesupa.armazem.model;

import java.time.LocalDate;

/**
 * Produto perecível: nível intermediário da herança (Produto -> ProdutoPerecivel -> Alimento/Bebida).
 */
public abstract class ProdutoPerecivel extends Produto {

    private static final long serialVersionUID = 1L;

    private LocalDate validade;
    private double temperaturaConservacao; // em °C

    /** Construtor padrão com valores iniciais válidos. */
    protected ProdutoPerecivel() {
        super();
        setValidade(LocalDate.now().plusDays(30));
        setTemperaturaConservacao(5);
    }

    /** Construtor parametrizado: chama super(...) e valida os dados próprios. */
    protected ProdutoPerecivel(String nome, String descricao, double preco, double peso, int quantidade,
                               int estoqueMinimo, int tempoSeparacao, LocalDate validade, double temperatura) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao);
        setValidade(validade);
        setTemperaturaConservacao(temperatura);
    }

    public LocalDate getValidade() {
        return validade;
    }

    public double getTemperaturaConservacao() {
        return temperaturaConservacao;
    }

    /** RN04: perecíveis não podem ter validade no passado. */
    public final void setValidade(LocalDate validade) {
        if (validade == null) {
            throw new IllegalArgumentException("Informe a data de validade.");
        }
        if (validade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A data de validade não pode estar no passado.");
        }
        this.validade = validade;
    }

    public final void setTemperaturaConservacao(double temperaturaConservacao) {
        this.temperaturaConservacao = temperaturaConservacao;
    }

    /** Sobrecarga: reabastece e também atualiza a validade do novo lote (chamada pelo Armazem). */
    void reabastecer(int quantidade, LocalDate novaValidade) {
        Validador.positivo(quantidade, "Quantidade");
        setValidade(novaValidade);
        super.reabastecer(quantidade);
    }

    @Override
    public boolean estaVencido() {
        return validade.isBefore(LocalDate.now());
    }

    @Override
    public String exibirDetalhes() {
        return detalhesBasicos() + " | Validade: " + validade + " | Conservação: " + temperaturaConservacao + "°C";
    }

}
