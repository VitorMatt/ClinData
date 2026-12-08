package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public abstract class UsuarioDAO<T extends Usuario> extends AbstractDAO<T> {

    public T buscar(String cpf) {
        String sql = "SELECT * FROM " + getTabela() + " WHERE cpf = ?";
        return buscarUm(sql, cpf.replaceAll("\\D", ""));
    }

    public T buscar(String email, String senha) {
        String sql = "SELECT * FROM " + getTabela() + " WHERE LOWER(email) = LOWER(?) AND senha = ?";
        return buscarUm(sql, email, senha);
    }

    public T buscarPorEmail(String email) {
        String sql = "SELECT * FROM " + getTabela() + " WHERE LOWER(email) = LOWER(?)";
        return buscarUm(sql, email);
    }

    protected void preencherDadosComuns(T usuario, ResultSet rs) throws SQLException {
        usuario.setNome(rs.getString("nome"));
        usuario.setCpf(rs.getString("cpf"));
        usuario.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setTelefone(rs.getString("telefone"));
        usuario.setEndereco(rs.getString("endereco"));
    }
}
