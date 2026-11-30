package br.cesupa.armazem.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Raiz dos dados do sistema: usuários, armazéns e pedidos.
 * Tudo é gravado em arquivo e recarregado ao iniciar (RN10).
 */
public class Sistema implements Persistivel, Serializable {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Usuario> usuarios = new ArrayList<>();
    private final ArrayList<Armazem> armazens = new ArrayList<>();
    private final ArrayList<Pedido> pedidos = new ArrayList<>();

    /** Cria um sistema vazio. */
    public Sistema() {
    }

    /** Cria um sistema já com alguns armazéns cadastrados. */
    public Sistema(List<Armazem> armazensIniciais) {
        armazens.addAll(armazensIniciais);
    }

    public List<Armazem> getArmazens() {
        return new ArrayList<>(armazens);
    }

    public List<Pedido> getPedidos() {
        return new ArrayList<>(pedidos);
    }

    /** Cadastra um usuário; não permite dois usuários com o mesmo e-mail. */
    public void cadastrarUsuario(Usuario usuario) {
        for (Usuario existente : usuarios) {
            if (existente.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
            }
        }
        usuarios.add(usuario);
    }

    /** Devolve o usuário com e-mail e senha corretos, ou null se não existir. */
    public Usuario autenticar(String email, String senha) {
        for (Usuario usuario : usuarios) {
            if (usuario.autenticar(email, senha)) {
                return usuario;
            }
        }
        return null;
    }

    public void cadastrarArmazem(Armazem armazem) {
        armazens.add(armazem);
    }

    public void registrarPedido(Pedido pedido) {
        pedidos.add(pedido);
    }

    /** Grava todo o sistema no arquivo, por serialização de objetos. */
    @Override
    public void salvar(String caminho) throws IOException {
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(caminho))) {
            saida.writeObject(this);
        }
    }

    /** Carrega o sistema do arquivo; se ele ainda não existir, devolve um sistema vazio. */
    public static Sistema carregar(String caminho) throws IOException, ClassNotFoundException {
        File arquivo = new File(caminho);
        if (!arquivo.exists()) {
            return new Sistema();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (Sistema) entrada.readObject();
        }
    }

}
