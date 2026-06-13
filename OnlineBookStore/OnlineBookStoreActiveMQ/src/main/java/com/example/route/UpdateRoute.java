package com.example.route;

import com.example.config.AppConfig;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class UpdateRoute extends RouteBuilder {

    @Override
    public void configure() {

        // PRODUCER
        from("direct:update-" + AppConfig.ENTITY_NAME)
                .routeId("producer-update-" + AppConfig.ENTITY_NAME)
                .log(">>> [PRODUCER] Sending UPDATE request to ActiveMQ queue: "
                        + AppConfig.QUEUE_UPDATE + " (id=${header.targetId})")

                .setHeader("operationMethod", constant("PUT"))
                .setHeader("operationEndpoint",
                        simple(AppConfig.BASE_URL + "/${header.targetId}"))

                .to("activemq:queue:" + AppConfig.QUEUE_UPDATE)
                .log(">>> [PRODUCER] Message sent to ActiveMQ queue: "
                        + AppConfig.QUEUE_UPDATE);

        // CONSUMER
        from("activemq:queue:" + AppConfig.QUEUE_UPDATE)
                .routeId("consumer-update-" + AppConfig.ENTITY_NAME)
                .log("<<< [CONSUMER] Received message from ActiveMQ queue: "
                        + AppConfig.QUEUE_UPDATE + " (id=${header.targetId})")

                .setHeader(Exchange.HTTP_METHOD, constant("PUT"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                .setHeader(Exchange.HTTP_PATH, simple("/${header.targetId}"))

                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .log("<<< [CONSUMER] Backend responded with status: "
                        + "${header.CamelHttpResponseCode}");
    }
}