package com.pedro.todo.service;

import com.pedro.todo.BaseIntegrationTest;
import com.pedro.todo.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioServiceTest extends BaseIntegrationTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registrar_DeveSalvarUsuarioComSenhaCriptografadaERoleUser() {
        Usuario usuario = Usuario.builder()
                .nome("Pedro Moreira")
                .email("pedro@email.com")
                .senha("senha123")
                .build();

        Usuario salvo = usuarioService.registrar(usuario);

        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getNome()).isEqualTo("Pedro Moreira");
        assertThat(salvo.getEmail()).isEqualTo("pedro@email.com");
        // Valida que a senha está criptografada
        assertThat(salvo.getSenha()).isNotEqualTo("senha123");
        assertThat(passwordEncoder.matches("senha123", salvo.getSenha())).isTrue();
        assertThat(salvo.getRoles()).containsExactly("ROLE_USER");
    }

    @Test
    void registrar_DeveLancarExcecaoQuandoEmailJaExiste() {
        Usuario usuario1 = Usuario.builder()
                .nome("Usuario 1")
                .email("duplicado@email.com")
                .senha("senha123")
                .build();
        usuarioService.registrar(usuario1);

        Usuario usuario2 = Usuario.builder()
                .nome("Usuario 2")
                .email("duplicado@email.com")
                .senha("senha456")
                .build();

        assertThatThrownBy(() -> usuarioService.registrar(usuario2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Já existe um usuário cadastrado com este e-mail.");
    }

    @Test
    void loadUserByUsername_DeveRetornarUserDetailsCorreto() {
        Usuario usuario = Usuario.builder()
                .nome("Carlos")
                .email("carlos@email.com")
                .senha("senha123")
                .build();
        usuarioService.registrar(usuario);

        UserDetails userDetails = usuarioService.loadUserByUsername("carlos@email.com");

        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo("carlos@email.com");
        assertThat(passwordEncoder.matches("senha123", userDetails.getPassword())).isTrue();
        assertThat(userDetails.getAuthorities()).hasSize(1);
        assertThat(userDetails.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_USER");
    }

    @Test
    void loadUserByUsername_DeveLancarExcecaoQuandoUsuarioNaoExiste() {
        assertThatThrownBy(() -> usuarioService.loadUserByUsername("inexistente@email.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado com o e-mail: inexistente@email.com");
    }

    @Test
    void buscarPorEmail_DeveRetornarUsuarioCorreto() {
        Usuario usuario = Usuario.builder()
                .nome("Maria")
                .email("maria@email.com")
                .senha("senha123")
                .build();
        usuarioService.registrar(usuario);

        Optional<Usuario> encontrado = usuarioService.buscarPorEmail("maria@email.com");

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Maria");

        Optional<Usuario> naoEncontrado = usuarioService.buscarPorEmail("vazio@email.com");
        assertThat(naoEncontrado).isEmpty();
    }
}
