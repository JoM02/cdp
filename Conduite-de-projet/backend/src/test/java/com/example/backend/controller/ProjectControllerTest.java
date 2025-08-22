// package com.example.backend.controller;

// import java.util.List;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import static org.mockito.ArgumentMatchers.any;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import static org.mockito.Mockito.doNothing;
// import static org.mockito.Mockito.when;
// import org.mockito.MockitoAnnotations;
// import org.springframework.http.ResponseEntity;

// import com.example.backend.model.Project;
// import com.example.backend.model.User;
// import com.example.backend.service.ProjectService;

// class ProjectControllerTest {

// @Mock
// private ProjectService projectService;

// @InjectMocks
// private ProjectController projectController;

// private Project mockProject;

// private User mockUser;

// @BeforeEach
// void setUp() {
// MockitoAnnotations.openMocks(this);

// mockProject = new Project();
// mockProject.setId(1L);
// mockProject.setName("Test Project");
// }

// @Test
// void testGetAllProjects() {
// when(projectService.getAllProjects()).thenReturn(List.of(mockProject));

// List<Project> response = projectController.getAllProjects();

// assertNotNull(response);
// assertEquals(1, response.size());
// assertEquals("Test Project", response.get(0).getName());
// }

// @Test
// void testCreateProject() {
// when(projectService.createProject(mockUser,
// any(Project.class))).thenReturn(mockProject);

// Project response = projectController.createProject(mockUser.getUsername(),
// mockProject);

// assertNotNull(response);
// assertEquals("Test Project", response.getName());
// }

// @Test
// void testArchiveProject() {
// doNothing().when(projectService).archiveProject(1L);

// ResponseEntity<?> response = projectController.archiveProject(1L);

// assertNotNull(response);
// assertEquals(200, response.getStatusCodeValue());
// }
// }
