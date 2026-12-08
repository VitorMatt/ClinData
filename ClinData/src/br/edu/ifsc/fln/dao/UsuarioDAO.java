package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public abstract class UsuarioDAO<T extends Usuario> extends AbstractDAO<T> {

    public abstract T buscar(String cpf);

    public abstract T buscar(String email, String senha);

    public abstract T buscarPorEmail(String email);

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