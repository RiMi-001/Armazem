package br.cesupa.armazem.model;

import java.io.Serializable;

/**
 * Superclasse abstrata dos usuários do sistema (Cliente e GerenteArmazem).
 */
public abstract class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private String email;
    private String senha;

    /** Construtor padrão com valores iniciais válidos. */
    protected Usuario() {
        this("Usuário", "usuario@exemplo.com", "123456");
    }

    /** Construtor parametrizado: aplica as mesmas validações dos métodos set. */
    protected Usuario(String nome, String email, String senha) {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public final void setNome(String nome) {
        this.nome = Validador.nome(nome, "Nome");
    }

    /** RN01: o e-mail precisa conter "@". */
    public final void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido: deve conter \"@\".");
        }
        this.email = email.trim();
    }

    /** RN01: a senha precisa ter no mínimo 6 caracteres. */
    public final void setSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        }
        this.senha = senha;
    }

    /** Confere e-mail e senha informados no login. */
    public boolean autenticar(String email, String senha) {
        String emailInformado = (email == null) ? "" : email.trim();
        return this.email.equalsIgnoreCase(emailInformado) && this.senha.equals(senha);
    }

    /** Nome do perfil, definido por cada subclasse. */
    public abstract String getPerfil();

}
