package br.com.core.base.api.common.utils;

import static br.com.core.base.api.modules.auth.constant.AuthConstants.HASH_ALGORITHM;
import static br.com.core.base.api.modules.auth.constant.AuthConstants.MSG_HASH_ALGORITHM_NOT_FOUND;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CryptoUtils {

    public static String hashToken(String rawValue) {
        try {
            byte[] digest =
                    MessageDigest.getInstance(HASH_ALGORITHM)
                            .digest(rawValue.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(MSG_HASH_ALGORITHM_NOT_FOUND, ex);
        }
    }
}
