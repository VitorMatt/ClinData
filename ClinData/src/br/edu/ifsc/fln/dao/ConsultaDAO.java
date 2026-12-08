package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ConsultaDAO extends AbstractDAO<Consulta> {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ProfissionalDAO profissionalDAO = new ProfissionalDAO();
    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    @Override
    protected String getTabela() {
        return "CONSULTA";
    }

    @Override
    protected String getColunaId() {
        return "id_consulta";
    }

    @Override
    protected Consulta mapear(ResultSet rs) throws SQLException {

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

        int id = inserirRetornandoId(sql,
                consulta.getTipo(),
                consulta.getDataLocalDate(),
                horaParaTexto(consulta.getHorarioLocalTime()),
                duracaoParaTexto(consulta.getDuracao()),
                booleanParaInt(consulta.isRealizada()),
                consulta.getUnidadeClinica().getIdUnidade(),
                consulta.getPaciente().getIdPaciente(),
                consulta.getProfissional().getIdProfissional());

        if (id > 0) {
            consulta.setIdConsulta(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean atualizar(Consulta consulta) {

        String sql = "UPDATE CONSULTA SET tipo = ?, data = ?, horario = ?, duracao = ?, realizada = ?, "
                + "id_unidade_clinica = ?, id_paciente = ?, id_profissional = ? WHERE id_consulta = ?";

        return executar(sql,
                consulta.getTipo(),
                consulta.getDataLocalDate(),
                horaParaTexto(consulta.getHorarioLocalTime()),
                duracaoParaTexto(consulta.getDuracao()),
                booleanParaInt(consulta.isRealizada()),
                consulta.getUnidadeClinica().getIdUnidade(),
                consulta.getPaciente().getIdPaciente(),
                consulta.getProfissional().getIdProfissional(),
                consulta.getIdConsulta()) > 0;
    }

    public List<Consulta> listarPor(Paciente paciente) {
        return buscarVarios("SELECT * FROM CONSULTA WHERE id_paciente = ? ORDER BY data, horario",
                paciente.getIdPaciente());
    }

    public List<Consulta> listarPor(Profissional profissional) {
        return buscarVarios("SELECT * FROM CONSULTA WHERE id_profissional = ? ORDER BY data, horario",
                profissional.getIdProfissional());
    }

    public boolean existe(Paciente paciente, Profissional profissional, LocalDate data, LocalTime horario) {
        return buscarUm("SELECT * FROM CONSULTA WHERE id_paciente = ? AND id_profissional = ? "
                        + "AND data = ? AND horario = ?",
                paciente.getIdPaciente(), profissional.getIdProfissional(), data, horaParaTexto(horario)) != null;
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
