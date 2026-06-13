package com.example.controller;

import com.example.config.AppConfig;
import org.apache.camel.ProducerTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/camel/books")
public class CamelTriggerController {

    private static final Logger LOG = LoggerFactory.getLogger(CamelTriggerController.class);

    //Camel tool to send message
    private final ProducerTemplate producerTemplate;

    // Spring injects auto ProducerTemplate
    public CamelTriggerController(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }

    // GET /camel/books ==> launchs la route "direct:get-all-book"
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> triggerGetAll() {
        LOG.info("HTTP trigger received: GET /camel/books");

        // requestBody sends a message and wait for the response
        String result = producerTemplate.requestBody(
                "direct:get-all-" + AppConfig.ENTITY_NAME, null, String.class);
        return ResponseEntity.ok(result);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> triggerGetOne(@PathVariable Long id) {
        LOG.info("HTTP trigger received: GET /camel/books/{}", id);

        //id into the headers because the route needs it (url = /books/{id})
        Map<String, Object> headers = new HashMap<>();
        headers.put("targetId", id);

        // requestBodyAndHeaders sends body + headers
        String result = producerTemplate.requestBodyAndHeaders(
                "direct:get-one-" + AppConfig.ENTITY_NAME, null, headers, String.class);
        return ResponseEntity.ok(result);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> triggerCreate(@RequestBody String bookJson) {
        LOG.info("HTTP trigger received: POST /camel/books");

        //JSON directly as the body
        String result = producerTemplate.requestBody(
                "direct:create-" + AppConfig.ENTITY_NAME, bookJson, String.class);
        return ResponseEntity.ok(result);
    }

    @PutMapping(value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> triggerUpdate(@PathVariable Long id,
                                                @RequestBody String bookJson) {
        LOG.info("HTTP trigger received: PUT /camel/books/{}", id);

        Map<String, Object> headers = new HashMap<>();
        headers.put("targetId", id);

        String result = producerTemplate.requestBodyAndHeaders(
                "direct:update-" + AppConfig.ENTITY_NAME, bookJson, headers, String.class);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> triggerDelete(@PathVariable Long id) {
        LOG.info("HTTP trigger received: DELETE /camel/books/{}", id);

        Map<String, Object> headers = new HashMap<>();
        headers.put("targetId", id);

        // null because DELETE has no body
        String result = producerTemplate.requestBodyAndHeaders(
                "direct:delete-" + AppConfig.ENTITY_NAME, null, headers, String.class);
        return ResponseEntity.ok(result);
    }
}