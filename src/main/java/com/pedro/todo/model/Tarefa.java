package com.pedro.todo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "tarefas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarefa {

    @Id
    private String id;

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
    private String titulo;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
    private String descricao;

    @NotNull(message = "O status da tarefa é obrigatório")
    private StatusTarefa status;

    @NotNull(message = "A prioridade da tarefa é obrigatória")
    private PrioridadeTarefa prioridade;

    private LocalDate dataLimite;

    @Builder.Default
    private LocalDateTime dataCriacao = LocalDateTime.now();

    private List<String> tags;

    private String usuarioId;
}
