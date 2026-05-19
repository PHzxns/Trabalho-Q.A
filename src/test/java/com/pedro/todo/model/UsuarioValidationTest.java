package com.pedro.todo.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void usuarioValido_NaoDeveTerViolacoes() {
        Usuario usuario = Usuario.builder()
                .nome("Pedro Moreira")
                .email("pedro@email.com")
                .senha("senha123")
                .build();

        Set<ConstraintViolation<Usuario>> violations = validator.validate(usuario);
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "ab"})
    void nomeInvalido_DeveTerViolacoes(String nomeInvalido) {
        Usuario usuario = Usuario.builder()
                .nome(nomeInvalido)
                .email("pedro@email.com")
                .senha("senha123")
                .build();

        Set<ConstraintViolation<Usuario>> violations = validator.validate(usuario);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("nome é obrigatório") || msg.contains("nome deve ter entre"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "pedro", "pedro@", "@email.com", "pedro.com"})
    void emailInvalido_DeveTerViolacoes(String emailInvalido) {
        Usuario usuario = Usuario.builder()
                .nome("Pedro Moreira")
                .email(emailInvalido)
                .senha("senha123")
                .build();

        Set<ConstraintViolation<Usuario>> violations = validator.validate(usuario);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("e-mail é obrigatório") || msg.contains("e-mail deve ser válido"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "12345"})
    void senhaInvalida_DeveTerViolacoes(String senhaInvalida) {
        Usuario usuario = Usuario.builder()
                .nome("Pedro Moreira")
                .email("pedro@email.com")
                .senha(senhaInvalida)
                .build();

        Set<ConstraintViolation<Usuario>> violations = validator.validate(usuario);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("senha é obrigatória") || msg.contains("senha deve ter no mínimo"));
    }
}
