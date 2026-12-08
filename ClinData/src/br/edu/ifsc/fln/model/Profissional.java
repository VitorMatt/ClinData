package br.edu.ifsc.fln.model;

import java.util.Objects;

public class Profissional extends Usuario {

    private Integer idProfissional;
    private String especialidade;
    private UnidadeClinica unidadeClinica;

    public Profissional() {
    }

    @Override
    public Integer getId() {
        return idProfissional;
    }

    @Override
    public String getTipo() {
        return "Profissional";
    }

    public Integer getIdProfissional() {
        return idProfissional;
    }

    public void setIdProfissional(Integer idProfissional) {
        this.idProfissional = idProfissional;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public UnidadeClinica getUnidadeClinica() {
        return unidadeClinica;
    }

    public void setUnidadeClinica(UnidadeClinica unidadeClinica) {
        this.unidadeClinica = unidadeClinica;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Profissional)) return false;
        Profissional outro = (Profissional) o;
        return idProfissional != null && idProfissional.equals(outro.idProfissional);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idProfissional);
    }

    @Override
    public String toString() {
        return super.toString() +
                "\nEspecialidade: " + especialidade +
                "\nUnidade Clínica: " + (unidadeClinica != null ? unidadeClinica.resumo() : "Não informada");
    }
}
