package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Paciente;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PacienteDAO extends UsuarioDAO<Paciente> {

    @Override
    protected String getTabela() {
        return "PACIENTE";
    }

    @Override
    protected String getColunaId() {
        return "id_paciente";
    }

    @Override
    protected Paciente mapear(ResultSet rs) throws SQLException {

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

        int id = inserirRetornandoId(sql,
                paciente.getNome(),
                paciente.getCpf(),
                paciente.getDataNascimentoLocalDate(),
                paciente.getEmail(),
                paciente.getSenha(),
                paciente.getTelefoneNumeros(),
                paciente.getEndereco(),
                booleanParaInt(paciente.getPreferencial()),
                paciente.getRelatorioMedico(),
                paciente.getAlergias(),
                paciente.getMedicamentosEmUso(),
                paciente.getObservacoes());

        if (id > 0) {
            paciente.setIdPaciente(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean atualizar(Paciente paciente) {

        String sql = "UPDATE PACIENTE SET nome = ?, cpf = ?, data_nascimento = ?, email = ?, senha = ?, "
                + "telefone = ?, endereco = ?, preferencial = ?, relatorio_medico = ?, alergias = ?, "
                + "medicamentos_em_uso = ?, observacoes = ? WHERE id_paciente = ?";

        return executar(sql,
                paciente.getNome(),
                paciente.getCpf(),
                paciente.getDataNascimentoLocalDate(),
                paciente.getEmail(),
                paciente.getSenha(),
                paciente.getTelefoneNumeros(),
                paciente.getEndereco(),
                booleanParaInt(paciente.getPreferencial()),
                paciente.getRelatorioMedico(),
                paciente.getAlergias(),
                paciente.getMedicamentosEmUso(),
                paciente.getObservacoes(),
                paciente.getIdPaciente()) > 0;
    }
}
