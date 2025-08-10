package com.example.filecrypto.controller;

import com.example.filecrypto.service.FileCryptoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import javax.crypto.SecretKey;
import java.io.File;

@RestController
@RequestMapping("/api/files")
public class FileCryptoController {

    @Autowired
    private FileCryptoService fileCryptoService;

    @PostMapping("/process")
    public String processFile(@RequestParam("file") MultipartFile file) throws Exception {
        // 1. Save uploaded file
        File originalFile = File.createTempFile("original-", file.getOriginalFilename());
        file.transferTo(originalFile);
        originalFile.deleteOnExit();

        // 2. Generate hash
        String originalHash = fileCryptoService.hashFile(originalFile);

        // 3. Generate key and encrypt
        SecretKey key = fileCryptoService.generateKey();
        File encryptedFile = File.createTempFile("encrypted-", ".enc");
        fileCryptoService.encryptFile(originalFile, encryptedFile, key);
        encryptedFile.deleteOnExit();

        // 4. Decrypt
        File decryptedFile = File.createTempFile("decrypted-", file.getOriginalFilename());
        fileCryptoService.decryptFile(encryptedFile, decryptedFile, key);
        decryptedFile.deleteOnExit();

        // 5. Verify hash
        String decryptedHash = fileCryptoService.hashFile(decryptedFile);
        boolean isMatch = originalHash.equals(decryptedHash);

        return String.format(
                "Original Hash: %s%n" +
                        "AES Key (Base64): %s%n" +
                        "Decrypted Hash: %s%n" +
                        "Hashes Match: %s",
                originalHash,
                fileCryptoService.keyToBase64(key),
                decryptedHash,
                isMatch
        );
    }
}