package br.cesupa.armazem.ui;

import br.cesupa.armazem.model.Armazem;
import br.cesupa.armazem.model.Cliente;
import br.cesupa.armazem.model.ItemPedido;
import br.cesupa.armazem.model.Pedido;
import br.cesupa.armazem.model.Produto;
import br.cesupa.armazem.model.Sistema;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controlador da tela do Cliente: escolha do armazém, montagem e finalização do pedido.
 * As regras de negócio ficam no modelo; aqui só são chamados os métodos dele.
 */
public class ClienteController {

    private final Sistema sistema;
    private final Cliente cliente;
    private final BorderPane raiz = new BorderPane();

    private final TableView<Armazem> tbArmazens = new TableView<>();
    private final TableView<Produto> tbProdutos = new TableView<>();
    private final TableView<ItemPedido> tbItens = new TableView<>();
    private final Spinner<Integer> spQtd = new Spinner<>(1, 100000, 1);
    private final Label lbTotal = new Label();
    private final Label lbTempo = new Label();
    private final Label lbDetalhes = new Label();

    private Armazem escolhido;
    private Pedido pedido;

    public ClienteController(Sistema sistema, Cliente cliente) {
        this.sistema = sistema;
        this.cliente = cliente;
        montar();
        tbArmazens.setItems(FXCollections.observableArrayList(sistema.getArmazens()));
        atualizarPedido();
    }

    public Parent getRaiz() {
        return raiz;
    }

    // ---------- Montagem da tela ----------

    /** Monta as três colunas da tela: armazéns, produtos e pedido. */
    private void montar() {
        // Barra superior com o nome do cliente e o botão de sair
        Button btSair = new Button("Sair");
        btSair.setOnAction(e -> {
            Main.salvar();
            Main.mostrarLogin();
        });
        Label saudacao = new Label("Cliente: " + cliente.getNome());
        saudacao.setStyle("-fx-font-weight: bold;");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, saudacao, espaco, btSair);
        topo.setPadding(new Insets(10));

        // Coluna 1: lista de armazéns
        tbArmazens.getColumns().add(Util.<Armazem>coluna("Armazém", Armazem::getNome));
        tbArmazens.getColumns().add(Util.<Armazem>coluna("Endereço", a -> a.getEndereco().toString()));
        tbArmazens.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tbArmazens.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            escolherArmazem(novo);
        });
        VBox colArmazens = new VBox(6, new Label("1. Escolha um armazém"), tbArmazens);
        VBox.setVgrow(tbArmazens, Priority.ALWAYS);
        colArmazens.setPadding(new Insets(10));
        colArmazens.setPrefWidth(340);

        // Coluna 2: produtos do armazém escolhido
        tbProdutos.getColumns().add(Util.<Produto>coluna("Cód.", p -> String.valueOf(p.getCodigo())));
        tbProdutos.getColumns().add(Util.<Produto>coluna("Produto", Produto::getNome));
        tbProdutos.getColumns().add(Util.<Produto>coluna("Preço", p -> Util.moeda(p.getPreco())));
        tbProdutos.getColumns().add(Util.<Produto>coluna("Disponível", p -> String.valueOf(p.getQuantidade())));
        tbProdutos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tbProdutos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, produto) -> {
            // exibirDetalhes() é polimórfico: cada tipo de produto mostra seus dados
            lbDetalhes.setText(produto == null ? "" : Util.detalhes(produto));
        });
        lbDetalhes.setWrapText(true);
        spQtd.setEditable(true);
        Button btAdicionar = new Button("Adicionar ao pedido");
        btAdicionar.setOnAction(e -> adicionarItem());
        VBox colProdutos = new VBox(6, new Label("2. Escolha os produtos"), tbProdutos, lbDetalhes,
                new HBox(8, new Label("Quantidade:"), spQtd, btAdicionar));
        VBox.setVgrow(tbProdutos, Priority.ALWAYS);
        colProdutos.setPadding(new Insets(10));
        HBox.setHgrow(colProdutos, Priority.ALWAYS);

        // Coluna 3: itens, total e tempo de espera do pedido
        tbItens.getColumns().add(Util.<ItemPedido>coluna("Item", i -> i.getProduto().getNome()));
        tbItens.getColumns().add(Util.<ItemPedido>coluna("Qtd.", i -> String.valueOf(i.getQuantidade())));
        tbItens.getColumns().add(Util.<ItemPedido>coluna("Valor", i -> Util.moeda(i.calcularValor())));
        tbItens.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        lbTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Button btRemover = new Button("Remover item");
        Button btFinalizar = new Button("Finalizar pedido");
        btRemover.setOnAction(e -> removerItem());
        btFinalizar.setOnAction(e -> finalizar());
        VBox colPedido = new VBox(6, new Label("3. Seu pedido"), tbItens, lbTotal, lbTempo,
                new HBox(8, btRemover, btFinalizar));
        VBox.setVgrow(tbItens, Priority.ALWAYS);
        colPedido.setPadding(new Insets(10));
        colPedido.setPrefWidth(400);

        raiz.setTop(topo);
        raiz.setLeft(colArmazens);
        raiz.setCenter(colProdutos);
        raiz.setRight(colPedido);
    }

    // ---------- Ações do usuário ----------

    /** Ao escolher um armazém, começa um novo pedido e lista os produtos disponíveis. */
    private void escolherArmazem(Armazem armazem) {
        escolhido = armazem;
        pedido = (armazem == null) ? null : new Pedido(cliente, armazem);
        List<Produto> disponiveis = (armazem == null) ? List.<Produto>of() : armazem.produtosDisponiveis();
        tbProdutos.setItems(FXCollections.observableArrayList(disponiveis));
        atualizarPedido();
    }

    /** Adiciona o produto selecionado ao pedido (RN07). */
    private void adicionarItem() {
        Produto produto = tbProdutos.getSelectionModel().getSelectedItem();
        if (pedido == null) {
            Util.aviso("Escolha um armazém primeiro.");
            return;
        }
        if (produto == null) {
            Util.aviso("Selecione um produto.");
            return;
        }
        try {
            pedido.adicionarItem(produto, spQtd.getValue());
            atualizarPedido();
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

    /** Remove o item selecionado do pedido. */
    private void removerItem() {
        ItemPedido item = tbItens.getSelectionModel().getSelectedItem();
        if (pedido == null || item == null) {
            Util.aviso("Selecione um item do pedido.");
            return;
        }
        pedido.removerItem(item);
        atualizarPedido();
    }

    /** Finaliza o pedido: o modelo dá baixa no estoque (RN09) e os dados são salvos. */
    private void finalizar() {
        if (pedido == null) {
            Util.aviso("Escolha um armazém primeiro.");
            return;
        }
        try {
            pedido.finalizar();
            sistema.registrarPedido(pedido);
            Main.salvar();
            Util.info("Pedido finalizado!\nTotal: " + Util.moeda(pedido.calcularTotal())
                    + "\nTempo estimado de espera: " + pedido.calcularTempoEspera() + " minutos.");

            // Começa um novo pedido e recarrega a lista com o estoque atualizado
            escolherArmazem(escolhido);
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

    /** Atualiza a tabela de itens, o total e o tempo de espera na tela (RN08). */
    private void atualizarPedido() {
        List<ItemPedido> itens = (pedido == null) ? List.<ItemPedido>of() : pedido.getItens();
        tbItens.setItems(FXCollections.observableArrayList(itens));
        lbTotal.setText("Total: " + Util.moeda(pedido == null ? 0 : pedido.calcularTotal()));
        lbTempo.setText("Tempo estimado de espera: " + (pedido == null ? 0 : pedido.calcularTempoEspera()) + " min");
        tbProdutos.refresh();
    }

}
