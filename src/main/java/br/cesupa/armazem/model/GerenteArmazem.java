package br.cesupa.armazem.model;

/**
 * Usuário que cadastra o armazém e gerencia os produtos do estoque.
 */
public class GerenteArmazem extends Usuario {

    private static final long serialVersionUID = 1L;

    // Agregação: o armazém existe independentemente do gerente
    private Armazem armazem;

    public GerenteArmazem() {
        super();
    }

    public GerenteArmazem(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public void setArmazem(Armazem armazem) {
        this.armazem = armazem;
    }

    @Override
    public String getPerfil() {
        return "Gerente do Armazém";
    }

}
