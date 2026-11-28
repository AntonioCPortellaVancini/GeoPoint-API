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

    public PointService(PointRepository repository) {
        this.repository = repository;
    }
    public List<PointEntity> findAll() {

        return repository.findAll();
    }

    public PointEntity findById(UUID id) {
        PointEntity point = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Ponto não localizado com o ID: " + id));
        return point;
    }

    public PointEntity insert (PointRequest pointRequest) {
        //TODO validar os dados
        if  (pointRequest == null)
            throw new RuntimeException("Objeto Nulo");
        if (pointRequest.name() == null || pointRequest.name().isBlank())
            throw new RuntimeException("Nome Invalido");
        if (pointRequest.latitude() == null || pointRequest.latitude().compareTo(BigDecimal.valueOf(-90)) < 0 ||
         pointRequest.latitude() == null || pointRequest.latitude().compareTo(BigDecimal.valueOf(90)) > 0)
            throw new RuntimeException("Latitude Invalida - Intervalo aceito: -90 a 90");

        //TODO fazer o restante das validaçoes

        PointEntity point = new PointEntity();

        point.setId(java.util.UUID.randomUUID());
        point.setName(pointRequest.name());
        point.setDescription(pointRequest.description());
        point.setLatitude(pointRequest.latitude());
        point.setLongitude(pointRequest.longitude());

        return repository.insert(point);
    }

    public void delete(UUID id) {
        if (!repository.deleteById(id))
            throw new NoSuchElementException("Ponto não localizado com o ID: " + id);
    }

    public PointEntity update(UUID id, PointRequest pointRequest) {
        if (pointRequest == null)
            throw new RuntimeException("Objeto Nulo");
        if (pointRequest.name() == null || pointRequest.name().isBlank())
            throw new RuntimeException("Nome Invalido");
        if (pointRequest.latitude() == null || pointRequest.latitude().compareTo(BigDecimal.valueOf(-90)) < 0 ||
            pointRequest.latitude().compareTo(BigDecimal.valueOf(90)) > 0)
            throw new RuntimeException("Latitude Invalida - Intervalo aceito: -90 a 90");

        PointEntity point = findById(id);
        point.setName(pointRequest.name());
        point.setDescription(pointRequest.description());
        point.setLatitude(pointRequest.latitude());
        point.setLongitude(pointRequest.longitude());

        if (!repository.update(point))
            throw new NoSuchElementException("Ponto não localizado com o ID: " + id);

        return point;
    }

}
