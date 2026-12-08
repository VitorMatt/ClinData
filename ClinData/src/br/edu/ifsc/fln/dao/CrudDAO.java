package br.edu.ifsc.fln.dao;

import java.util.List;

public interface CrudDAO<T> {

    boolean inserir(T objeto);

    T buscar(int id);

    List<T> listar();

    boolean atualizar(T objeto);

    boolean excluir(int id);
}
