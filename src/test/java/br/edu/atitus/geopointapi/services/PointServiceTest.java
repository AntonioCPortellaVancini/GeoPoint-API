package br.edu.atitus.geopointapi.services;

import br.edu.atitus.geopointapi.dtos.PointRequest;
import br.edu.atitus.geopointapi.entities.PointEntity;
import br.edu.atitus.geopointapi.repositories.PointRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointServiceTest {

    @Mock
    private PointRepository repository;

    @InjectMocks
    private PointService service;

    private PointRequest validRequest;
    private UUID sampleId;

    @BeforeEach
    void setUp() {
        validRequest = new PointRequest(
                "  Praça da Matriz  ",
                "  Ponto turístico central  ",
                new BigDecimal("-28.2625000"),
                new BigDecimal("-52.4083000")
        );
        sampleId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Deve cadastrar ponto com sucesso e aplicar trim nas Strings")
    void testInsertSuccess() {
        when(repository.existsByName("Praça da Matriz")).thenReturn(false);
        when(repository.insert(any(PointEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PointEntity result = service.insert(validRequest);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Praça da Matriz", result.getName());
        assertEquals("Ponto turístico central", result.getDescription());
        assertEquals(new BigDecimal("-28.2625000"), result.getLatitude());
        assertEquals(new BigDecimal("-52.4083000"), result.getLongitude());

        verify(repository, times(1)).existsByName("Praça da Matriz");
        verify(repository, times(1)).insert(any(PointEntity.class));
    }

    @Test
    @DisplayName("Deve falhar ao tentar cadastrar ponto com nome duplicado")
    void testInsertDuplicateName() {
        when(repository.existsByName("Praça da Matriz")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.insert(validRequest));
        assertTrue(exception.getMessage().contains("Já existe um ponto cadastrado com o nome informado"));

        verify(repository, never()).insert(any(PointEntity.class));
    }

    @Test
    @DisplayName("Deve falhar quando o corpo da requisição for nulo")
    void testInsertNullRequest() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.insert(null));
        assertTrue(exception.getMessage().contains("Dados da requisição não foram informados"));
    }

    @Test
    @DisplayName("Deve falhar quando o nome for nulo ou apenas espaços")
    void testInsertInvalidName() {
        PointRequest nullName = new PointRequest(null, "desc", BigDecimal.ZERO, BigDecimal.ZERO);
        assertThrows(RuntimeException.class, () -> service.insert(nullName));

        PointRequest blankName = new PointRequest("    ", "desc", BigDecimal.ZERO, BigDecimal.ZERO);
        assertThrows(RuntimeException.class, () -> service.insert(blankName));
    }

    @Test
    @DisplayName("Deve falhar quando a latitude estiver fora do intervalo [-90, 90] ou for nula")
    void testInsertInvalidLatitude() {
        PointRequest nullLat = new PointRequest("Ponto", "desc", null, BigDecimal.ZERO);
        assertThrows(RuntimeException.class, () -> service.insert(nullLat));

        PointRequest latBelowMin = new PointRequest("Ponto", "desc", new BigDecimal("-90.0001"), BigDecimal.ZERO);
        assertThrows(RuntimeException.class, () -> service.insert(latBelowMin));

        PointRequest latAboveMax = new PointRequest("Ponto", "desc", new BigDecimal("90.0001"), BigDecimal.ZERO);
        assertThrows(RuntimeException.class, () -> service.insert(latAboveMax));
    }

    @Test
    @DisplayName("Deve falhar quando a longitude estiver fora do intervalo [-180, 180] ou for nula")
    void testInsertInvalidLongitude() {
        PointRequest nullLong = new PointRequest("Ponto", "desc", BigDecimal.ZERO, null);
        assertThrows(RuntimeException.class, () -> service.insert(nullLong));

        PointRequest longBelowMin = new PointRequest("Ponto", "desc", BigDecimal.ZERO, new BigDecimal("-180.0001"));
        assertThrows(RuntimeException.class, () -> service.insert(longBelowMin));

        PointRequest longAboveMax = new PointRequest("Ponto", "desc", BigDecimal.ZERO, new BigDecimal("180.0001"));
        assertThrows(RuntimeException.class, () -> service.insert(longAboveMax));
    }

    @Test
    @DisplayName("Deve buscar ponto por ID existente")
    void testFindByIdSuccess() {
        PointEntity entity = new PointEntity();
        entity.setId(sampleId);
        entity.setName("Parque");

        when(repository.findById(sampleId)).thenReturn(Optional.of(entity));

        PointEntity result = service.findById(sampleId);
        assertEquals(sampleId, result.getId());
        assertEquals("Parque", result.getName());
    }

    @Test
    @DisplayName("Deve lançar NoSuchElementException quando ID não for encontrado")
    void testFindByIdNotFound() {
        when(repository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.findById(sampleId));
    }

    @Test
    @DisplayName("Deve listar todos os pontos")
    void testFindAll() {
        PointEntity p1 = new PointEntity();
        p1.setName("A");
        PointEntity p2 = new PointEntity();
        p2.setName("B");

        when(repository.findAll()).thenReturn(List.of(p1, p2));

        List<PointEntity> list = service.findAll();
        assertEquals(2, list.size());
    }

    @Test
    @DisplayName("Deve alterar ponto existente com sucesso")
    void testUpdateSuccess() {
        PointEntity existing = new PointEntity();
        existing.setId(sampleId);
        existing.setName("Nome Antigo");

        when(repository.findById(sampleId)).thenReturn(Optional.of(existing));
        when(repository.existsByNameAndIdNot("Praça da Matriz", sampleId)).thenReturn(false);
        when(repository.update(any(PointEntity.class))).thenReturn(true);

        PointEntity updated = service.update(sampleId, validRequest);

        assertEquals("Praça da Matriz", updated.getName());
        assertEquals("Ponto turístico central", updated.getDescription());
        verify(repository, times(1)).update(existing);
    }

    @Test
    @DisplayName("Deve falhar ao tentar alterar com nome já usado por outro ponto")
    void testUpdateDuplicateName() {
        PointEntity existing = new PointEntity();
        existing.setId(sampleId);
        existing.setName("Nome Antigo");

        when(repository.findById(sampleId)).thenReturn(Optional.of(existing));
        when(repository.existsByNameAndIdNot("Praça da Matriz", sampleId)).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.update(sampleId, validRequest));
        assertTrue(exception.getMessage().contains("Já existe outro ponto cadastrado com o nome informado"));

        verify(repository, never()).update(any(PointEntity.class));
    }

    @Test
    @DisplayName("Deve lançar NoSuchElementException ao tentar alterar ponto inexistente")
    void testUpdateNotFound() {
        when(repository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.update(sampleId, validRequest));
        verify(repository, never()).update(any(PointEntity.class));
    }

    @Test
    @DisplayName("Deve excluir ponto existente com sucesso")
    void testDeleteSuccess() {
        PointEntity existing = new PointEntity();
        existing.setId(sampleId);

        when(repository.findById(sampleId)).thenReturn(Optional.of(existing));
        when(repository.deleteById(sampleId)).thenReturn(true);

        assertDoesNotThrow(() -> service.delete(sampleId));

        verify(repository, times(1)).findById(sampleId);
        verify(repository, times(1)).deleteById(sampleId);
    }

    @Test
    @DisplayName("Deve falhar ao tentar excluir ponto inexistente com 404")
    void testDeleteNotFound() {
        when(repository.findById(sampleId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.delete(sampleId));
        verify(repository, never()).deleteById(sampleId);
    }
}
