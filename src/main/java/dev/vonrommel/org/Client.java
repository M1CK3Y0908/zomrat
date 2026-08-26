package dev.vonrommel.org;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import dev.vonrommel.org.exception.AdmissionException;
import dev.vonrommel.org.exception.AuthException;
import dev.vonrommel.org.exception.ConflictException;
import dev.vonrommel.org.exception.FisProxyException;
import dev.vonrommel.org.exception.OperationFailedException;
import dev.vonrommel.org.exception.OperationTimeoutException;
import dev.vonrommel.org.exception.TransportException;
import dev.vonrommel.org.internal.Hmac;
import dev.vonrommel.org.internal.Json;
import dev.vonrommel.org.model.Entrance;
import dev.vonrommel.org.model.Operation;
import dev.vonrommel.org.model.RawResponse;
import dev.vonrommel.org.model.SessionStatus;
import dev.vonrommel.org.model.StopResult;
import dev.vonrommel.org.model.UserProfile;
import dev.vonrommel.org.options.ChangeIpOptions;
import dev.vonrommel.org.options.ClientOptions;
import dev.vonrommel.org.options.ListOperationsOptions;
import dev.vonrommel.org.options.RequestOptions;
import dev.vonrommel.org.options.StartOptions;
import dev.vonrommel.org.options.WaitOptions;
import dev.vonrommel.org.transport.HttpURLConnectionTransport;
import dev.vonrommel.org.transport.Transport;

/**
 * FisProxy 用户会话核心客户端。
 * 兼容 Java 8+，无第三方运行时依赖。
 */
public class Client implements AutoCloseable {
    public static final String DEFAULT_BASE_URL = "https://api.fisproxy.org";
    static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    private static final int ADMISSION_REFRESH_SKEW_SECONDS = 5;
    private static final Set<String> REFRESHABLE_ADMISSION_CODES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(
                    "ADMISSION_EXPIRED",
                    "ADMISSION_PROCESS_EXPIRED",
                    "ADMISSION_INVALID",
                    "EDGE_ADMISSION_EXPIRED",
                    "REQUEST_TIMESTAMP_INVALID")));
    private static final Set<String> IDENTITY_TERMINATION_CODES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(
                    "USER_BANNED",
                    "ACCOUNT_PERMANENTLY_BANNED",
                    "SESSION_EXPIRED",
                    "SESSION_REVOKED",
                    "TOKEN_REVOKED")));
    private static final Set<String> UNSIGNED_PATHS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("/api/v1/auth/admission")));

    private final String token;
    private final String baseUrl;
    private final String clientId;
    private final Duration timeout;
    private final String userAgent;
    private final Transport transport;
    private final Object lock = new Object();
    private Admission admission;

    public Client(String token) {
        this(token, ClientOptions.defaults());
    }

    public Client(String token, ClientOptions options) {
        if (options == null) {
            options = ClientOptions.defaults();
        }
        String cleaned = token == null ? "" : token.trim();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("token is required");
        }
        String generated = (options.clientId() == null || options.clientId().trim().isEmpty())
                ? UUID.randomUUID().toString().replace("-", "")
                : options.clientId();
        if (!Hmac.validClientId(generated)) {
            throw new IllegalArgumentException("client_id must match [A-Za-z0-9._~:-]{1,96}");
        }
        String base = options.baseUrl() == null || options.baseUrl().trim().isEmpty()
                ? DEFAULT_BASE_URL
                : options.baseUrl();
        this.token = cleaned;
        this.baseUrl = stripTrailingSlash(base);
        this.clientId = generated;
        this.timeout = options.timeout() == null ? DEFAULT_TIMEOUT : options.timeout();
        this.userAgent = options.userAgent() == null || options.userAgent().trim().isEmpty()
                ? "fisproxy-java/" + Version.VERSION
                : options.userAgent();
        int timeoutMs = (int) this.timeout.toMillis();
        this.transport = options.transport() == null
                ? new HttpURLConnectionTransport(timeoutMs, timeoutMs)
                : options.transport();
    }

    public static Client fromEnv() {
        return fromEnv(System.getenv(), ClientOptions.defaults());
    }

    public static Client fromEnv(ClientOptions options) {
        return fromEnv(System.getenv(), options);
    }

    static Client fromEnv(Map<String, String> env, ClientOptions options) {
        if (options == null) {
            options = ClientOptions.defaults();
        }
        String token = trimToNull(env == null ? null : env.get("FISPROXY_API_TOKEN"));
        if (token == null) {
            throw new IllegalArgumentException("FISPROXY_API_TOKEN is required");
        }
        String base = firstNonBlank(options.baseUrl(), env == null ? null : env.get("FISPROXY_API_BASE"), DEFAULT_BASE_URL);
        String clientId = firstNonBlank(options.clientId(), env == null ? null : env.get("FISPROXY_CLIENT_ID"), null);
        return new Client(token, ClientOptions.builder()
                .baseUrl(base)
                .clientId(clientId)
                .timeout(options.timeout())
                .userAgent(options.userAgent())
                .transport(options.transport())
                .build());
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String clientId() {
        return clientId;
    }

    @Override
    public void close() {
        synchronized (lock) {
            admission = null;
        }
    }

    /** 查询当前账户 (GET /api/v1/me) */
    public UserProfile me() {
        return UserProfile.fromResponse(request("GET", "/api/v1/me"));
    }

    /** 列出可用服务 (GET /api/v1/me/services) */
    public List<Map<String, Object>> services() {
        Map<String, Object> payload = request("GET", "/api/v1/me/services");
        Object items = payload.get("services");
        if (!(items instanceof List<?>)) {
            return Collections.emptyList();
        }
        List<?> list = (List<?>) items;
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Object item : list) {
            if (item instanceof Map<?, ?>) {
                result.add(Json.freeze(Json.asObject(item)));
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** 查询会话与连接入口 (GET /api/v1/sessions/status) */
    public SessionStatus status() {
        return SessionStatus.fromResponse(request("GET", "/api/v1/sessions/status"));
    }

    /** 查询可用连接入口 (GET /api/v1/me/entrances) */
    public List<Map<String, Object>> entrances() {
        return entrances(null);
    }

    /** 按服务查询入口 (GET /api/v1/me/entrances?serviceId=) */
    public List<Map<String, Object>> entrances(String serviceId) {
        Map<String, Object> query = new LinkedHashMap<String, Object>();
        if (serviceId != null) {
            query.put("serviceId", serviceId);
        }
        Map<String, Object> payload = request("GET", "/api/v1/me/entrances", RequestOptions.builder().query(query).build());
        Object items = payload.get("entrances");
        if (!(items instanceof List<?>)) {
            return Collections.emptyList();
        }
        List<?> list = (List<?>) items;
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Object item : list) {
            if (item instanceof Map<?, ?>) {
                result.add(Json.freeze(Json.asObject(item)));
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** 开始计费会话 (POST /api/v1/sessions/start)，默认 wait=true */
    public Operation start() {
        return start(StartOptions.defaults());
    }

    /** 开始计费会话 (POST /api/v1/sessions/start) */
    public Operation start(StartOptions options) {
        if (options == null) {
            options = StartOptions.defaults();
        }
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        if (options.serviceId() != null) {
            body.put("serviceId", options.serviceId());
        }
        if (options.target() != null) {
            body.put("target", options.target());
        }
        if (options.autoNfa() != null) {
            body.put("autoNfa", options.autoNfa());
        }
        if (options.nfaItemId() != null) {
            body.put("nfaItemId", options.nfaItemId());
        }
        if (options.reuseNfaItemId() != null) {
            body.put("reuseNfaItemId", options.reuseNfaItemId());
        }
        if (options.nfaSource() != null) {
            body.put("nfaSource", options.nfaSource());
        }
        if (options.nfaSku() != null) {
            body.put("nfaSku", options.nfaSku());
        }
        if (options.tryPreviousNfa() != null) {
            body.put("tryPreviousNfa", options.tryPreviousNfa());
        }
        String idempotency = options.idempotencyKey() == null || options.idempotencyKey().trim().isEmpty()
                ? newIdempotencyKey()
                : options.idempotencyKey();
        Operation operation = operationFromPayload(request("POST", "/api/v1/sessions/start", RequestOptions.builder()
                .jsonBody(body)
                .idempotencyKey(idempotency)
                .build()));
        if (options.shouldWait()) {
            return waitOperation(operation.id(), WaitOptions.builder()
                    .timeoutSeconds(options.timeoutSeconds())
                    .intervalSeconds(options.intervalSeconds())
                    .build());
        }
        return operation;
    }

    /** 更换出口 IP (POST /api/v1/sessions/change-ip)，默认 wait=true, waitRouteAck=true */
    public Operation changeIp() {
        return changeIp(ChangeIpOptions.defaults());
    }

    /** 更换出口 IP (POST /api/v1/sessions/change-ip) */
    public Operation changeIp(ChangeIpOptions options) {
        if (options == null) {
            options = ChangeIpOptions.defaults();
        }
        String idempotency = options.idempotencyKey() == null || options.idempotencyKey().trim().isEmpty()
                ? newIdempotencyKey()
                : options.idempotencyKey();
        Operation operation = operationFromPayload(request("POST", "/api/v1/sessions/change-ip", RequestOptions.builder()
                .jsonBody(Collections.<String, Object>emptyMap())
                .idempotencyKey(idempotency)
                .build()));
        if (!options.shouldWait()) {
            return operation;
        }
        Operation finished = waitOperation(operation.id(), WaitOptions.builder()
                .timeoutSeconds(options.timeoutSeconds())
                .intervalSeconds(options.intervalSeconds())
                .build());
        if (options.waitRouteAck() && finished.succeeded() && !finished.routeAcked()) {
            return waitOperation(operation.id(), WaitOptions.builder()
                    .timeoutSeconds(options.timeoutSeconds())
                    .intervalSeconds(options.intervalSeconds())
                    .until(new Predicate<Operation>() {
                        @Override
                        public boolean test(Operation item) {
                            return item.terminal() && (item.routeAcked() || !item.succeeded());
                        }
                    })
                    .build());
        }
        return finished;
    }

    /** 停止计费 (POST /api/v1/sessions/stop)，同步返回结算结果 */
    public StopResult stop() {
        return StopResult.fromResponse(request("POST", "/api/v1/sessions/stop", RequestOptions.builder()
                .jsonBody(Collections.<String, Object>emptyMap())
                .build()));
    }

    /** 获取指定异步操作状态 (GET /api/v1/operations/{id}) */
    public Operation getOperation(String operationId) {
        Map<String, Object> payload = request("GET", "/api/v1/operations/" + Hmac.quote(operationId, ""));
        return operationFromPayload(payload);
    }

    /** 查询操作列表 (GET /api/v1/operations) */
    public List<Operation> listOperations() {
        return listOperations(ListOperationsOptions.defaults());
    }

    /** 按条件查询操作列表 (GET /api/v1/operations) */
    public List<Operation> listOperations(ListOperationsOptions options) {
        if (options == null) {
            options = ListOperationsOptions.defaults();
        }
        Map<String, Object> query = new LinkedHashMap<String, Object>();
        query.put("status", options.status());
        query.put("kind", options.kind());
        query.put("limit", options.limit() == null ? null : String.valueOf(options.limit()));
        Map<String, Object> payload = request("GET", "/api/v1/operations", RequestOptions.builder().query(query).build());
        Object items = payload.get("operations");
        if (!(items instanceof List<?>)) {
            return Collections.emptyList();
        }
        List<?> list = (List<?>) items;
        List<Operation> result = new ArrayList<Operation>();
        for (Object item : list) {
            result.add(Operation.fromMapping(item));
        }
        return Collections.unmodifiableList(result);
    }

    /** 取消指定操作 (POST /api/v1/operations/{id}/cancel) */
    public Operation cancelOperation(String operationId) {
        Map<String, Object> payload = request(
                "POST",
                "/api/v1/operations/" + Hmac.quote(operationId, "") + "/cancel",
                RequestOptions.builder().jsonBody(Collections.<String, Object>emptyMap()).build());
        return operationFromPayload(payload);
    }

    /** 轮询等待操作结束 */
    public Operation waitOperation(String operationId) {
        return waitOperation(operationId, WaitOptions.defaults());
    }

    /** 按指定选项轮询等待操作结束 */
    public Operation waitOperation(String operationId, WaitOptions options) {
        if (options == null) {
            options = WaitOptions.defaults();
        }
        long deadline = System.nanoTime() + secondsToNanos(options.timeoutSeconds());
        Operation last = null;
        Predicate<Operation> predicate = options.until() == null ? new Predicate<Operation>() {
            @Override
            public boolean test(Operation op) {
                return op.terminal();
            }
        } : options.until();
        while (System.nanoTime() < deadline) {
            last = getOperation(operationId);
            if (predicate.test(last)) {
                if ("failed".equals(last.status()) || "canceled".equals(last.status())) {
                    throw new OperationFailedException(last);
                }
                return last;
            }
            sleepSeconds(Math.max(options.intervalSeconds(), 0.05));
        }
        throw new OperationTimeoutException(operationId, last);
    }

    /** 发起通用 HTTP 请求 */
    public Map<String, Object> request(String method, String path) {
        return request(method, path, RequestOptions.none());
    }

    /** 发起带选项的通用 HTTP 请求 */
    public Map<String, Object> request(String method, String path, RequestOptions options) {
        if (options == null) {
            options = RequestOptions.none();
        }
        if (path == null || !path.startsWith("/") || path.startsWith("//") || path.contains("\\")) {
            throw new IllegalArgumentException("path must be an absolute URL path");
        }
        String target = Hmac.withQuery(path, options.query());
        String methodUpper = method.toUpperCase();
        byte[] body;
        String contentType;
        if (options.jsonBody() == null) {
            body = new byte[0];
            contentType = "";
        } else {
            body = Json.dumps(new LinkedHashMap<String, Object>(options.jsonBody()));
            contentType = "application/json";
        }
        String pathname = path.split("\\?", 2)[0];
        boolean shouldSign = options.sign() == null ? !UNSIGNED_PATHS.contains(pathname) : options.sign();
        String idempotency = options.idempotencyKey() == null ? "" : options.idempotencyKey();
        return send(methodUpper, target, body, contentType, idempotency, shouldSign, true);
    }

    private Map<String, Object> send(
            String method,
            String target,
            byte[] body,
            String contentType,
            String idempotencyKey,
            boolean sign,
            boolean allowRefresh) {
        Map<String, String> headers = new LinkedHashMap<String, String>();
        headers.put("Accept", "application/json");
        headers.put("Authorization", "Bearer " + token);
        headers.put("User-Agent", userAgent);
        headers.put("X-FP-Content-Length", Integer.toString(body.length));
        headers.put("X-FP-Content-SHA256", Hmac.sha256B64Url(body));
        if (!contentType.isEmpty()) {
            headers.put("Content-Type", contentType);
        }
        if (!idempotencyKey.isEmpty()) {
            headers.put("Idempotency-Key", idempotencyKey);
        }
        if (sign) {
            synchronized (lock) {
                Admission current = ensureAdmission();
                headers.putAll(signatureHeaders(current, method, target, body, contentType, idempotencyKey));
            }
        }
        RawResponse response = transport.exchange(method, baseUrl + target, headers, body.length == 0 ? null : body);
        Object payload = decodePayload(response);
        if (sign && allowRefresh && isRefreshableAdmissionFailure(response.status(), payload)) {
            synchronized (lock) {
                admission = null;
            }
            return send(method, target, body, contentType, idempotencyKey, sign, false);
        }
        if (response.status() >= 400 || isErrorPayload(payload)) {
            throw errorFromResponse(response.status(), payload);
        }
        if (!(payload instanceof Map<?, ?>)) {
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "INVALID_RESPONSE");
            err.put("message", "expected a JSON object");
            throw new FisProxyException(response.status(), err);
        }
        return Json.asObject(payload);
    }

    private Admission ensureAdmission() {
        long now = System.currentTimeMillis() / 1000L;
        Admission current = admission;
        if (current != null && current.expiresAt > now + ADMISSION_REFRESH_SKEW_SECONDS) {
            return current;
        }
        return exchangeAdmission();
    }

    private Admission exchangeAdmission() {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("clientId", clientId);
        Map<String, Object> payload = send(
                "POST",
                "/api/v1/auth/admission",
                Json.dumps(body),
                "application/json",
                "",
                false,
                false);
        Object admissionToken = payload.get("admission");
        Object requestKey = payload.get("requestKey");
        Object subject = payload.get("subject");
        Object admissionId = payload.get("admissionId");
        Long expiresAt = Hmac.asLong(payload.get("expiresAt"));
        Long serverTime = Hmac.asLong(payload.get("serverTime"));
        Object serverEpoch = payload.get("serverEpoch");
        if (!Boolean.TRUE.equals(payload.get("ok"))
                || !(admissionToken instanceof String)
                || !(requestKey instanceof String)
                || !(subject instanceof String)
                || !(admissionId instanceof String)
                || expiresAt == null
                || serverTime == null
                || !(serverEpoch instanceof String)) {
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "INVALID_ADMISSION");
            err.put("message", "invalid admission exchange response");
            throw new AdmissionException(500, err);
        }
        String admissionText = (String) admissionToken;
        String requestKeyText = (String) requestKey;
        String subjectText = (String) subject;
        String admissionIdText = (String) admissionId;
        String serverEpochText = (String) serverEpoch;

        Map<String, Object> parsed;
        try {
            parsed = Hmac.parseAdmissionPayload(admissionText);
        } catch (IllegalArgumentException exception) {
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "INVALID_ADMISSION");
            err.put("message", "invalid admission exchange response");
            throw new AdmissionException(500, err);
        }
        if (!subjectText.equals(parsed.get("subject"))
                || !admissionIdText.equals(parsed.get("admissionId"))
                || !clientId.equals(parsed.get("clientId"))
                || !expiresAt.equals(Hmac.asLong(parsed.get("expiresAt")))) {
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "INVALID_ADMISSION");
            err.put("message", "admission payload mismatch");
            throw new AdmissionException(500, err);
        }
        Admission credential = new Admission(
                admissionText,
                requestKeyText,
                subjectText,
                admissionIdText,
                expiresAt,
                serverTime,
                serverEpochText,
                parsed,
                serverTime - System.currentTimeMillis(),
                0L);
        this.admission = credential;
        return credential;
    }

    private Map<String, String> signatureHeaders(
            Admission current,
            String method,
            String target,
            byte[] body,
            String contentType,
            String idempotencyKey) {
        String sequence = Hmac.formatSequence(current.sequence);
        current.sequence += 1;
        String timestamp = Long.toString(Math.round((double) (System.currentTimeMillis() + current.clockOffsetMs)));
        if (timestamp.length() != 13) {
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "REQUEST_TIMESTAMP_INVALID");
            err.put("message", "signed timestamp must be 13-digit unix milliseconds");
            throw new AdmissionException(400, err);
        }
        String contentLength = Integer.toString(body.length);
        String bodySha256 = Hmac.sha256B64Url(body);
        String canonical = Hmac.canonicalRequest(
                String.valueOf(current.payload.get("aud")),
                String.valueOf(current.payload.get("subject")),
                String.valueOf(current.payload.get("credentialId")),
                String.valueOf(current.payload.get("admissionId")),
                String.valueOf(current.payload.get("clientId")),
                sequence,
                timestamp,
                method,
                target,
                contentType,
                contentLength,
                idempotencyKey,
                bodySha256);
        String signature = Hmac.signRequest(current.requestKey, canonical);
        Map<String, String> headers = new LinkedHashMap<String, String>();
        headers.put("X-FP-Admission", current.admission);
        headers.put("X-FP-Subject", current.subject);
        headers.put("X-FP-Timestamp", timestamp);
        headers.put("X-FP-Client", String.valueOf(current.payload.get("clientId")));
        headers.put("X-FP-Sequence", sequence);
        headers.put("X-FP-Content-Length", contentLength);
        headers.put("X-FP-Content-SHA256", bodySha256);
        headers.put("X-FP-Signature", signature);
        return headers;
    }

    private static Object decodePayload(RawResponse response) {
        byte[] body = response.bodyRaw();
        if (body.length == 0) {
            return Collections.emptyMap();
        }
        String text = new String(body, StandardCharsets.UTF_8);
        try {
            return Json.parse(text);
        } catch (RuntimeException exception) {
            String snippet = text.length() > 300 ? text.substring(0, 300) : text;
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "INVALID_RESPONSE");
            err.put("message", snippet.isEmpty() ? "HTTP " + response.status() : snippet);
            return err;
        }
    }

    private static boolean isErrorPayload(Object payload) {
        if (!(payload instanceof Map<?, ?>)) {
            return false;
        }
        Map<?, ?> map = (Map<?, ?>) payload;
        if (Boolean.TRUE.equals(map.get("ok"))) {
            return false;
        }
        return Boolean.FALSE.equals(map.get("ok")) || Boolean.FALSE.equals(map.get("success"));
    }

    private static boolean isRefreshableAdmissionFailure(int status, Object payload) {
        if (status != 401 && status != 403) {
            return false;
        }
        return REFRESHABLE_ADMISSION_CODES.contains(FisProxyException.errorCodeOf(payload));
    }

    private static Operation operationFromPayload(Map<String, Object> payload) {
        Object operation = payload.get("operation");
        return Operation.fromMapping(operation != null ? operation : payload);
    }

    private static FisProxyException errorFromResponse(int status, Object payload) {
        Map<String, Object> data;
        if (payload instanceof Map<?, ?>) {
            data = Json.asObject((Map<?, ?>) payload);
        } else {
            data = new LinkedHashMap<String, Object>();
            data.put("message", String.valueOf(payload));
        }
        String code = FisProxyException.errorCodeOf(data);
        if (IDENTITY_TERMINATION_CODES.contains(code) || (status == 401 && (code.isEmpty() || "UNAUTHORIZED".equals(code)))) {
            return new AuthException(status, data);
        }
        if (REFRESHABLE_ADMISSION_CODES.contains(code) || code.startsWith("ADMISSION_") || code.startsWith("REQUEST_")) {
            return new AdmissionException(status, data);
        }
        if (status == 409 || "OPERATION_CONFLICT".equals(code)) {
            return new ConflictException(status, data);
        }
        return new FisProxyException(status, data, FisProxyException.errorMessageOf(data, "HTTP " + status));
    }

    private static String newIdempotencyKey() {
        return UUID.randomUUID().toString();
    }

    private static String stripTrailingSlash(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(0, end);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.trim();
        return stripped.isEmpty() ? null : stripped;
    }

    private static String firstNonBlank(String first, String second, String fallback) {
        String a = trimToNull(first);
        if (a != null) {
            return a;
        }
        String b = trimToNull(second);
        if (b != null) {
            return b;
        }
        return fallback;
    }

    private static long secondsToNanos(double seconds) {
        return (long) (seconds * 1000000000.0);
    }

    private static void sleepSeconds(double seconds) {
        try {
            long millis = Math.max(1L, Math.round(seconds * 1000.0));
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            Map<String, Object> err = new LinkedHashMap<String, Object>();
            err.put("errorCode", "TRANSPORT_ERROR");
            err.put("message", "interrupted");
            throw new TransportException(0, err);
        }
    }

    private static final class Admission {
        private final String admission;
        private final String requestKey;
        private final String subject;
        private final String admissionId;
        private final long expiresAt;
        private final long serverTime;
        private final String serverEpoch;
        private final Map<String, Object> payload;
        private final long clockOffsetMs;
        private long sequence;

        private Admission(
                String admission,
                String requestKey,
                String subject,
                String admissionId,
                long expiresAt,
                long serverTime,
                String serverEpoch,
                Map<String, Object> payload,
                long clockOffsetMs,
                long sequence) {
            this.admission = admission;
            this.requestKey = requestKey;
            this.subject = subject;
            this.admissionId = admissionId;
            this.expiresAt = expiresAt;
            this.serverTime = serverTime;
            this.serverEpoch = serverEpoch;
            this.payload = payload;
            this.clockOffsetMs = clockOffsetMs;
            this.sequence = sequence;
        }
    }
}
