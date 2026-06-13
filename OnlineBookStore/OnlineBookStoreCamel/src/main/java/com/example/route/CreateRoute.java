package com.example.route;

import com.example.config.AppConfig;
import com.example.processor.ResponseProcessor;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class CreateRoute extends RouteBuilder {

    private final ResponseProcessor responseProcessor;

    public CreateRoute(ResponseProcessor responseProcessor) {
        this.responseProcessor = responseProcessor;
    }

    @Override
    public void configure() {

        onException(Exception.class)
                .handled(true)
                .log("ERROR in create-" + AppConfig.ENTITY_NAME + ": ${exception.message}")
                .setBody(simple("{\"error\": \"${exception.message}\"}"))
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=create-"
                        + AppConfig.ENTITY_NAME + "-error-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json");

        from("direct:create-" + AppConfig.ENTITY_NAME)
                .routeId("create-" + AppConfig.ENTITY_NAME)
                .log(">>> Triggered: create-" + AppConfig.ENTITY_NAME)
                .setProperty(ResponseProcessor.OP_METHOD, constant("POST"))
                .setProperty(ResponseProcessor.OP_ENDPOINT, constant(AppConfig.BASE_URL))
                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                //body already has the JSON of the book sent by the controller
                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .process(responseProcessor)
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=create-"
                        + AppConfig.ENTITY_NAME + "-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json")
                .log("<<< Completed: create-" + AppConfig.ENTITY_NAME);
    }
}