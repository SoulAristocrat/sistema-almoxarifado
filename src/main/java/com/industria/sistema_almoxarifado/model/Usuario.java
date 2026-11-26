package com.industria.sistema_almoxarifado.model;

// jakarta e pra traduzir o codigo java pro banco de dados
import jakarta.persistence.*;

// pra esconder a senha e evitar bug no put de usuario
import com.fasterxml.jackson.annotation.JsonProperty;

// pra definir que e uma tabela relacional e associar a tabela usuario no banco
@Entity
@Table(name = "usuario")
public class Usuario {

    // diz que ID e a chave primaria
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 50, unique = true)
    private String login;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    // esconde a senha xdxdxdxd ( LENDA  da cybersegurança (Eu) )
    private String senha;

    @Column(nullable = false)
    private Boolean ativo = true;

    public Usuario() {
    }

    // getters e setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}