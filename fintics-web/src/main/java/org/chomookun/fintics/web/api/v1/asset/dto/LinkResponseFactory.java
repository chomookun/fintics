package org.chomookun.fintics.web.api.v1.asset.dto;

import java.util.*;

public class LinkResponseFactory {

    public static List<LinkResponse> getLinks(AssetResponse asset) {
        List<LinkResponse> links = new ArrayList<>();
        String market = Optional.ofNullable(asset.getMarket()).orElse("");
        switch (market) {
            case "US" -> links.addAll(getUsLinks(asset));
            case "KR" -> links.addAll(getKrLinks(asset));
            case "GB" -> links.addAll(getGbLinks(asset));
            case "UPBIT" -> links.addAll(getUpbitLinks(asset));
        }
        return links;
    }

    static List<LinkResponse> getUsLinks(AssetResponse asset) {
        List<LinkResponse> links = new ArrayList<>();
        String symbol = asset.getSymbol();
        String type = Optional.ofNullable(asset.getType()).orElse("");
        String exchange = Optional.ofNullable(asset.getExchange()).orElse("");
        // alphasquare
        links.add(LinkResponse.of("Alphasquare", String.format("https://alphasquare.co.kr/home/market-summary?code=%s", asset.getSymbol())));
        // naver
        String naverTicker = switch(exchange) {
            case "XNAS" -> String.format("%s.O", symbol);
            default -> {
                if (symbol.length() > 3) {
                    yield String.format("%s.K", symbol);
                } else {
                    yield symbol;
                }
            }
        };
        String naverLinkUrl = switch (type) {
            case "STOCK" -> String.format("https://stock.naver.com/worldstock/stock/%s/price", naverTicker);
            case "ETF" -> String.format("https://stock.naver.com/worldstock/etf/%s/price", naverTicker);
            default -> "";
        };
        links.add(LinkResponse.of("Naver", naverLinkUrl));
        // nasdaq
        switch (type) {
            case "STOCK" -> links.add(LinkResponse.of("Nasdaq", String.format("https://www.nasdaq.com/market-activity/stocks/%s", symbol)));
            case "ETF" -> links.add(LinkResponse.of("Nasdaq", String.format("https://www.nasdaq.com/market-activity/etf/%s", symbol)));
        }
        // yahoo
        links.add(LinkResponse.of("Yahoo", String.format("https://finance.yahoo.com/quote/%s", symbol)));
        // finviz
        links.add(LinkResponse.of("Finviz", String.format("https://finviz.com/quote.ashx?t=%s", symbol)));
        // seekingalpha
        links.add(LinkResponse.of("Seekingalpha", String.format("https://seekingalpha.com/symbol/%s", symbol)));
        // morningstar
        switch (exchange) {
            case "XASE" -> links.add(LinkResponse.of("Morningstar", String.format("https://www.morningstar.com/%ss/arcx/%s/quote", type.toLowerCase(), symbol.toLowerCase())));
            default -> links.add(LinkResponse.of("Morningstar", String.format("https://www.morningstar.com/%ss/%s/%s/quote", type.toLowerCase(), exchange.toLowerCase(), symbol.toLowerCase())));
        }
        // etf.com
        if (Objects.equals(type, "ETF")) {
            links.add(LinkResponse.of("etf.com", String.format("https://etf.com/%s", symbol)));
        }
        // return
        return links;
    }

    static List<LinkResponse> getKrLinks(AssetResponse asset) {
        List<LinkResponse> links = new ArrayList<>();
        // alphasquare
        links.add(LinkResponse.of("Alphasquare", String.format("https://alphasquare.co.kr/home/market-summary?code=%s", asset.getSymbol())));
        // naver
        links.add(LinkResponse.of("Naver", String.format("https://finance.naver.com/item/main.naver?code=%s", asset.getSymbol())));
        // etf
        if (Objects.equals(asset.getType(),"ETF")) {
            // k-etf
            links.add(LinkResponse.of("K-ETF", String.format("https://www.k-etf.com/etf/%s",asset.getSymbol())));
            // etfcheck
            links.add(LinkResponse.of("ETFCheck", String.format("https://www.etfcheck.co.kr/mobile/etpitem/%s", asset.getSymbol())));
        }
        // return
        return links;
    }

    static List<LinkResponse> getGbLinks(AssetResponse asset) {
        List<LinkResponse> links = new ArrayList<>();
        links.add(LinkResponse.of("Yahoo", String.format("https://finance.yahoo.com/quote/%s.L/", asset.getSymbol())));
        links.add(LinkResponse.of("Google", String.format("https://www.google.com/finance/quote/%s:LON",asset.getSymbol())));
        links.add(LinkResponse.of("Market Watch", String.format("https://www.marketwatch.com/investing/fund/%s?countrycode=uk", asset.getSymbol())));
        return links;
    }

    static List<LinkResponse> getUpbitLinks(AssetResponse asset) {
        return List.of(
                LinkResponse.of("Upbit", String.format("https://upbit.com/exchange?code=CRIX.UPBIT.%s", asset.getSymbol()))
        );
    }

}
