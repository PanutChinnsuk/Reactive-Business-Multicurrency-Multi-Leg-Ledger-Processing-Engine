package com.panut.centralbanking.cardservice.integration;


import com.panut.centralbanking.cardservice.IntegrationDevTest;
import com.panut.centralbanking.cardservice.application.cards.utils.SimpleCardEncryption;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class SimpleEncryptionTest implements IntegrationDevTest {
    @Autowired
    private SimpleCardEncryption encryption;

    @Autowired
    private CardProperty property;


    @Test
    public void shouldEncrypt() throws InvalidAlgorithmParameterException,
            NoSuchPaddingException, IllegalBlockSizeException,
            NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        String value = "value";
        var keyVersion = property.getCurrentEncryptionVersion();

        String encrypted = encryption.encrypt(value, keyVersion);

        String decrypted = encryption.decrypt(encrypted, keyVersion);
        Assertions.assertEquals(value, decrypted);
    }
}
