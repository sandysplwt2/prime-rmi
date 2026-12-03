import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.rmi.server.RMIClientSocketFactory;

// Serialized with the remote stub so clients use the same socket settings.
public final class TimeoutSocketFactory implements RMIClientSocketFactory, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), 2000);
            socket.setSoTimeout(3000); // Per-read timeout, not an RPC deadline.
            return socket;
        } catch (IOException e) {
            try { socket.close(); } catch (IOException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    // Equivalent factories can share RMI transport connections.
    @Override public boolean equals(Object other) {
        return other instanceof TimeoutSocketFactory;
    }
    @Override public int hashCode() { return TimeoutSocketFactory.class.hashCode(); }
}
