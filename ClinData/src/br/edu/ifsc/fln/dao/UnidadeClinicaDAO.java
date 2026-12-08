package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.UnidadeClinica;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UnidadeClinicaDAO extends AbstractDAO<UnidadeClinica> {

    @Override
    protected String getTabela() {
        return "UNIDADE_CLINICA";
    }

    @Override
    protected String getColunaId() {
        return "id_unidade_clinica";
    }

    @Override
    protected UnidadeClinica mapear(ResultSet rs) throws SQLException {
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

        int id = inserirRetornandoId(sql,
                unidade.getNome(),
                unidade.getEstado(),
                unidade.getCidade(),
                unidade.getBairro(),
                unidade.getRua(),
                unidade.getNumeroEndereco(),
                unidade.getComplemento());

        if (id > 0) {
            unidade.setIdUnidade(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean atualizar(UnidadeClinica unidade) {

        String sql = "UPDATE UNIDADE_CLINICA SET nome = ?, estado = ?, cidade = ?, bairro = ?, rua = ?, "
                + "numero_endereco = ?, complemento = ? WHERE id_unidade_clinica = ?";

        return executar(sql,
                unidade.getNome(),
                unidade.getEstado(),
                unidade.getCidade(),
                unidade.getBairro(),
                unidade.getRua(),
                unidade.getNumeroEndereco(),
                unidade.getComplemento(),
                unidade.getIdUnidade()) > 0;
    }

    public List<UnidadeClinica> buscar(String cidade) {
        return buscarVarios("SELECT * FROM UNIDADE_CLINICA WHERE cidade LIKE ? ORDER BY nome", "%" + cidade + "%");
    }
}
