package com.example.route;

import com.example.config.AppConfig;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class GetAllRoute extends RouteBuilder {

    @Override
    public void configure() {

        //PRODUCER CamelTriggerController via the direct canal and send it to the AMQ queue "books.get-all"
        from("direct:get-all-" + AppConfig.ENTITY_NAME)
                .routeId("producer-get-all-" + AppConfig.ENTITY_NAME)
                .log(">>> [PRODUCER] Sending GET ALL request to ActiveMQ queue: "
                        + AppConfig.QUEUE_GET_ALL)

                // save of metadata because camel does not transport camel's properties
                .setHeader("operationMethod", constant("GET"))
                .setHeader("operationEndpoint", constant(AppConfig.BASE_URL))

                //
                // sends the message into AMQ queue
                .to("activemq:queue:" + AppConfig.QUEUE_GET_ALL)
                .log(">>> [PRODUCER] Message sent to ActiveMQ queue: "
                        + AppConfig.QUEUE_GET_ALL);

        //CONSUMER
        //listen AMQ queue books.get-all ==> when a message arrives, calls backends and returns response
        from("activemq:queue:" + AppConfig.QUEUE_GET_ALL)
                .routeId("consumer-get-all-" + AppConfig.ENTITY_NAME)
                .log("<<< [CONSUMER] Received message from ActiveMQ queue: "
                        + AppConfig.QUEUE_GET_ALL)

                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))

                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .log("<<< [CONSUMER] Backend responded with status: "
                        + "${header.CamelHttpResponseCode}");
    }
}