package br.cesupa.armazem.ui;

import br.cesupa.armazem.model.Alimento;
import br.cesupa.armazem.model.Armazem;
import br.cesupa.armazem.model.Bebida;
import br.cesupa.armazem.model.Eletronico;
import br.cesupa.armazem.model.GerenteArmazem;
import br.cesupa.armazem.model.Produto;
import br.cesupa.armazem.model.ProdutoPerecivel;
import br.cesupa.armazem.model.Sistema;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Controlador da tela do Gerente: cadastro do armazém e gerenciamento dos produtos.
 * As regras de negócio ficam no modelo; aqui só são chamados os métodos dele.
 */
public class GerenteController {

    private final Sistema sistema;
    private final GerenteArmazem gerente;
    private final BorderPane raiz = new BorderPane();

    // Campos da aba Armazém
    private final TextField tfArmNome = new TextField();
    private final TextField tfArmRua = new TextField();
    private final TextField tfArmNumero = new TextField();
    private final TextField tfArmCidade = new TextField();
    private final TextField tfArmCap = new TextField();
    private final Label lbOcupacao = new Label();

    // Campos comuns a todos os produtos
    private final ComboBox<String> cbTipo = new ComboBox<>(
            FXCollections.observableArrayList("Alimento", "Bebida", "Eletrônico"));
    private final TextField tfNome = new TextField();
    private final TextField tfDesc = new TextField();
    private final TextField tfPreco = new TextField();
    private final TextField tfPeso = new TextField();
    private final TextField tfQtd = new TextField();
    private final TextField tfMin = new TextField();
    private final TextField tfTempo = new TextField();

    // Campos específicos de cada tipo de produto
    private final DatePicker dpValidade = new DatePicker();
    private final TextField tfTemp = new TextField();
    private final TextField tfCategoria = new TextField();
    private final CheckBox ckOrganico = new CheckBox("Orgânico");
    private final TextField tfVolume = new TextField();
    private final CheckBox ckAlcoolica = new CheckBox("Alcoólica");
    private final ComboBox<Integer> cbVoltagem = new ComboBox<>(FXCollections.observableArrayList(110, 220));
    private final TextField tfGarantia = new TextField();

    // Blocos do formulário que aparecem conforme o tipo escolhido
    private VBox boxPerecivel;
    private VBox boxAlimento;
    private VBox boxBebida;
    private VBox boxEletronico;

    private final TableView<Produto> tabela = new TableView<>();
    private final Label lbAlertas = new Label();
    private final Label lbDetalhes = new Label("Selecione um produto para ver os detalhes.");

    public GerenteController(Sistema sistema, GerenteArmazem gerente) {
        this.sistema = sistema;
        this.gerente = gerente;
        montar();
        carregarArmazem();
        atualizarTabela();
    }

    public Parent getRaiz() {
        return raiz;
    }

    // ---------- Montagem da tela ----------

    /** Monta a barra superior e as duas abas (Armazém e Produtos). */
    private void montar() {
        Button btSair = new Button("Sair");
        btSair.setOnAction(e -> {
            Main.salvar();
            Main.mostrarLogin();
        });
        Label saudacao = new Label("Gerente: " + gerente.getNome());
        saudacao.setStyle("-fx-font-weight: bold;");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, saudacao, espaco, btSair);
        topo.setPadding(new Insets(10));

        TabPane abas = new TabPane(new Tab("Armazém", montarAbaArmazem()), new Tab("Produtos", montarAbaProdutos()));
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        raiz.setTop(topo);
        raiz.setCenter(abas);
    }

    /** Cria uma linha do formulário: rótulo à esquerda e campo à direita. */
    private HBox linha(String rotulo, Node campo) {
        Label etiqueta = new Label(rotulo);
        etiqueta.setMinWidth(130);
        HBox linha = new HBox(8, etiqueta, campo);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    /** Aba com o formulário de cadastro do armazém. */
    private Node montarAbaArmazem() {
        Button btSalvar = new Button("Salvar armazém");
        btSalvar.setOnAction(e -> salvarArmazem());

        VBox caixa = new VBox(8, linha("Nome", tfArmNome), linha("Rua", tfArmRua), linha("Número", tfArmNumero),
                linha("Cidade", tfArmCidade), linha("Capacidade (kg)", tfArmCap), btSalvar, lbOcupacao);
        caixa.setPadding(new Insets(20));
        return caixa;
    }

    /** Aba com o formulário de produtos (à esquerda) e a tabela com os botões (à direita). */
    private Node montarAbaProdutos() {
        cbTipo.setValue("Alimento");
        cbVoltagem.setValue(110);
        dpValidade.setValue(LocalDate.now().plusDays(30));

        // Blocos de campos específicos; só o do tipo escolhido fica visível
        boxPerecivel = new VBox(6, linha("Validade", dpValidade), linha("Temperatura (°C)", tfTemp));
        boxAlimento = new VBox(6, linha("Categoria", tfCategoria), ckOrganico);
        boxBebida = new VBox(6, linha("Volume (ml)", tfVolume), ckAlcoolica);
        boxEletronico = new VBox(6, linha("Voltagem", cbVoltagem), linha("Garantia (meses)", tfGarantia));
        cbTipo.valueProperty().addListener((obs, antigo, novo) -> {
            atualizarCampos();
        });

        VBox formulario = new VBox(6, linha("Tipo", cbTipo), linha("Nome", tfNome), linha("Descrição", tfDesc),
                linha("Preço Unitário(R$)", tfPreco), linha("Peso (kg)", tfPeso), linha("Quantidade", tfQtd),
                linha("Estoque mínimo", tfMin), linha("Separação (min/un)", tfTempo),
                boxPerecivel, boxAlimento, boxBebida, boxEletronico);
        formulario.setPadding(new Insets(10));
        atualizarCampos();

        ScrollPane rolagem = new ScrollPane(formulario);
        rolagem.setPrefWidth(420);
        rolagem.setFitToWidth(true);

        configurarTabela();

        // Botões de ação
        Button btAdicionar = new Button("Adicionar");
        Button btAtualizar = new Button("Atualizar selecionado");
        Button btRemover = new Button("Remover");
        Button btReabastecer = new Button("Reabastecer");
        Button btLimpar = new Button("Limpar formulário");
        Button btSalvar = new Button("Salvar alterações");
        btAdicionar.setOnAction(e -> adicionar());
        btAtualizar.setOnAction(e -> atualizar());
        btRemover.setOnAction(e -> remover());
        btReabastecer.setOnAction(e -> reabastecer());
        btLimpar.setOnAction(e -> limparFormulario());
        btSalvar.setOnAction(e -> {
            if (Main.salvar()) {
                Util.info("Alterações salvas com sucesso.");
            }
        });
        FlowPane botoes = new FlowPane(8, 8, btAdicionar, btAtualizar, btRemover, btReabastecer, btLimpar, btSalvar);

        lbAlertas.setStyle("-fx-text-fill: #b71c1c; -fx-font-weight: bold;");
        lbDetalhes.setWrapText(true);

        VBox direita = new VBox(8, lbAlertas, tabela, lbDetalhes, botoes);
        direita.setPadding(new Insets(10));
        VBox.setVgrow(tabela, Priority.ALWAYS);
        HBox.setHgrow(direita, Priority.ALWAYS);
        return new HBox(rolagem, direita);
    }

    /** Define as colunas, as cores dos alertas e o que acontece ao selecionar uma linha. */
    private void configurarTabela() {
        tabela.getColumns().add(Util.<Produto>coluna("Cód.", p -> String.valueOf(p.getCodigo())));
        tabela.getColumns().add(Util.<Produto>coluna("Nome", Produto::getNome));
        tabela.getColumns().add(Util.<Produto>coluna("Tipo", p -> p.getClass().getSimpleName()));
        tabela.getColumns().add(Util.<Produto>coluna("Preço", p -> Util.moeda(p.getPreco())));
        tabela.getColumns().add(Util.<Produto>coluna("Qtd.", p -> String.valueOf(p.getQuantidade())));
        tabela.getColumns().add(Util.<Produto>coluna("Mín.", p -> String.valueOf(p.getEstoqueMinimo())));
        tabela.getColumns().add(Util.<Produto>coluna("Situação", this::situacao));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // RN04: alertas em destaque (vermelho = vencido, laranja = estoque baixo)
        tabela.setRowFactory(tv -> new TableRow<Produto>() {

            @Override
            protected void updateItem(Produto produto, boolean vazio) {
                super.updateItem(produto, vazio);
                if (vazio || produto == null) {
                    setStyle("");
                } else if (produto.estaVencido()) {
                    setStyle("-fx-background-color: #ffcdd2;");
                } else if (produto.estoqueBaixo()) {
                    setStyle("-fx-background-color: #ffe0b2;");
                } else {
                    setStyle("");
                }
            }

        });

        // Ao selecionar um produto, mostra os detalhes e preenche o formulário para edição
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, produto) -> {
            if (produto != null) {
                lbDetalhes.setText(Util.detalhes(produto));
                preencherFormulario(produto);
            }
        });
    }

    /** Texto da coluna Situação de cada produto. */
    private String situacao(Produto produto) {
        if (produto.estaVencido()) {
            return "VENCIDO";
        }
        if (produto.estoqueBaixo()) {
            return "ESTOQUE BAIXO";
        }
        return "OK";
    }

    /** Mostra somente os campos do tipo de produto escolhido. */
    private void atualizarCampos() {
        String tipo = cbTipo.getValue();
        mostrar(boxPerecivel, "Alimento".equals(tipo) || "Bebida".equals(tipo));
        mostrar(boxAlimento, "Alimento".equals(tipo));
        mostrar(boxBebida, "Bebida".equals(tipo));
        mostrar(boxEletronico, "Eletrônico".equals(tipo));
    }

    /** Mostra ou esconde um bloco, sem deixar espaço vazio quando escondido. */
    private void mostrar(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel);
    }

    // ---------- Armazém ----------

    /** Preenche a aba Armazém com os dados do armazém do gerente, se já existir. */
    private void carregarArmazem() {
        Armazem armazem = gerente.getArmazem();
        if (armazem == null) {
            lbOcupacao.setText("Nenhum armazém cadastrado ainda.");
            return;
        }
        tfArmNome.setText(armazem.getNome());
        tfArmRua.setText(armazem.getEndereco().getRua());
        tfArmNumero.setText(String.valueOf(armazem.getEndereco().getNumero()));
        tfArmCidade.setText(armazem.getEndereco().getCidade());
        tfArmCap.setText(String.valueOf(armazem.getCapacidadeMaxima()));
        lbOcupacao.setText(String.format("Ocupação: %.2f / %.2f kg",
                armazem.capacidadeOcupada(), armazem.getCapacidadeMaxima()));
    }

    /** Cria o armazém (primeira vez) ou atualiza os dados do armazém existente. */
    private void salvarArmazem() {
        try {
            String nome = tfArmNome.getText();
            String rua = tfArmRua.getText();
            String cidade = tfArmCidade.getText();
            int numero = inteiro(tfArmNumero, "Número");
            double capacidade = decimal(tfArmCap, "Capacidade");

            Armazem armazem = gerente.getArmazem();
            if (armazem == null) {
                armazem = new Armazem(nome, rua, numero, cidade, capacidade);
                sistema.cadastrarArmazem(armazem);
                gerente.setArmazem(armazem);
            } else {
                // O modelo valida tudo antes de alterar qualquer dado
                armazem.atualizarDados(nome, rua, numero, cidade, capacidade);
            }
            Main.salvar();
            carregarArmazem();
            Util.info("Armazém salvo com sucesso.");
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

    /** Devolve o armazém do gerente ou avisa que ele precisa cadastrá-lo antes. */
    private Armazem exigirArmazem() {
        if (gerente.getArmazem() == null) {
            Util.aviso("Cadastre o armazém na aba \"Armazém\" primeiro.");
        }
        return gerente.getArmazem();
    }

    // ---------- Produtos ----------

    /** Cadastra um novo produto com os dados do formulário. */
    private void adicionar() {
        Armazem armazem = exigirArmazem();
        if (armazem == null) {
            return;
        }
        try {
            armazem.adicionarProduto(lerFormulario());
            Main.salvar();
            limparFormulario();
            atualizarTabela();
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

    /** Substitui o produto selecionado pelos dados do formulário. */
    private void atualizar() {
        Armazem armazem = exigirArmazem();
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (armazem == null) {
            return;
        }
        if (selecionado == null) {
            Util.aviso("Selecione um produto na tabela.");
            return;
        }
        try {
            armazem.atualizarProduto(selecionado.getCodigo(), lerFormulario());
            Main.salvar();
            atualizarTabela();
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

    /** Remove o produto selecionado, depois de pedir confirmação. */
    private void remover() {
        Armazem armazem = exigirArmazem();
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (armazem == null) {
            return;
        }
        if (selecionado == null) {
            Util.aviso("Selecione um produto na tabela.");
            return;
        }
        if (Util.confirmar("Remover o produto \"" + selecionado.getNome() + "\"?")) {
            armazem.removerProduto(selecionado.getCodigo());
            Main.salvar();
            atualizarTabela();
        }
    }

    /** Registra a entrada de novas unidades; perecíveis também pedem a validade do novo lote. */
    private void reabastecer() {
        Armazem armazem = exigirArmazem();
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (armazem == null) {
            return;
        }
        if (selecionado == null) {
            Util.aviso("Selecione um produto na tabela.");
            return;
        }

        TextInputDialog dialogoQtd = new TextInputDialog("1");
        dialogoQtd.setHeaderText("Reabastecer " + selecionado.getNome());
        dialogoQtd.setContentText("Quantidade a adicionar:");
        Optional<String> quantidade = dialogoQtd.showAndWait();
        if (quantidade.isEmpty()) {
            return;
        }

        try {
            LocalDate novaValidade = null;

            // instanceof apenas para o recurso exclusivo dos perecíveis (validade do lote)
            if (selecionado instanceof ProdutoPerecivel) {
                TextInputDialog dialogoData = new TextInputDialog(LocalDate.now().plusDays(30).toString());
                dialogoData.setHeaderText("Validade do novo lote");
                dialogoData.setContentText("Data (AAAA-MM-DD):");
                Optional<String> data = dialogoData.showAndWait();
                if (data.isEmpty()) {
                    return;
                }
                novaValidade = LocalDate.parse(data.get().trim());
            }

            armazem.reabastecerProduto(selecionado.getCodigo(), Integer.parseInt(quantidade.get().trim()), novaValidade);
            Main.salvar();
            atualizarTabela();
        } catch (NumberFormatException | DateTimeParseException ex) {
            Util.erro("Valor inválido. Use um número inteiro e a data no formato AAAA-MM-DD.");
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

    /** Cria o produto do tipo escolhido. As validações acontecem nos construtores do modelo (RN01). */
    private Produto lerFormulario() {
        String nome = tfNome.getText();
        String descricao = tfDesc.getText();
        double preco = decimal(tfPreco, "Preço");
        double peso = decimal(tfPeso, "Peso");
        int quantidade = inteiro(tfQtd, "Quantidade");
        int minimo = inteiro(tfMin, "Estoque mínimo");
        int tempo = inteiro(tfTempo, "Tempo de separação");

        return switch (cbTipo.getValue()) {
            case "Alimento" -> new Alimento(nome, descricao, preco, peso, quantidade, minimo, tempo,
                    dpValidade.getValue(), decimal(tfTemp, "Temperatura"), tfCategoria.getText(),
                    ckOrganico.isSelected());
            case "Bebida" -> new Bebida(nome, descricao, preco, peso, quantidade, minimo, tempo,
                    dpValidade.getValue(), decimal(tfTemp, "Temperatura"), inteiro(tfVolume, "Volume"),
                    ckAlcoolica.isSelected());
            default -> new Eletronico(nome, descricao, preco, peso, quantidade, minimo, tempo,
                    cbVoltagem.getValue(), inteiro(tfGarantia, "Garantia"));
        };
    }

    /** Copia os dados do produto selecionado para o formulário, para permitir a edição. */
    private void preencherFormulario(Produto produto) {
        tfNome.setText(produto.getNome());
        tfDesc.setText(produto.getDescricao());
        tfPreco.setText(String.valueOf(produto.getPreco()));
        tfPeso.setText(String.valueOf(produto.getPeso()));
        tfQtd.setText(String.valueOf(produto.getQuantidade()));
        tfMin.setText(String.valueOf(produto.getEstoqueMinimo()));
        tfTempo.setText(String.valueOf(produto.getTempoSeparacao()));

        // downcast (instanceof) apenas para acessar os campos exclusivos de cada tipo
        if (produto instanceof ProdutoPerecivel perecivel) {
            dpValidade.setValue(perecivel.getValidade());
            tfTemp.setText(String.valueOf(perecivel.getTemperaturaConservacao()));
        }
        if (produto instanceof Alimento alimento) {
            cbTipo.setValue("Alimento");
            tfCategoria.setText(alimento.getCategoria());
            ckOrganico.setSelected(alimento.isOrganico());
        } else if (produto instanceof Bebida bebida) {
            cbTipo.setValue("Bebida");
            tfVolume.setText(String.valueOf(bebida.getVolumeMl()));
            ckAlcoolica.setSelected(bebida.isAlcoolica());
        } else if (produto instanceof Eletronico eletronico) {
            cbTipo.setValue("Eletrônico");
            cbVoltagem.setValue(eletronico.getVoltagem());
            tfGarantia.setText(String.valueOf(eletronico.getGarantiaMeses()));
        }
    }

    /** Esvazia todos os campos do formulário de produto. */
    private void limparFormulario() {
        TextField[] campos = {tfNome, tfDesc, tfPreco, tfPeso, tfQtd, tfMin, tfTempo,
                tfTemp, tfCategoria, tfVolume, tfGarantia};
        for (TextField campo : campos) {
            campo.clear();
        }
        ckOrganico.setSelected(false);
        ckAlcoolica.setSelected(false);
        dpValidade.setValue(LocalDate.now().plusDays(30));
        tabela.getSelectionModel().clearSelection();
    }

    /** Recarrega a tabela e atualiza o aviso de produtos vencidos e com estoque baixo. */
    private void atualizarTabela() {
        Armazem armazem = gerente.getArmazem();
        List<Produto> produtos = (armazem == null) ? List.<Produto>of() : armazem.listarProdutos();
        tabela.setItems(FXCollections.observableArrayList(produtos));
        tabela.refresh();

        int vencidos = 0;
        int estoqueBaixo = 0;
        for (Produto produto : produtos) {
            if (produto.estaVencido()) {
                vencidos++;
            } else if (produto.estoqueBaixo()) {
                estoqueBaixo++;
            }
        }
        if (vencidos + estoqueBaixo == 0) {
            lbAlertas.setText("");
        } else {
            lbAlertas.setText("⚠ " + vencidos + " produto(s) vencido(s) | "
                    + estoqueBaixo + " produto(s) com estoque baixo");
        }
        carregarArmazem();
    }

    // ---------- Conversão dos campos de texto ----------

    /** Converte o texto do campo em inteiro, ou lança um erro com mensagem amigável. */
    private static int inteiro(TextField campo, String nome) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + " deve ser um número inteiro.");
        }
    }

    /** Converte o texto do campo em decimal (aceita vírgula), ou lança um erro com mensagem amigável. */
    private static double decimal(TextField campo, String nome) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + " deve ser um número válido.");
        }
    }

}
