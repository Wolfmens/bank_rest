package com.example.bankcards.util;

import com.example.bankcards.exception.EncododeCardNumberException;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Slf4j
public class CardEncrypt {

    public static String encrypt(String cardNumber, String key, String alg) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), alg);
            Cipher cipher = Cipher.getInstance(alg);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

            return Base64.getEncoder().encodeToString(cipher.doFinal(cardNumber.getBytes()));

        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException | IllegalBlockSizeException |
                 BadPaddingException ex) {
            throw new EncododeCardNumberException(String.format("Encode card error: %s message: %s", cardNumber, ex.getMessage()));
        }
    }

    public static String decrypt(String cardNumber, String key, String alg) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), alg);
            Cipher cipher = Cipher.getInstance(alg);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

            return new String(cipher.doFinal(Base64.getDecoder().decode(cardNumber)));

        } catch (NoSuchPaddingException |
                 NoSuchAlgorithmException |
                 InvalidKeyException |
                 IllegalBlockSizeException |
                 BadPaddingException ex) {

            throw new EncododeCardNumberException(String.format("Decode card error: %s message: %s", cardNumber, ex.getMessage()));
        }
    }

    public static String maskCard(String cardNumber) {
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
