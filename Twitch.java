package cory.giveaways;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.net.ssl.SSLSocketFactory;
/** Read-only, anonymous Twitch chat: no password or token needed. */
public class Twitch {
    private volatile Socket socket;
    private volatile boolean closed;
    public volatile String status = "Connecting...";

    public Twitch(String channel, Consumer<Join> onJoin) {
        Thread t = new Thread(() -> {
            try (Socket s = SSLSocketFactory.getDefault().createSocket("irc.chat.twitch.tv", 6697)) {
                socket = s;
                if (closed) return;
                var in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                var out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
                send(out, "NICK justinfan" + (10000 + (int) (Math.random() * 80000)));
                send(out, "JOIN #" + channel);
                for (String line; !closed && (line = in.readLine()) != null; ) {
                    if (line.startsWith("PING")) send(out, "PONG" + line.substring(4));
                    else if (line.contains(" 366 ")) status = "Joins OPEN - type !join";
                    else { Join j = Join.parse(line); if (j != null) onJoin.accept(j); }
                }
                if (!closed) status = "Disconnected - press Open again";
            } catch (IOException e) {
                if (!closed) status = "Could not connect to Twitch";
            }
        }, "twitch-giveaway");
        t.setDaemon(true);
        t.start();
    }
    private static void send(PrintWriter out, String s) { out.print(s + "\r\n"); out.flush(); }
    public void close() {
        closed = true;
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}
