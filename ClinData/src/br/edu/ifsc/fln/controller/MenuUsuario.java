package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.Usuario;
import br.edu.ifsc.fln.util.Validator;

import java.util.Scanner;

public class MenuUsuario {

    private final Usuarios usuarios;
    private final Scanner read;

    private final CadastroProfissional cadastroProfissional;
    private final CadastroPaciente cadastroPaciente;

    private final GerenciadorAgendamento gerenciadorAgendamento;
    private final GerenciadorConsulta gerenciadorConsulta;
    private final GerenciadorProcedimento gerenciadorProcedimento;

    public MenuUsuario(
            Usuarios usuarios,
            Scanner read,
            CadastroProfissional cadastroProfissional,
            CadastroPaciente cadastroPaciente,
            GerenciadorAgendamento gerenciadorAgendamento,
            GerenciadorConsulta gerenciadorConsulta,
            GerenciadorProcedimento gerenciadorProcedimento) {

        this.usuarios = usuarios;
        this.read = read;
        this.cadastroProfissional = cadastroProfissional;
        this.cadastroPaciente = cadastroPaciente;
        this.gerenciadorAgendamento = gerenciadorAgendamento;
        this.gerenciadorConsulta = gerenciadorConsulta;
        this.gerenciadorProcedimento = gerenciadorProcedimento;
    }

    public void inicializarMenu() {

        int opcao;

        do {

            opcao = mostrarMenu();

            switch (opcao) {

                case 1:
                    entrar();
                    break;

                case 2:
                    cadastrarUsuario();
                    break;

                case 3:
                    encontrarUsuario();
                    break;

                case 4:
                    modificarUsuario();
                    break;

                case 5:
                    deletarUsuario();
                    break;

                case 0:
                    System.out.println("Encerrando ClinData...");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    public int mostrarMenu() {

        System.out.println(
                "\n========== CLINDATA ==========\n" +
                        "1 - Entrar no sistema\n" +
                        "2 - Cadastrar usuário\n" +
                        "3 - Encontrar usuário\n" +
                        "4 - Modificar usuário\n" +
                        "5 - Deletar usuário\n" +
                        "0 - Sair\n" +
                        "=============================="
        );

        try {
            return Integer.parseInt(read.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void cadastrarUsuario() {

        System.out.println("\n1 - Profissional\n2 - Paciente");

        switch (read.nextLine().trim()) {

            case "1":
                cadastroProfissional.cadastrarProfissional();
                break;

            case "2":
                cadastroPaciente.cadastrarPaciente();
                break;

            default:
                System.out.println("Opção inválida!");
        }
    }

    public void entrar() {

        System.out.println("\n===== LOGIN CLINDATA =====");

        System.out.print("E-mail: ");
        String email = read.nextLine().trim();

        System.out.print("Senha: ");
        String senha = read.nextLine().trim();

        Usuario usuario = usuarios.buscarPorEmail(email);

        if (usuario == null || !usuario.autenticar(email, senha)) {
            System.out.println("E-mail ou senha incorretos!");
            return;
        }

        System.out.println("\nLogin realizado com sucesso! (" + usuario.getTipo() + ")");

        if (usuario instanceof Profissional) {

            new MenuProfissional(
                    (Profissional) usuario,
                    read,
                    usuarios,
                    gerenciadorAgendamento,
                    gerenciadorConsulta,
                    gerenciadorProcedimento
            ).inicializarMenu();

        } else if (usuario instanceof Paciente) {

            new MenuPaciente(
                    (Paciente) usuario,
                    read,
                    gerenciadorAgendamento,
                    gerenciadorConsulta,
                    gerenciadorProcedimento,
                    cadastroPaciente
            ).inicializarMenu();
        }
    }

    public void encontrarUsuario() {

        System.out.println("\n1 - Buscar por e-mail");
        System.out.println("2 - Buscar por CPF");

        Usuario usuario;

        switch (read.nextLine().trim()) {

            case "1":
                System.out.print("E-mail: ");
                usuario = usuarios.buscarPorEmail(read.nextLine().trim());
                break;

            case "2":
                System.out.print("CPF: ");
                usuario = usuarios.buscarPorCPF(read.nextLine().trim());
                break;

            default:
                System.out.println("Opção inválida!");
                return;
        }

        if (usuario == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        System.out.println("\n===== USUÁRIO ENCONTRADO =====");
        System.out.println("Tipo: " + usuario.getTipo());
        System.out.println("Nome: " + usuario.getNome());
        System.out.println("E-mail: " + usuario.getEmail());
        System.out.println("CPF: " + usuario.getCpf());

        if (usuario instanceof Profissional) {
            System.out.println("Especialidade: " + ((Profissional) usuario).getEspecialidade());
        }
    }

    public void modificarUsuario() {

        System.out.print("\nCPF do usuário: ");
        Usuario usuario = usuarios.buscarPorCPF(read.nextLine().trim());

        if (usuario == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        System.out.println("\nModificando " + usuario.getTipo() + ": " + usuario.getNome());
        System.out.println("1 - Nome");
        System.out.println("2 - E-mail");
        System.out.println("3 - Senha");
        System.out.println("4 - Telefone");
        System.out.println("5 - Endereço");

        String opcao = read.nextLine().trim();
        String novoValor;

        switch (opcao) {

            case "1":
                System.out.print("Novo nome: ");
                novoValor = read.nextLine().trim();
                if (Validator.isEmpty(novoValor)) {
                    System.out.println("O nome não pode ser vazio.");
                    return;
                }
                usuario.setNome(novoValor);
                break;

            case "2":
                System.out.print("Novo e-mail: ");
                novoValor = read.nextLine().trim();
                if (!Validator.isEmail(novoValor)) {
                    System.out.println("E-mail inválido.");
                    return;
                }
                usuario.setEmail(novoValor);
                break;

            case "3":
                System.out.print("Nova senha: ");
                novoValor = read.nextLine().trim();
                if (Validator.isEmpty(novoValor)) {
                    System.out.println("A senha não pode ser vazia.");
                    return;
                }
                usuario.setSenha(novoValor);
                break;

            case "4":
                System.out.print("Novo telefone: ");
                novoValor = read.nextLine().trim();
                if (!Validator.isTelefoneFormatValid(novoValor)) {
                    System.out.println("Telefone inválido.");
                    return;
                }
                usuario.setTelefone(novoValor);
                break;

            case "5":
                System.out.print("Novo endereço: ");
                usuario.setEndereco(read.nextLine().trim());
                break;

            default:
                System.out.println("Opção inválida!");
                return;
        }

        if (usuarios.atualizarUsuario(usuario)) {
            System.out.println("Usuário atualizado com sucesso!");
        }
    }

    public void deletarUsuario() {

        System.out.print("\nCPF do usuário: ");
        Usuario usuario = usuarios.buscarPorCPF(read.nextLine().trim());

        if (usuario == null) {
            System.out.println("Usuário não encontrado!");
            return;
        }

        System.out.println("Deseja realmente excluir " + usuario.getNome()
                + " (" + usuario.getTipo() + ")? (S/N)");

        if (!read.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        if (usuarios.removerUsuario(usuario)) {
            System.out.println("Usuário removido com sucesso!");
        }
    }
}
