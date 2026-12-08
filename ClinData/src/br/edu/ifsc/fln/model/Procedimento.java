package br.edu.ifsc.fln.model;

import br.edu.ifsc.fln.util.DateFormatter;
import br.edu.ifsc.fln.util.HorarioFormatter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Procedimento {

    private Integer idProcedimento;
    private String resumo;
    private LocalDate data;
    private LocalTime horario;
    private String descricao;
    private String recomendacoes;
    private String medicamentos;
    private StatusProcedimento status = StatusProcedimento.PENDENTE;

    private Consulta consulta;

    public Procedimento() {
    }

    public Integer getIdProcedimento() {
        return idProcedimento;
    }

    public void setIdProcedimento(Integer idProcedimento) {
        this.idProcedimento = idProcedimento;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getRecomendacoes() {
        return recomendacoes;
    }

    public void setRecomendacoes(String recomendacoes) {
        this.recomendacoes = recomendacoes;
    }

    public String getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(String medicamentos) {
        this.medicamentos = medicamentos;
    }

    public StatusProcedimento getStatus() {
        return status;
    }

    public void setStatus(StatusProcedimento status) {
        this.status = status;
    }

    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Procedimento)) return false;
        Procedimento outro = (Procedimento) o;
        return idProcedimento != null && idProcedimento.equals(outro.idProcedimento);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idProcedimento);
    }

    @Override
    public String toString() {
        return "\nId: " + idProcedimento +
                "\nResumo: " + resumo +
                "\nData: " + (data != null ? new DateFormatter().exibirData(data) : "-") +
                "\nHorário: " + (horario != null ? new HorarioFormatter().exibirHorario(horario) : "-") +
                "\nDescrição: " + descricao +
                "\nRecomendações: " + (recomendacoes != null ? recomendacoes : "-") +
                "\nMedicamentos: " + (medicamentos != null ? medicamentos : "-") +
                "\nStatus: " + status +
                "\nConsulta: " + (consulta != null
                ? consulta.getIdConsulta() + " - " + consulta.getTipo() + " em " + consulta.getData()
                + " (paciente: " + (consulta.getPaciente() != null ? consulta.getPaciente().getNome() : "-") + ")"
                : "Não vinculada");
    }
}
