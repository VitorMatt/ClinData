package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.dao.UnidadeClinicaDAO;
import br.edu.ifsc.fln.model.UnidadeClinica;

public class UnidadesClinicas {

    private final UnidadeClinicaDAO unidadeClinicaDAO = new UnidadeClinicaDAO();

    public String listarUnidades() {

        StringBuilder texto = new StringBuilder();

        for (UnidadeClinica unidade : unidadeClinicaDAO.listar()) {
            texto.append(unidade.resumo()).append("\n");
        }

        return texto.toString();
    }

    public UnidadeClinica getUnidade(int id) {

        UnidadeClinica unidade = unidadeClinicaDAO.buscar(id);

        if (unidade == null) {
            System.out.println("Unidade clínica não encontrada!");
        }

        return unidade;
    }
}
