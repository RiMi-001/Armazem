package br.cesupa.armazem.ui;

import br.cesupa.armazem.model.Cliente;
import br.cesupa.armazem.model.GerenteArmazem;
import br.cesupa.armazem.model.Sistema;
import br.cesupa.armazem.model.Usuario;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Ponto de entrada do sistema. Carrega os dados, guarda a janela principal
 * e controla a navegação entre as telas.
 */
public class Main extends Application {

    // Arquivo onde os dados são gravados (RN10)
    static final String ARQUIVO = "dados_armazem.bin";

    private static Stage palco;
    private static Sistema sistema;

    /** Chamado pelo JavaFX ao iniciar: carrega os dados e mostra a tela de login. */
    @Override
    public void start(Stage stage) {
        palco = stage;
        try {
            sistema = Sistema.carregar(ARQUIVO);
        } catch (IOException | ClassNotFoundException e) {
            Util.erro("Não foi possível carregar os dados salvos. Iniciando com dados vazios.\n" + e.getMessage());
            sistema = new Sistema();
        }
        stage.setTitle("Sistema de Gestão de Armazém");
        mostrarLogin();
        stage.show();
    }

    /** Chamado pelo JavaFX ao fechar a janela: grava os dados. */
    @Override
    public void stop() {
        salvar();
    }

    /** Grava todos os dados em arquivo; devolve true se deu certo. */
    static boolean salvar() {
        try {
            sistema.salvar(ARQUIVO);
            return true;
        } catch (IOException e) {
            Util.erro("Erro ao salvar os dados: " + e.getMessage());
            return false;
        }
    }

    /** Mostra a tela de login e cadastro. */
    static void mostrarLogin() {
        trocar(new LoginController(sistema).getRaiz(), 440, 420);
    }

    /** Abre a tela correspondente ao perfil do usuário que entrou. */
    static void entrar(Usuario usuario) {
        // downcast apenas para escolher a tela de cada perfil
        if (usuario instanceof GerenteArmazem gerente) {
            trocar(new GerenteController(sistema, gerente).getRaiz(), 1250, 760);
        } else if (usuario instanceof Cliente cliente) {
            trocar(new ClienteController(sistema, cliente).getRaiz(), 1200, 700);
        }
    }

    /** Troca o conteúdo da janela por uma nova tela. */
    private static void trocar(Parent raiz, double largura, double altura) {
        palco.setScene(new Scene(raiz, largura, altura));
        palco.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
