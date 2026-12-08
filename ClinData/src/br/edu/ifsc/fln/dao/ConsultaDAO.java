package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ConsultaDAO extends AbstractDAO<Consulta> {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ProfissionalDAO profissionalDAO = new ProfissionalDAO();
    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    private Consulta criarConsulta(ResultSet rs) throws SQLException {

        Consulta consulta = new Consulta();

        consulta.setIdConsulta(rs.getInt("id_consulta"));
        consulta.setTipo(rs.getString("tipo"));
        consulta.setData(rs.getObject("data", LocalDate.class));
        consulta.setHorario(textoParaHora(rs.getString("horario")));
        consulta.setDuracao(textoParaDuracao(rs.getString("duracao")));
        consulta.setRealizada(rs.getInt("realizada") == 1);
        consulta.setUnidadeClinica(unidadeClinicaDAO.buscar(rs.getInt("id_unidade_clinica")));
        consulta.setPaciente(pacienteDAO.buscar(rs.getInt("id_paciente")));
        consulta.setProfissional(profissionalDAO.buscar(rs.getInt("id_profissional")));

        return consulta;
    }

    @Override
    public boolean inserir(Consulta consulta) {

        String sql = "INSERT INTO CONSULTA (tipo, data, horario, duracao, realizada, id_unidade_clinica, "
                + "id_paciente, id_profissional) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, consulta.getTipo());
            stmt.setObject(2, consulta.getDataLocalDate());
            stmt.setString(3, horaParaTexto(consulta.getHorarioLocalTime()));
            stmt.setString(4, duracaoParaTexto(consulta.getDuracao()));
            stmt.setInt(5, booleanParaInt(consulta.isRealizada()));
            stmt.setInt(6, consulta.getUnidadeClinica().getIdUnidade());
            stmt.setInt(7, consulta.getPaciente().getIdPaciente());
            stmt.setInt(8, consulta.getProfissional().getIdProfissional());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next() && chaves.getInt(1) > 0) {
                    consulta.setIdConsulta(chaves.getInt(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }
        return false;
    }

    @Override
    public Consulta buscar(int id) {

        String sql = "SELECT * FROM CONSULTA WHERE id_consulta = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarConsulta(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public List<Consulta> listar() {

        List<Consulta> lista = new ArrayList<>();
        String sql = "SELECT * FROM CONSULTA ORDER BY id_consulta";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(criarConsulta(rs));
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public boolean atualizar(Consulta consulta) {

        String sql = "UPDATE CONSULTA SET tipo = ?, data = ?, horario = ?, duracao = ?, realizada = ?, "
                + "id_unidade_clinica = ?, id_paciente = ?, id_profissional = ? WHERE id_consulta = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, consulta.getTipo());
            stmt.setObject(2, consulta.getDataLocalDate());
            stmt.setString(3, horaParaTexto(consulta.getHorarioLocalTime()));
            stmt.setString(4, duracaoParaTexto(consulta.getDuracao()));
            stmt.setInt(5, booleanParaInt(consulta.isRealizada()));
            stmt.setInt(6, consulta.getUnidadeClinica().getIdUnidade());
            stmt.setInt(7, consulta.getPaciente().getIdPaciente());
            stmt.setInt(8, consulta.getProfissional().getIdProfissional());
            stmt.setInt(9, consulta.getIdConsulta());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return false;
        }
    }

    @Override
    public boolean excluir(int id) {

        String sql = "DELETE FROM CONSULTA WHERE id_consulta = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return false;
        }
    }

    public List<Consulta> listarPor(Paciente paciente) {
        return listarPorId("SELECT * FROM CONSULTA WHERE id_paciente = ? ORDER BY data, horario",
                paciente.getIdPaciente());
    }

    public List<Consulta> listarPor(Profissional profissional) {
        return listarPorId("SELECT * FROM CONSULTA WHERE id_profissional = ? ORDER BY data, horario",
                profissional.getIdProfissional());
    }

    public boolean existe(Paciente paciente, Profissional profissional, LocalDate data, LocalTime horario) {

        String sql = "SELECT * FROM CONSULTA WHERE id_paciente = ? AND id_profissional = ? "
                + "AND data = ? AND horario = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, paciente.getIdPaciente());
            stmt.setInt(2, profissional.getIdProfissional());
            stmt.setObject(3, data);
            stmt.setString(4, horaParaTexto(horario));

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
            return false;
        }
    }

    private List<Consulta> listarPorId(String sql, int id) {

        List<Consulta> lista = new ArrayList<>();

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(criarConsulta(rs));
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    private static String duracaoParaTexto(Duration duracao) {
        if (duracao == null) {
            return "00:00";
        }
        long minutos = duracao.toMinutes();
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }

    private static Duration textoParaDuracao(String texto) {
        if (texto == null || !texto.contains(":")) {
            return Duration.ZERO;
        }
        String[] partes = texto.split(":");
        return Duration.ofHours(Long.parseLong(partes[0])).plusMinutes(Long.parseLong(partes[1]));
    }
}