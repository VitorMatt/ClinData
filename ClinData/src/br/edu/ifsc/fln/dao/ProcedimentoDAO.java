package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Procedimento;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.StatusProcedimento;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ProcedimentoDAO extends AbstractDAO<Procedimento> {

    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    @Override
    protected String getTabela() {
        return "PROCEDIMENTO";
    }

    @Override
    protected String getColunaId() {
        return "id_procedimento";
    }

    @Override
    protected Procedimento mapear(ResultSet rs) throws SQLException {

        Procedimento procedimento = new Procedimento();

        procedimento.setIdProcedimento(rs.getInt("id_procedimento"));
        procedimento.setResumo(rs.getString("resumo"));
        procedimento.setData(rs.getObject("data", LocalDate.class));
        procedimento.setHorario(textoParaHora(rs.getString("horario")));
        procedimento.setDescricao(rs.getString("descricao"));
        procedimento.setRecomendacoes(rs.getString("recomendacoes"));
        procedimento.setMedicamentos(rs.getString("medicamentos"));
        procedimento.setStatus(StatusProcedimento.deDescricao(rs.getString("status")));
        procedimento.setConsulta(consultaDAO.buscar(rs.getInt("id_consulta")));

        return procedimento;
    }

    @Override
    public boolean inserir(Procedimento procedimento) {

        String sql = "INSERT INTO PROCEDIMENTO (resumo, data, horario, descricao, recomendacoes, medicamentos, "
                + "status, id_consulta) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        int id = inserirRetornandoId(sql,
                procedimento.getResumo(),
                procedimento.getData(),
                horaParaTexto(procedimento.getHorario()),
                procedimento.getDescricao(),
                procedimento.getRecomendacoes(),
                procedimento.getMedicamentos(),
                procedimento.getStatus().getDescricao(),
                procedimento.getConsulta().getIdConsulta());

        if (id > 0) {
            procedimento.setIdProcedimento(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean atualizar(Procedimento procedimento) {

        String sql = "UPDATE PROCEDIMENTO SET resumo = ?, data = ?, horario = ?, descricao = ?, recomendacoes = ?, "
                + "medicamentos = ?, status = ?, id_consulta = ? WHERE id_procedimento = ?";

        return executar(sql,
                procedimento.getResumo(),
                procedimento.getData(),
                horaParaTexto(procedimento.getHorario()),
                procedimento.getDescricao(),
                procedimento.getRecomendacoes(),
                procedimento.getMedicamentos(),
                procedimento.getStatus().getDescricao(),
                procedimento.getConsulta().getIdConsulta(),
                procedimento.getIdProcedimento()) > 0;
    }

    public List<Procedimento> listarPor(Consulta consulta) {
        return buscarVarios("SELECT * FROM PROCEDIMENTO WHERE id_consulta = ? ORDER BY data, horario",
                consulta.getIdConsulta());
    }

    public List<Procedimento> listarPor(Paciente paciente) {
        return buscarVarios("SELECT p.* FROM PROCEDIMENTO p JOIN CONSULTA c ON c.id_consulta = p.id_consulta "
                + "WHERE c.id_paciente = ? ORDER BY p.data, p.horario", paciente.getIdPaciente());
    }

    public List<Procedimento> listarPor(Profissional profissional) {
        return buscarVarios("SELECT p.* FROM PROCEDIMENTO p JOIN CONSULTA c ON c.id_consulta = p.id_consulta "
                + "WHERE c.id_profissional = ? ORDER BY p.data, p.horario", profissional.getIdProfissional());
    }

    public int excluirPorConsulta(Consulta consulta) {
        return executar("DELETE FROM PROCEDIMENTO WHERE id_consulta = ?", consulta.getIdConsulta());
    }
}
