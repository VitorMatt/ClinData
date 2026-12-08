package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.dao.PacienteDAO;
import br.edu.ifsc.fln.dao.ProfissionalDAO;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class Usuarios {

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ProfissionalDAO profissionalDAO = new ProfissionalDAO();

    public boolean registrarUsuario(Usuario usuario) {

        if (usuario instanceof Paciente) {

            if (pacienteDAO.buscar(usuario.getCpf()) != null
                    || pacienteDAO.buscarPorEmail(usuario.getEmail()) != null) {
                System.out.println("Já existe um paciente com esse CPF ou e-mail!");
                return false;
            }
            return pacienteDAO.inserir((Paciente) usuario);
        }

        if (usuario instanceof Profissional) {

            if (profissionalDAO.buscar(usuario.getCpf()) != null
                    || profissionalDAO.buscarPorEmail(usuario.getEmail()) != null) {
                System.out.println("Já existe um profissional com esse CPF ou e-mail!");
                return false;
            }
            return profissionalDAO.inserir((Profissional) usuario);
        }

        return false;
    }

    public Usuario buscarPorEmail(String email) {

        Usuario usuario = pacienteDAO.buscarPorEmail(email);
        return usuario != null ? usuario : profissionalDAO.buscarPorEmail(email);
    }

    public Usuario buscarPorCPF(String cpf) {

        Usuario usuario = pacienteDAO.buscar(cpf);
        return usuario != null ? usuario : profissionalDAO.buscar(cpf);
    }

    public Paciente buscarPaciente(String cpf) {
        return pacienteDAO.buscar(cpf);
    }

    public Profissional buscarProfissional(String cpf) {
        return profissionalDAO.buscar(cpf);
    }

    public boolean atualizarUsuario(Usuario usuario) {

        if (usuario instanceof Paciente) {
            return pacienteDAO.atualizar((Paciente) usuario);
        }
        if (usuario instanceof Profissional) {
            return profissionalDAO.atualizar((Profissional) usuario);
        }
        return false;
    }

    public boolean removerUsuario(Usuario usuario) {

        if (usuario instanceof Paciente) {
            return pacienteDAO.excluir(usuario.getId());
        }
        if (usuario instanceof Profissional) {
            return profissionalDAO.excluir(usuario.getId());
        }
        return false;
    }

    public List<Usuario> getUsuarios() {

        List<Usuario> todos = new ArrayList<>();
        todos.addAll(pacienteDAO.listar());
        todos.addAll(profissionalDAO.listar());
        return todos;
    }
}
