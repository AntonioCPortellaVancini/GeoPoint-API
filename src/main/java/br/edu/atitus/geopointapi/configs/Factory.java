package br.edu.atitus.geopointapi.configs;

import br.edu.atitus.geopointapi.controllers.PointController;
import br.edu.atitus.geopointapi.repositories.PointRepository;
import br.edu.atitus.geopointapi.services.PointService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class Factory {

    @Bean
    public PointController pointController(JdbcTemplate jdbcTemplate) {

        PointRepository repository = new PointRepository(jdbcTemplate);

        PointService service = new PointService(repository);

        return new PointController(service);
    }
}
