package lab09_network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * The thin adapter that speaks the real protocol. Host, port and timeout are parameters;
 * nothing happens in the constructor; every call opens, uses and closes its own connection.
 */
public class SocketScoreService implements ScoreService {
    private final String host;
    private final int port;
    private final Duration timeout;

    public SocketScoreService(String host, int port, Duration timeout) {
        this.host = host;
        this.port = port;
        this.timeout = timeout;
    }

    @Override
    public boolean submit(String player, int score) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), (int) timeout.toMillis());
            socket.setSoTimeout((int) timeout.toMillis());
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out.println("SUBMIT " + player + " " + score);
            return "OK".equals(in.readLine());
        }
    }
}
