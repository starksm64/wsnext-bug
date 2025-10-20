package com.si.prices.endpoint;

public interface MiniTickerStreamsListener {
    void onEvent(MiniTicker[] miniTickers);
}
