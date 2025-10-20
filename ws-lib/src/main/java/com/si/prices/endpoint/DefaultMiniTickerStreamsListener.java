package com.si.prices.endpoint;

import io.quarkus.arc.DefaultBean;
import jakarta.enterprise.context.ApplicationScoped;

@DefaultBean
@ApplicationScoped
public class DefaultMiniTickerStreamsListener implements MiniTickerStreamsListener {
    @Override
    public void onEvent(MiniTicker[] miniTickers) {
    }
}
