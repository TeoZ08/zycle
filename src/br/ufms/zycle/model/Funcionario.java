package br.ufms.zycle.model;

public class Funcionario {
    private String matricula;
    private String cpf;
    private String nome;
    private String endereco;
    private String telefone;
    private String email;
    private String dataContratacao;
    private String tipoPermissao;
    private String login;
    private String senha;

    public Funcionario(String matricula, String cpf, String nome, String endereco, String telefone,
                       String email, String dataContratacao, String tipoPermissao, String login, String senha) {
        this.matricula = matricula;
        this.cpf = cpf;
        this.nome = nome;
        this.endereco = endereco;
        this.telefone = telefone;
        this.email = email;
        this.dataContratacao = dataContratacao;
        this.tipoPermissao = tipoPermissao;
        this.login = login;
        this.senha = senha;
    }

    public String getMatricula() { return matricula; }
    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public String getTelefone() { return telefone; }
    public String getEmail() { return email; }
    public String getDataContratacao() { return dataContratacao; }
    public String getTipoPermissao() { return tipoPermissao; }
    public String getLogin() { return login; }
    public String getSenha() { return senha; }

    public boolean isAdministrador() {
        return "administrador".equalsIgnoreCase(tipoPermissao);
    }

    @Override
    public String toString() {
        return nome + " (" + tipoPermissao + ")";
    }
}
