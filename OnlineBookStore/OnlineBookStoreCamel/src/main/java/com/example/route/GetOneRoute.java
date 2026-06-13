package com.example.route;

import com.example.config.AppConfig;
import com.example.processor.ResponseProcessor;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class GetOneRoute extends RouteBuilder {

    private final ResponseProcessor responseProcessor;

    public GetOneRoute(ResponseProcessor responseProcessor) {
        this.responseProcessor = responseProcessor;
    }

    @Override
    public void configure() {

        onException(Exception.class)
                .handled(true)
                .log("ERROR in get-one-" + AppConfig.ENTITY_NAME + ": ${exception.message}")
                .setBody(simple("{\"error\": \"${exception.message}\"}"))
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=get-one-"
                        + AppConfig.ENTITY_NAME + "-error-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json");

        from("direct:get-one-" + AppConfig.ENTITY_NAME)
                .routeId("get-one-" + AppConfig.ENTITY_NAME)
                .log(">>> Triggered: get-one-" + AppConfig.ENTITY_NAME + " id=${header.targetId}")
                .setProperty(ResponseProcessor.OP_METHOD, constant("GET"))
                .setProperty(ResponseProcessor.OP_ENDPOINT,
                        simple(AppConfig.BASE_URL + "/${header.targetId}"))
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                //add of the id into HTTP path
                .setHeader(Exchange.HTTP_PATH, simple("/${header.targetId}"))
                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .process(responseProcessor)
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=get-one-"
                        + AppConfig.ENTITY_NAME + "-id${header.targetId}-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json")
                .log("<<< Completed: get-one-" + AppConfig.ENTITY_NAME);
    }
}