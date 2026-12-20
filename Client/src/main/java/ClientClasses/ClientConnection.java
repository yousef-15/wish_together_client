
package ClientClasses;

import sharedClasses.Request;
import sharedClasses.Response;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientConnection implements AutoCloseable {

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private final String host;
    private final int port;

    public ClientConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // Connect to the server
    public void connect() throws IOException {

        socket = new Socket(host, port);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        in = new ObjectInputStream(socket.getInputStream());
    }

    // Send a request and receive its response
    public synchronized Response sendRequest(Request request)
            throws IOException, ClassNotFoundException {

        out.writeObject(request);
        out.flush();

        Object received = in.readObject();

        if (!(received instanceof Response)) {
            throw new IOException("Invalid response from server");
        }

        return (Response) received;
    }

    // Check connection status
    public boolean isConnected() {
        return socket != null
                && socket.isConnected()
                && !socket.isClosed();
    }

    // Close connection
    @Override
    public void close() throws IOException {

        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}
