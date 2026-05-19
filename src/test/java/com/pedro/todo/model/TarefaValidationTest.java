package com.pedro.todo.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TarefaValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void tarefaValida_NaoDeveTerViolacoes() {
        Tarefa tarefa = Tarefa.builder()
                .titulo("Tarefa Valida")
                .descricao("Minha descricao")
                .status(StatusTarefa.PENDENTE)
                .prioridade(PrioridadeTarefa.MEDIA)
                .build();

        Set<ConstraintViolation<Tarefa>> violations = validator.validate(tarefa);
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void tituloInvalido_DeveTerViolacoes(String tituloInvalido) {
        Tarefa tarefa = Tarefa.builder()
                .titulo(tituloInvalido)
                .status(StatusTarefa.PENDENTE)
                .prioridade(PrioridadeTarefa.MEDIA)
                .build();

        Set<ConstraintViolation<Tarefa>> violations = validator.validate(tarefa);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("título é obrigatório"));
    }

    @Test
    void tituloMuitoLongo_DeveTerViolacoes() {
        String tituloLongo = "a".repeat(151);
        Tarefa tarefa = Tarefa.builder()
                .titulo(tituloLongo)
                .status(StatusTarefa.PENDENTE)
                .prioridade(PrioridadeTarefa.MEDIA)
                .build();

        Set<ConstraintViolation<Tarefa>> violations = validator.validate(tarefa);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("título deve ter no máximo 150 caracteres"));
    }

    @Test
    void statusNulo_DeveTerViolacoes() {
        Tarefa tarefa = Tarefa.builder()
                .titulo("Título")
                .status(null)
                .prioridade(PrioridadeTarefa.MEDIA)
                .build();

        Set<ConstraintViolation<Tarefa>> violations = validator.validate(tarefa);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("status da tarefa é obrigatório"));
    }

    @Test
    void prioridadeNula_DeveTerViolacoes() {
        Tarefa tarefa = Tarefa.builder()
                .titulo("Título")
                .status(StatusTarefa.PENDENTE)
                .prioridade(null)
                .build();

        Set<ConstraintViolation<Tarefa>> violations = validator.validate(tarefa);
        assertThat(violations).isNotEmpty();
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .anyMatch(msg -> msg.contains("prioridade da tarefa é obrigatória"));
    }
}
