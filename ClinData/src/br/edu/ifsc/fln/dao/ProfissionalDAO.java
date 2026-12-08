package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Profissional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProfissionalDAO extends UsuarioDAO<Profissional> {

    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    @Override
    protected String getTabela() {
        return "PROFISSIONAL";
    }

    @Override
    protected String getColunaId() {
        return "id_profissional";
    }

    @Override
    protected Profissional mapear(ResultSet rs) throws SQLException {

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

        int id = inserirRetornandoId(sql,
                profissional.getNome(),
                profissional.getCpf(),
                profissional.getDataNascimentoLocalDate(),
                profissional.getEspecialidade(),
                profissional.getEmail(),
                profissional.getSenha(),
                profissional.getTelefoneNumeros(),
                profissional.getEndereco(),
                profissional.getUnidadeClinica().getIdUnidade());

        if (id > 0) {
            profissional.setIdProfissional(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean atualizar(Profissional profissional) {

        String sql = "UPDATE PROFISSIONAL SET nome = ?, cpf = ?, data_nascimento = ?, especialidade = ?, "
                + "email = ?, senha = ?, telefone = ?, endereco = ?, id_unidade_clinica = ? "
                + "WHERE id_profissional = ?";

        return executar(sql,
                profissional.getNome(),
                profissional.getCpf(),
                profissional.getDataNascimentoLocalDate(),
                profissional.getEspecialidade(),
                profissional.getEmail(),
                profissional.getSenha(),
                profissional.getTelefoneNumeros(),
                profissional.getEndereco(),
                profissional.getUnidadeClinica().getIdUnidade(),
                profissional.getIdProfissional()) > 0;
    }

    public List<Profissional> listarPorEspecialidade(String especialidade) {
        return buscarVarios("SELECT * FROM PROFISSIONAL WHERE especialidade LIKE ? ORDER BY nome",
                "%" + especialidade + "%");
    }
}
