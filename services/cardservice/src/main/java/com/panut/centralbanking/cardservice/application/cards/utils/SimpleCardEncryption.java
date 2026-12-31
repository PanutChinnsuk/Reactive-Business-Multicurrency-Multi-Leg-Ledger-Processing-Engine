package com.panut.centralbanking.cardservice.application.cards.utils;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import org.springframework.stereotype.Component;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class SimpleCardEncryption {
    private final SecureRandom secureRandom = new SecureRandom();
    private final CardProperty property;

    private final String ivTag = "_IV_";
    private final int tagLength = 128;
    private final int split = 2;

    public SimpleCardEncryption(CardProperty property) {
        this.property = property;
    }

    public GCMParameterSpec gcmParameterSpec(byte[] vector) {
        return new GCMParameterSpec(tagLength, vector);
    }

    public byte[] defaultVector() {
        var vector = new byte[16];
        secureRandom.nextBytes(vector);

        return vector;
    }

    public SecretKeySpec secretKey(final Long version) {
        return new SecretKeySpec(
                property.getEncryptionKey(version).getBytes(StandardCharsets.UTF_8),
                "AES"
        );
    }

    private String encryptValue(final String any,
                          final Long keyVersion) throws NoSuchPaddingException,
            NoSuchAlgorithmException, InvalidAlgorithmParameterException,
            InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        var vector = defaultVector();

        var cipher = Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(Cipher.ENCRYPT_MODE, secretKey(keyVersion), gcmParameterSpec(vector));
        var encrypted = cipher.doFinal(any.getBytes(StandardCharsets.UTF_8));

        var encryptedValue = Base64.getEncoder()
                .encodeToString(encrypted);
        var ivValue = Base64.getEncoder()
                .encodeToString(vector);
        var text = encryptedValue + ivTag + ivValue;


        return text;
    }


    private String decryptValue(final String any,
                          final Long keyVersion) throws NoSuchPaddingException,
            NoSuchAlgorithmException,
            InvalidAlgorithmParameterException, InvalidKeyException,
            IllegalBlockSizeException, BadPaddingException {

        var encodedValues = any.split(ivTag, split);
        if (encodedValues.length != split)
            throw new IllegalArgumentException("Encoded values splitted length is not "
             + split);



        var value = Base64.getDecoder()
                .decode(encodedValues[0]);
        var iv = Base64.getDecoder()
                .decode(encodedValues[1]);


        var cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey(keyVersion),
                gcmParameterSpec(iv));

        var decrypted = cipher.doFinal(value);

        return new String(decrypted, StandardCharsets.UTF_8);
    }

    public String encrypt(final String any,
                               final Long keyVersion) {
        try {
            return encryptValue(any, keyVersion);
        }catch (Exception e) {
            throw new BusinessException("Failed to encrypt value (AES), " +
                    e.getLocalizedMessage());
        }
    }

    public String decrypt(final String any,
                          final Long keyVersion) {
        try {
            return decryptValue(any, keyVersion);
        }catch (Exception e) {
            throw new BusinessException("Failed to decrypt value (AES), " +
                    e.getLocalizedMessage());
        }
    }





}
