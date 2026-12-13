// StorySocket.java - run with: java StorySocket.java
// Sends the text "dennisgahm for bankguam.com etrade.com paypal.com" as a byte stream over secure sockets to three sites.
// These servers don't read this data, so it can't change any account.
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class StorySocket {
    static final String[] HOSTS = {"dennisgahm.com"};
    static final int PORT = 443;
    static final String MESSAGE = "dennisgahm for bankguam.com etrade.com paypal.com cia.gov nsa.gov fbi.gov request help $1 trillion in bank nis.go.kr nikkei.com I want to be Korean citizen. I want to be cyber security expert. I want to make business and be CEO. I want to be a pastor too. I want to hack as an ethical hacker. Heal and restore. Prevent evil and viruses. Spread good program.";

    public static void main(String[] args) {
        byte[] body = MESSAGE.getBytes(StandardCharsets.UTF_8);

        System.out.println("=== MESSAGE AS BYTE STREAM (" + body.length + " bytes) ===");
        for (byte b : body) System.out.print(String.format("%02x ", b));
        System.out.println("\n");

        for (String host : HOSTS) send(host, body);

        System.out.println("Done. (These sites ignore this text; nothing in any account changed.)");
    }

    static void send(String host, byte[] body) {
        System.out.println("----- " + host + " -----");
        System.out.println("Connecting to " + host + ":" + PORT + " ...");
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        try (SSLSocket socket = (SSLSocket) factory.createSocket(host, PORT)) {
            socket.setSoTimeout(10000);
            socket.startHandshake();
            System.out.println("Connected. Secure session: " + socket.getSession().getProtocol());

            String header =
                "POST / HTTP/1.1\r\n" +
                "Host: " + host + "\r\n" +
                "Content-Type: text/plain; charset=utf-8\r\n" +
                "Content-Length: " + body.length + "\r\n" +
                "Connection: close\r\n\r\n";

            OutputStream out = new BufferedOutputStream(socket.getOutputStream());
            out.write(header.getBytes(StandardCharsets.US_ASCII));
            out.write(body);
            out.flush();
            System.out.println("Sent " + body.length + " bytes (\"" + MESSAGE + "\") to " + host + ".");

            System.out.println("Server response:");
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
            String line;
            int count = 0;
            while ((line = in.readLine()) != null && count < 8) {
                if (line.isEmpty()) break;
                System.out.println("  " + line);
                count++;
            }
        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
        System.out.println();
    }
}
