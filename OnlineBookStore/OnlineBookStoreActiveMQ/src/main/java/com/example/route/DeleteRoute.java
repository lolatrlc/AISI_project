package com.example.route;

import com.example.config.AppConfig;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class DeleteRoute extends RouteBuilder {

    @Override
    public void configure() {

        //PRODUCER
        // get id from the headers
        from("direct:delete-" + AppConfig.ENTITY_NAME)
                .routeId("producer-delete-" + AppConfig.ENTITY_NAME)
                .log(">>> [PRODUCER] Sending DELETE request to ActiveMQ queue: "
                        + AppConfig.QUEUE_DELETE + " (id=${header.targetId})")

                .setHeader("operationMethod", constant("DELETE"))
                .setHeader("operationEndpoint",
                        simple(AppConfig.BASE_URL + "/${header.targetId}"))
                // DELETE has no body
                .setBody(constant(null))

                .to("activemq:queue:" + AppConfig.QUEUE_DELETE)
                .log(">>> [PRODUCER] Message sent to ActiveMQ queue: "
                        + AppConfig.QUEUE_DELETE);

        //CONSUMER
        from("activemq:queue:" + AppConfig.QUEUE_DELETE)
                .routeId("consumer-delete-" + AppConfig.ENTITY_NAME)
                .log("<<< [CONSUMER] Received message from ActiveMQ queue: "
                        + AppConfig.QUEUE_DELETE + " (id=${header.targetId})")

                .setHeader(Exchange.HTTP_METHOD, constant("DELETE"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                .setHeader(Exchange.HTTP_PATH, simple("/${header.targetId}"))
                .setBody(constant(null))

                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .log("<<< [CONSUMER] Backend responded with status: "
                        + "${header.CamelHttpResponseCode}");
    }
}