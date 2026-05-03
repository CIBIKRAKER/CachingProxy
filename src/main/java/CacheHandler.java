import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;

public class CacheHandler {
    private static final String CACHE_FILE = "cache.json";
    private static ConcurrentHashMap<String, String> map
            = loadCache();

    public static void runServer(int port, String origin) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/", new MyHandler(origin));
            server.setExecutor(null);
            server.start();
            System.out.println("Server started on port " + port);
        }catch (IOException e) {
            System.out.println("Error starting the server: " + e.getMessage());
        }
    }

    public static void clearCache() {
        map.clear();
        try {
            Files.deleteIfExists(Paths.get(CACHE_FILE));
            System.out.println("Cache cleared");
        } catch (IOException e) {
            System.out.println("Error clearing cache: " + e.getMessage());
        }
    }

    private static ConcurrentHashMap<String, String> loadCache() {
        try {
            File file = new File(CACHE_FILE);
            if (file.exists()) {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(file, ConcurrentHashMap.class);
            }
        } catch (IOException e) {
            System.out.println("Error loading cache: " + e.getMessage());
        }
        return new ConcurrentHashMap<>();
    }

    private static void saveCache() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(new File(CACHE_FILE), map);
        } catch (IOException e) {
            System.out.println("Error saving cache: " + e.getMessage());
        }
    }

    static class MyHandler implements HttpHandler {
        private final String origin;
        public boolean clearCache =  false;


        public MyHandler(String origin) {
            this.origin = origin;
        }

        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String url = origin + path;
            String body = "";

            try{
                if(map.containsKey(path)) {
                    exchange.getResponseHeaders().add("X-Cache", "HIT");
                    body = map.get(path);

                }
                else{
                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .build();
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    exchange.getResponseHeaders().add("X-Cache", "MISS");
                    body = response.body();
                    map.put(path, body);
                    saveCache();
                }

                exchange.sendResponseHeaders(200, body.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(body.getBytes());
                os.close();
            }catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        }
    }

}
