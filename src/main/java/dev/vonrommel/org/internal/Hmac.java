package dev.vonrommel.org.internal;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** HMAC v2 helpers matching the Python SDK and user-session API. Compatible with Java 8+. */
public final class Hmac {
    public static final String CANONICAL_PREFIX = "FISPROXY-REQUEST-V2";
    public static final String EMPTY_BODY_SHA256 = sha256B64Url(new byte[0]);
    private static final Pattern CLIENT_ID_RE = Pattern.compile("^[A-Za-z0-9._~:-]{1,96}$");
    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    private Hmac() {
    }

    public static String b64url(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    public static byte[] b64urlDecode(String value) {
        return Base64.getUrlDecoder().decode(value);
    }

    public static String sha256B64Url(byte[] body) {
        try {
            return b64url(MessageDigest.getInstance("SHA-256").digest(body));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required", exception);
        }
    }

    public static boolean validClientId(String value) {
        return value != null && CLIENT_ID_RE.matcher(value).matches();
    }

    public static String normalizeContentType(String value) {
        if (value == null) {
            return "";
        }
        String text = value.trim().toLowerCase(Locale.ROOT);
        text = text.replaceAll("\\s*;\\s*", ";");
        return text.replaceAll("\\s*=\\s*", "=");
    }

    public static String canonicalRequest(
            String aud,
            String subject,
            String credentialId,
            String admissionId,
            String clientId,
            String sequence,
            String timestamp,
            String method,
            String target,
            String contentType,
            String contentLength,
            String idempotencyKey,
            String bodySha256) {
        StringBuilder sb = new StringBuilder();
        sb.append(CANONICAL_PREFIX).append("\n");
        sb.append(aud).append("\n");
        sb.append(subject).append("\n");
        sb.append(credentialId).append("\n");
        sb.append(admissionId).append("\n");
        sb.append(clientId).append("\n");
        sb.append(sequence).append("\n");
        sb.append(timestamp).append("\n");
        sb.append(method).append("\n");
        sb.append(target).append("\n");
        sb.append(normalizeContentType(contentType)).append("\n");
        sb.append(contentLength).append("\n");
        sb.append(idempotencyKey).append("\n");
        sb.append(bodySha256);
        return sb.toString();
    }

    public static String signRequest(String requestKey, String canonical) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(b64urlDecode(requestKey), "HmacSHA256"));
            return b64url(mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("HMAC-SHA256 is required", exception);
        } catch (InvalidKeyException exception) {
            throw new IllegalStateException("Invalid HMAC key", exception);
        }
    }

    public static Map<String, Object> parseAdmissionPayload(String token) {
        if (token == null) {
            throw new IllegalArgumentException("invalid admission token");
        }
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3 || !"a2".equals(parts[0]) || parts[1].isEmpty() || parts[2].isEmpty()) {
            throw new IllegalArgumentException("invalid admission token");
        }
        Object parsed;
        try {
            parsed = Json.parse(new String(b64urlDecode(parts[1]), StandardCharsets.UTF_8));
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("invalid admission payload", exception);
        }
        if (!(parsed instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("invalid admission payload");
        }
        Map<String, Object> payload = Json.asObject(parsed);
        if (!Long.valueOf(2L).equals(asLong(payload.get("version")))) {
            throw new IllegalArgumentException("unsupported admission version");
        }
        List<String> requiredKeys = Arrays.asList(
                "version", "aud", "admissionId", "subject", "credentialId", "clientId", "serverEpoch", "expiresAt");
        for (String key : requiredKeys) {
            if (!payload.containsKey(key)) {
                throw new IllegalArgumentException("invalid admission payload");
            }
        }
        return payload;
    }

    public static String formatSequence(long value) {
        if (value < 0) {
            throw new ArithmeticException("admission sequence exhausted");
        }
        return Long.toString(value);
    }

    public static String quote(String value, String extraSafe) {
        if (value == null) {
            return "";
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        StringBuilder result = new StringBuilder(bytes.length);
        for (byte raw : bytes) {
            int character = raw & 0xff;
            if (isUnreserved(character) || (extraSafe != null && extraSafe.indexOf(character) >= 0)) {
                result.append((char) character);
            } else {
                result.append('%');
                result.append(HEX[character >>> 4]);
                result.append(HEX[character & 0x0f]);
            }
        }
        return result.toString();
    }

    public static String withQuery(String path, Map<String, ?> query) {
        if (query == null || query.isEmpty()) {
            return path;
        }
        StringBuilder encoded = new StringBuilder();
        for (Map.Entry<String, ?> entry : query.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                continue;
            }
            if (encoded.length() > 0) {
                encoded.append('&');
            }
            encoded.append(quote(entry.getKey(), "/"));
            encoded.append('=');
            encoded.append(quote(String.valueOf(value), "/"));
        }
        if (encoded.length() == 0) {
            return path;
        }
        return path + "?" + encoded.toString();
    }

    public static Long asLong(Object value) {
        if (value instanceof Boolean) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof Short) {
            return ((Short) value).longValue();
        }
        if (value instanceof Byte) {
            return ((Byte) value).longValue();
        }
        if (value instanceof java.math.BigDecimal) {
            try {
                return ((java.math.BigDecimal) value).stripTrailingZeros().longValueExact();
            } catch (ArithmeticException exception) {
                return null;
            }
        }
        if (value instanceof Double) {
            Double number = (Double) value;
            if (number == Math.rint(number) && !number.isInfinite() && !number.isNaN()) {
                return number.longValue();
            }
        }
        if (value instanceof Float) {
            Float number = (Float) value;
            if (number == Math.rint(number) && !number.isInfinite() && !number.isNaN()) {
                return number.longValue();
            }
        }
        return null;
    }

    public static Map<String, Object> linked(Map<String, ?> source) {
        return source == null ? new LinkedHashMap<String, Object>() : new LinkedHashMap<String, Object>(source);
    }

    private static boolean isUnreserved(int character) {
        return (character >= 'A' && character <= 'Z')
                || (character >= 'a' && character <= 'z')
                || (character >= '0' && character <= '9')
                || character == '-'
                || character == '.'
                || character == '_'
                || character == '~';
    }
}
