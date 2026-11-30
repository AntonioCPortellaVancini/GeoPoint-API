package br.edu.atitus.geopointapi.services;

import br.edu.atitus.geopointapi.dtos.PointRequest;
import br.edu.atitus.geopointapi.entities.PointEntity;
import br.edu.atitus.geopointapi.repositories.PointRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class PointService {
    private final PointRepository repository;

    private static final BigDecimal MIN_LATITUDE = new BigDecimal("-90");
    private static final BigDecimal MAX_LATITUDE = new BigDecimal("90");
    private static final BigDecimal MIN_LONGITUDE = new BigDecimal("-180");
    private static final BigDecimal MAX_LONGITUDE = new BigDecimal("180");

    public PointService(PointRepository repository) {
        this.repository = repository;
    }

    public List<PointEntity> findAll() {
        return repository.findAll();
    }

    public PointEntity findById(UUID id) {
        if (id == null) {
            throw new RuntimeException("ID não pode ser nulo.");
        }
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Ponto não localizado com o ID: " + id));
    }

    public PointEntity insert(PointRequest pointRequest) {
        validatePointRequest(pointRequest);

        String trimmedName = pointRequest.name().trim();
        String trimmedDescription = pointRequest.description() != null ? pointRequest.description().trim() : null;

        if (repository.existsByName(trimmedName)) {
            throw new RuntimeException("Já existe um ponto cadastrado com o nome informado: " + trimmedName);
        }

        PointEntity point = new PointEntity();
        point.setId(UUID.randomUUID());
        point.setName(trimmedName);
        point.setDescription(trimmedDescription);
        point.setLatitude(pointRequest.latitude());
        point.setLongitude(pointRequest.longitude());

        return repository.insert(point);
    }

    public void delete(UUID id) {
        // Verifica se o ponto existe antes de excluir (lança 404 se não existir)
        findById(id);

        if (!repository.deleteById(id)) {
            throw new NoSuchElementException("Ponto não localizado com o ID: " + id);
        }
    }

    public PointEntity update(UUID id, PointRequest pointRequest) {
        // Antes de realizar a alteração, verifica se o ponto informado realmente existe
        PointEntity point = findById(id);

        validatePointRequest(pointRequest);

        String trimmedName = pointRequest.name().trim();
        String trimmedDescription = pointRequest.description() != null ? pointRequest.description().trim() : null;

        // Verifica se já existe outro ponto com o mesmo nome, permitindo manter o próprio nome
        if (repository.existsByNameAndIdNot(trimmedName, id)) {
            throw new RuntimeException("Já existe outro ponto cadastrado com o nome informado: " + trimmedName);
        }

        point.setName(trimmedName);
        point.setDescription(trimmedDescription);
        point.setLatitude(pointRequest.latitude());
        point.setLongitude(pointRequest.longitude());

        if (!repository.update(point)) {
            throw new NoSuchElementException("Ponto não localizado com o ID: " + id);
        }

        return point;
    }

    private void validatePointRequest(PointRequest pointRequest) {
        if (pointRequest == null) {
            throw new RuntimeException("Dados da requisição não foram informados.");
        }

        if (pointRequest.name() == null || pointRequest.name().trim().isEmpty()) {
            throw new RuntimeException("O campo 'name' é obrigatório e não pode conter apenas espaços em branco.");
        }

        if (pointRequest.latitude() == null) {
            throw new RuntimeException("O campo 'latitude' é obrigatório.");
        }

        if (pointRequest.latitude().compareTo(MIN_LATITUDE) < 0 || pointRequest.latitude().compareTo(MAX_LATITUDE) > 0) {
            throw new RuntimeException("Latitude inválida. O valor deve estar entre -90 e 90.");
        }

        if (pointRequest.longitude() == null) {
            throw new RuntimeException("O campo 'longitude' é obrigatório.");
        }

        if (pointRequest.longitude().compareTo(MIN_LONGITUDE) < 0 || pointRequest.longitude().compareTo(MAX_LONGITUDE) > 0) {
            throw new RuntimeException("Longitude inválida. O valor deve estar entre -180 e 180.");
        }
    }
}
