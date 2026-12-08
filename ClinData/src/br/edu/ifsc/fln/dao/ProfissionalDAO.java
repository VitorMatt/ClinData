package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Profissional;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProfissionalDAO extends UsuarioDAO<Profissional> {

    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    private Profissional criarProfissional(ResultSet rs) throws SQLException {

        Profissional profissional = new Profissional();

        profissional.setIdProfissional(rs.getInt("id_profissional"));
        preencherDadosComuns(profissional, rs);
        profissional.setEspecialidade(rs.getString("especialidade"));
        profissional.setUnidadeClinica(unidadeClinicaDAO.buscar(rs.getInt("id_unidade_clinica")));

        return profissional;
    }

    @Override
    public boolean inserir(Profissional profissional) {

        String sql = "INSERT INTO PROFISSIONAL (nome, cpf, data_nascimento, especialidade, email, senha, "
                + "telefone, endereco, id_unidade_clinica) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, profissional.getNome());
            stmt.setString(2, profissional.getCpf());
            stmt.setObject(3, profissional.getDataNascimentoLocalDate());
            stmt.setString(4, profissional.getEspecialidade());
            stmt.setString(5, profissional.getEmail());
            stmt.setString(6, profissional.getSenha());
            stmt.setString(7, profissional.getTelefoneNumeros());
            stmt.setString(8, profissional.getEndereco());
            stmt.setInt(9, profissional.getUnidadeClinica().getIdUnidade());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next() && chaves.getInt(1) > 0) {
                    profissional.setIdProfissional(chaves.getInt(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }
        return false;
    }

    @Override
    public Profissional buscar(int id) {

        String sql = "SELECT * FROM PROFISSIONAL WHERE id_profissional = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarProfissional(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public Profissional buscar(String cpf) {

        String sql = "SELECT * FROM PROFISSIONAL WHERE cpf = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, cpf.replaceAll("\\D", ""));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarProfissional(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public Profissional buscar(String email, String senha) {

        String sql = "SELECT * FROM PROFISSIONAL WHERE LOWER(email) = LOWER(?) AND senha = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarProfissional(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public Profissional buscarPorEmail(String email) {

        String sql = "SELECT * FROM PROFISSIONAL WHERE LOWER(email) = LOWER(?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarProfissional(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    @Override
    public List<Profissional> listar() {

        List<Profissional> lista = new ArrayList<>();
        String sql = "SELECT * FROM PROFISSIONAL ORDER BY id_profissional";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(criarProfissional(rs));
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    public List<Profissional> listarPorEspecialidade(String especialidade) {

        List<Profissional> lista = new ArrayList<>();
        String sql = "SELECT * FROM PROFISSIONAL WHERE especialidade LIKE ? ORDER BY nome";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, "%" + especialidade + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(criarProfissional(rs));
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public boolean atualizar(Profissional profissional) {

        String sql = "UPDATE PROFISSIONAL SET nome = ?, cpf = ?, data_nascimento = ?, especialidade = ?, "
                + "email = ?, senha = ?, telefone = ?, endereco = ?, id_unidade_clinica = ? "
                + "WHERE id_profissional = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, profissional.getNome());
            stmt.setString(2, profissional.getCpf());
            stmt.setObject(3, profissional.getDataNascimentoLocalDate());
            stmt.setString(4, profissional.getEspecialidade());
            stmt.setString(5, profissional.getEmail());
            stmt.setString(6, profissional.getSenha());
            stmt.setString(7, profissional.getTelefoneNumeros());
            stmt.setString(8, profissional.getEndereco());
            stmt.setInt(9, profissional.getUnidadeClinica().getIdUnidade());
            stmt.setInt(10, profissional.getIdProfissional());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("atualizar", e);
            return false;
        }
    }

    @Override
    public boolean excluir(int id) {

        String sql = "DELETE FROM PROFISSIONAL WHERE id_profissional = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("remover", e);
            return false;
        }
    }
}