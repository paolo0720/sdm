package lab09_network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.net.Socket;

/** Talks to the high-score server: sends "SUBMIT <player> <score>", the server answers "OK" or "REJECTED". */
public class HighScoreClient {
    private final BufferedReader in;
    private final PrintWriter out;

    public HighScoreClient() {
        try {
            Socket socket = new Socket("scores.example.invalid", 4444);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public boolean submit(String player, int score) throws IOException {
        out.println("SUBMIT " + player + " " + score);
        return "OK".equals(in.readLine());
    }
}
