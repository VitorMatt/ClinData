package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.dao.ConsultaDAO;
import br.edu.ifsc.fln.dao.ProcedimentoDAO;
import br.edu.ifsc.fln.model.AgendamentoPagamento;
import br.edu.ifsc.fln.model.Consulta;
import br.edu.ifsc.fln.model.Paciente;
import br.edu.ifsc.fln.model.Profissional;
import br.edu.ifsc.fln.model.Status;
import br.edu.ifsc.fln.util.Validator;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

public class GerenciadorConsulta {

    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final ProcedimentoDAO procedimentoDAO = new ProcedimentoDAO();

    private final GerenciadorAgendamento gerenciadorAgendamento;
    private final Scanner read;

    public GerenciadorConsulta(GerenciadorAgendamento gerenciadorAgendamento, Scanner read) {
        this.gerenciadorAgendamento = gerenciadorAgendamento;
        this.read = read;
    }

    public void registrarConsulta(Profissional profissional) {

        gerenciadorAgendamento.listarAgendamentosProfissional(profissional);

        System.out.print("\nCPF do paciente: ");
        String cpf = read.nextLine().trim().replaceAll("\\D", "");

        if (!Validator.isCpfFormatValid(cpf)) {
            System.out.println("CPF inválido!");
            return;
        }

        AgendamentoPagamento agendamentoEncontrado = null;

        for (AgendamentoPagamento agendamento : gerenciadorAgendamento.getAgendamentos(profissional)) {

            boolean liberado = agendamento.getStatus() == Status.CONFIRMADO
                    || (agendamento.getStatus() == Status.AGENDADO && agendamento.isPago());

            if (agendamento.getPaciente().getCpf().equals(cpf) && liberado) {
                agendamentoEncontrado = agendamento;
                break;
            }
        }

        if (agendamentoEncontrado == null) {
            System.out.println("Agendamento não encontrado, ainda não pago ou já concluído!");
            return;
        }

        if (consultaDAO.existe(agendamentoEncontrado.getPaciente(), profissional,
                agendamentoEncontrado.getData(), agendamentoEncontrado.getHorario())) {
            System.out.println("Já existe uma consulta registrada para esse agendamento!");
            return;
        }

        Consulta consulta = new Consulta();
        consulta.setPaciente(agendamentoEncontrado.getPaciente());
        consulta.setProfissional(profissional);
        consulta.setData(agendamentoEncontrado.getData());
        consulta.setHorario(agendamentoEncontrado.getHorario());
        consulta.setUnidadeClinica(agendamentoEncontrado.getUnidadeClinica());
        consulta.setRealizada(false);

        System.out.print("Tipo de consulta: ");
        String tipo = read.nextLine().trim();

        if (tipo.isEmpty()) {
            System.out.println("O tipo de consulta não pode ficar vazio!");
            return;
        }

        consulta.setTipo(tipo);

        System.out.print("Duração da consulta (min): ");
        String duracao = read.nextLine().trim();

        if (!Validator.isInteger(duracao)) {
            System.out.println("Duração inválida!");
            return;
        }

        long minutos = Long.parseLong(duracao);

        if (minutos < 20 || minutos > 50) {
            System.out.println("A duração da consulta deve ser entre 20 a 50 min.");
            return;
        }

        consulta.setDuracao(Duration.ofMinutes(minutos));

        if (consultaDAO.inserir(consulta)) {
            gerenciadorAgendamento.marcarComoConfirmado(agendamentoEncontrado);
            System.out.println("\nConsulta registrada com sucesso! Id: " + consulta.getIdConsulta());
        }
    }

    public void listarConsultasProfissional(Profissional profissional) {
        System.out.println("\n===== MINHAS CONSULTAS =====");
        exibirLista(consultaDAO.listarPor(profissional));
    }

    public void listarConsultasPaciente(Paciente paciente) {
        System.out.println("\n===== MINHAS CONSULTAS =====");
        exibirLista(consultaDAO.listarPor(paciente));
    }

    public void finalizarConsulta(Profissional profissional) {

        listarConsultasProfissional(profissional);

        Consulta consulta = pedirConsulta(profissional, "finalizar");

        if (consulta == null) {
            return;
        }

        if (consulta.isRealizada()) {
            System.out.println("Esta consulta já foi finalizada.");
            return;
        }

        consulta.setRealizada(true);

        if (consultaDAO.atualizar(consulta)) {
            gerenciadorAgendamento.concluirAgendamentoDa(consulta);
            System.out.println("Consulta finalizada com sucesso!");
        }
    }

    public void excluirConsulta(Profissional profissional) {

        listarConsultasProfissional(profissional);

        Consulta consulta = pedirConsulta(profissional, "excluir");

        if (consulta == null) {
            return;
        }

        int qtdProcedimentos = procedimentoDAO.listarPor(consulta).size();

        System.out.println("\nPaciente: " + consulta.getPaciente().getNome());
        System.out.println("Data: " + consulta.getData() + " às " + consulta.getHorario());

        if (qtdProcedimentos > 0) {
            System.out.println("Atenção: os " + qtdProcedimentos + " procedimento(s) desta consulta também serão excluídos.");
        }

        System.out.print("\nDeseja realmente excluir esta consulta? (S/N): ");

        if (!read.nextLine().trim().equalsIgnoreCase("S")) {
            System.out.println("Exclusão cancelada.");
            return;
        }

        procedimentoDAO.excluirPorConsulta(consulta);

        if (consultaDAO.excluir(consulta.getIdConsulta())) {
            System.out.println("Consulta excluída com sucesso!");
        }
    }

    public List<Consulta> getConsultas(Profissional profissional) {
        return consultaDAO.listarPor(profissional);
    }

    private Consulta pedirConsulta(Profissional profissional, String acao) {

        System.out.print("\nID da consulta que deseja " + acao + ": ");
        String entradaId = read.nextLine().trim();

        if (!Validator.isInteger(entradaId)) {
            System.out.println("ID inválido!");
            return null;
        }

        Consulta consulta = consultaDAO.buscar(Integer.parseInt(entradaId));

        if (consulta == null || !profissional.equals(consulta.getProfissional())) {
            System.out.println("Consulta não encontrada!");
            return null;
        }

        return consulta;
    }

    private void exibirLista(List<Consulta> consultas) {

        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta encontrada.");
            return;
        }

        for (Consulta consulta : consultas) {
            exibirConsulta(consulta);
        }
    }

    public void exibirConsulta(Consulta consulta) {
        System.out.println("\n----------------------------");
        System.out.println(consulta);
    }
}
