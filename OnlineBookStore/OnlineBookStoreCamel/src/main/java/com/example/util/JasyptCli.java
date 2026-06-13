package com.example.util;

import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.jasypt.iv.NoIvGenerator;

//used once ==> to generate the encrypted version of the password, put then into application.properties
public final class JasyptCli {

    public static final String ALGORITHM = "PBEWithMD5AndDES";
    private static final int POOL_SIZE = 1;

    private JasyptCli() {}

    public static void main(String[] args) {
        // On chiffre directement le mot de passe du keystore
        // avec le mot de passe maître "bookstoreDemo"
        String valueToEncrypt = "bookstore123";
        String masterPassword = "bookstoreDemo";

        PooledPBEStringEncryptor encryptor = newEncryptor(masterPassword);
        String encrypted = encryptor.encrypt(valueToEncrypt);

        System.out.println("Plaintext  : " + valueToEncrypt);
        System.out.println("Encrypted  : ENC(" + encrypted + ")");
        System.out.println("Round-trip : " + encryptor.decrypt(encrypted));
    }

    public static PooledPBEStringEncryptor newEncryptor(String masterPassword) {
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        config.setPassword(masterPassword);
        config.setAlgorithm(ALGORITHM);
        config.setKeyObtentionIterations("1000");
        config.setPoolSize(String.valueOf(POOL_SIZE));
        config.setIvGenerator(new NoIvGenerator());
        config.setStringOutputType("base64");

        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        encryptor.setConfig(config);
        return encryptor;
    }
}