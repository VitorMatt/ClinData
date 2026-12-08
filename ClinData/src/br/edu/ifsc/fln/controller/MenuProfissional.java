package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.util.Validator;

import java.util.Scanner;

public class MenuProfissional {

    private final Profissional profissional;
    private final Scanner read;
    private final Usuarios usuarios;

    private final GerenciadorAgendamento gerenciadorAgendamento;
    private final GerenciadorConsulta gerenciadorConsulta;
    private final GerenciadorProcedimento gerenciadorProcedimento;

    public MenuProfissional(
            Profissional profissional,
            Scanner read,
            Usuarios usuarios,
            GerenciadorAgendamento gerenciadorAgendamento,
            GerenciadorConsulta gerenciadorConsulta,
            GerenciadorProcedimento gerenciadorProcedimento) {

        this.profissional = profissional;
        this.read = read;
        this.usuarios = usuarios;
        this.gerenciadorAgendamento = gerenciadorAgendamento;
        this.gerenciadorConsulta = gerenciadorConsulta;
        this.gerenciadorProcedimento = gerenciadorProcedimento;
    }

    public void inicializarMenu() {

        int opcao;

        do {

            System.out.println("\nCLINDATA | PROFISSIONAL\n");
            System.out.println("Bem-vindo(a), " + profissional.getNome());

            System.out.println("1 - Visualizar meus dados");
            System.out.println("2 - Visualizar agendamentos");
            System.out.println("3 - Modificar agendamento");
            System.out.println("4 - Cancelar agendamento");
            System.out.println("5 - Confirmar agendamento");
            System.out.println("6 - Registrar consulta");
            System.out.println("7 - Visualizar consultas");
            System.out.println("8 - Finalizar consulta");
            System.out.println("9 - Excluir consulta");
            System.out.println("10 - Gerenciar procedimentos");
            System.out.println("11 - Alterar Prontuário do Paciente");
            System.out.println("0 - Sair");

            try {
                opcao = Integer.parseInt(read.nextLine().trim());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            switch (opcao) {

                case 1:
                    mostrarDados();
                    break;

                case 2:
                    gerenciadorAgendamento.listarAgendamentosProfissional(profissional);
                    break;

                case 3:
                    gerenciadorAgendamento.modificarAgendamentoProfissional(profissional);
                    break;

                case 4:
                    gerenciadorAgendamento.cancelarAgendamentoProfissional(profissional);
                    break;

                case 5:
                    System.out.print("Informe o ID do agendamento: ");
                    String entradaId = read.nextLine().trim();

                    if (Validator.isInteger(entradaId)) {
                        gerenciadorAgendamento.confirmarAgendamentoProfissional(
                                Integer.parseInt(entradaId), profissional);
                    } else {
                        System.out.println("ID inválido!");
                    }
                    break;

                case 6:
                    gerenciadorConsulta.registrarConsulta(profissional);
                    break;

                case 7:
                    gerenciadorConsulta.listarConsultasProfissional(profissional);
                    break;

                case 8:
                    gerenciadorConsulta.finalizarConsulta(profissional);
                    break;

                case 9:
                    gerenciadorConsulta.excluirConsulta(profissional);
                    break;

                case 10:
                    menuProcedimentos();
                    break;

                case 11:
                    modificarProntuarioPaciente();
                    break;

                case 0:
                    System.out.println("Saindo da área profissional...");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    private void menuProcedimentos() {

        int opcao;

        do {

            System.out.println("\nGERENCIAR PROCEDIMENTOS");
            System.out.println("1 - Cadastrar procedimento");
            System.out.println("2 - Visualizar procedimentos");
            System.out.println("3 - Modificar procedimento");
            System.out.println("4 - Excluir procedimento");
            System.out.println("0 - Voltar");

            try {
                opcao = Integer.parseInt(read.nextLine().trim());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            switch (opcao) {

                case 1:
                    gerenciadorProcedimento.cadastrarProcedimento(profissional);
                    break;

                case 2:
                    gerenciadorProcedimento.listarProcedimentosProfissional(profissional);
                    break;

                case 3:
                    gerenciadorProcedimento.modificarProcedimento(profissional);
                    break;

                case 4:
                    gerenciadorProcedimento.excluirProcedimento(profissional);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);
    }

    private void modificarProntuarioPaciente() {

        System.out.print("\nInforme o CPF do paciente: ");
        Paciente paciente = usuarios.buscarPaciente(read.nextLine().trim());

        if (paciente == null) {
            System.out.println("Paciente não encontrado!");
            return;
        }

        int opcao;

        do {

            System.out.println("\nMODIFICAR PRONTUÁRIO");
            System.out.println("Paciente: " + paciente.getNome());

            System.out.println("\n1 - Relatório Médico");
            System.out.println("2 - Alergias do Paciente");
            System.out.println("3 - Medicamentos em Uso");
            System.out.println("4 - Observações");
            System.out.println("5 - Paciente preferencial?");
            System.out.println("0 - Voltar");

            System.out.print("\nEscolha uma opção: ");

            try {
                opcao = Integer.parseInt(read.nextLine().trim());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            boolean alterou = true;

            switch (opcao) {

                case 1:
                    System.out.print("Novo relatório médico: ");
                    paciente.setRelatorioMedico(read.nextLine());
                    break;

                case 2:
                    System.out.print("Informe as alergias do paciente: ");
                    paciente.setAlergias(read.nextLine());
                    break;

                case 3:
                    System.out.print("Informe os medicamentos em uso: ");
                    paciente.setMedicamentosEmUso(read.nextLine());
                    break;

                case 4:
                    System.out.print("Informe as observações: ");
                    paciente.setObservacoes(read.nextLine());
                    break;

                case 5:
                    System.out.print("Paciente preferencial? (S/N): ");
                    String resposta = read.nextLine().trim();

                    if (resposta.equalsIgnoreCase("S")) {
                        paciente.setPreferencial(true);
                    } else if (resposta.equalsIgnoreCase("N")) {
                        paciente.setPreferencial(false);
                    } else {
                        System.out.println("Resposta inválida!");
                        alterou = false;
                    }
                    break;

                case 0:
                    System.out.println("Voltando ao menu profissional...");
                    alterou = false;
                    break;

                default:
                    System.out.println("Opção inválida!");
                    alterou = false;
            }

            if (alterou && usuarios.atualizarUsuario(paciente)) {
                System.out.println("Prontuário atualizado!");
            }

        } while (opcao != 0);
    }

    private void mostrarDados() {
        System.out.println("\nMEUS DADOS\n");
        System.out.println(profissional);
    }
}
