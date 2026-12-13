
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.*;

public class MindEase {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0);

        server.createContext("/api/mood", exchange -> {

            if (!exchange.getRequestMethod().equals("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

            String mood = "";

            for (String part : body.split("&")) {
                String[] pair = part.split("=", 2);

                if (pair.length == 2 &&
                    pair[0].equals("mood")) {
                    mood = URLDecoder.decode(
                        pair[1], StandardCharsets.UTF_8);
                }
            }

            String message;

            switch (mood) {
                case "Happy":
                    message = "Keep smiling! Stay positive.";
                    break;

                case "Sad":
                    message = "Your feelings matter. Talk to someone you trust.";
                    break;

                case "Stressed":
                    message = "Take a deep breath. Give yourself a break.";
                    break;

                case "Calm":
                    message = "Wonderful! Continue your peaceful routine.";
                    break;

                default:
                    message = "Please select a valid mood.";
            }

            byte[] response = message.getBytes(
                StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

            exchange.sendResponseHeaders(200, response.length);

            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.createContext("/", exchange -> {

            String file = exchange.getRequestURI().getPath();

            if (file.equals("/")) {
                file = "/index.html";
            }

            if (!file.equals("/index.html") &&
                !file.equals("/style.css")) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            Path path = Path.of("." + file);
            byte[] data = Files.readAllBytes(path);

            String type = file.endsWith(".css")
                ? "text/css" : "text/html";

            exchange.getResponseHeaders().set(
                "Content-Type", type + "; charset=UTF-8");

            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        });

        server.start();

        System.out.println("MindEase Server Started!");
        System.out.println(
            "Open http://localhost:8080 in Chrome");
    }
}
