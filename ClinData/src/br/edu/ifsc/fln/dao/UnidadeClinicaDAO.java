package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.UnidadeClinica;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UnidadeClinicaDAO extends AbstractDAO<UnidadeClinica> {

    private UnidadeClinica criarUnidade(ResultSet rs) throws SQLException {
        return new UnidadeClinica(
                rs.getInt("id_unidade_clinica"),
                rs.getString("nome"),
                rs.getString("estado"),
                rs.getString("cidade"),
                rs.getString("bairro"),
                rs.getString("rua"),
                rs.getInt("numero_endereco"),
                rs.getString("complemento")
        );
    }

    @Override
    public boolean inserir(UnidadeClinica unidade) {

        String sql = "INSERT INTO UNIDADE_CLINICA (nome, estado, cidade, bairro, rua, numero_endereco, complemento) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, unidade.getNome());
            stmt.setString(2, unidade.getEstado());
            stmt.setString(3, unidade.getCidade());
            stmt.setString(4, unidade.getBairro());
            stmt.setString(5, unidade.getRua());
            stmt.setInt(6, unidade.getNumeroEndereco());
            stmt.setString(7, unidade.getComplemento());
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next() && chaves.getInt(1) > 0) {
                    unidade.setIdUnidade(chaves.getInt(1));
                    return true;
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }
        return false;
    }

    @Override
    public UnidadeClinica buscar(int id) {

        String sql = "SELECT * FROM UNIDADE_CLINICA WHERE id_unidade_clinica = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUnidade(rs);
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return null;
    }

    public List<UnidadeClinica> buscar(String cidade) {

        List<UnidadeClinica> lista = new ArrayList<>();
        String sql = "SELECT * FROM UNIDADE_CLINICA WHERE cidade LIKE ? ORDER BY nome";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, "%" + cidade + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(criarUnidade(rs));
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public List<UnidadeClinica> listar() {

        List<UnidadeClinica> lista = new ArrayList<>();
        String sql = "SELECT * FROM UNIDADE_CLINICA ORDER BY id_unidade_clinica";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(criarUnidade(rs));
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }
        return lista;
    }

    @Override
    public boolean atualizar(UnidadeClinica unidade) {

        String sql = "UPDATE UNIDADE_CLINICA SET nome = ?, estado = ?, cidade = ?, bairro = ?, rua = ?, "
                + "numero_endereco = ?, complemento = ? WHERE id_unidade_clinica = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setString(1, unidade.getNome());
            stmt.setString(2, unidade.getEstado());
            stmt.setString(3, unidade.getCidade());
            stmt.setString(4, unidade.getBairro());
            stmt.setString(5, unidade.getRua());
            stmt.setInt(6, unidade.getNumeroEndereco());
            stmt.setString(7, unidade.getComplemento());
            stmt.setInt(8, unidade.getIdUnidade());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("atualizar", e);
            return false;
        }
    }

    @Override
    public boolean excluir(int id) {

        String sql = "DELETE FROM UNIDADE_CLINICA WHERE id_unidade_clinica = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            tratarErro("remover", e);
            return false;
        }
    }
}