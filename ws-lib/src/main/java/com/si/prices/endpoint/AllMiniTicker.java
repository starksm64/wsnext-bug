package com.si.prices.endpoint;

/*
{"id":"23a33baa-aaca-45c2-8df0-8e0610fc5b60","params":["!miniTicker@arr"],"method":"SUBSCRIBE"}
{"id":"2","params":["!miniTicker@arr"],"method":"SUBSCRIBE"}
 */
public class AllMiniTicker {
    public String id = "2";
    public String[] params = {"!miniTicker@arr"};
    public String method = "SUBSCRIBE";
}
