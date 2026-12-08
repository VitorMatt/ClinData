package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.dao.AgendamentoDAO;
import br.edu.ifsc.fln.model.AgendamentoPagamento;
import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.Status;
import br.edu.ifsc.fln.model.UnidadeClinica;
import br.edu.ifsc.fln.util.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public class GerenciadorAgendamento {

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();

    private final Usuarios usuarios;
    private final Scanner read;

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public GerenciadorAgendamento(Usuarios usuarios, Scanner read) {
        this.usuarios = usuarios;
        this.read = read;
    }

    private LocalDate converterData(String entrada) {
        if (!Validator.isDate(entrada)) {
            throw new DateTimeParseException("Data inválida", entrada, 0);
        }
        return LocalDate.parse(entrada, formatoData);
    }

    private boolean dataNoPassado(LocalDate data, LocalTime horario) {

        if (data.isBefore(LocalDate.now())) {
            System.out.println("Não é possível usar uma data passada!");
            return true;
        }

        if (data.equals(LocalDate.now()) && !horario.isAfter(LocalTime.now())) {
            System.out.println("Esse horário já passou!");
            return true;
        }

        return false;
    }

    public void agendarConsulta(Paciente paciente) {

        System.out.println("\n===== NOVO AGENDAMENTO =====");

        System.out.print("CPF do profissional: ");
        String cpf = read.nextLine().trim();

        if (!Validator.isCpfFormatValid(cpf)) {
            System.out.println("Informe um CPF válido!");
            return;
        }

        Profissional profissional = usuarios.buscarProfissional(cpf);

        if (profissional == null) {
            System.out.println("Profissional não encontrado!");
            return;
        }

        System.out.println("Profissional: " + profissional.getNome() + " - " + profissional.getEspecialidade());

        LocalDate data;
        LocalTime horario;

        try {
            System.out.print("Data (dd/MM/yyyy): ");
            data = converterData(read.nextLine().trim());

            System.out.print("Horário (HH:mm): ");
            horario = LocalTime.parse(read.nextLine().trim());

        } catch (DateTimeParseException e) {
            System.out.println("Data ou horário inválido!");
            return;
        }

        if (dataNoPassado(data, horario)) {
            return;
        }

        if (agendamentoDAO.horarioOcupado(profissional, data, horario, 0)) {
            System.out.println("Esse horário já está ocupado!");
            return;
        }

        UnidadesClinicas unidadesClinicas = new UnidadesClinicas();

        System.out.println("Qual a unidade do agendamento?\n" + unidadesClinicas.listarUnidades());
        System.out.print("Código da unidade: ");
        String entradaUnidade = read.nextLine().trim();

        if (!Validator.isInteger(entradaUnidade)) {
            System.out.println("Código de unidade inválido!");
            return;
        }

        UnidadeClinica unidade = unidadesClinicas.getUnidade(Integer.parseInt(entradaUnidade));

        if (unidade == null) {
            return;
        }

        AgendamentoPagamento agendamento = new AgendamentoPagamento();
        agendamento.setPaciente(paciente);
        agendamento.setProfissional(profissional);
        agendamento.setData(data);
        agendamento.setHorario(horario);
        agendamento.setStatus(Status.AGENDADO);
        agendamento.setUnidadeClinica(unidade);

        if (agendamentoDAO.inserir(agendamento)) {
            System.out.println("\nAgendamento realizado com sucesso! Id: " + agendamento.getIdAgendamento());
        }
    }

    public void listarAgendamentosPaciente(Paciente paciente) {

        System.out.println("\n===== MEUS AGENDAMENTOS =====");
        exibirLista(agendamentoDAO.listarPor(paciente));
    }

    public void modificarAgendamentoPaciente(Paciente paciente) {

        System.out.println("\n--- MODIFICAR AGENDAMENTO ---");
        listarAgendamentosPaciente(paciente);

        AgendamentoPagamento encontrado = pedirAgendamento(paciente);

        if (encontrado == null || !podeAlterar(encontrado)) {
            return;
        }

        LocalDate novaData;
        LocalTime novoHorario;

        try {
            System.out.print("Nova data (dd/MM/yyyy): ");
            novaData = converterData(read.nextLine().trim());

            System.out.print("Novo horário (HH:mm): ");
            novoHorario = LocalTime.parse(read.nextLine().trim());

        } catch (DateTimeParseException e) {
            System.out.println("Data ou horário inválido!");
            return;
        }

        salvarNovaDataHorario(encontrado, novaData, novoHorario);
    }

    public void cancelarAgendamento(Paciente paciente) {

        listarAgendamentosPaciente(paciente);

        AgendamentoPagamento encontrado = pedirAgendamento(paciente);

        if (encontrado == null || !podeAlterar(encontrado)) {
            return;
        }

        System.out.print("Deseja cancelar este agendamento? (S/N): ");

        if (read.nextLine().trim().equalsIgnoreCase("S")) {
            encontrado.setStatus(Status.CANCELADO);

            if (agendamentoDAO.atualizar(encontrado)) {
                System.out.println("Agendamento cancelado com sucesso!");
            }
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    public void realizarPagamento(int idAgendamento, Paciente paciente) {

        AgendamentoPagamento agendamento = agendamentoDAO.buscar(idAgendamento);

        if (agendamento == null || !paciente.equals(agendamento.getPaciente())) {
            System.out.println("Agendamento não encontrado.");
            return;
        }

        if (agendamento.getStatus() == Status.CANCELADO) {
            System.out.println("Agendamento cancelado. Pagamento não permitido.");
            return;
        }

        if (agendamento.isPago()) {
            System.out.println("Este agendamento já foi pago.");
            return;
        }

        System.out.println("\n--- REALIZAR PAGAMENTO ---");
        System.out.println("Valor: R$ " + String.format("%.2f", agendamento.getValor()));
        System.out.println("1 - Pix");
        System.out.println("2 - Cartão de crédito");
        System.out.println("3 - Cartão de débito");
        System.out.println("4 - Dinheiro");
        System.out.println("5 - Convênio");
        System.out.print("Escolha a forma de pagamento: ");

        String formaPagamento;

        switch (read.nextLine().trim()) {
            case "1":
                formaPagamento = "Pix";
                break;
            case "2":
                formaPagamento = "Cartão de crédito";
                break;
            case "3":
                formaPagamento = "Cartão de débito";
                break;
            case "4":
                formaPagamento = "Dinheiro";
                break;
            case "5":
                formaPagamento = "Convênio";
                break;
            default:
                System.out.println("Opção inválida!");
                return;
        }

        agendamento.setFormaPagamento(formaPagamento);
        agendamento.setDataHoraPagamento(LocalDateTime.now().withNano(0));

        if (agendamentoDAO.atualizar(agendamento)) {
            System.out.println("Pagamento realizado com sucesso! Forma de pagamento: " + formaPagamento);
        }
    }

    public void listarAgendamentosProfissional(Profissional profissional) {

        System.out.println("\n===== AGENDAMENTOS RECEBIDOS =====");
        exibirLista(agendamentoDAO.listarPor(profissional));
    }

    public void modificarAgendamentoProfissional(Profissional profissional) {

        listarAgendamentosProfissional(profissional);

        AgendamentoPagamento encontrado = pedirAgendamento(profissional);

        if (encontrado == null || !podeAlterar(encontrado)) {
            return;
        }

        System.out.println("\n1 - Alterar data");
        System.out.println("2 - Alterar horário");
        System.out.print("Escolha: ");

        String opcao = read.nextLine().trim();
        LocalDate novaData = encontrado.getData();
        LocalTime novoHorario = encontrado.getHorario();

        try {
            switch (opcao) {
                case "1":
                    System.out.print("Nova data (dd/MM/yyyy): ");
                    novaData = converterData(read.nextLine().trim());
                    break;

                case "2":
                    System.out.print("Novo horário (HH:mm): ");
                    novoHorario = LocalTime.parse(read.nextLine().trim());
                    break;

                default:
                    System.out.println("Opção inválida!");
                    return;
            }
        } catch (DateTimeParseException e) {
            System.out.println("Data ou horário inválido!");
            return;
        }

        salvarNovaDataHorario(encontrado, novaData, novoHorario);
    }

    public void cancelarAgendamentoProfissional(Profissional profissional) {

        listarAgendamentosProfissional(profissional);

        AgendamentoPagamento encontrado = pedirAgendamento(profissional);

        if (encontrado == null || !podeAlterar(encontrado)) {
            return;
        }

        System.out.print("Deseja cancelar este agendamento? (S/N): ");
        String confirmacao = read.nextLine().trim();

        if (confirmacao.equalsIgnoreCase("S")) {
            encontrado.setStatus(Status.CANCELADO);

            if (agendamentoDAO.atualizar(encontrado)) {
                System.out.println("Agendamento cancelado com sucesso!");
            }
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    public void confirmarAgendamentoProfissional(int idAgendamento, Profissional profissional) {

        AgendamentoPagamento agendamento = agendamentoDAO.buscar(idAgendamento);

        if (agendamento == null || !profissional.equals(agendamento.getProfissional())) {
            System.out.println("Agendamento não encontrado.");
            return;
        }

        if (agendamento.getStatus() != Status.AGENDADO) {
            System.out.println("Só é possível confirmar agendamentos com status 'Agendado' (atual: "
                    + agendamento.getStatus() + ").");
            return;
        }

        if (!agendamento.isPago()) {
            System.out.println("O agendamento ainda não foi pago.");
            return;
        }

        agendamento.setStatus(Status.CONFIRMADO);

        if (agendamentoDAO.atualizar(agendamento)) {
            System.out.println("Agendamento confirmado com sucesso!");
        }
    }

    // ===================== USADOS PELO GerenciadorConsulta =====================

    public List<AgendamentoPagamento> getAgendamentos(Profissional profissional) {
        return agendamentoDAO.listarPor(profissional);
    }

    public void marcarComoConfirmado(AgendamentoPagamento agendamento) {
        agendamento.setStatus(Status.CONFIRMADO);
        agendamentoDAO.atualizar(agendamento);
    }

    /** Quando a consulta é finalizada, o agendamento correspondente vira "Concluído". */
    public void concluirAgendamentoDa(Consulta consulta) {

        AgendamentoPagamento agendamento = agendamentoDAO.buscar(
                consulta.getPaciente(),
                consulta.getProfissional(),
                consulta.getDataLocalDate(),
                consulta.getHorarioLocalTime());

        if (agendamento != null) {
            agendamento.setStatus(Status.CONCLUIDO);
            agendamentoDAO.atualizar(agendamento);
        }
    }

    // ===================== AJUDANTES =====================

    /** OVERLOADING: pede o id e confere se o agendamento é do paciente. */
    private AgendamentoPagamento pedirAgendamento(Paciente paciente) {

        AgendamentoPagamento agendamento = pedirAgendamentoPorId();

        if (agendamento != null && !paciente.equals(agendamento.getPaciente())) {
            System.out.println("Agendamento não encontrado!");
            return null;
        }
        return agendamento;
    }

    /** OVERLOADING: pede o id e confere se o agendamento é do profissional. */
    private AgendamentoPagamento pedirAgendamento(Profissional profissional) {

        AgendamentoPagamento agendamento = pedirAgendamentoPorId();

        if (agendamento != null && !profissional.equals(agendamento.getProfissional())) {
            System.out.println("Agendamento não encontrado!");
            return null;
        }
        return agendamento;
    }

    private AgendamentoPagamento pedirAgendamentoPorId() {

        System.out.print("\nID do agendamento: ");
        String entradaId = read.nextLine().trim();

        if (!Validator.isInteger(entradaId)) {
            System.out.println("ID inválido!");
            return null;
        }

        AgendamentoPagamento agendamento = agendamentoDAO.buscar(Integer.parseInt(entradaId));

        if (agendamento == null) {
            System.out.println("Agendamento não encontrado!");
        }
        return agendamento;
    }

    private boolean podeAlterar(AgendamentoPagamento agendamento) {

        if (agendamento.getStatus() == Status.CANCELADO) {
            System.out.println("Este agendamento está cancelado!");
            return false;
        }
        if (agendamento.getStatus() == Status.CONCLUIDO) {
            System.out.println("Este agendamento já foi concluído!");
            return false;
        }
        return true;
    }

    private void salvarNovaDataHorario(AgendamentoPagamento agendamento, LocalDate novaData, LocalTime novoHorario) {

        if (dataNoPassado(novaData, novoHorario)) {
            return;
        }

        if (agendamentoDAO.horarioOcupado(agendamento.getProfissional(), novaData, novoHorario,
                agendamento.getIdAgendamento())) {
            System.out.println("Esse horário já está ocupado!");
            return;
        }

        agendamento.setData(novaData);
        agendamento.setHorario(novoHorario);

        if (agendamentoDAO.atualizar(agendamento)) {
            System.out.println("Agendamento atualizado com sucesso!");
        }
    }

    private void exibirLista(List<AgendamentoPagamento> agendamentos) {

        if (agendamentos.isEmpty()) {
            System.out.println("Nenhum agendamento encontrado.");
            return;
        }

        for (AgendamentoPagamento agendamento : agendamentos) {
            exibirAgendamento(agendamento);
        }
    }

    public void exibirAgendamento(AgendamentoPagamento agendamento) {
        System.out.println("\n----------------------------");
        System.out.println(agendamento);
    }
}
