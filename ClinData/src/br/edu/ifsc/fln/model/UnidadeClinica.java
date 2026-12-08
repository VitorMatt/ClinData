package br.edu.ifsc.fln.model;

import java.util.Objects;

public class UnidadeClinica {

    private Integer idUnidadeClinica;
    private String nome;
    private String estado;
    private String cidade;
    private String bairro;
    private String rua;
    private Integer numeroEndereco;
    private String complemento;

    public UnidadeClinica() {
    }

    public UnidadeClinica(Integer idUnidadeClinica, String nome, String estado, String cidade,
                          String bairro, String rua, Integer numeroEndereco, String complemento) {
        this.idUnidadeClinica = idUnidadeClinica;
        this.nome = nome;
        this.estado = estado;
        this.cidade = cidade;
        this.bairro = bairro;
        this.rua = rua;
        this.numeroEndereco = numeroEndereco;
        this.complemento = complemento;
    }

    public Integer getIdUnidade() {
        return idUnidadeClinica;
    }

    public void setIdUnidade(Integer idUnidadeClinica) {
        this.idUnidadeClinica = idUnidadeClinica;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public Integer getNumeroEndereco() {
        return numeroEndereco;
    }

    public void setNumeroEndereco(Integer numeroEndereco) {
        this.numeroEndereco = numeroEndereco;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String resumo() {
        return idUnidadeClinica + " - " + nome + " (" + cidade + "/" + estado + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UnidadeClinica)) return false;
        UnidadeClinica outra = (UnidadeClinica) o;
        return idUnidadeClinica != null && idUnidadeClinica.equals(outra.idUnidadeClinica);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idUnidadeClinica);
    }

    @Override
    public String toString() {
        return  "\nUnidade: " + idUnidadeClinica +
                "\nNome: " + nome +
                "\nEstado: " + estado +
                "\nCidade: " + cidade +
                "\nBairro: " + bairro +
                "\nRua: " + rua + ", " + numeroEndereco +
                "\nComplemento: " + (complemento != null ? complemento : "-") + "\n";
    }
}
