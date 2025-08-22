package com.example.backend.service;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;

import com.example.backend.model.FileEntity;
import com.example.backend.model.FileType;
import com.example.backend.model.Project;
import com.example.backend.repository.FileRepo;
import com.example.backend.repository.ProjectRepo;

class FileServiceTest {

    @Mock
    private FileRepo fileRepository;

    @Mock
    private ProjectRepo projectRepository;

    @InjectMocks
    private FileService fileService;

    private FileEntity mockFile;
    private Project mockProject;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockProject = new Project();
        mockProject.setId(1L);

        mockFile = new FileEntity();
        mockFile.setId(1L);
        mockFile.setName("test.txt");
    }

    @Test
    void testSaveFileSuccess() throws IOException {
        MultipartFile mockMultipartFile = mock(MultipartFile.class);
        when(mockMultipartFile.getOriginalFilename()).thenReturn("test.txt");
        when(mockMultipartFile.getBytes()).thenReturn(new byte[10]);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));
        when(fileRepository.save(any(FileEntity.class))).thenReturn(mockFile);

        FileEntity result = fileService.saveFile(mockMultipartFile, 1L, FileType.DOCUMENT, "2024-02-22T02:06:58.147Z", "test");

        assertNotNull(result);
        assertEquals("test.txt", result.getName());
        verify(fileRepository, times(1)).save(any(FileEntity.class));
    }

    @Test
    void testSaveFileInvalidProject() {
        MultipartFile mockMultipartFile = mock(MultipartFile.class);
        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            fileService.saveFile(mockMultipartFile, 1L, FileType.DOCUMENT, "2024-02-22T02:06:58.147Z", "test");
        });

        assertEquals("Invalid project ID", exception.getMessage());
    }

    @Test
    void testDeleteFile() {
        doNothing().when(fileRepository).deleteById(1L);

        fileService.deleteFile(1L);

        verify(fileRepository, times(1)).deleteById(1L);
    }
}
