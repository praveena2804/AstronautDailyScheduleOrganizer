package com.example.astronaut;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SimpleHttpServer {
    private final HttpServer server;
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules().enable(SerializationFeature.INDENT_OUTPUT);

    public SimpleHttpServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/tasks", new TasksHandler());
        server.createContext("/api/tasks/", new TaskIdHandler());
        server.createContext("/static", new StaticHandler("frontend"));
        server.setExecutor(null);
    }

    public void start() { server.start(); }
    public void stop() { server.stop(0); }

    private void sendJson(HttpExchange ex, int code, Object obj) throws IOException {
        byte[] resp = mapper.writeValueAsBytes(obj);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(code, resp.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(resp); }
    }

    class TasksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            ScheduleManager mgr = ScheduleManager.getInstance();
            if ("GET".equalsIgnoreCase(method)) {
                List<Task> tasks = mgr.getAllTasks();
                sendJson(ex,200,tasks);
                return;
            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String,Object> body = mapper.readValue(ex.getRequestBody(), Map.class);
                try {
                    String desc = (String)body.get("description");
                    String sStart = (String)body.get("start");
                    String sEnd = (String)body.get("end");
                    String pr = (String)body.get("priority");
                    LocalTime start = LocalTime.parse(sStart);
                    LocalTime end = LocalTime.parse(sEnd);
                    if (!start.isBefore(end)) {
                        sendJson(ex,400,Map.of("error","start must be before end"));
                        return;
                    }
                    Task t = TaskFactory.create(desc, start, end, Priority.fromString(pr));
                    Optional<String> conflict = mgr.addTask(t);
                    if (conflict.isPresent()) {
                        sendJson(ex,409,Map.of("error","Task conflicts with existing task: "+conflict.get()));
                    } else {
                        sendJson(ex,201,t);
                    }
                } catch (Exception e) {
                    sendJson(ex,400,Map.of("error", "invalid request: "+e.getMessage()));
                }
                return;
            }
            ex.sendResponseHeaders(405, -1);
        }
    }

    class TaskIdHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            String[] parts = path.split("/");
            if (parts.length < 4) { ex.sendResponseHeaders(404,-1); return; }
            String id = parts[3];
            ScheduleManager mgr = ScheduleManager.getInstance();
            if ("DELETE".equalsIgnoreCase(method)) {
                boolean ok = mgr.removeTask(id);
                if (ok) sendJson(ex,200,Map.of("status","deleted"));
                else sendJson(ex,404,Map.of("error","not found"));
                return;
            } else if ("PUT".equalsIgnoreCase(method)) {
                Map<String,Object> body = mapper.readValue(ex.getRequestBody(), Map.class);
                try {
                    String desc = (String)body.get("description");
                    String sStart = (String)body.get("start");
                    String sEnd = (String)body.get("end");
                    String pr = (String)body.get("priority");
                    LocalTime start = LocalTime.parse(sStart);
                    LocalTime end = LocalTime.parse(sEnd);
                    boolean ok = mgr.editTask(id, desc, start, end, Priority.fromString(pr));
                    if (ok) sendJson(ex,200,Map.of("status","updated"));
                    else sendJson(ex,409,Map.of("error","conflict or not found"));
                } catch (Exception e) {
                    sendJson(ex,400,Map.of("error","invalid request: "+e.getMessage()));
                }
                return;
            } else if ("POST".equalsIgnoreCase(method) && path.endsWith("/complete")) {
                boolean ok = mgr.markCompleted(id);
                if (ok) sendJson(ex,200,Map.of("status","completed"));
                else sendJson(ex,404,Map.of("error","not found"));
                return;
            }
            ex.sendResponseHeaders(405,-1);
        }
    }

    class StaticHandler implements HttpHandler {
        private final String root;
        public StaticHandler(String root) { this.root = root; }
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath().replaceFirst("/static/?","");
            if (path.isEmpty()) path = "index.html";
            File f = new File(root, path);
            if (!f.exists() || f.isDirectory()) { ex.sendResponseHeaders(404,-1); return; }
            Headers h = ex.getResponseHeaders();
            h.add("Content-Type", Files.probeContentType(f.toPath()));
            byte[] bytes = Files.readAllBytes(f.toPath());
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        }
    }
}