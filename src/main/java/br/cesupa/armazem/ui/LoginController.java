package br.cesupa.armazem.ui;

import br.cesupa.armazem.model.Cliente;
import br.cesupa.armazem.model.GerenteArmazem;
import br.cesupa.armazem.model.Sistema;
import br.cesupa.armazem.model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controlador da tela de login e cadastro de usuário.
 */
public class LoginController {

    private static final String CLIENTE = "Cliente";
    private static final String GERENTE = "Gerente do Armazém";

    private final Sistema sistema;
    private final VBox raiz = new VBox(10);
    private final ComboBox<String> cbPerfil = new ComboBox<>();
    private final TextField tfNome = new TextField();
    private final TextField tfEmail = new TextField();
    private final PasswordField pfSenha = new PasswordField();

    /** Monta a tela com os campos e os botões Entrar e Cadastrar. */
    public LoginController(Sistema sistema) {
        this.sistema = sistema;

        Label titulo = new Label("Gestão de Armazém");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        cbPerfil.getItems().addAll(CLIENTE, GERENTE);
        cbPerfil.setValue(CLIENTE);
        tfNome.setPromptText("Nome (apenas para cadastro)");
        tfEmail.setPromptText("E-mail");
        pfSenha.setPromptText("Senha (mínimo 6 caracteres)");

        Button btEntrar = new Button("Entrar");
        Button btCadastrar = new Button("Cadastrar");
        btEntrar.setOnAction(e -> entrar());
        btCadastrar.setOnAction(e -> cadastrar());

        raiz.getChildren().addAll(titulo, new Label("Perfil"), cbPerfil, tfNome, tfEmail, pfSenha,
                new HBox(10, btEntrar, btCadastrar));
        raiz.setAlignment(Pos.CENTER_LEFT);
        raiz.setPadding(new Insets(30));
    }

    /** Devolve o layout da tela para ser colocado na janela. */
    public Parent getRaiz() {
        return raiz;
    }

    /** Valida e-mail, senha e perfil; se estiver tudo certo, abre a tela do usuário. */
    private void entrar() {
        Usuario usuario = sistema.autenticar(tfEmail.getText(), pfSenha.getText());
        if (usuario == null) {
            Util.erro("E-mail ou senha incorretos.");
        } else if (!usuario.getPerfil().equals(cbPerfil.getValue())) {
            Util.erro("Este usuário não possui o perfil \"" + cbPerfil.getValue() + "\".");
        } else {
            Main.entrar(usuario);
        }
    }

    /** Cria um usuário do perfil escolhido. As validações acontecem nos construtores do modelo (RN01). */
    private void cadastrar() {
        try {
            Usuario usuario;
            if (CLIENTE.equals(cbPerfil.getValue())) {
                usuario = new Cliente(tfNome.getText(), tfEmail.getText(), pfSenha.getText());
            } else {
                usuario = new GerenteArmazem(tfNome.getText(), tfEmail.getText(), pfSenha.getText());
            }
            sistema.cadastrarUsuario(usuario);
            Main.salvar();
            Util.info("Usuário cadastrado! Agora é só entrar.");
        } catch (IllegalArgumentException ex) {
            Util.erro(ex.getMessage());
        }
    }

}
