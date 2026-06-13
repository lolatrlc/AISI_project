package com.example.route;

import com.example.config.AppConfig;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class CreateRoute extends RouteBuilder {

    @Override
    public void configure() {

        // PRODUCER
        //receive JSON from the CamelTriggerController into the body
        from("direct:create-" + AppConfig.ENTITY_NAME)
                .routeId("producer-create-" + AppConfig.ENTITY_NAME)
                .log(">>> [PRODUCER] Sending CREATE request to ActiveMQ queue: "
                        + AppConfig.QUEUE_CREATE)

                .setHeader("operationMethod", constant("POST"))
                .setHeader("operationEndpoint", constant(AppConfig.BASE_URL))
                // the body has the JSON of the book, AMQ transports it as it is

                .to("activemq:queue:" + AppConfig.QUEUE_CREATE)
                .log(">>> [PRODUCER] Message sent to ActiveMQ queue: "
                        + AppConfig.QUEUE_CREATE);

        // CONSUMER
        from("activemq:queue:" + AppConfig.QUEUE_CREATE)
                .routeId("consumer-create-" + AppConfig.ENTITY_NAME)
                .log("<<< [CONSUMER] Received message from ActiveMQ queue: "
                        + AppConfig.QUEUE_CREATE)

                .setHeader(Exchange.HTTP_METHOD, constant("POST"))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                // JSON body took from AMQ

                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .log("<<< [CONSUMER] Backend responded with status: "
                        + "${header.CamelHttpResponseCode}");
    }
}