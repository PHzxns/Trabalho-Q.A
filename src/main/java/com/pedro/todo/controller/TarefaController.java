package com.pedro.todo.controller;

import com.pedro.todo.model.PrioridadeTarefa;
import com.pedro.todo.model.StatusTarefa;
import com.pedro.todo.model.Tarefa;
import com.pedro.todo.service.TarefaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/tarefas")
@RequiredArgsConstructor
public class TarefaController {

    private final TarefaService tarefaService;

    @GetMapping
    public String listarTarefas(
            @RequestParam(value = "status", required = false) StatusTarefa status,
            @RequestParam(value = "prioridade", required = false) PrioridadeTarefa prioridade,
            Model model,
            Principal principal) {
        
        String email = principal.getName();
        List<Tarefa> tarefas;

        if (status != null) {
            tarefas = tarefaService.listarPorStatus(email, status);
        } else if (prioridade != null) {
            tarefas = tarefaService.listarPorPrioridade(email, prioridade);
        } else {
            tarefas = tarefaService.listarTodas(email);
        }

        model.addAttribute("tarefas", tarefas);
        model.addAttribute("statusOptions", StatusTarefa.values());
        model.addAttribute("prioridadeOptions", PrioridadeTarefa.values());
        model.addAttribute("statusFiltro", status);
        model.addAttribute("prioridadeFiltro", prioridade);
        model.addAttribute("usuarioEmail", email);
        return "tarefas";
    }

    @GetMapping("/nova")
    public String exibirFormularioNovaTarefa(Model model) {
        model.addAttribute("tarefa", new Tarefa());
        model.addAttribute("statusOptions", StatusTarefa.values());
        model.addAttribute("prioridadeOptions", PrioridadeTarefa.values());
        return "tarefa-form";
    }

    @PostMapping("/nova")
    public String criarTarefa(@Valid @ModelAttribute("tarefa") Tarefa tarefa, BindingResult result, Principal principal, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statusOptions", StatusTarefa.values());
            model.addAttribute("prioridadeOptions", PrioridadeTarefa.values());
            return "tarefa-form";
        }
        
        tarefaService.salvar(tarefa, principal.getName());
        return "redirect:/tarefas";
    }

    @GetMapping("/editar/{id}")
    public String exibirFormularioEditarTarefa(@PathVariable("id") String id, Model model, Principal principal) {
        try {
            Tarefa tarefa = tarefaService.buscarPorId(id, principal.getName());
            model.addAttribute("tarefa", tarefa);
            model.addAttribute("statusOptions", StatusTarefa.values());
            model.addAttribute("prioridadeOptions", PrioridadeTarefa.values());
            return "tarefa-form";
        } catch (Exception e) {
            return "redirect:/tarefas?error=" + e.getMessage();
        }
    }

    @PostMapping("/editar/{id}")
    public String editarTarefa(@PathVariable("id") String id, @Valid @ModelAttribute("tarefa") Tarefa tarefa, BindingResult result, Principal principal, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statusOptions", StatusTarefa.values());
            model.addAttribute("prioridadeOptions", PrioridadeTarefa.values());
            return "tarefa-form";
        }

        try {
            // Garante que o ID da URL seja mantido
            tarefa.setId(id);
            tarefaService.salvar(tarefa, principal.getName());
            return "redirect:/tarefas";
        } catch (Exception e) {
            return "redirect:/tarefas?error=" + e.getMessage();
        }
    }

    @PostMapping("/deletar/{id}")
    public String deletarTarefa(@PathVariable("id") String id, Principal principal) {
        try {
            tarefaService.deletar(id, principal.getName());
        } catch (Exception e) {
            return "redirect:/tarefas?error=" + e.getMessage();
        }
        return "redirect:/tarefas";
    }

    @PostMapping("/alterar-status/{id}")
    public String alterarStatusTarefa(
            @PathVariable("id") String id,
            @RequestParam("status") StatusTarefa status,
            Principal principal) {
        try {
            tarefaService.alterarStatus(id, status, principal.getName());
        } catch (Exception e) {
            return "redirect:/tarefas?error=" + e.getMessage();
        }
        return "redirect:/tarefas";
    }
}
