package br.edu.atitus.geopointapi.controllers;

import br.edu.atitus.geopointapi.dtos.PointRequest;
import br.edu.atitus.geopointapi.entities.PointEntity;
import br.edu.atitus.geopointapi.services.PointService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointControllerTest {

    @Mock
    private PointService service;

    @InjectMocks
    private PointController controller;

    @Test
    @DisplayName("insertPoint deve retornar 201 Created")
    void testInsertPointSuccess() {
        PointRequest request = new PointRequest("Praça", "Desc", BigDecimal.ZERO, BigDecimal.ZERO);
        PointEntity entity = new PointEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Praça");

        when(service.insert(request)).thenReturn(entity);

        ResponseEntity<PointEntity> response = controller.insertPoint(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Praça", response.getBody().getName());
        verify(service, times(1)).insert(request);
    }

    @Test
    @DisplayName("findAll deve retornar 200 OK com lista de pontos")
    void testFindAllSuccess() {
        PointEntity entity = new PointEntity();
        entity.setName("Praça");
        when(service.findAll()).thenReturn(List.of(entity));

        ResponseEntity<List<PointEntity>> response = controller.findAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(service, times(1)).findAll();
    }

    @Test
    @DisplayName("findById deve retornar 200 OK quando encontrado")
    void testFindByIdSuccess() {
        UUID id = UUID.randomUUID();
        PointEntity entity = new PointEntity();
        entity.setId(id);
        when(service.findById(id)).thenReturn(entity);

        ResponseEntity<PointEntity> response = controller.findById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(id, response.getBody().getId());
        verify(service, times(1)).findById(id);
    }

    @Test
    @DisplayName("updatePoint deve retornar 200 OK")
    void testUpdatePointSuccess() {
        UUID id = UUID.randomUUID();
        PointRequest request = new PointRequest("Praça Nova", "Desc", BigDecimal.ZERO, BigDecimal.ZERO);
        PointEntity entity = new PointEntity();
        entity.setId(id);
        entity.setName("Praça Nova");

        when(service.update(id, request)).thenReturn(entity);

        ResponseEntity<PointEntity> response = controller.updatePoint(id, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Praça Nova", response.getBody().getName());
        verify(service, times(1)).update(id, request);
    }

    @Test
    @DisplayName("deletePoint deve retornar 204 No Content")
    void testDeletePointSuccess() {
        UUID id = UUID.randomUUID();
        doNothing().when(service).delete(id);

        ResponseEntity<Void> response = controller.deletePoint(id);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service, times(1)).delete(id);
    }

    @Test
    @DisplayName("handleNotFound deve retornar status 404")
    void testHandleNotFound() {
        NoSuchElementException ex = new NoSuchElementException("Ponto não localizado com o ID: 123");
        ResponseEntity<String> response = controller.handleNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Ponto não localizado com o ID: 123", response.getBody());
    }

    @Test
    @DisplayName("handleBadRequest deve retornar status 400")
    void testHandleBadRequest() {
        RuntimeException ex = new RuntimeException("Latitude inválida.");
        ResponseEntity<String> response = controller.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Latitude inválida.", response.getBody());
    }

    @Test
    @DisplayName("handleInternalError deve retornar status 500")
    void testHandleInternalError() {
        Exception ex = new Exception("Falha desconhecida");
        ResponseEntity<String> response = controller.handleInternalError(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Erro interno do servidor.", response.getBody());
    }
}
