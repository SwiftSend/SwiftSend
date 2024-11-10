package org.swiftsend.utils;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;

public class Encryptor {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final IvParameterSpec IV = new IvParameterSpec("AbhishekSingh$15".getBytes()); // Example 16-byte IV

    // Constructor
    public Encryptor() {
    }

    public File encrypt(File inputFile, File outputFile, String keyString) throws Exception {
        SecretKeySpec key = createKeyFromString(keyString);
        return processFile(Cipher.ENCRYPT_MODE, inputFile, outputFile, key, IV);
    }

    public File decrypt(File inputFile, File outputFile, String keyString) throws Exception {
        SecretKeySpec key = createKeyFromString(keyString);
        return processFile(Cipher.DECRYPT_MODE, inputFile, outputFile, key, IV);
    }

    private SecretKeySpec createKeyFromString(String keyString) {
        if (keyString.length() != 16) {
            throw new IllegalArgumentException("Key must be exactly 16 characters long.");
        }
        byte[] keyBytes = keyString.getBytes();
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    private File processFile(int cipherMode, File inputFile, File outputFile, SecretKeySpec key, IvParameterSpec iv)
            throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(cipherMode, key, iv);

        try (FileInputStream fileInputStream = new FileInputStream(inputFile);
                FileOutputStream fileOutputStream = new FileOutputStream(outputFile);
                CipherOutputStream cipherOutputStream = (cipherMode == Cipher.ENCRYPT_MODE)
                        ? new CipherOutputStream(fileOutputStream, cipher)
                        : null;
                CipherInputStream cipherInputStream = (cipherMode == Cipher.DECRYPT_MODE)
                        ? new CipherInputStream(fileInputStream, cipher)
                        : null) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            if (cipherMode == Cipher.ENCRYPT_MODE) {
                while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                    cipherOutputStream.write(buffer, 0, bytesRead);
                }
                cipherOutputStream.flush();
            } else {
                try (FileOutputStream decryptedOutput = new FileOutputStream(outputFile)) {
                    while ((bytesRead = cipherInputStream.read(buffer)) != -1) {
                        decryptedOutput.write(buffer, 0, bytesRead);
                    }
                    decryptedOutput.flush();
                }
            }
        }

        return outputFile;
    }

    // Main method for testing
    public static void main(String[] args) {
        try {
            Encryptor encryptor = new Encryptor();
            String keyString = "example16charKey"; // Example 16-character key

            File inputFile = new File("path/to/input/file.txt");
            File encryptedFile = new File("path/to/encrypted/file.enc");
            File decryptedFile = new File("path/to/decrypted/file.txt");

            System.out.println("Encrypting file...");
            encryptor.encrypt(inputFile, encryptedFile, keyString);
            System.out.println("Encryption completed: " + encryptedFile.getAbsolutePath());

            System.out.println("Decrypting file...");
            encryptor.decrypt(encryptedFile, decryptedFile, keyString);
            System.out.println("Decryption completed: " + decryptedFile.getAbsolutePath());

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
