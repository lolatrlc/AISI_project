package com.example.config;

import org.apache.camel.converter.crypto.CryptoDataFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.HexFormat;

@Configuration
public class CryptoConfig {

    //bean name
    public static final String AES_FORMAT = "aesFormat";

    // crypto algo : AES en mode CBC avec padding PKCS5
    private static final String CIPHER = "AES/CBC/PKCS5Padding";

    // @Value injects auto the values from application.properties ==> if it doesn't exist, error
    @Bean(AES_FORMAT)
    public CryptoDataFormat aesFormat(
            @Value("${app.crypto.aes-key-hex}") String keyHex,
            @Value("${app.crypto.aes-iv-hex}") String ivHex) {

        //conv the hexa key into an octet tab
        byte[] keyBytes = HexFormat.of().parseHex(keyHex);

        //creatio of the AES key
        SecretKey key = new SecretKeySpec(keyBytes, "AES");

        //convertion of the hexa IV into an octet tab
        byte[] iv = HexFormat.of().parseHex(ivHex);

        //creation of the camel crypto with the key + algo
        CryptoDataFormat fmt = new CryptoDataFormat(CIPHER, key);

        //configuration of the IV (so that crypto is different everytime
        fmt.setInitializationVector(iv);
        // shouldInlineInitializationVector : IV included into crypted message
        fmt.setShouldInlineInitializationVector(true);

        // shouldAppendHMAC : add a signature to verify the integrity of the message ==> if modified, decrypt fails
        fmt.setShouldAppendHMAC(true);

        return fmt;
    }
}