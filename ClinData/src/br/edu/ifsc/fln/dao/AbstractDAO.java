package br.edu.ifsc.fln.dao;

import br.edu.ifsc.fln.util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractDAO<T> implements CrudDAO<T> {

    protected static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    protected abstract String getTabela();

    protected abstract String getColunaId();

    protected abstract T mapear(ResultSet rs) throws SQLException;

    private static final Map<String, Object> CACHE = new HashMap<>();

    @Override
    public T buscar(int id) {

        String chave = getTabela() + "#" + id;

        if (CACHE.containsKey(chave)) {
            return (T) CACHE.get(chave);
        }

        String sql = "SELECT * FROM " + getTabela() + " WHERE " + getColunaId() + " = ?";
        T objeto = buscarUm(sql, id);

        if (objeto != null) {
            CACHE.put(chave, objeto);
        }
        return objeto;
    }

    @Override
    public List<T> listar() {
        String sql = "SELECT * FROM " + getTabela() + " ORDER BY " + getColunaId();
        return buscarVarios(sql);
    }

    @Override
    public boolean excluir(int id) {
        String sql = "DELETE FROM " + getTabela() + " WHERE " + getColunaId() + " = ?";
        return executar(sql, id) > 0;
    }

    protected Connection getConnection() throws SQLException {
        return Conexao.getConnection();
    }

    protected T buscarUm(String sql, Object... parametros) {
        List<T> resultado = buscarVarios(sql, parametros);
        return resultado.isEmpty() ? null : resultado.get(0);
    }

    protected List<T> buscarVarios(String sql, Object... parametros) {

        List<T> lista = new ArrayList<>();

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            preencherParametros(stmt, parametros);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            tratarErro("consultar", e);
        }

        return lista;
    }

    protected int executar(String sql, Object... parametros) {

        CACHE.clear();

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {

            preencherParametros(stmt, parametros);
            return stmt.executeUpdate();

        } catch (SQLException e) {
            tratarErro("gravar", e);
            return 0;
        }
    }

    protected int inserirRetornandoId(String sql, Object... parametros) {

        CACHE.clear();

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, parametros);
            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }

        } catch (SQLException e) {
            tratarErro("inserir", e);
        }

        return -1;
    }

    private void preencherParametros(PreparedStatement stmt, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            stmt.setObject(i + 1, parametros[i]);
        }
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
