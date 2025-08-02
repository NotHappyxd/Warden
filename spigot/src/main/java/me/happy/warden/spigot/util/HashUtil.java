package me.happy.warden.spigot.util;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class HashUtil {

    public static String getHash(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(ip.getBytes(StandardCharsets.UTF_8));

            return new BigInteger(1, hash).toString(36);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
