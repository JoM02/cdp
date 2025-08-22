package com.example.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

import com.example.backend.model.Issue;
import com.example.backend.service.IssueService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

class IssueControllerTest {

    @Mock
    private IssueService issueService;

    @InjectMocks
    private IssueController issueController;

    private Issue mockIssue;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mockIssue = new Issue();
        mockIssue.setId(1L);
        mockIssue.setPriority("High");
    }

    @Test
    void testGetIssuesByPriority() {
        when(issueService.findByPriority("High")).thenReturn(List.of(mockIssue));

        List<Issue> response = issueController.getIssuesByPriority("High");

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("High", response.get(0).getPriority());
    }

    @Test
    void testCreateIssue() {
        when(issueService.createIssue(eq(1L), any(Issue.class))).thenReturn(mockIssue);

        Issue response = issueController.createIssue(1L, mockIssue);

        assertNotNull(response);
        assertEquals("High", response.getPriority());
    }

    @Test
    void testDeleteIssue() {
        doNothing().when(issueService).deleteById(1L);

        ResponseEntity<?> response = issueController.deleteIssue(1L, 1L);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
    }
}
