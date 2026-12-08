package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Paciente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO extends UsuarioDAO<Paciente> {

    private Paciente criarPaciente(ResultSet rs) throws SQLException {

        Paciente paciente = new Paciente();

        paciente.setIdPaciente(rs.getInt("id_paciente"));
        preencherDadosComuns(paciente, rs);
        paciente.setPreferencial(rs.getInt("preferencial") == 1);
        paciente.setRelatorioMedico(rs.getString("relatorio_medico"));
        paciente.setAlergias(rs.getString("alergias"));
        paciente.setMedicamentosEmUso(rs.getString("medicamentos_em_uso"));
        paciente.setObservacoes(rs.getString("observacoes"));

        return paciente;
    }

    @Override
    public boolean inserir(Paciente paciente) {

        String sql = "INSERT INTO PACIENTE (nome, cpf, data_nascimento, email, senha, telefone, endereco, "
                + "preferencial, relatorio_medico, alergias, medicamentos_em_uso, observacoes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.setObject(3, paciente.getDataNascimentoLocalDate());
            stmt.setString(4, paciente.getEmail());
            stmt.setString(5, paciente.getSenha());
            stmt.setString(6, paciente.getTelefoneNumeros());
            stmt.setString(7, paciente.getEndereco());
            stmt.setInt(8, booleanParaInt(paciente.getPreferencial()));
            stmt.setString(9, paciente.getRelatorioMedico());
            stmt.setString(10, paciente.getAlergias());
            stmt.setString(11, paciente.getMedicamentosEmUso());
            stmt.setString(12, paciente.getObservacoes());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next() && chaves.getInt(1) > 0) {
                    paciente.setIdPaciente(chaves.getInt(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }
        return false;
    }

    @Override
    public Paciente buscar(int id) {

        String sql = "SELECT * FROM PACIENTE WHERE id_paciente = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarPaciente(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public Paciente buscar(String cpf) {

        String sql = "SELECT * FROM PACIENTE WHERE cpf = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, cpf.replaceAll("\\D", ""));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarPaciente(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public Paciente buscar(String email, String senha) {

        String sql = "SELECT * FROM PACIENTE WHERE LOWER(email) = LOWER(?) AND senha = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarPaciente(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public Paciente buscarPorEmail(String email) {

        String sql = "SELECT * FROM PACIENTE WHERE LOWER(email) = LOWER(?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarPaciente(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public List<Paciente> listar() {

        List<Paciente> lista = new ArrayList<>();
        String sql = "SELECT * FROM PACIENTE ORDER BY id_paciente";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(criarPaciente(rs));
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public boolean atualizar(Paciente paciente) {

        String sql = "UPDATE PACIENTE SET nome = ?, cpf = ?, data_nascimento = ?, email = ?, senha = ?, "
                + "telefone = ?, endereco = ?, preferencial = ?, relatorio_medico = ?, alergias = ?, "
                + "medicamentos_em_uso = ?, observacoes = ? WHERE id_paciente = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.setObject(3, paciente.getDataNascimentoLocalDate());
            stmt.setString(4, paciente.getEmail());
            stmt.setString(5, paciente.getSenha());
            stmt.setString(6, paciente.getTelefoneNumeros());
            stmt.setString(7, paciente.getEndereco());
            stmt.setInt(8, booleanParaInt(paciente.getPreferencial()));
            stmt.setString(9, paciente.getRelatorioMedico());
            stmt.setString(10, paciente.getAlergias());
            stmt.setString(11, paciente.getMedicamentosEmUso());
            stmt.setString(12, paciente.getObservacoes());
            stmt.setInt(13, paciente.getIdPaciente());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("atualizar", e);
            return false;
        }
    }

    @Override
    public boolean excluir(int id) {

        String sql = "DELETE FROM PACIENTE WHERE id_paciente = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("remover", e);
            return false;
        }
    }
}