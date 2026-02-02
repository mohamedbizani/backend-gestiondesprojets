package com.example.projecttask.service;


import com.example.projecttask.entity.Project;
import com.example.projecttask.entity.Task;
import com.example.projecttask.entity.TaskStatus;
import com.example.projecttask.repository.ProjectRepository;
import com.example.projecttask.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    public List<Task> findByProjectId(Long projectId) {
        // Vérifie que le projet existe
        projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet non trouvé"));
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> findByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    public Task findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tâche non trouvée avec l'id : " + id));
    }

    @Transactional
    public Task create(Long projectId, Task task) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet non trouvé"));

        task.setProject(project);
        project.addTask(task);   // synchronise la relation bidirectionnelle

        return taskRepository.save(task);
    }

    @Transactional
    public Task update(Long id, Task updatedTask) {
        Task existing = findById(id);

        existing.setTitle(updatedTask.getTitle());
        existing.setStatus(updatedTask.getStatus());
        existing.setDueDate(updatedTask.getDueDate());

        // On ne change PAS le projet d'une tâche ici (sinon il faudrait une logique séparée)

        return taskRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Task task = findById(id);
        Project project = task.getProject();
        if (project != null) {
            project.removeTask(task);   // synchronise la relation bidirectionnelle
        }
        taskRepository.delete(task);
    }
}
