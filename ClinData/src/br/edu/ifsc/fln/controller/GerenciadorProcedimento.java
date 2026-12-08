package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.dao.ProcedimentoDAO;
import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Procedimento;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.StatusProcedimento;
import br.edu.ifsc.fln.util.Validator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GerenciadorProcedimento {

    private final ProcedimentoDAO procedimentoDAO = new ProcedimentoDAO();

    private final Scanner read;
    private final GerenciadorConsulta gerenciadorConsulta;

    public GerenciadorProcedimento(Scanner read, GerenciadorConsulta gerenciadorConsulta) {
        this.read = read;
        this.gerenciadorConsulta = gerenciadorConsulta;
    }

    public void cadastrarProcedimento(Profissional profissional) {

        System.out.println("\n===== CADASTRAR PROCEDIMENTO =====");

        System.out.print("CPF do paciente: ");
        String cpf = read.nextLine().trim().replaceAll("\\D", "");

        if (!Validator.isCpfFormatValid(cpf)) {
            System.out.println("CPF inválido!");
            return;
        }

        List<Consulta> consultasEncontradas = new ArrayList<>();

        for (Consulta consulta : gerenciadorConsulta.getConsultas(profissional)) {
            if (consulta.getPaciente() != null && consulta.getPaciente().getCpf().equals(cpf)) {
                consultasEncontradas.add(consulta);
            }
        }

        if (consultasEncontradas.isEmpty()) {
            System.out.println("Nenhuma consulta encontrada para esse paciente.");
            return;
        }

        System.out.println("\nConsultas encontradas:");

        for (Consulta consulta : consultasEncontradas) {
            System.out.println("ID: " + consulta.getIdConsulta()
                    + " | Data: " + consulta.getData()
                    + " | Horário: " + consulta.getHorario()
                    + " | Tipo: " + consulta.getTipo());
        }

        System.out.print("\nInforme o ID da consulta: ");
        String entradaIdConsulta = read.nextLine().trim();

        if (!Validator.isInteger(entradaIdConsulta)) {
            System.out.println("ID inválido!");
            return;
        }

        int idConsulta = Integer.parseInt(entradaIdConsulta);
        Consulta consultaSelecionada = null;

        for (Consulta consulta : consultasEncontradas) {
            if (consulta.getIdConsulta() == idConsulta) {
                consultaSelecionada = consulta;
                break;
            }
        }

        if (consultaSelecionada == null) {
            System.out.println("Consulta não encontrada!");
            return;
        }

        System.out.print("Resumo do procedimento: ");
        String resumo = read.nextLine().trim();

        if (resumo.isEmpty()) {
            System.out.println("O resumo não pode ficar vazio!");
            return;
        }

        System.out.print("Descrição: ");
        String descricao = read.nextLine().trim();

        if (descricao.isEmpty()) {
            System.out.println("A descrição não pode ficar vazia!");
            return;
        }

        System.out.print("Recomendações (Enter para deixar em branco): ");
        String recomendacoes = read.nextLine().trim();

        System.out.print("Medicamentos (Enter para deixar em branco): ");
        String medicamentos = read.nextLine().trim();

        Procedimento procedimento = new Procedimento();
        procedimento.setResumo(resumo);
        procedimento.setDescricao(descricao);
        procedimento.setRecomendacoes(recomendacoes.isEmpty() ? null : recomendacoes);
        procedimento.setMedicamentos(medicamentos.isEmpty() ? null : medicamentos);
        procedimento.setData(LocalDate.now());
        procedimento.setHorario(LocalTime.now().withSecond(0).withNano(0));
        procedimento.setStatus(StatusProcedimento.PENDENTE);
        procedimento.setConsulta(consultaSelecionada);

        if (procedimentoDAO.inserir(procedimento)) {
            System.out.println("\nProcedimento cadastrado com sucesso! Id: " + procedimento.getIdProcedimento());
        }
    }

    public void listarProcedimentosProfissional(Profissional profissional) {
        System.out.println("\n===== PROCEDIMENTOS REGISTRADOS =====");
        exibirLista(procedimentoDAO.listarPor(profissional));
    }

    public void listarProcedimentosPaciente(Paciente paciente) {
        System.out.println("\n===== MEUS PROCEDIMENTOS =====");
        exibirLista(procedimentoDAO.listarPor(paciente));
    }

    public void modificarProcedimento(Profissional profissional) {

        listarProcedimentosProfissional(profissional);

        Procedimento procedimento = pedirProcedimento(profissional);

        if (procedimento == null) {
            return;
        }

        System.out.println("\n1 - Alterar resumo");
        System.out.println("2 - Alterar descrição");
        System.out.println("3 - Alterar recomendações");
        System.out.println("4 - Alterar medicamentos");
        System.out.println("5 - Alterar status");
        System.out.print("Escolha uma opção: ");

        String novoValor;

        switch (read.nextLine().trim()) {
            case "1":
                System.out.print("Novo resumo: ");
                novoValor = read.nextLine().trim();
                if (novoValor.isEmpty()) {
                    System.out.println("O resumo não pode ficar vazio!");
                    return;
                }
                procedimento.setResumo(novoValor);
                break;

            case "2":
                System.out.print("Nova descrição: ");
                novoValor = read.nextLine().trim();
                if (novoValor.isEmpty()) {
                    System.out.println("A descrição não pode ficar vazia!");
                    return;
                }
                procedimento.setDescricao(novoValor);
                break;

            case "3":
                System.out.print("Novas recomendações: ");
                procedimento.setRecomendacoes(read.nextLine().trim());
                break;

            case "4":
                System.out.print("Novos medicamentos: ");
                procedimento.setMedicamentos(read.nextLine().trim());
                break;

            case "5":
                System.out.println("1 - Pendente\n2 - Em andamento\n3 - Concluído");
                switch (read.nextLine().trim()) {
                    case "1":
                        procedimento.setStatus(StatusProcedimento.PENDENTE);
                        break;
                    case "2":
                        procedimento.setStatus(StatusProcedimento.EM_ANDAMENTO);
                        break;
                    case "3":
                        procedimento.setStatus(StatusProcedimento.CONCLUIDO);
                        break;
                    default:
                        System.out.println("Opção inválida!");
                        return;
                }
                break;

            default:
                System.out.println("Opção inválida!");
                return;
        }

        if (procedimentoDAO.atualizar(procedimento)) {
            System.out.println("Procedimento atualizado com sucesso!");
        }
    }

    public void excluirProcedimento(Profissional profissional) {

        listarProcedimentosProfissional(profissional);

        Procedimento procedimento = pedirProcedimento(profissional);

        if (procedimento == null) {
            return;
        }

        System.out.print("Deseja excluir o procedimento " + procedimento.getResumo() + "? (S/N): ");

        if (!read.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Operação cancelada.");
            return;
        }

        if (procedimentoDAO.excluir(procedimento.getIdProcedimento())) {
            System.out.println("Procedimento excluído com sucesso!");
        }
    }

    private Procedimento pedirProcedimento(Profissional profissional) {

        System.out.print("\nInforme o ID do procedimento: ");
        String entradaId = read.nextLine().trim();

        if (!Validator.isInteger(entradaId)) {
            System.out.println("ID inválido!");
            return null;
        }

        Procedimento procedimento = procedimentoDAO.buscar(Integer.parseInt(entradaId));

        if (procedimento == null
                || procedimento.getConsulta() == null
                || !profissional.equals(procedimento.getConsulta().getProfissional())) {
            System.out.println("Procedimento não encontrado!");
            return null;
        }

        return procedimento;
    }

    private void exibirLista(List<Procedimento> procedimentos) {

        if (procedimentos.isEmpty()) {
            System.out.println("Nenhum procedimento encontrado.");
            return;
        }

        for (Procedimento procedimento : procedimentos) {
            exibirProcedimento(procedimento);
        }
    }

    public void exibirProcedimento(Procedimento procedimento) {
        System.out.println("\n----------------------------");
        System.out.println(procedimento);
    }
}
