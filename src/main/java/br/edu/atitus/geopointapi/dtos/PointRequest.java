package br.edu.atitus.geopointapi.dtos;

import java.math.BigDecimal;

public record PointRequest(String name, String description, BigDecimal latitude, BigDecimal longitude) {

}
