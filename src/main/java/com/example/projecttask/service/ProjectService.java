package com.example.projecttask.service;
import com.example.projecttask.entity.Project;
import com.example.projecttask.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet non trouvé avec l'id : " + id));
    }

    @Transactional
    public Project create(Project project) {
        // createdAt est déjà initialisé dans l'entité
        return projectRepository.save(project);
    }

    @Transactional
    public Project update(Long id, Project updatedProject) {
        Project existing = findById(id);

        existing.setName(updatedProject.getName());
        existing.setDescription(updatedProject.getDescription());

        // Note : on ne touche PAS aux tâches ici (pas de remplacement de la liste)
        // Si on veut permettre de modifier les tâches, il faudrait une logique plus complexe

        return projectRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Project project = findById(id);
        projectRepository.delete(project);
        // Les tâches sont supprimées automatiquement grâce à cascade = CascadeType.ALL
    }
}
