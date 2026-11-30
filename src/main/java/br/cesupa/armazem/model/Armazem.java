package br.cesupa.armazem.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Armazém que guarda produtos e controla sua capacidade máxima (em kg).
 */
public class Armazem implements GerenciavelEstoque, Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private final Endereco endereco; // composição: criado pelo próprio Armazem
    private double capacidadeMaxima; // em kg
    private final ArrayList<Produto> produtos = new ArrayList<>(); // agregação
    private int proximoCodigo = 1; // RN02: códigos sequenciais a partir de 1

    /** Construtor padrão com valores iniciais válidos. */
    public Armazem() {
        this("Armazém", "Rua não informada", 1, "Cidade não informada", 1.0);
    }

    /** Construtor parametrizado: cria o Endereco internamente (composição). */
    public Armazem(String nome, String rua, int numero, String cidade, double capacidadeMaxima) {
        setNome(nome);
        this.endereco = new Endereco(rua, numero, cidade);
        setCapacidadeMaxima(capacidadeMaxima);
    }

    public String getNome() {
        return nome;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public double getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public final void setNome(String nome) {
        this.nome = Validador.nome(nome, "Nome do armazém");
    }

    public final void setCapacidadeMaxima(double capacidadeMaxima) {
        validarCapacidade(capacidadeMaxima);
        this.capacidadeMaxima = capacidadeMaxima;
    }

    /** A capacidade deve ser positiva e não pode ficar menor que o peso já armazenado. */
    private void validarCapacidade(double capacidade) {
        Validador.positivo(capacidade, "Capacidade máxima");
        if (capacidade < capacidadeOcupada()) {
            throw new IllegalArgumentException("A capacidade não pode ser menor que a ocupada ("
                    + String.format(Locale.forLanguageTag("pt-BR"), "%.2f", capacidadeOcupada()) + " kg).");
        }
    }

    /**
     * Atualiza todos os dados do armazém de uma vez.
     * Primeiro valida tudo; se algum valor for inválido, nada é alterado.
     */
    public void atualizarDados(String nome, String rua, int numero, String cidade, double capacidadeMaxima) {
        Validador.nome(nome, "Nome do armazém");
        Validador.nome(rua, "Rua");
        Validador.positivo(numero, "Número");
        Validador.nome(cidade, "Cidade");
        validarCapacidade(capacidadeMaxima);

        setNome(nome);
        endereco.setRua(rua);
        endereco.setNumero(numero);
        endereco.setCidade(cidade);
        setCapacidadeMaxima(capacidadeMaxima);
    }

    /** Soma de (peso × quantidade) de todos os produtos (RN03). */
    public double capacidadeOcupada() {
        double total = 0;
        for (Produto produto : produtos) {
            total += produto.getPesoTotal();
        }
        return total;
    }

    /** Espaço ainda livre no armazém, em kg. */
    public double espacoDisponivel() {
        return capacidadeMaxima - capacidadeOcupada();
    }

    /** RN03: recusa a operação que ultrapassa a capacidade e informa o espaço livre. */
    private void exigirEspaco(double kg) {
        if (kg > espacoDisponivel() + 1e-9) {
            throw new IllegalArgumentException(String.format(Locale.forLanguageTag("pt-BR"),
                    "Capacidade excedida. Espaço disponível: %.2f kg.", Math.max(0, espacoDisponivel())));
        }
    }

    @Override
    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        exigirEspaco(produto.getPesoTotal());
        produto.setCodigo(proximoCodigo++); // RN02: o próprio armazém gera o código
        produtos.add(produto);
    }

    @Override
    public void atualizarProduto(int codigo, Produto novo) {
        Produto antigo = buscarProduto(codigo);
        if (antigo == null || novo == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        // O espaço do produto antigo é liberado antes de conferir o novo
        double espacoLivre = espacoDisponivel() + antigo.getPesoTotal();
        if (novo.getPesoTotal() > espacoLivre + 1e-9) {
            throw new IllegalArgumentException(String.format(Locale.forLanguageTag("pt-BR"),
                    "Capacidade excedida. Espaço disponível: %.2f kg.", espacoLivre));
        }
        novo.setCodigo(codigo);
        produtos.set(produtos.indexOf(antigo), novo);
    }

    @Override
    public boolean removerProduto(int codigo) {
        Produto produto = buscarProduto(codigo);
        return produto != null && produtos.remove(produto);
    }

    @Override
    public Produto buscarProduto(int codigo) {
        for (Produto produto : produtos) {
            if (produto.getCodigo() == codigo) {
                return produto;
            }
        }
        return null;
    }

    @Override
    public List<Produto> listarProdutos() {
        return new ArrayList<>(produtos);
    }

    /** Produtos exibidos ao cliente: não vencidos (RN04) e com estoque. */
    public List<Produto> produtosDisponiveis() {
        List<Produto> disponiveis = new ArrayList<>();
        for (Produto produto : produtos) {
            if (!produto.estaVencido() && produto.getQuantidade() > 0) {
                disponiveis.add(produto);
            }
        }
        return disponiveis;
    }

    /** Reabastece um produto validando a capacidade; perecíveis recebem a validade do novo lote. */
    public void reabastecerProduto(int codigo, int quantidade, LocalDate novaValidade) {
        Produto produto = buscarProduto(codigo);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        Validador.positivo(quantidade, "Quantidade");
        exigirEspaco(produto.getPeso() * quantidade);

        // instanceof com downcast apenas para o recurso exclusivo dos perecíveis
        if (novaValidade != null && produto instanceof ProdutoPerecivel perecivel) {
            perecivel.reabastecer(quantidade, novaValidade);
        } else {
            produto.reabastecer(quantidade);
        }
    }

    @Override
    public String toString() {
        return nome + " (" + endereco.getCidade() + ")";
    }

}
