package com.pedro.todo.controller;

import com.pedro.todo.BaseIntegrationTest;
import com.pedro.todo.model.PrioridadeTarefa;
import com.pedro.todo.model.StatusTarefa;
import com.pedro.todo.model.Tarefa;
import com.pedro.todo.model.Usuario;
import com.pedro.todo.repository.TarefaRepository;
import com.pedro.todo.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class TarefaControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TarefaRepository tarefaRepository;

    private Usuario user1;
    private Usuario user2;

    @BeforeEach
    void setUp() {
        user1 = Usuario.builder()
                .nome("User Um")
                .email("user1@email.com")
                .senha("senha123")
                .roles(Set.of("ROLE_USER"))
                .build();
        usuarioRepository.save(user1);

        user2 = Usuario.builder()
                .nome("User Dois")
                .email("user2@email.com")
                .senha("senha123")
                .roles(Set.of("ROLE_USER"))
                .build();
        usuarioRepository.save(user2);
    }

    @Test
    void listarTarefas_SemAutenticacao_DeveRedirecionarParaLogin() throws Exception {
        mockMvc.perform(get("/tarefas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void listarTarefas_ComAutenticacao_DeveRetornarTarefasApenasDoUsuario() throws Exception {
        Tarefa t1 = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user1.getId()).build();
        Tarefa t2 = Tarefa.builder().titulo("T2").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user2.getId()).build();
        tarefaRepository.saveAll(List.of(t1, t2));

        mockMvc.perform(get("/tarefas").with(user("user1@email.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefas"))
                .andExpect(model().attributeExists("tarefas"))
                .andExpect(model().attribute("usuarioEmail", "user1@email.com"));

        // Valida que apenas a tarefa de user1 esta presente na lista no modelo
        List<?> tarefasRetornadas = (List<?>) mockMvc.perform(get("/tarefas").with(user("user1@email.com")))
                .andReturn().getModelAndView().getModel().get("tarefas");

        assertThat(tarefasRetornadas).hasSize(1);
        Tarefa ret = (Tarefa) tarefasRetornadas.get(0);
        assertThat(ret.getTitulo()).isEqualTo("T1");
        assertThat(ret.getUsuarioId()).isEqualTo(user1.getId());
    }

    @Test
    void exibirFormularioNovaTarefa_ComAutenticacao_DeveRetornar200() throws Exception {
        mockMvc.perform(get("/tarefas/nova").with(user("user1@email.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa-form"))
                .andExpect(model().attributeExists("tarefa"));
    }

    @Test
    void criarTarefa_ComDadosValidos_DeveSalvarERedirecionar() throws Exception {
        mockMvc.perform(post("/tarefas/nova")
                        .param("titulo", "Nova Tarefa Integrada")
                        .param("descricao", "Minha descricao de teste")
                        .param("status", "PENDENTE")
                        .param("prioridade", "MEDIA")
                        .with(user("user1@email.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"));

        List<Tarefa> tarefas = tarefaRepository.findByUsuarioId(user1.getId());
        assertThat(tarefas).hasSize(1);
        assertThat(tarefas.get(0).getTitulo()).isEqualTo("Nova Tarefa Integrada");
        assertThat(tarefas.get(0).getUsuarioId()).isEqualTo(user1.getId());
    }

    @Test
    void exibirFormularioEditarTarefa_QuandoDono_DeveRetornar200() throws Exception {
        Tarefa t = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user1.getId()).build();
        tarefaRepository.save(t);

        mockMvc.perform(get("/tarefas/editar/{id}", t.getId()).with(user("user1@email.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("tarefa-form"))
                .andExpect(model().attributeExists("tarefa"));
    }

    @Test
    void exibirFormularioEditarTarefa_QuandoNaoDono_DeveRedirecionarComErro() throws Exception {
        Tarefa t = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user2.getId()).build();
        tarefaRepository.save(t);

        mockMvc.perform(get("/tarefas/editar/{id}", t.getId()).with(user("user1@email.com")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tarefas?error=*"));
    }

    @Test
    void editarTarefa_QuandoDono_DeveAtualizarERedirecionar() throws Exception {
        Tarefa t = Tarefa.builder().titulo("Original").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user1.getId()).build();
        tarefaRepository.save(t);

        mockMvc.perform(post("/tarefas/editar/{id}", t.getId())
                        .param("titulo", "Atualizado")
                        .param("status", "EM_ANDAMENTO")
                        .param("prioridade", "ALTA")
                        .with(user("user1@email.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"));

        Tarefa atualizada = tarefaRepository.findById(t.getId()).orElse(null);
        assertThat(atualizada).isNotNull();
        assertThat(atualizada.getTitulo()).isEqualTo("Atualizado");
        assertThat(atualizada.getStatus()).isEqualTo(StatusTarefa.EM_ANDAMENTO);
    }

    @Test
    void deletarTarefa_QuandoDono_DeveDeletarERedirecionar() throws Exception {
        Tarefa t = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user1.getId()).build();
        tarefaRepository.save(t);

        mockMvc.perform(post("/tarefas/deletar/{id}", t.getId())
                        .with(user("user1@email.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"));

        assertThat(tarefaRepository.findById(t.getId())).isEmpty();
    }

    @Test
    void deletarTarefa_QuandoNaoDono_DeveRedirecionarComErro() throws Exception {
        Tarefa t = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user2.getId()).build();
        tarefaRepository.save(t);

        mockMvc.perform(post("/tarefas/deletar/{id}", t.getId())
                        .with(user("user1@email.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tarefas?error=*"));

        assertThat(tarefaRepository.findById(t.getId())).isPresent();
    }

    @Test
    void alterarStatusTarefa_QuandoDono_DeveAlterarStatusERedirecionar() throws Exception {
        Tarefa t = Tarefa.builder().titulo("T1").status(StatusTarefa.PENDENTE).prioridade(PrioridadeTarefa.BAIXA).usuarioId(user1.getId()).build();
        tarefaRepository.save(t);

        mockMvc.perform(post("/tarefas/alterar-status/{id}", t.getId())
                        .param("status", "CONCLUIDA")
                        .with(user("user1@email.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tarefas"));

        Tarefa atualizada = tarefaRepository.findById(t.getId()).orElse(null);
        assertThat(atualizada).isNotNull();
        assertThat(atualizada.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
    }
}
