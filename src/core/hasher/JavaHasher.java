package core.hasher;

import exceptions.DexException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class JavaHasher implements Hasher{
    @Override
    public String hash(byte[] data) {
        try {
            MessageDigest hashingTool = MessageDigest.getInstance("SHA-256");
            byte[] hash = hashingTool.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new DexException("Wrong hashing algorithm SHA-256");
        }
    }
}
