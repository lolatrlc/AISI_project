package com.example.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class ResponseProcessor implements Processor {

    private static final Logger LOG = LoggerFactory.getLogger(ResponseProcessor.class);
    private static final int PREVIEW_LENGTH = 200;

    public static final String OP_METHOD = "opMethod";
    public static final String OP_ENDPOINT = "opEndpoint";

    private final ObjectMapper mapper = new ObjectMapper();

    // process() auto called everytime a message passes through this processor
    @Override
    public void process(Exchange exchange) throws Exception {

        //recuperation of the metadata
        String routeId  = exchange.getFromRouteId();
        String method   = exchange.getProperty(OP_METHOD, "UNKNOWN", String.class);
        String endpoint = exchange.getProperty(OP_ENDPOINT, "UNKNOWN", String.class);
        Integer status  = exchange.getIn().getHeader(
                Exchange.HTTP_RESPONSE_CODE, Integer.class);

        //recuperation of the body
        String rawBody = exchange.getIn().getBody(String.class);
        if (rawBody == null) rawBody = "";

        //Preview limited at 200 caracteres
        String preview = rawBody.length() > PREVIEW_LENGTH
                ? rawBody.substring(0, PREVIEW_LENGTH) + "..."
                : rawBody;

        LOG.info("┌─ Response ──────────────────────");
        LOG.info("│ Route   : {}", routeId);
        LOG.info("│ Method  : {}", method);
        LOG.info("│ Endpoint: {}", endpoint);
        LOG.info("│ Status  : {}", status);
        LOG.info("│ Preview : {}", preview);
        LOG.info("└─────────────────────────────────");

        // built of a JSON object (encapsulate infos and saved into the file)
        ObjectNode envelope = mapper.createObjectNode();
        envelope.put("capturedAt", LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        envelope.put("routeId", routeId);
        envelope.put("httpMethod", method);
        envelope.put("endpoint", endpoint);
        envelope.put("httpStatus", status != null ? status : 0);

        //parse of the body as JSON ==> if not, just String
        try {
            envelope.set("response",
                    mapper.readTree(rawBody.isEmpty() ? "null" : rawBody));
        } catch (Exception e) {
            envelope.put("response", rawBody);
        }

        //formate JSON
        String envelopeJson = mapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(envelope);

        //replace exchange's body by our JSON
        exchange.getIn().setBody(envelopeJson);
        exchange.getIn().setHeader(Exchange.CONTENT_TYPE, "application/json");
    }
}