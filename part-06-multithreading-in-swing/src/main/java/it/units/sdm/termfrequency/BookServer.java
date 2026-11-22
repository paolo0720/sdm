package it.units.sdm.termfrequency;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.Objects;
import java.util.concurrent.Executors;

public class BookServer {

    static void main() throws IOException {
        new BookServer();
    }

    public BookServer() throws IOException {
        HttpServer httpServer = HttpServer.create();
        httpServer.bind(new InetSocketAddress(8080), 0);
        httpServer.createContext("/", new BookHandler());
        httpServer.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        httpServer.start();
    }

    static class BookHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            URI requestURI = exchange.getRequestURI();
            exchange.sendResponseHeaders(200, 0);
            byte[] buffer = new byte[8192];
            InputStream resourceAsStream = getClass().getClassLoader().getResourceAsStream("it/units/sdm" + requestURI.getPath() + ".txt");
            try (InputStream is = new BufferedInputStream(Objects.requireNonNull(resourceAsStream))) {
                int read;
                while ((read = is.read(buffer)) != -1) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    exchange.getResponseBody().write(buffer, 0, read);
                }
            }
            exchange.close();
        }
    }

}
