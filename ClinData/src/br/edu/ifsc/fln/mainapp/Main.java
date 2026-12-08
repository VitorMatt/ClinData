package br.edu.ifsc.fln.mainapp;

import br.edu.ifsc.fln.controller.CadastroPaciente;
import br.edu.ifsc.fln.controller.CadastroProfissional;
import br.edu.ifsc.fln.controller.GerenciadorAgendamento;
import br.edu.ifsc.fln.controller.GerenciadorConsulta;
import br.edu.ifsc.fln.controller.GerenciadorProcedimento;
import br.edu.ifsc.fln.controller.MenuUsuario;
import br.edu.ifsc.fln.controller.Usuarios;
import br.edu.ifsc.fln.util.Conexao;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner read = new Scanner(System.in);

        Usuarios usuarios = new Usuarios();

        CadastroProfissional cadastroProfissional = new CadastroProfissional(usuarios, read);
        CadastroPaciente cadastroPaciente = new CadastroPaciente(usuarios, read);

        GerenciadorAgendamento gerenciadorAgendamento = new GerenciadorAgendamento(usuarios, read);
        GerenciadorConsulta gerenciadorConsulta = new GerenciadorConsulta(gerenciadorAgendamento, read);
        GerenciadorProcedimento gerenciadorProcedimento = new GerenciadorProcedimento(read, gerenciadorConsulta);

        MenuUsuario menu = new MenuUsuario(
                usuarios,
                read,
                cadastroProfissional,
                cadastroPaciente,
                gerenciadorAgendamento,
                gerenciadorConsulta,
                gerenciadorProcedimento
        );

        menu.inicializarMenu();

        Conexao.fechar();
        read.close();
    }
}
