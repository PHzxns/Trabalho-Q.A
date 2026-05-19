package com.pedro.todo.service;

import com.pedro.todo.BaseIntegrationTest;
import com.pedro.todo.model.PrioridadeTarefa;
import com.pedro.todo.model.StatusTarefa;
import com.pedro.todo.model.Tarefa;
import com.pedro.todo.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TarefaServiceTest extends BaseIntegrationTest {

    @Autowired
    private TarefaService tarefaService;

    @Autowired
    private UsuarioService usuarioService;

    private Usuario user1;
    private Usuario user2;

    @BeforeEach
    void setUp() {
        user1 = usuarioService.registrar(Usuario.builder()
                .nome("User Um")
                .email("user1@email.com")
                .senha("senha123")
                .build());

        user2 = usuarioService.registrar(Usuario.builder()
                .nome("User Dois")
                .email("user2@email.com")
                .senha("senha123")
                .build());
    }

    @Test
    void salvar_DeveAssociarTarefaAoUsuarioCorreto() {
        Tarefa tarefa = Tarefa.builder()
                .titulo("Tarefa Teste")
                .descricao("Desc")
                .status(StatusTarefa.PENDENTE)
                .prioridade(PrioridadeTarefa.MEDIA)
                .dataLimite(LocalDate.now().plusDays(1))
                .build();

        Tarefa salva = tarefaService.salvar(tarefa, "user1@email.com");

        assertThat(salva.getId()).isNotNull();
        assertThat(salva.getUsuarioId()).isEqualTo(user1.getId());
    }

    @Test
    void listarTodas_DeveRetornarApenasTarefasDoUsuarioAutenticado() {
        Tarefa t1 = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).build();
        Tarefa t2 = Tarefa.builder().titulo("T2").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).build();
        Tarefa t3 = Tarefa.builder().titulo("T3").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).build();

        tarefaService.salvar(t1, "user1@email.com");
        tarefaService.salvar(t2, "user1@email.com");
        // Salva t3 para user2
        tarefaService.salvar(t3, "user2@email.com");

        List<Tarefa> tarefasUser1 = tarefaService.listarTodas("user1@email.com");
        List<Tarefa> tarefasUser2 = tarefaService.listarTodas("user2@email.com");

        assertThat(tarefasUser1).hasSize(2).extracting(Tarefa::getTitulo).containsExactlyInAnyOrder("T1", "T2");
        assertThat(tarefasUser2).hasSize(1).extracting(Tarefa::getTitulo).containsExactly("T3");
    }

    @Test
    void listarPorStatus_DeveFiltrarCorretamente() {
        Tarefa t1 = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).build();
        Tarefa t2 = Tarefa.builder().titulo("T2").status(StatusTarefa.EM_ANDAMENTO).prioridade(PrioridadeTarefa.BAIXA).build();

        tarefaService.salvar(t1, "user1@email.com");
        tarefaService.salvar(t2, "user1@email.com");

        List<Tarefa> pendentes = tarefaService.listarPorStatus("user1@email.com", StatusTarefa.PENDENTE);
        List<Tarefa> emAndamento = tarefaService.listarPorStatus("user1@email.com", StatusTarefa.EM_ANDAMENTO);

        assertThat(pendentes).hasSize(1).extracting(Tarefa::getTitulo).containsExactly("T1");
        assertThat(emAndamento).hasSize(1).extracting(Tarefa::getTitulo).containsExactly("T2");
    }

    @Test
    void listarPorPrioridade_DeveFiltrarCorretamente() {
        Tarefa t1 = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).build();
        Tarefa t2 = Tarefa.builder().titulo("T2").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.ALTA).build();

        tarefaService.salvar(t1, "user1@email.com");
        tarefaService.salvar(t2, "user1@email.com");

        List<Tarefa> baixas = tarefaService.listarPorPrioridade("user1@email.com", PrioridadeTarefa.BAIXA);
        List<Tarefa> altas = tarefaService.listarPorPrioridade("user1@email.com", PrioridadeTarefa.ALTA);

        assertThat(baixas).hasSize(1).extracting(Tarefa::getTitulo).containsExactly("T1");
        assertThat(altas).hasSize(1).extracting(Tarefa::getTitulo).containsExactly("T2");
    }

    @Test
    void buscarPorId_DeveRetornarTarefaQuandoForDono() {
        Tarefa t = Tarefa.builder().titulo("T").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.MEDIA).build();
        Tarefa salva = tarefaService.salvar(t, "user1@email.com");

        Tarefa encontrada = tarefaService.buscarPorId(salva.getId(), "user1@email.com");
        assertThat(encontrada).isNotNull();
        assertThat(encontrada.getTitulo()).isEqualTo("T");
    }

    @Test
    void buscarPorId_DeveLancarExcecaoQuandoNaoForDono() {
        Tarefa t = Tarefa.builder().titulo("T").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.MEDIA).build();
        Tarefa salva = tarefaService.salvar(t, "user1@email.com");

        assertThatThrownBy(() -> tarefaService.buscarPorId(salva.getId(), "user2@email.com"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Você não tem permissão para acessar esta tarefa.");
    }

    @Test
    void deletar_DeveRemoverTarefaQuandoForDono() {
        Tarefa t = Tarefa.builder().titulo("T").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.MEDIA).build();
        Tarefa salva = tarefaService.salvar(t, "user1@email.com");

        tarefaService.deletar(salva.getId(), "user1@email.com");

        List<Tarefa> tarefas = tarefaService.listarTodas("user1@email.com");
        assertThat(tarefas).isEmpty();
    }

    @Test
    void deletar_DeveLancarExcecaoQuandoNaoForDono() {
        Tarefa t = Tarefa.builder().titulo("T").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.MEDIA).build();
        Tarefa salva = tarefaService.salvar(t, "user1@email.com");

        assertThatThrownBy(() -> tarefaService.deletar(salva.getId(), "user2@email.com"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void alterarStatus_DeveAtualizarStatusQuandoForDono() {
        Tarefa t = Tarefa.builder().titulo("T").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.MEDIA).build();
        Tarefa salva = tarefaService.salvar(t, "user1@email.com");

        Tarefa atualizada = tarefaService.alterarStatus(salva.getId(), StatusTarefa.CONCLUIDA, "user1@email.com");

        assertThat(atualizada.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
    }

    @Test
    void alterarStatus_DeveLancarExcecaoQuandoNaoForDono() {
        Tarefa t = Tarefa.builder().titulo("T").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.MEDIA).build();
        Tarefa salva = tarefaService.salvar(t, "user1@email.com");

        assertThatThrownBy(() -> tarefaService.alterarStatus(salva.getId(), StatusTarefa.CONCLUIDA, "user2@email.com"))
                .isInstanceOf(AccessDeniedException.class);
    }
}
