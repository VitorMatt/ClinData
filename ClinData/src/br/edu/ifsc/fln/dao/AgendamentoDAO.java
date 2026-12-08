package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.AgendamentoPagamento;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.Status;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDAO extends AbstractDAO<AgendamentoPagamento> {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ProfissionalDAO profissionalDAO = new ProfissionalDAO();
    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    private AgendamentoPagamento criarAgendamento(ResultSet rs) throws SQLException {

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

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setObject(1, agendamento.getData());
            stmt.setString(2, horaParaTexto(agendamento.getHorario()));
            stmt.setString(3, agendamento.getStatus().getDescricao());
            stmt.setObject(4, agendamento.getValor());
            stmt.setString(5, agendamento.getFormaPagamento());
            stmt.setObject(6, agendamento.getDataHoraPagamento());
            stmt.setInt(7, agendamento.getUnidadeClinica().getIdUnidade());
            stmt.setInt(8, agendamento.getPaciente().getIdPaciente());
            stmt.setInt(9, agendamento.getProfissional().getIdProfissional());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next() && chaves.getInt(1) > 0) {
                    agendamento.setIdAgendamento(chaves.getInt(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }
        return false;
    }

    @Override
    public AgendamentoPagamento buscar(int id) {

        String sql = "SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_agendamento = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarAgendamento(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public List<AgendamentoPagamento> listar() {

        List<AgendamentoPagamento> lista = new ArrayList<>();
        String sql = "SELECT * FROM AGENDAMENTO_PAGAMENTO ORDER BY id_agendamento";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(criarAgendamento(rs));
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public boolean atualizar(AgendamentoPagamento agendamento) {

        String sql = "UPDATE AGENDAMENTO_PAGAMENTO SET data = ?, horario = ?, status = ?, valor = ?, "
                + "forma_pagamento = ?, data_hora_pagamento = ?, id_unidade_clinica = ?, id_paciente = ?, "
                + "id_profissional = ? WHERE id_agendamento = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setObject(1, agendamento.getData());
            stmt.setString(2, horaParaTexto(agendamento.getHorario()));
            stmt.setString(3, agendamento.getStatus().getDescricao());
            stmt.setObject(4, agendamento.getValor());
            stmt.setString(5, agendamento.getFormaPagamento());
            stmt.setObject(6, agendamento.getDataHoraPagamento());
            stmt.setInt(7, agendamento.getUnidadeClinica().getIdUnidade());
            stmt.setInt(8, agendamento.getPaciente().getIdPaciente());
            stmt.setInt(9, agendamento.getProfissional().getIdProfissional());
            stmt.setInt(10, agendamento.getIdAgendamento());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return false;
        }
    }

    @Override
    public boolean excluir(int id) {

        String sql = "DELETE FROM AGENDAMENTO_PAGAMENTO WHERE id_agendamento = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return false;
        }
    }

    public List<AgendamentoPagamento> listarPor(Paciente paciente) {
        return listarPorId("SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_paciente = ? ORDER BY data, horario",
                paciente.getIdPaciente());
    }

    public List<AgendamentoPagamento> listarPor(Profissional profissional) {
        return listarPorId("SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_profissional = ? ORDER BY data, horario",
                profissional.getIdProfissional());
    }

    public AgendamentoPagamento buscar(Paciente paciente, Profissional profissional, LocalDate data, LocalTime horario) {

        String sql = "SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_paciente = ? AND id_profissional = ? "
                + "AND data = ? AND horario = ? AND status <> ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, paciente.getIdPaciente());
            stmt.setInt(2, profissional.getIdProfissional());
            stmt.setObject(3, data);
            stmt.setString(4, horaParaTexto(horario));
            stmt.setString(5, Status.CANCELADO.getDescricao());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarAgendamento(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    public boolean horarioOcupado(Profissional profissional, LocalDate data, LocalTime horario, int idIgnorado) {

        String sql = "SELECT * FROM AGENDAMENTO_PAGAMENTO WHERE id_profissional = ? AND data = ? "
                + "AND horario = ? AND status <> ? AND id_agendamento <> ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, profissional.getIdProfissional());
            stmt.setObject(2, data);
            stmt.setString(3, horaParaTexto(horario));
            stmt.setString(4, Status.CANCELADO.getDescricao());
            stmt.setInt(5, idIgnorado);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
            return false;
        }
    }

    private List<AgendamentoPagamento> listarPorId(String sql, int id) {

        List<AgendamentoPagamento> lista = new ArrayList<>();

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(criarAgendamento(rs));
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }
}