package com.example.route;

import com.example.config.AppConfig;
import com.example.config.CryptoConfig;
import com.example.processor.ResponseProcessor;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.converter.crypto.CryptoDataFormat;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class GetAllRoute extends RouteBuilder {

    private final ResponseProcessor responseProcessor;

    //injection of AES format to encrypt/decrypt payload
    private final CryptoDataFormat aesFormat;

    public GetAllRoute(ResponseProcessor responseProcessor,
                       @Qualifier(CryptoConfig.AES_FORMAT) CryptoDataFormat aesFormat) {
        this.responseProcessor = responseProcessor;
        this.aesFormat = aesFormat;
    }

    @Override
    public void configure() {
        //error handling : if problem, save of the error
        onException(Exception.class)
                .handled(true)
                .log("ERROR in get-all-" + AppConfig.ENTITY_NAME + ": ${exception.message}")
                .setBody(simple("{\"error\": \"${exception.message}\"}"))
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=get-all-"
                        + AppConfig.ENTITY_NAME + "-error-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json");

        // "direct:get-all-book" ==> name of the intern canal (CamelTriggerController sends messages on this canal)
        from("direct:get-all-" + AppConfig.ENTITY_NAME)
                .routeId("get-all-" + AppConfig.ENTITY_NAME)
                .log(">>> Triggered: get-all-" + AppConfig.ENTITY_NAME)

                //storage of metadata into exchange's properties
                .setProperty(ResponseProcessor.OP_METHOD, constant("GET"))
                .setProperty(ResponseProcessor.OP_ENDPOINT, constant(AppConfig.BASE_URL))

                //configuration of HTTP request
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))

                //backend called (bridgeEndpoint=true ==> camel does not overwrite the url)
                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")

                //convertion of the body before encrypted it
                .convertBodyTo(byte[].class)

                // AES encryption : the payload is encrypted
                .marshal(aesFormat)
                .log("Payload encrypted successfully")

                // AES decryption : to deal with the response in a normal way
                .unmarshal(aesFormat)
                .log("Payload decrypted successfully")

                //convertion into string so ResponseProcessor can deal with it
                .convertBodyTo(String.class)

                .process(responseProcessor)

                //save
                .to("file:" + AppConfig.OUTPUT_DIR + "?fileName=get-all-"
                        + AppConfig.ENTITY_NAME + "-${date:now:"
                        + AppConfig.TIMESTAMP_FORMAT + "}.json")

                .log("<<< Completed: get-all-" + AppConfig.ENTITY_NAME);
    }
}