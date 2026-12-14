package com.example.demo.service.project;

import com.example.demo.dto.ProjectDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.Project;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.request.ProjectRequest;
import com.example.demo.request.ProjectUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService implements IProjectService {

    private final ProjectRepository projectRepository;
    private final ModelMapper modelMapper;

    @Override
    public ProjectDto addProject(ProjectRequest request) {
        if (projectRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Project with name " + request.getName() + " already exists");
        }

        Project project = new Project();
        project.setName(request.getName());
        project.setActive(true);

        return toProjectDto(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDto getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (!project.isActive()) {
            throw new ResourceNotFoundException("Project is not active");
        }
        return toProjectDto(project);
    }

    @Override
    public ProjectDto getProjectByName(String name) {
        Project project = projectRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (!project.isActive()) {
            throw new ResourceNotFoundException("Project is not active");
        }
        return toProjectDto(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDto> getAllProjects() {
        return convertAllProjectsToDto(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDto> getAllActiveProjects() {
        return convertAllProjectsToDto(
                projectRepository.findAll()
                        .stream()
                        .filter(Project::isActive)
                        .toList()
        );
    }

    @Override
    public ProjectDto updateProject(Long id, ProjectUpdateRequest request) {
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (!existingProject.isActive()) {
            throw new ResourceNotFoundException("Project is not active");
        }

        if (!existingProject.getName().equals(request.getName()) &&
                projectRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Project with name " + request.getName() + " already exists");
        }

        existingProject.setName(request.getName());

        return toProjectDto(projectRepository.save(existingProject));
    }

    @Override
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        projectRepository.delete(project);
    }

    @Override
    public void inActiveProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (!project.isActive()) {
            throw new ResourceNotFoundException("Project is already not active");
        }
        project.setActive(false);
        projectRepository.save(project);
    }

    @Override
    public void activeProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (project.isActive()) {
            throw new AlreadyExistsException("Project is already active");
        }
        project.setActive(true);
        projectRepository.save(project);
    }

    @Override
    public ProjectDto toProjectDto(Project project) {
        return modelMapper.map(project, ProjectDto.class);
    }

    @Override
    public List<ProjectDto> convertAllProjectsToDto(List<Project> projects) {
        return projects.stream()
                .map(this::toProjectDto)
                .toList();
    }
}