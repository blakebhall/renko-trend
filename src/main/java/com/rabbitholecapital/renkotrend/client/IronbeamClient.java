package com.rabbitholecapital.renkotrend.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Lightweight Ironbeam REST + WebSocket client.
 *
 * - Uses Java 11 HttpClient and built-in WebSocket API
 * - JSON mapping via Jackson
 *
 * NOTE: This is a minimal production-ready starting point: add retries/backoff,
 * validation, logging, and thorough error handling before using with real money.
 *
 * Docs / OpenAPI: https://docs.ironbeamapi.com/
 */
public class IronbeamClient {
    private final String baseUrl;         // e.g. "https://demo.ironbeamapi.com/v2"
    private final String wsBase;         // e.g. "wss://demo.ironbeamapi.com/v2"
    private final HttpClient http;
    private final ObjectMapper json;
    private volatile String bearerToken; // "Bearer <token>" stored as token string (no "Bearer " prefix)
    private final Duration defaultTimeout = Duration.ofSeconds(20);

    public IronbeamClient(String baseUrl, String wsBase) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length()-1) : baseUrl;
        this.wsBase = wsBase.endsWith("/") ? wsBase.substring(0, wsBase.length()-1) : wsBase;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.json = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .setSerializationInclusion(JsonInclude.Include.NON_NULL)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    // -----------------------
    // Authentication
    // POST /auth   (body: { username, password })
    // returns JSON { token: "..." }
    // -----------------------
    public String authenticate(String username, String password) throws Exception {
        Map<String, String> body = Map.of("username", username, "password", password);
        String reqJson = json.writeValueAsString(body);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/auth"))
                .timeout(defaultTimeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(reqJson))
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new RuntimeException("Auth failed: " + resp.statusCode() + " -> " + resp.body());
        }
        Map<String, Object> map = json.readValue(resp.body(), new TypeReference<>(){});
        String token = (String) map.get("token");
        if (token == null || token.isBlank()) throw new RuntimeException("Auth response missing token: " + resp.body());
        this.bearerToken = token;
        return token;
    }

    private HttpRequest.Builder withAuth(HttpRequest.Builder b) {
        if (bearerToken != null && !bearerToken.isBlank()) {
            b.header("Authorization", "Bearer " + bearerToken);
        }
        b.header("Accept", "application/json");
        return b;
    }

    // -----------------------
    // Place order
    // POST /order/{accountId}
    // body: see docs (exchSym, side, quantity, orderType, limitPrice, stopPrice, duration, etc.)
    // -----------------------
    public PlaceOrderResponse placeOrder(PlaceOrderRequest request) throws Exception {
        if (request == null) throw new IllegalArgumentException("request required");
        String accountId = request.getAccountId();
        String url = String.format("%s/order/%s", baseUrl, accountId);
        String bodyJson = json.writeValueAsString(request);

        HttpRequest req = withAuth(HttpRequest.newBuilder())
                .uri(URI.create(url))
                .timeout(defaultTimeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(bodyJson))
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            return json.readValue(resp.body(), PlaceOrderResponse.class);
        } else {
            throw new RuntimeException("placeOrder failed: " + resp.statusCode() + " -> " + resp.body());
        }
    }

    // -----------------------
    // Cancel order
    // DELETE /order/{accountId}/cancel/{orderId}
    // -----------------------
    public CancelOrderResponse cancelOrder(String accountId, String orderId) throws Exception {
        String url = String.format("%s/order/%s/cancel/%s", baseUrl, accountId, encode(orderId));
        HttpRequest req = withAuth(HttpRequest.newBuilder())
                .uri(URI.create(url))
                .timeout(defaultTimeout)
                .DELETE()
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            return json.readValue(resp.body(), CancelOrderResponse.class);
        } else {
            throw new RuntimeException("cancelOrder failed: " + resp.statusCode() + " -> " + resp.body());
        }
    }

    // -----------------------
    // Get orders
    // GET /order/{accountId}
    // -----------------------
    public OrdersResponse getOrders(String accountId) throws Exception {
        String url = String.format("%s/order/%s", baseUrl, accountId);
        HttpRequest req = withAuth(HttpRequest.newBuilder())
                .uri(URI.create(url))
                .timeout(defaultTimeout)
                .GET()
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            return json.readValue(resp.body(), OrdersResponse.class);
        } else {
            throw new RuntimeException("getOrders failed: " + resp.statusCode() + " -> " + resp.body());
        }
    }

    // -----------------------
    // Streaming support: create streamId and open WebSocket
    // POST/GET /stream/create then open wss://{host}/v2/stream/{streamId}?token={token}
    // -----------------------
    public StreamCreateResponse createStream() throws Exception {
        String url = baseUrl + "/stream/create";
        HttpRequest req = withAuth(HttpRequest.newBuilder())
                .uri(URI.create(url))
                .timeout(defaultTimeout)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            return json.readValue(resp.body(), StreamCreateResponse.class);
        } else {
            throw new RuntimeException("createStream failed: " + resp.statusCode() + " -> " + resp.body());
        }
    }

    /**
     * Connect to the stream with a simple WebSocket and pass messages to messageHandler.
     * This example treats server messages as text.
     */
    public CompletableFuture<Void> connectStream(String streamId, java.util.function.Consumer<String> messageHandler) {
        if (bearerToken == null) throw new IllegalStateException("authenticate() first");
        String wsUrl = String.format("%s/stream/%s?token=%s", wsBase, streamId, bearerToken);
        CompletableFuture<Void> cf = new CompletableFuture<>();
        WebSocket.Listener listener = new WebSocket.Listener() {
            private final StringBuilder sb = new StringBuilder();

            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                sb.append(data);
                if (last) {
                    String msg = sb.toString();
                    sb.setLength(0);
                    try {
                        messageHandler.accept(msg);
                    } catch (Throwable t) {
                        t.printStackTrace();
                    }
                }
                webSocket.request(1);
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public void onOpen(WebSocket webSocket) {
                System.out.println("WebSocket open: " + wsUrl);
                webSocket.request(1);
            }

            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                System.out.printf("WebSocket closed: %d %s%n", statusCode, reason);
                cf.complete(null);
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public void onError(WebSocket webSocket, Throwable error) {
                System.err.println("WebSocket error: " + error.getMessage());
                cf.completeExceptionally(error);
            }

            @Override
            public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
                // Not expected for textual stream, but handle gracefully
                webSocket.request(1);
                return CompletableFuture.completedFuture(null);
            }
        };

        http.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .buildAsync(URI.create(wsUrl), listener)
                .whenComplete((ws, ex) -> {
                    if (ex != null) {
                        cf.completeExceptionally(ex);
                    } else {
                        // ws object provided; cf will be completed onClose/onError
                    }
                });

        return cf;
    }

    // -----------------------
    // Utility / encoding
    // -----------------------
    private static String encode(String v) {
        return v.replace(" ", "%20"); // simplistic - adapt to URLEncoder if needed
    }

    // -----------------------
    // DTO classes (minimal)
    // -----------------------
    public static class PlaceOrderRequest {
        // Required fields per docs
        private String accountId;
        private String exchSym;   // e.g. "XCME:ES.U25"
        private String side;      // "BUY" or "SELL"
        private Double quantity;  // double
        private String orderType; // "MARKET","LIMIT","STOP","STOP_LIMIT"
        private Double limitPrice;
        private Double stopPrice;
        private String duration;  // "0" = DAY, "1" = GTC
        private Boolean waitForOrderId; // default true

        // getters/setters...
        public PlaceOrderRequest() {}
        public String getAccountId() { return accountId; }
        public void setAccountId(String accountId) { this.accountId = accountId; }
        public String getExchSym() { return exchSym; }
        public void setExchSym(String exchSym) { this.exchSym = exchSym; }
        public String getSide() { return side; }
        public void setSide(String side) { this.side = side; }
        public Double getQuantity() { return quantity; }
        public void setQuantity(Double quantity) { this.quantity = quantity; }
        public String getOrderType() { return orderType; }
        public void setOrderType(String orderType) { this.orderType = orderType; }
        public Double getLimitPrice() { return limitPrice; }
        public void setLimitPrice(Double limitPrice) { this.limitPrice = limitPrice; }
        public Double getStopPrice() { return stopPrice; }
        public void setStopPrice(Double stopPrice) { this.stopPrice = stopPrice; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public Boolean getWaitForOrderId() { return waitForOrderId; }
        public void setWaitForOrderId(Boolean waitForOrderId) { this.waitForOrderId = waitForOrderId; }
    }

    public static class PlaceOrderResponse {
        public String status;
        public String message;
        public List<Map<String, Object>> orders; // the API returns orders array; keep flexible
        // getters/setters omitted for brevity
    }

    public static class CancelOrderResponse {
        public String status;
        public String message;
        public List<Map<String, Object>> orders;
    }

    public static class OrdersResponse {
        public String status;
        public String message;
        public List<Map<String, Object>> orders;
    }

    public static class StreamCreateResponse {
        public String status;
        public String message;
        public String streamId;
    }

    // -----------------------
    // Example usage
    // -----------------------
    public static void main(String[] args) throws Exception {
        // Use demo endpoints for testing
        String restBase = "https://demo.ironbeamapi.com/v2";
        String wsBase = "wss://demo.ironbeamapi.com/v2";

        IronbeamClient client = new IronbeamClient(restBase, wsBase);
        String apiKey = "cb9357c831fb494a9cfca7a8d79add4c";
        String accountId = "23064254";

        // 1) authenticate
        String token = client.authenticate("23064254", "K2fkwBXe6uG6ylz3");
        System.out.println("Authenticated token: " + token);

        // 2) place a limit order example
        PlaceOrderRequest ord = new PlaceOrderRequest();
        ord.setAccountId("5123345"); // your accountId
        ord.setExchSym("XCME:ES.U25"); // example symbol syntax used by Ironbeam docs
        ord.setSide("BUY");
        ord.setQuantity(1.0);
        ord.setOrderType("LIMIT");
        ord.setLimitPrice(4700.25);
        ord.setDuration("0"); // 0 = DAY, 1 = GTC
        ord.setWaitForOrderId(true);

        PlaceOrderResponse ordResp = client.placeOrder(ord);
        System.out.println("Place order response: " + client.json.writeValueAsString(ordResp));

        // 3) create a stream and connect
        StreamCreateResponse s = client.createStream();
        System.out.println("streamId: " + s.streamId);
        CompletableFuture<Void> wsFuture = client.connectStream(
                s.streamId,
                msg -> System.out.println("STREAM MSG: " + msg)
        );

        // keep demo running for some seconds to receive stream messages
        try { Thread.sleep(20000); } catch (InterruptedException ignored) {}
        // Close by canceling future (in this example we exit)
        wsFuture.cancel(true);
    }
}
