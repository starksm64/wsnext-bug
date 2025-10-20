package com.si.hack.endpoint;

import com.si.prices.endpoint.MiniTicker;
import com.si.prices.endpoint.MiniTickerStreamsListener;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class NoopStreamsListener implements MiniTickerStreamsListener {
    @Override
    public void onEvent(MiniTicker[] miniTickers) {
    }
}
