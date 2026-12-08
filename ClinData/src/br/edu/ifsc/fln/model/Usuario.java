package br.edu.ifsc.fln.model;

import br.edu.ifsc.fln.util.DateFormatter;
import br.edu.ifsc.fln.util.TelefoneFormatter;

import java.time.LocalDate;

public abstract class Usuario implements Autenticavel {

    private String nome;
    private String email;
    private String senha;
    private LocalDate dataNascimento;
    private String telefone;
    private String cpf;
    private String endereco;

    public Usuario() {
    }

    public abstract Integer getId();

    public abstract String getTipo();

    @Override
    public boolean autenticar(String email, String senha) {
        return this.email != null
                && this.email.equalsIgnoreCase(email)
                && autenticar(senha);
    }

    public boolean autenticar(String senha) {
        return this.senha != null && this.senha.equals(senha);
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public String getDataNascimento() {
        if (dataNascimento == null) {
            return "Não informada";
        }
        return new DateFormatter().exibirData(this.dataNascimento);
    }

    public LocalDate getDataNascimentoLocalDate() {
        return dataNascimento;
    }

    public String getTelefone() {
        if (telefone == null) {
            return "Não informado";
        }
        return new TelefoneFormatter().formatarTelefone(this.telefone);
    }

    public String getTelefoneNumeros() {
        return telefone;
    }

    public String getCpf() {
        return this.cpf;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setDataNascimento(String dataNascimento) {
        this.dataNascimento = DateFormatter.formatarData(dataNascimento);
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? null : telefone.replaceAll("\\D", "");
    }

    public void setCpf(String cpf) {
        this.cpf = cpf == null ? null : cpf.replaceAll("\\D", "");
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    @Override
    public String toString() {
        return  "\nTipo: " + getTipo() +
                "\nId: " + getId() +
                "\nNome: " + nome +
                "\nEmail: " + email +
                "\nData de nascimento: " + getDataNascimento() +
                "\nTelefone: " + getTelefone() +
                "\nCPF: " + getCpf() +
                "\nEndereço: " + (endereco != null ? endereco : "Não informado");
    }
}
