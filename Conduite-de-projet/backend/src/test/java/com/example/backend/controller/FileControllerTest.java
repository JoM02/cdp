// package com.example.backend.controller;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.junit.jupiter.api.Assertions.assertNull;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.doNothing;
// import static org.mockito.Mockito.doThrow;
// import static org.mockito.Mockito.eq;
// import static org.mockito.Mockito.when;

// import com.example.backend.model.FileEntity;
// import com.example.backend.model.FileType;
// import com.example.backend.service.FileService;
// import java.io.IOException;
// import java.util.List;
// import java.util.Optional;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;
// import org.springframework.http.ResponseEntity;
// import org.springframework.mock.web.MockMultipartFile;

// class FileControllerTest {

// @Mock
// private FileService fileService;

// @InjectMocks
// private FileController fileController;

// private FileEntity mockFileEntity;

// @BeforeEach
// void setUp() {
// MockitoAnnotations.openMocks(this);

// // Initialize mock data
// mockFileEntity = new FileEntity();
// mockFileEntity.setId(1L);
// mockFileEntity.setName("test-file.txt");
// mockFileEntity.setType(FileType.DOCUMENT);
// mockFileEntity.setContentType("text/plain");
// mockFileEntity.setData("Sample content".getBytes());
// }

// @Test
// void testUploadFileSuccess() throws IOException {
// MockMultipartFile mockMultipartFile = new MockMultipartFile(
// "file",
// "test-file.txt",
// "text/plain",
// "Sample content".getBytes()
// );

// when(fileService.saveFile(eq(mockMultipartFile), eq(1L),
// eq(FileType.DOCUMENT), anyString(), eq("customName")))
// .thenReturn(mockFileEntity);

// ResponseEntity<String> response = fileController.uploadFile(1L,
// FileType.DOCUMENT, mockMultipartFile, "customName",
// "2024-02-22T02:06:58.147Z");

// assertNotNull(response);
// assertEquals(201, response.getStatusCodeValue());
// assertTrue(response.getBody().contains("File uploaded successfully! ID:"));
// }

// @Test
// void testUploadFileFailure() throws IOException {
// MockMultipartFile mockMultipartFile = new MockMultipartFile(
// "file",
// "test-file.txt",
// "text/plain",
// "Sample content".getBytes()
// );

// when(fileService.saveFile(eq(mockMultipartFile), eq(1L),
// eq(FileType.DOCUMENT), anyString(), eq("customName")))
// .thenThrow(new RuntimeException("File upload error"));

// ResponseEntity<String> response = fileController.uploadFile(1L,
// FileType.DOCUMENT, mockMultipartFile, "customName",
// "2024-02-22T02:06:58.147Z");

// assertNotNull(response);
// assertEquals(500, response.getStatusCodeValue());
// assertTrue(response.getBody().contains("File upload failed: File upload
// error"));
// }

// @Test
// void testGetFilesByTypeSuccess() {
// when(fileService.getFilesByType(1L,
// FileType.DOCUMENT)).thenReturn(List.of(mockFileEntity));

// ResponseEntity<List<FileEntity>> response = fileController.getFilesByType(1L,
// FileType.DOCUMENT);

// assertNotNull(response);
// assertEquals(200, response.getStatusCodeValue());
// assertEquals(1, response.getBody().size());
// }

// @Test
// void testGetFilesByTypeFailure() {
// when(fileService.getFilesByType(1L, FileType.DOCUMENT)).thenThrow(new
// RuntimeException("Error fetching files"));

// ResponseEntity<List<FileEntity>> response = fileController.getFilesByType(1L,
// FileType.DOCUMENT);

// assertNotNull(response);
// assertEquals(500, response.getStatusCodeValue());
// assertNull(response.getBody());
// }

// @Test
// void testGetFileSuccess() {
// when(fileService.getFile(1L)).thenReturn(Optional.of(mockFileEntity));

// ResponseEntity<?> response = fileController.getFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(200, response.getStatusCodeValue());
// }

// @Test
// void testGetFileNotFound() {
// when(fileService.getFile(1L)).thenReturn(Optional.empty());

// ResponseEntity<?> response = fileController.getFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(404, response.getStatusCodeValue());
// }

// @Test
// void testGetFileTypeMismatch() {
// mockFileEntity.setType(FileType.ARCHIVE);
// when(fileService.getFile(1L)).thenReturn(Optional.of(mockFileEntity));

// ResponseEntity<?> response = fileController.getFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(400, response.getStatusCodeValue());
// }

// @Test
// void testDeleteFileSuccess() {
// when(fileService.getFile(1L)).thenReturn(Optional.of(mockFileEntity));
// doNothing().when(fileService).deleteFile(1L);

// ResponseEntity<?> response = fileController.deleteFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(200, response.getStatusCodeValue());
// }

// @Test
// void testDeleteFileTypeMismatch() {
// mockFileEntity.setType(FileType.ARCHIVE);
// when(fileService.getFile(1L)).thenReturn(Optional.of(mockFileEntity));

// ResponseEntity<?> response = fileController.deleteFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(400, response.getStatusCodeValue());
// assertTrue(response.getBody().toString().contains("File type mismatch"));
// }

// @Test
// void testDeleteFileNotFound() {
// when(fileService.getFile(1L)).thenReturn(Optional.empty());

// ResponseEntity<?> response = fileController.deleteFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(400, response.getStatusCodeValue());
// assertTrue(response.getBody().toString().contains("File type mismatch or file
// not found"));
// }

// @Test
// void testDeleteFileFailure() {
// when(fileService.getFile(1L)).thenReturn(Optional.of(mockFileEntity));
// doThrow(new RuntimeException("Delete
// error")).when(fileService).deleteFile(1L);

// ResponseEntity<?> response = fileController.deleteFile(1L, FileType.DOCUMENT,
// 1L);

// assertNotNull(response);
// assertEquals(500, response.getStatusCodeValue());
// assertTrue(response.getBody().toString().contains("Failed to delete file:
// Delete error"));
// }
// }
