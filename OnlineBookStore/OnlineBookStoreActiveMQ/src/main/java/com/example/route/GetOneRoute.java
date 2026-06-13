package com.example.route;

import com.example.config.AppConfig;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class GetOneRoute extends RouteBuilder {

    @Override
    public void configure() {

        // PRODUCER
        // id of the book into targetId
        from("direct:get-one-" + AppConfig.ENTITY_NAME)
                .routeId("producer-get-one-" + AppConfig.ENTITY_NAME)
                .log(">>> [PRODUCER] Sending GET ONE request to ActiveMQ queue: "
                        + AppConfig.QUEUE_GET_ONE + " (id=${header.targetId})")

                // save of the id
                .setHeader("operationMethod", constant("GET"))
                .setHeader("operationEndpoint",
                        simple(AppConfig.BASE_URL + "/${header.targetId}"))

                .to("activemq:queue:" + AppConfig.QUEUE_GET_ONE)
                .log(">>> [PRODUCER] Message sent to ActiveMQ queue: "
                        + AppConfig.QUEUE_GET_ONE);

        // CONSUMER
        from("activemq:queue:" + AppConfig.QUEUE_GET_ONE)
                .routeId("consumer-get-one-" + AppConfig.ENTITY_NAME)
                .log("<<< [CONSUMER] Received message from ActiveMQ queue: "
                        + AppConfig.QUEUE_GET_ONE + " (id=${header.targetId})")

                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                // rebuild of the path with the id got with the headers
                .setHeader(Exchange.HTTP_PATH, simple("/${header.targetId}"))

                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .log("<<< [CONSUMER] Backend responded with status: "
                        + "${header.CamelHttpResponseCode}");
    }
}