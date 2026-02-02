package com.example.projecttask.controller;

import com.example.projecttask.entity.Task;
import com.example.projecttask.entity.TaskStatus;
import com.example.projecttask.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class TaskController {

    private final TaskService taskService;

    // Une seule méthode pour /api/tasks (avec ou sans filtre status)
    @GetMapping("/tasks")
    public List<Task> getTasks(
            @RequestParam(required = false) TaskStatus status) {
        if (status != null) {
            return taskService.findByStatus(status);
        }
        return taskService.findAll();
    }

    // Tâches d'un projet spécifique
    @GetMapping("/projects/{projectId}/tasks")
    public List<Task> getTasksByProject(@PathVariable Long projectId) {
        return taskService.findByProjectId(projectId);
    }

    // Créer une tâche dans un projet
    @PostMapping("/projects/{projectId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public Task createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody Task task) {
        return taskService.create(projectId, task);
    }

    // Modifier une tâche
    @PutMapping("/tasks/{id}")
    public Task updateTask(
            @PathVariable Long id,
            @Valid @RequestBody Task task) {
        return taskService.update(id, task);
    }

    // Supprimer une tâche
    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        taskService.delete(id);
    }
}