package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.util.Conexao;
import br.edu.ifsc.fln.util.DateFormatter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ProfissionalDAO {

    public void inserir(Profissional profissional) {

        String sql = "INSERT INTO PROFISSIONAL (nome, data_nascimento, telefone, especialidade, email, senha, cpf, endereco, " +
                "id_unidade_clinica) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn = Conexao.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, profissional.getNome());
            stmt.setObject(2, DateFormatter.formatarData(profissional.getDataNascimento()));
            stmt.setString(3, profissional.getTelefone());
            stmt.setString(4, profissional.getEspecialidade());
            stmt.setString(5, profissional.getEmail());
            stmt.setString(6, profissional.getSenha());
            stmt.setString(7, profissional.getCpf());
            stmt.setString(8, profissional.getEndereco());
            stmt.setInt(9, profissional.getUnidadeClinica().getIdUnidade());

            stmt.executeUpdate();
            System.out.println("Profissional inserido com sucesso!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Profissional buscar(String cpf, String email) {

        return null;
    }

    public void excluir(String cpf, String email) {

//        Profissional profissional = buscar(cpf, email);
//
//        if (profissional == null) {
//            System.out.println("Profissional não encontrado.");
//            return;
//        }

        String sql = "DELETE FROM PROFISSIONAL WHERE id_profissional = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, 12);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                System.out.println("Profissional excluído com sucesso!");
            } else {
                System.out.println("Nenhum profissional foi excluído.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
