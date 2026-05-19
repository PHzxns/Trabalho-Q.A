package com.pedro.todo.repository;

import com.pedro.todo.model.Tarefa;
import com.pedro.todo.model.StatusTarefa;
import com.pedro.todo.model.PrioridadeTarefa;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TarefaRepository extends MongoRepository<Tarefa, String> {
    List<Tarefa> findByUsuarioId(String usuarioId);
    List<Tarefa> findByUsuarioIdAndStatus(String usuarioId, StatusTarefa status);
    List<Tarefa> findByUsuarioIdAndPrioridade(String usuarioId, PrioridadeTarefa prioridade);
}
