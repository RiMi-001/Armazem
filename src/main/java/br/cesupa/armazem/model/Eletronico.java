package br.cesupa.armazem.model;

/**
 * Produto durável (não vence). Também é frágil (interface Fragil).
 */
public class Eletronico extends Produto implements Fragil {

    private static final long serialVersionUID = 1L;

    private int voltagem;
    private int garantiaMeses;

    public Eletronico() {
        super();
        setVoltagem(110);
        setGarantiaMeses(12);
    }

    public Eletronico(String nome, String descricao, double preco, double peso, int quantidade,
                      int estoqueMinimo, int tempoSeparacao, int voltagem, int garantiaMeses) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    public int getVoltagem() {
        return voltagem;
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    /** RN01: a voltagem só pode ser 110 ou 220. */
    public final void setVoltagem(int voltagem) {
        if (voltagem != 110 && voltagem != 220) {
            throw new IllegalArgumentException("A voltagem deve ser 110 ou 220.");
        }
        this.voltagem = voltagem;
    }

    /** RN01: a garantia deve estar entre 0 e 60 meses. */
    public final void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > 60) {
            throw new IllegalArgumentException("A garantia deve estar entre 0 e 60 meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }

    /** RN05: eletrônico paga 5% do preço como taxa de manuseio. */
    @Override
    public double calcularTaxaManuseio() {
        return getPreco() * 0.05;
    }

    /** RN06: taxa fixa de embalagem especial por unidade. */
    @Override
    public double getTaxaEmbalagemEspecial() {
        return TAXA_EMBALAGEM_PADRAO;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Frágil: evitar impactos e umidade.";
    }

    @Override
    public String exibirDetalhes() {
        return detalhesBasicos() + " | " + voltagem + "V | Garantia: " + garantiaMeses + " meses";
    }

}
