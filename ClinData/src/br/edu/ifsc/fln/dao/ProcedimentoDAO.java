package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Procedimento;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.StatusProcedimento;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProcedimentoDAO extends AbstractDAO<Procedimento> {

    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    private Procedimento criarProcedimento(ResultSet rs) throws SQLException {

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

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, procedimento.getResumo());
            stmt.setObject(2, procedimento.getData());
            stmt.setString(3, horaParaTexto(procedimento.getHorario()));
            stmt.setString(4, procedimento.getDescricao());
            stmt.setString(5, procedimento.getRecomendacoes());
            stmt.setString(6, procedimento.getMedicamentos());
            stmt.setString(7, procedimento.getStatus().getDescricao());
            stmt.setInt(8, procedimento.getConsulta().getIdConsulta());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next() && chaves.getInt(1) > 0) {
                    procedimento.setIdProcedimento(chaves.getInt(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }
        return false;
    }

    @Override
    public Procedimento buscar(int id) {

        String sql = "SELECT * FROM PROCEDIMENTO WHERE id_procedimento = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarProcedimento(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public List<Procedimento> listar() {

        List<Procedimento> lista = new ArrayList<>();
        String sql = "SELECT * FROM PROCEDIMENTO ORDER BY id_procedimento";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(criarProcedimento(rs));
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public boolean atualizar(Procedimento procedimento) {

        String sql = "UPDATE PROCEDIMENTO SET resumo = ?, data = ?, horario = ?, descricao = ?, recomendacoes = ?, "
                + "medicamentos = ?, status = ?, id_consulta = ? WHERE id_procedimento = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, procedimento.getResumo());
            stmt.setObject(2, procedimento.getData());
            stmt.setString(3, horaParaTexto(procedimento.getHorario()));
            stmt.setString(4, procedimento.getDescricao());
            stmt.setString(5, procedimento.getRecomendacoes());
            stmt.setString(6, procedimento.getMedicamentos());
            stmt.setString(7, procedimento.getStatus().getDescricao());
            stmt.setInt(8, procedimento.getConsulta().getIdConsulta());
            stmt.setInt(9, procedimento.getIdProcedimento());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return false;
        }
    }

    @Override
    public boolean excluir(int id) {

        String sql = "DELETE FROM PROCEDIMENTO WHERE id_procedimento = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return false;
        }
    }

    public List<Procedimento> listarPor(Consulta consulta) {
        return listarPorId("SELECT * FROM PROCEDIMENTO WHERE id_consulta = ? ORDER BY data, horario",
                consulta.getIdConsulta());
    }

    public List<Procedimento> listarPor(Paciente paciente) {
        return listarPorId("SELECT p.* FROM PROCEDIMENTO p JOIN CONSULTA c ON c.id_consulta = p.id_consulta "
                + "WHERE c.id_paciente = ? ORDER BY p.data, p.horario", paciente.getIdPaciente());
    }

    public List<Procedimento> listarPor(Profissional profissional) {
        return listarPorId("SELECT p.* FROM PROCEDIMENTO p JOIN CONSULTA c ON c.id_consulta = p.id_consulta "
                + "WHERE c.id_profissional = ? ORDER BY p.data, p.horario", profissional.getIdProfissional());
    }

    public int excluirPorConsulta(Consulta consulta) {

        String sql = "DELETE FROM PROCEDIMENTO WHERE id_consulta = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, consulta.getIdConsulta());
            return stmt.executeUpdate();

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return 0;
        }
    }

    private List<Procedimento> listarPorId(String sql, int id) {

        List<Procedimento> lista = new ArrayList<>();

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(criarProcedimento(rs));
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }
}