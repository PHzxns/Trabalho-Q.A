package com.pedro.todo.service;

import com.pedro.todo.model.PrioridadeTarefa;
import com.pedro.todo.model.StatusTarefa;
import com.pedro.todo.model.Tarefa;
import com.pedro.todo.model.Usuario;
import com.pedro.todo.repository.TarefaRepository;
import com.pedro.todo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;

    private Usuario obterUsuario(String emailUsuario) {
        return usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com o e-mail: " + emailUsuario));
    }

    public List<Tarefa> listarTodas(String emailUsuario) {
        Usuario usuario = obterUsuario(emailUsuario);
        return tarefaRepository.findByUsuarioId(usuario.getId());
    }

    public List<Tarefa> listarPorStatus(String emailUsuario, StatusTarefa status) {
        Usuario usuario = obterUsuario(emailUsuario);
        return tarefaRepository.findByUsuarioIdAndStatus(usuario.getId(), status);
    }

    public List<Tarefa> listarPorPrioridade(String emailUsuario, PrioridadeTarefa prioridade) {
        Usuario usuario = obterUsuario(emailUsuario);
        return tarefaRepository.findByUsuarioIdAndPrioridade(usuario.getId(), prioridade);
    }

    public Tarefa buscarPorId(String id, String emailUsuario) {
        Usuario usuario = obterUsuario(emailUsuario);
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada com o ID: " + id));

        if (!tarefa.getUsuarioId().equals(usuario.getId())) {
            throw new AccessDeniedException("Você não tem permissão para acessar esta tarefa.");
        }

        return tarefa;
    }

    public Tarefa salvar(Tarefa tarefa, String emailUsuario) {
        Usuario usuario = obterUsuario(emailUsuario);
        tarefa.setUsuarioId(usuario.getId());
        return tarefaRepository.save(tarefa);
    }

    public void deletar(String id, String emailUsuario) {
        Tarefa tarefa = buscarPorId(id, emailUsuario);
        tarefaRepository.delete(tarefa);
    }

    public Tarefa alterarStatus(String id, StatusTarefa status, String emailUsuario) {
        Tarefa tarefa = buscarPorId(id, emailUsuario);
        tarefa.setStatus(status);
        return tarefaRepository.save(tarefa);
    }
}
