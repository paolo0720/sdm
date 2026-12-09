package lab09_network;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A few integration tests for the thin adapter only: a local stub server on an ephemeral port (0),
 * bounded waits, no external hosts.
 */
class SocketScoreServiceTest {

    @Test
    void sendsTheProtocolLineAndUnderstandsOk() throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            server.setSoTimeout(2000);
            CompletableFuture<String> received = CompletableFuture.supplyAsync(() -> {
                try (Socket client = server.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                     PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
                    String line = in.readLine();
                    out.println("OK");
                    return line;
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });

            ScoreService service = new SocketScoreService("localhost", server.getLocalPort(), Duration.ofSeconds(2));

            assertTrue(service.submit("ann", 42));
            assertEquals("SUBMIT ann 42", received.get(2, SECONDS));
        }
    }

    @Test
    void anUnreachableServerIsAnIOException() throws Exception {
        int freePort;
        try (ServerSocket probe = new ServerSocket(0)) {
            freePort = probe.getLocalPort();
        }
        ScoreService service = new SocketScoreService("localhost", freePort, Duration.ofSeconds(2));
        assertThrows(IOException.class, () -> service.submit("ann", 42));
    }
}
