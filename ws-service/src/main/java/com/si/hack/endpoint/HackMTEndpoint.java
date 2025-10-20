package com.si.hack.endpoint;

import com.si.prices.endpoint.MiniTicker;
import com.si.prices.endpoint.MiniTickerStreamsListener;
import io.quarkus.logging.Log;
import io.quarkus.websockets.next.OnError;
import io.quarkus.websockets.next.OnPingMessage;
import io.quarkus.websockets.next.OnPongMessage;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.TextDecodeException;
import io.quarkus.websockets.next.WebSocketClient;
import io.quarkus.websockets.next.WebSocketClientConnection;
import io.smallrye.common.annotation.RunOnVirtualThread;
import io.vertx.core.buffer.Buffer;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Endpoint for requests made against the web-socket-streams service
 * https://github.com/binance/binance-spot-api-docs/blob/master/web-socket-streams.md
 */
@WebSocketClient(path = "/miniticker")
public class HackMTEndpoint {

    private long totalCount;
    @Inject
    MiniTickerStreamsListener listener;

    public long getTotalCount() {
        return totalCount;
    }

    @OnPingMessage
    void ping(Buffer data) {
        Log.debugf("ping: " + data);
    }

    @OnPongMessage
    void pong(Buffer data) {
        Log.debugf("pong: " + data);
    }

    @OnError
    public void onError(Throwable t, WebSocketClientConnection connection) {
        if(t instanceof TextDecodeException tde) {
            Log.infof("serialization error, control message=%s", tde.getText());
        } else {
            Log.errorf(t, "onError, id=%s, closed=%s", connection.clientId(), connection.isClosed());
        }
    }

    @Transactional
    @OnTextMessage
    @RunOnVirtualThread
    void onMessage(MiniTicker[] miniTickers) {
        totalCount += miniTickers.length;
        Log.debugf("onMessage(MiniTicker/%d): %d", totalCount, miniTickers.length);
        listener.onEvent(miniTickers);
    }
}
