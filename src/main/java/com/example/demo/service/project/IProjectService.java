package com.example.demo.service.project;
import com.example.demo.dto.ProjectDto;
import com.example.demo.dto.VehicleDto;
import com.example.demo.model.Project;
import com.example.demo.request.ProjectRequest;
import com.example.demo.request.ProjectUpdateRequest;

import java.util.List;

public interface IProjectService {
    ProjectDto addProject(ProjectRequest request);
    ProjectDto getProjectById(Long id);
    ProjectDto getProjectByName(String name);
    List<ProjectDto> getAllProjects();
    List<ProjectDto> getAllActiveProjects();
    ProjectDto updateProject(Long id, ProjectUpdateRequest request);
    void deleteProject(Long id);
    void inActiveProjectById(Long id);
    void activeProjectById(Long id);
    ProjectDto toProjectDto(Project project);
    List<ProjectDto> convertAllProjectsToDto(List<Project> projects);
}