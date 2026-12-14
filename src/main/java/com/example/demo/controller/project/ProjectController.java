package com.example.demo.controller.project;

import com.example.demo.dto.ProjectDto;
import com.example.demo.request.ProjectRequest;
import com.example.demo.request.ProjectUpdateRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.project.IProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/projects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProjectController {

    private final IProjectService projectService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllProjects() {
        List<ProjectDto> projects = projectService.getAllProjects();
        return ResponseEntity.ok(new ApiResponse("Success!", projects));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveProjects() {
        List<ProjectDto> projects = projectService.getAllActiveProjects();
        return ResponseEntity.ok(new ApiResponse("Success!", projects));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getProjectById(@PathVariable Long id) {
        ProjectDto project = projectService.getProjectById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", project));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getProjectByName(@RequestParam String name) {
        ProjectDto project = projectService.getProjectByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", project));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addProject(@RequestBody ProjectRequest request) {
        ProjectDto project = projectService.addProject(request);
        return ResponseEntity.ok(new ApiResponse("Project added successfully!", project));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateProject(
            @PathVariable Long id,
            @RequestBody ProjectUpdateRequest request) {
        ProjectDto project = projectService.updateProject(id, request);
        return ResponseEntity.ok(new ApiResponse("Project updated successfully!", project));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(new ApiResponse("Project deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveProjectById(@PathVariable Long id) {
        projectService.inActiveProjectById(id);
        return ResponseEntity.ok(new ApiResponse("Project inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeProjectById(@PathVariable Long id) {
        projectService.activeProjectById(id);
        return ResponseEntity.ok(new ApiResponse("Project activated successfully!", null));
    }
}