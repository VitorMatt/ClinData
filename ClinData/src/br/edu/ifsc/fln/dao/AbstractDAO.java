package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.util.Conexao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public abstract class AbstractDAO<T> implements CrudDAO<T> {

    protected static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    protected Connection getConnection() throws SQLException {
        return Conexao.getConnection();
    }

    protected void tratarErro(String acao, SQLException e) {

        if (e instanceof SQLIntegrityConstraintViolationException) {
            System.out.println("Não foi possível " + acao + ": o registro já existe (CPF/e-mail repetido) "
                    + "ou está ligado a outros dados (consultas, agendamentos...).");
        } else {
            System.out.println("Erro no banco de dados ao " + acao + ": " + e.getMessage());
        }
    }

    protected static String horaParaTexto(LocalTime horario) {
        return horario == null ? null : horario.format(FORMATO_HORA);
    }

    protected static LocalTime textoParaHora(String texto) {
        return texto == null ? null : LocalTime.parse(texto, FORMATO_HORA);
    }

    protected static int booleanParaInt(Boolean valor) {
        return Boolean.TRUE.equals(valor) ? 1 : 0;
    }
}