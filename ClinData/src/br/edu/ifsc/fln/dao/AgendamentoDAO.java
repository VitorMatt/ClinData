package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.AgendamentoPagamento;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.Status;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class AgendamentoDAO extends AbstractDAO<AgendamentoPagamento> {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ProfissionalDAO profissionalDAO = new ProfissionalDAO();
    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    @Override
    protected String getTabela() {
        return "AGENDAMENTO_PAGAMENTO";
    }

    @Override
    protected String getColunaId() {
        return "id_agendamento";
    }

    @Override
    protected AgendamentoPagamento mapear(ResultSet rs) throws SQLException {

        AgendamentoPagamento agendamento = new AgendamentoPagamento();

        agendamento.setIdAgendamento(rs.getInt("id_agendamento"));
        agendamento.setData(rs.getObject("data", LocalDate.class));
        agendamento.setHorario(textoParaHora(rs.getString("horario")));
        agendamento.setStatus(Status.deDescricao(rs.getString("status")));
        agendamento.setValor(rs.getDouble("valor"));
        agendamento.setFormaPagamento(rs.getString("forma_pagamento"));
        agendamento.setDataHoraPagamento(rs.getObject("data_hora_pagamento", LocalDateTime.class));
        agendamento.setUnidadeClinica(unidadeClinicaDAO.buscar(rs.getInt("id_unidade_clinica")));
        agendamento.setPaciente(pacienteDAO.buscar(rs.getInt("id_paciente")));
        agendamento.setProfissional(profissionalDAO.buscar(rs.getInt("id_profissional")));

        return agendamento;
    }

    @Override
    public boolean inserir(AgendamentoPagamento agendamento) {

        String sql = "INSERT INTO AGENDAMENTO_PAGAMENTO (data, horario, status, valor, forma_pagamento, "
                + "data_hora_pagamento, id_unidade_clinica, id_paciente, id_profissional) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        int id = inserirRetornandoId(sql,
                agendamento.getData(),
                horaParaTexto(agendamento.getHorario()),
                agendamento.getStatus().getDescricao(),
                agendamento.getValor(),
                agendamento.getFormaPagamento(),
                agendamento.getDataHoraPagamento(),
                agendamento.getUnidadeClinica().getIdUnidade(),
                agendamento.getPaciente().getIdPaciente(),
                agendamento.getProfissional().getIdProfissional());

        if (id > 0) {
            agendamento.setIdAgendamento(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean atualizar(AgendamentoPagamento agendamento) {

        String sql = "UPDATE AGENDAMENTO_PAGAMENTO SET data = ?, horario = ?, status = ?, valor = ?, "
                + "forma_pagamento = ?, data_hora_pagamento = ?, id_unidade_clinica = ?, id_paciente = ?, "
                + "id_profissional = ? WHERE id_agendamento = ?";

        return executar(sql,
                agendamento.getData(),
                horaParaTexto(agendamento.getHorario()),
                agendamento.getStatus().getDescricao(),
                agendamento.getValor(),
                agendamento.getFormaPagamento(),
                agendamento.getDataHoraPagamento(),
                agendamento.getUnidadeClinica().getIdUnidade(),
                agendamento.getPaciente().getIdPaciente(),
                agendamento.getProfissional().getIdProfissional(),
                agendamento.getIdAgendamento()) > 0;
    }

    public List<AgendamentoPagamento> listarPor(Paciente paciente) {
        return buscarVarios("SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_paciente = ? ORDER BY data, horario",
                paciente.getIdPaciente());
    }

    public List<AgendamentoPagamento> listarPor(Profissional profissional) {
        return buscarVarios("SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_profissional = ? ORDER BY data, horario",
                profissional.getIdProfissional());
    }

    public AgendamentoPagamento buscar(Paciente paciente, Profissional profissional, LocalDate data, LocalTime horario) {
        return buscarUm("SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_paciente = ? AND id_profissional = ? "
                        + "AND data = ? AND horario = ? AND status <> ?",
                paciente.getIdPaciente(), profissional.getIdProfissional(), data,
                horaParaTexto(horario), Status.CANCELADO.getDescricao());
    }

    public boolean horarioOcupado(Profissional profissional, LocalDate data, LocalTime horario, int idIgnorado) {
        return buscarUm("SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_profissional = ? AND data = ? "
                        + "AND horario = ? AND status <> ? AND id_agendamento <> ?",
                profissional.getIdProfissional(), data, horaParaTexto(horario),
                Status.CANCELADO.getDescricao(), idIgnorado) != null;
    }
}
