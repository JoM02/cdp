package com.example.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

import com.example.backend.service.TestService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

class TestControllerTest {

    @Mock
    private TestService testService;

    @InjectMocks
    private TestController testController;

    private com.example.backend.model.Test mockTest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mockTest = new com.example.backend.model.Test();
        mockTest.setId(1L);
    }

    @Test
    void testCreateTest() {
        when(testService.createTest(eq(1L), any(com.example.backend.model.Test.class))).thenReturn(mockTest);

        ResponseEntity<com.example.backend.model.Test> response = testController.createTest(1L, mockTest);

        assertNotNull(response);
        assertEquals(201, response.getStatusCodeValue());
    }

    @Test
    void testGetAllTests() {
        when(testService.getAllTests(1L)).thenReturn(List.of(mockTest));

        ResponseEntity<List<com.example.backend.model.Test>> response = testController.getAllTests(1L);

        assertNotNull(response);
        assertEquals(1, response.getBody().size());
    }
}
