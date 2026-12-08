package br.edu.ifsc.fln.model;

import java.util.Objects;

public class Paciente extends Usuario {

    private Integer idPaciente;
    private String relatorioMedico;
    private String alergias;
    private String medicamentosEmUso;
    private String observacoes;
    private Boolean preferencial = false;

    public Paciente() {
    }

    public Paciente(Integer idPaciente, String nome, String cpf,
                    String dataNascimento, String telefone,
                    String email, String endereco, Boolean preferencial) {

        this.idPaciente = idPaciente;
        this.preferencial = preferencial;

        setNome(nome);
        setCpf(cpf);
        setDataNascimento(dataNascimento);
        setTelefone(telefone);
        setEmail(email);
        setEndereco(endereco);
    }

    @Override
    public Integer getId() {
        return idPaciente;
    }

    @Override
    public String getTipo() {
        return "Paciente";
    }

    public Integer getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(Integer idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getRelatorioMedico() {
        return relatorioMedico;
    }

    public void setRelatorioMedico(String relatorioMedico) {
        this.relatorioMedico = relatorioMedico;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public String getMedicamentosEmUso() {
        return medicamentosEmUso;
    }

    public void setMedicamentosEmUso(String medicamentosEmUso) {
        this.medicamentosEmUso = medicamentosEmUso;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Boolean getPreferencial() {
        return preferencial;
    }

    public void setPreferencial(Boolean preferencial) {
        this.preferencial = preferencial;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Paciente)) return false;
        Paciente outro = (Paciente) o;
        return idPaciente != null && idPaciente.equals(outro.idPaciente);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idPaciente);
    }

    @Override
    public String toString() {
        return super.toString() +
                "\nRelatório Médico: " + (relatorioMedico != null ? relatorioMedico : "-") +
                "\nAlergias: " + (alergias != null ? alergias : "-") +
                "\nMedicamentos em uso: " + (medicamentosEmUso != null ? medicamentosEmUso : "-") +
                "\nObservações: " + (observacoes != null ? observacoes : "-") +
                "\nPreferencial: " + (Boolean.TRUE.equals(preferencial) ? "Sim" : "Não");
    }
}
