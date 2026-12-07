package notes_app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Embedded HTTP server exposing a REST API for notes and serving the web UI.
 * Uses only the JDK ({@code com.sun.net.httpserver}).
 */
public class WebServer {
    private final NoteService service;
    private final HttpServer server;

    public WebServer(NoteService service, int port) throws IOException {
        this.service = service;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/api/notes", this::handleApi);
        server.createContext("/", this::handleStatic);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            send(ex, 405, "text/plain", "Method not allowed");
            return;
        }
        try (InputStream in = WebServer.class.getResourceAsStream("/web/index.html")) {
            if (in == null) {
                send(ex, 404, "text/plain", "UI not found");
                return;
            }
            send(ex, 200, "text/html; charset=utf-8", new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @SuppressWarnings("unchecked")
    private void handleApi(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String[] parts = ex.getRequestURI().getPath().split("/");
            // ["", "api", "notes", id?, action?]
            Long id = parts.length > 3 ? Long.valueOf(parts[3]) : null;
            String action = parts.length > 4 ? parts[4] : null;

            if (id == null && "GET".equals(method)) {
                String q = queryParam(ex.getRequestURI().getRawQuery(), "q");
                List<Note> notes = (q == null || q.isBlank()) ? service.getAllNotes() : service.searchNotes(q);
                List<Note> sorted = notes.stream()
                        .sorted(Comparator.comparing(Note::isPinned).reversed()
                                .thenComparing(Note::getUpdatedOn, Comparator.reverseOrder()))
                        .toList();
                json(ex, 200, sorted.stream().map(NoteJson::toMap).toList());
            } else if (id == null && "POST".equals(method)) {
                Map<String, Object> body = body(ex);
                Note n = service.addNote((String) body.get("title"),
                        body.get("content") == null ? "" : (String) body.get("content"),
                        (List<String>) body.get("tags"));
                json(ex, 201, NoteJson.toMap(n));
            } else if (id != null && "pin".equals(action) && "POST".equals(method)) {
                json(ex, 200, NoteJson.toMap(service.togglePin(id)));
            } else if (id != null && "PUT".equals(method)) {
                Map<String, Object> body = body(ex);
                Note n = service.updateNote(id, (String) body.get("title"), (String) body.get("content"),
                        (List<String>) body.get("tags"), (Boolean) body.get("pinned"));
                json(ex, 200, NoteJson.toMap(n));
            } else if (id != null && "DELETE".equals(method)) {
                if (service.deleteNote(id)) {
                    json(ex, 200, Map.of("deleted", true));
                } else {
                    json(ex, 404, Map.of("error", "Note not found"));
                }
            } else {
                json(ex, 405, Map.of("error", "Method not allowed"));
            }
        } catch (IllegalArgumentException | ClassCastException e) {
            json(ex, 400, Map.of("error", String.valueOf(e.getMessage())));
        } catch (RuntimeException e) {
            json(ex, 500, Map.of("error", "Internal error"));
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> body(HttpExchange ex) throws IOException {
        String text = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Object parsed = Json.parse(text);
        if (!(parsed instanceof Map)) {
            throw new IllegalArgumentException("JSON object expected");
        }
        return (Map<String, Object>) parsed;
    }

    private static String queryParam(String rawQuery, String name) {
        if (rawQuery == null) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv[0].equals(name) && kv.length == 2) {
                return java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static void json(HttpExchange ex, int status, Object value) throws IOException {
        send(ex, status, "application/json; charset=utf-8", Json.write(value));
    }

    private static void send(HttpExchange ex, int status, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
