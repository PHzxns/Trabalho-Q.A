package com.pedro.todo.controller;

import com.pedro.todo.BaseIntegrationTest;
import com.pedro.todo.model.Usuario;
import com.pedro.todo.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class AuthControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void exibirFormularioLogin_DeveRetornar200ETemplateLogin() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void exibirFormularioCadastro_DeveRetornar200ETemplateRegister() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("usuario"));
    }

    @Test
    void registrarUsuario_ComDadosValidos_DeveSalvarNoBancoERedirecionar() throws Exception {
        mockMvc.perform(post("/register")
                        .param("nome", "Pedro Moreira")
                        .param("email", "pedro@email.com")
                        .param("senha", "senha123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        // Verifica no banco de dados real
        Usuario salvo = usuarioRepository.findByEmail("pedro@email.com").orElse(null);
        assertThat(salvo).isNotNull();
        assertThat(salvo.getNome()).isEqualTo("Pedro Moreira");
    }

    @Test
    void registrarUsuario_ComDadosInvalidos_DeveRetornarFormComErros() throws Exception {
        mockMvc.perform(post("/register")
                        .param("nome", "Pe") // Menor que 3 caracteres
                        .param("email", "email-invalido") // Formato invalido
                        .param("senha", "12") // Menor que 6
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().hasErrors());

        assertThat(usuarioRepository.findAll()).isEmpty();
    }

    @Test
    void registrarUsuario_ComEmailDuplicado_DeveRetornarErroValidacao() throws Exception {
        // Salva usuario ja existente
        Usuario existente = Usuario.builder()
                .nome("Usuario Existente")
                .email("existente@email.com")
                .senha("senha123")
                .build();
        usuarioRepository.save(existente);

        mockMvc.perform(post("/register")
                        .param("nome", "Pedro Moreira")
                        .param("email", "existente@email.com") // Email ja em uso
                        .param("senha", "senha123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("usuario", "email"));
    }
}
