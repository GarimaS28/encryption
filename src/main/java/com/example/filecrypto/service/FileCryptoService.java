package com.example.filecrypto.service;

import org.springframework.stereotype.Service;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.Files;
import java.security.*;
import java.util.Base64;

@Service
public class FileCryptoService {
    private static final String ALGORITHM = "AES";
    private static final String HASH_ALGORITHM = "SHA-256";

    public SecretKey generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(128); // AES-128
        return keyGen.generateKey();
    }

    public String keyToBase64(SecretKey key) {
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public String hashFile(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        byte[] hashBytes = digest.digest(fileBytes);
        return Base64.getEncoder().encodeToString(hashBytes);
    }

    public void encryptFile(File inputFile, File outputFile, SecretKey key) throws Exception {
        cipherFile(Cipher.ENCRYPT_MODE, key, inputFile, outputFile);
    }

    public void decryptFile(File inputFile, File outputFile, SecretKey key) throws Exception {
        cipherFile(Cipher.DECRYPT_MODE, key, inputFile, outputFile);
    }

    private void cipherFile(int cipherMode, SecretKey key, File inputFile, File outputFile) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(cipherMode, key);

        try (FileInputStream in = new FileInputStream(inputFile);
             FileOutputStream out = new FileOutputStream(outputFile);
             CipherOutputStream cipherOut = new CipherOutputStream(out, cipher)) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                cipherOut.write(buffer, 0, bytesRead);
            }
        }
    }
}