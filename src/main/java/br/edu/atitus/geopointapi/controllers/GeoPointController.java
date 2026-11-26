package br.edu.atitus.geopointapi.controllers;

import jakarta.websocket.Endpoint;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/helloworld")
public class GeoPointController {

    @GetMapping({"", "/{namePath}"})
    public ResponseEntity<String> getHellowHorld
            (@RequestParam(required = false) String name, @PathVariable(required = false) String namePath) {
        if (name == null)
            name = namePath == null ? "" : namePath;
        String response = "Hello " + name;
        return ResponseEntity.ok(response);
    }
}
