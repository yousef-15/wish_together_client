package ClientClasses;

import Interface.MessageListener;
import sharedClasses.Request;
import sharedClasses.Response;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import sharedClasses.ChatMessages;

public class ClientConnection implements AutoCloseable {

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private final String host;
    private final int port;

    private final AtomicLong requestCounter = new AtomicLong(0);

    private final ConcurrentHashMap<Long, CompletableFuture<Response>> pendingRequests = new ConcurrentHashMap<>();

    private volatile MessageListener messageListener;
    private volatile boolean running = false;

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
        running = true;

        Thread listenerThread = new Thread(this::listen);
        listenerThread.setName("ServerListener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    // Send a request and receive its response
    public CompletableFuture<Response> sendRequest(
            String type, Object data) {

        long requestId = requestCounter.incrementAndGet();

        Request request = new Request(requestId, type, data);

        CompletableFuture<Response> future = new CompletableFuture<>();

        pendingRequests.put(requestId, future);

        System.out.println("========== CLIENT REQUEST ==========");
        System.out.println("Sending: " + type);
        System.out.println("Request ID: " + requestId);

        try {

            synchronized (out) {
                out.writeObject(request);
                out.flush();
                out.reset();
            }
            System.out.println("Request sent successfully!");

        } catch (IOException ex) {

            pendingRequests.remove(requestId);
            future.completeExceptionally(ex);
        }

        return future;
    }

    private void listen() {

        try {

            while (running) {

                Object received = in.readObject();

                if (received instanceof Response) {

                    Response response = (Response) received;

                    System.out.println("========== SERVER RESPONSE ==========");
                    System.out.println("Status: " + response.getStatus());
                    System.out.println("Response ID: " + response.getRequestId());

                    CompletableFuture<Response> future
                            = pendingRequests.remove(response.getRequestId());

                    if (future != null) {
                        future.complete(response);
                        System.out.println("Future completed!");
                    } else {
                        System.out.println("No matching request found!");
                    }

                } else if (received instanceof ChatMessages) {

                    ChatMessages message = (ChatMessages) received;

                    MessageListener listener = messageListener;

                    if (listener != null) {
                        listener.onMessageReceived(message);
                    }

                }
            }

        } catch (IOException | ClassNotFoundException ex) {

            running = false;

            for (CompletableFuture<Response> future
                    : pendingRequests.values()) {

                future.completeExceptionally(ex);
            }

            pendingRequests.clear();

            System.out.println("Server connection lost.");
        }
    }

    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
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
