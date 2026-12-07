package eventplanner.client;

import eventplanner.protocol.Request;
import eventplanner.protocol.Response;
import ocsf.client.AbstractClient;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.*;

/** Correlates asynchronous OCSF callbacks to requests without blocking the Swing EDT. */
public final class EventPlannerClient extends AbstractClient {
    private final ConcurrentMap<UUID, CompletableFuture<Response>> pendingResponses = new ConcurrentHashMap<>();
    private volatile Runnable disconnected = () -> { };
    public EventPlannerClient(String host, int port) { super(host, port); }
    public void onDisconnected(Runnable callback) { disconnected = callback; }

    public CompletableFuture<Response> sendRequest(Request request) {
        CompletableFuture<Response> future = new CompletableFuture<>();
        pendingResponses.put(request.id(), future);
        future.orTimeout(12, TimeUnit.SECONDS).whenComplete((response, error) -> pendingResponses.remove(request.id()));
        try { synchronized (this) { sendToServer(request); } }
        catch (IOException e) { future.completeExceptionally(e); }
        return future;
    }
    @Override protected void handleMessageFromServer(Object message) {
        if (message instanceof Response response && response.requestId() != null) {
            CompletableFuture<Response> future = pendingResponses.remove(response.requestId());
            if (future != null) future.complete(response);
        }
    }
    @Override protected void connectionException(Exception e) { failPendingResponses(e); }
    @Override protected void connectionClosed() { failPendingResponses(new IOException("Connection closed")); }
    private void failPendingResponses(Exception e) {
        pendingResponses.values().forEach(future -> future.completeExceptionally(e));
        pendingResponses.clear(); disconnected.run();
    }
}
