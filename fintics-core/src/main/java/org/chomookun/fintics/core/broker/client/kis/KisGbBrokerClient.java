package org.chomookun.fintics.core.broker.client.kis;

import org.chomookun.fintics.core.asset.model.Asset;
import org.chomookun.fintics.core.asset.model.Ohlcv;
import org.chomookun.fintics.core.broker.client.BrokerClient;
import org.chomookun.fintics.core.broker.client.BrokerClientDefinition;
import org.chomookun.fintics.core.broker.model.Balance;
import org.chomookun.fintics.core.broker.model.DividendProfit;
import org.chomookun.fintics.core.broker.model.OrderBook;
import org.chomookun.fintics.core.broker.model.RealizedProfit;
import org.chomookun.fintics.core.order.model.Order;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

public class KisGbBrokerClient extends BrokerClient {

    public KisGbBrokerClient(BrokerClientDefinition definition, Properties properties) {
        super(definition, properties);
    }

    @Override
    public boolean isOpened(LocalDateTime datetime) throws InterruptedException {
        return false;
    }

    @Override
    public boolean isOhlcvTrusted() throws InterruptedException {
        return false;
    }

    @Override
    public List<Ohlcv> getMinuteOhlcvs(Asset asset) throws InterruptedException {
        return List.of();
    }

    @Override
    public List<Ohlcv> getDailyOhlcvs(Asset asset) throws InterruptedException {
        return List.of();
    }

    @Override
    public OrderBook getOrderBook(Asset asset) throws InterruptedException {
        return null;
    }

    @Override
    public Balance getBalance() throws InterruptedException {
        return null;
    }

    @Override
    public Order submitOrder(Asset asset, Order order) throws InterruptedException {
        return null;
    }

    @Override
    public List<Order> getWaitingOrders() throws InterruptedException {
        return List.of();
    }

    @Override
    public Order amendOrder(Asset asset, Order order) throws InterruptedException {
        return null;
    }

    @Override
    public List<RealizedProfit> getRealizedProfits(LocalDate dateFrom, LocalDate dateTo) throws InterruptedException {
        return List.of();
    }

    @Override
    public List<DividendProfit> getDividendProfits(LocalDate dateFrom, LocalDate dateTo) throws InterruptedException {
        return List.of();
    }

}
