package br.edu.ifsc.fln.model;

import br.edu.ifsc.fln.util.DateFormatter;
import br.edu.ifsc.fln.util.HorarioFormatter;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Consulta {

    private Integer idConsulta;
    private String tipo;
    private LocalDate data;
    private LocalTime horario;
    private Duration duracao;
    private boolean realizada;

    private Paciente paciente;
    private Profissional profissional;
    private UnidadeClinica unidadeClinica;

    public Consulta() {
    }

    public Consulta(Integer idConsulta, String tipo, LocalDate data, LocalTime horario,
                    Duration duracao, boolean realizada, Paciente paciente,
                    Profissional profissional, UnidadeClinica unidadeClinica) {

        this.idConsulta = idConsulta;
        this.tipo = tipo;
        this.data = data;
        this.horario = horario;
        this.duracao = duracao;
        this.realizada = realizada;
        this.paciente = paciente;
        this.profissional = profissional;
        this.unidadeClinica = unidadeClinica;
    }

    public Integer getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(Integer idConsulta) {
        this.idConsulta = idConsulta;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getData() {
        return data == null ? "-" : new DateFormatter().exibirData(this.data);
    }

    public LocalDate getDataLocalDate() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getHorario() {
        return horario == null ? "-" : new HorarioFormatter().exibirHorario(this.horario);
    }

    public LocalTime getHorarioLocalTime() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public Duration getDuracao() {
        return this.duracao;
    }

    public void setDuracao(Duration duracao) {
        this.duracao = duracao;
    }

    public boolean isRealizada() {
        return realizada;
    }

    public void setRealizada(boolean realizada) {
        this.realizada = realizada;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public void setProfissional(Profissional profissional) {
        this.profissional = profissional;
    }

    public UnidadeClinica getUnidadeClinica() {
        return this.unidadeClinica;
    }

    public void setUnidadeClinica(UnidadeClinica unidadeClinica) {
        this.unidadeClinica = unidadeClinica;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Consulta)) return false;
        Consulta outra = (Consulta) o;
        return idConsulta != null && idConsulta.equals(outra.idConsulta);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idConsulta);
    }

    @Override
    public String toString() {
        return  "\nId: " + idConsulta +
                "\nTipo: " + tipo +
                "\nData: " + getData() +
                "\nHorário: " + getHorario() +
                "\nDuração: " + (duracao != null ? duracao.toMinutes() + " min" : "-") +
                "\nRealizada? " + (realizada ? "Sim" : "Não") +
                "\nPaciente: " + (paciente != null ? paciente.getNome() : "-") +
                "\nProfissional: " + (profissional != null ? profissional.getNome() : "-") +
                "\nUnidade Clínica: " + (unidadeClinica != null ? unidadeClinica.resumo() : "-");
    }
}
