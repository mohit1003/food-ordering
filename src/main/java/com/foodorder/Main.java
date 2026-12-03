package com.foodorder;

import com.foodorder.cli.FoodOrderingCli;
import com.foodorder.payment.CardProcessorAdapter;
import com.foodorder.payment.MockCardProcessor;
import com.foodorder.payment.MockWalletClient;
import com.foodorder.payment.PaymentOption;
import com.foodorder.payment.WalletProviderAdapter;
import com.foodorder.notification.CustomerOrderObserver;
import com.foodorder.notification.RestaurentOrderObserver;
import com.foodorder.refund.AdminRefundProxy;
import com.foodorder.refund.RefundService;
import com.foodorder.refund.RefundServiceImpl;
import com.foodorder.service.CheckoutFacade;
import com.foodorder.service.OrderService;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        List<PaymentOption> paymentOptions = List.of(
                new PaymentOption("Card", new CardProcessorAdapter(new MockCardProcessor(true))),
                new PaymentOption("Wallet", new WalletProviderAdapter(new MockWalletClient(true)))
        );
        OrderService orderService = new OrderService();
        orderService.subscribeToOrderUpdates(new CustomerOrderObserver());
        orderService.subscribeToOrderUpdates(new RestaurentOrderObserver());

        CheckoutFacade checkoutFacade = new CheckoutFacade(orderService);
        RefundService refundService = new AdminRefundProxy(new RefundServiceImpl());
        new FoodOrderingCli(orderService, checkoutFacade, paymentOptions, refundService).run();
    }
}
