package br.edu.atitus.geopointapi.repositories;

import br.edu.atitus.geopointapi.entities.PointEntity;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PointRepository {
    //declarando uma dependencia da classe
    private final JdbcTemplate jdbcTemplate;
    //adiciona final se torna constante

    //injeçao de dependencia via construtor.
    public PointRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public PointEntity insert(PointEntity point) {

        String sql = """
        INSERT INTO points (
            id, name, description, latitude, longitude
        )
        VALUES (?, ?, ?, ?, ?)
        """;

        jdbcTemplate.update(
                sql,
                point.getId(),
                point.getName(),
                point.getDescription(),
                point.getLatitude(),
                point.getLongitude()
        );

        return point;
    }
    private final RowMapper<PointEntity> rowMapper = (rs, rowNum) -> {
        PointEntity point = new PointEntity();

        point.setId(rs.getObject("id", UUID.class));
        point.setName(rs.getString("name"));
        point.setDescription(rs.getString("description"));
        point.setLatitude(rs.getBigDecimal("latitude"));
        point.setLongitude(rs.getBigDecimal("longitude"));

        return point;
    };

    public List<PointEntity> findAll() {

        String sql = """
        SELECT id, name, description, latitude, longitude
        FROM points
        ORDER BY name
        """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<PointEntity> findById(UUID id) {

        String sql = """
            SELECT id, name, description, latitude, longitude
            FROM points
            WHERE id = ?
            """;
        try {
            PointEntity point = jdbcTemplate.queryForObject(sql,rowMapper,id);
            return Optional.ofNullable(point);

        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM points WHERE LOWER(TRIM(name)) = LOWER(TRIM(?))";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name);
        return count != null && count > 0;
    }

    public boolean existsByNameAndIdNot(String name, UUID id) {
        String sql = "SELECT COUNT(*) FROM points WHERE LOWER(TRIM(name)) = LOWER(TRIM(?)) AND id <> ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name, id);
        return count != null && count > 0;
    }

    public boolean existsById(UUID id) {
        String sql = "SELECT COUNT(*) FROM points WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    public boolean deleteById(UUID id) {
        String sql = "DELETE FROM points WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    public boolean update(PointEntity point) {
        String sql = """
            UPDATE points
            SET name = ?, description = ?, latitude = ?, longitude = ?
            WHERE id = ?
            """;
        return jdbcTemplate.update(
                sql,
                point.getName(),
                point.getDescription(),
                point.getLatitude(),
                point.getLongitude(),
                point.getId()
        ) > 0;
    }
}
