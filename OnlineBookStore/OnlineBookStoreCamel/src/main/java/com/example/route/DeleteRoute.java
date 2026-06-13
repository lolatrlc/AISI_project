package com.example.route;

import com.example.config.AppConfig;
import com.example.processor.ResponseProcessor;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class DeleteRoute extends RouteBuilder {

    private final ResponseProcessor responseProcessor;

    public DeleteRoute(ResponseProcessor responseProcessor) {
        this.responseProcessor = responseProcessor;
    }

    @Override
    public void configure() {

        onException(Exception.class)
                .handled(true)
                .log("ERROR in delete-" + AppConfig.ENTITY_NAME + ": ${exception.message}")
                .setBody(simple("{\"error\": \"${exception.message}\"}"))
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=delete-"
                        + AppConfig.ENTITY_NAME + "-error-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json");

        from("direct:delete-" + AppConfig.ENTITY_NAME)
                .routeId("delete-" + AppConfig.ENTITY_NAME)
                .log(">>> Triggered: delete-" + AppConfig.ENTITY_NAME + " id=${header.targetId}")
                .setProperty(ResponseProcessor.OP_METHOD, constant("DELETE"))
                .setProperty(ResponseProcessor.OP_ENDPOINT,
                        simple(AppConfig.BASE_URL + "/${header.targetId}"))
                .setHeader(Exchange.HTTP_METHOD, constant("DELETE"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                .setHeader(Exchange.HTTP_PATH, simple("/${header.targetId}"))
                .setBody(constant(null))
                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .process(responseProcessor)
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=delete-"
                        + AppConfig.ENTITY_NAME + "-id${header.targetId}-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json")
                .log("<<< Completed: delete-" + AppConfig.ENTITY_NAME);
    }
}