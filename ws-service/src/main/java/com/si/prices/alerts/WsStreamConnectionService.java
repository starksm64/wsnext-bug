package com.si.prices.alerts;

import com.si.hack.endpoint.HackMTEndpoint;
import com.si.prices.endpoint.AllMiniTicker;
import com.si.prices.endpoint.MiniTickerStreamsEndpoint;
import io.quarkus.logging.Log;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.scheduler.Scheduled;
import io.quarkus.websockets.next.OnError;
import io.quarkus.websockets.next.WebSocketClientConnection;
import io.quarkus.websockets.next.WebSocketConnector;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Startup
@Singleton
public class WsStreamConnectionService {
    private static final String USER_AGENT =
            String.format(
                    "binance-algo/1.2.0 (Java/%s; %s; %s)",
                    System.getProperty("java.version"), System.getProperty("name.os"), System.getProperty("os.arch"));

    @ConfigProperty(name = "miniticker.streams.uri")
    URI streamsUri;

    @Inject
    WebSocketConnector<MiniTickerStreamsEndpoint> streams;
    //@Inject
    //WebSocketConnector<HackMTEndpoint> streams;
    private WebSocketClientConnection streamsConnection;

    @OnError
    public void onError(Throwable t, WebSocketClientConnection connection) {
        Log.errorf(t, "onError, id=%s", connection.clientId());
    }

    /**
     * Reconnect every 23 h * 60 m = 1410m
     */
    @Scheduled(every="1410m", delay = 1410, delayUnit = TimeUnit.MINUTES)
    void increment() {
        reconnect();
    }

    /**
     * Create the stream on startup
     * @param event
     */
    void openStream(@Observes StartupEvent event) {
        Log.info("openStream");
        reconnect();
    }

    void observeError(@Observes Throwable t) {
        reconnect();
    }
    void reconnect() {
        if(streamsConnection != null) {
            streamsConnection.closeAndAwait();
            Log.info("Closed existing stream");
        }
        streamsConnection = streams
                .baseUri(streamsUri)
                .addHeader("User-Agent", USER_AGENT)
                .connectAndAwait();
        Log.info("connected to streams, "+streamsConnection.clientId());
        streamsConnection.sendTextAndAwait(new AllMiniTicker());
        Log.info("Sent AllMiniTicker request");
    }
}
