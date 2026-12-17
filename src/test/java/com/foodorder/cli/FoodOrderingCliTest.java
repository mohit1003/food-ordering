package com.foodorder.cli;

import com.foodorder.model.Cart;
import com.foodorder.model.Order;
import com.foodorder.service.OrderService;
import com.foodorder.payment.CardProcessorAdapter;
import com.foodorder.payment.MockCardProcessor;
import com.foodorder.payment.MockWalletClient;
import com.foodorder.payment.PaymentOption;
import com.foodorder.payment.WalletProviderAdapter;
import com.foodorder.pricing.NoDiscountStrategy;
import com.foodorder.service.CheckoutFacade;
import com.foodorder.refund.AdminRefundProxy;
import com.foodorder.refund.RefundServiceImpl;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FoodOrderingCliTest {
    @Test
    void menuOptionDisplaysCategoriesAndItems() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var input = new ByteArrayInputStream("1\n0\n".getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli().run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Mains"));
            assertTrue(displayed.contains("Sides"));
            assertTrue(displayed.contains("Drinks"));
            assertTrue(displayed.contains("1. Burger — INR 120.00"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void addItemFlowOffersDecoratorsAndDisplaysCustomizedDiscountedOrder() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var input = new ByteArrayInputStream(("2\n1\n2\ny\nn\n3\n4\n1\n10\n"
                + "Asha\n555-0100\nLeave at reception\n1\n0\n")
                .getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli().run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Burger + Cheese x2 — INR 280.00"));
            assertTrue(displayed.contains("Subtotal: INR 280.00"));
            assertTrue(displayed.contains("Discount: INR 28.00"));
            assertTrue(displayed.contains("Total: INR 252.00"));
            assertTrue(displayed.contains("Customer: Asha"));
            assertTrue(displayed.contains("Contact: 555-0100"));
            assertTrue(displayed.contains("Delivery instructions: Leave at reception"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void lemonadeDoesNotOfferFoodAddOns() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var input = new ByteArrayInputStream("2\n5\n1\n3\n4\n0\n\n\n\n1\n0\n"
                .getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli().run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Lemonade x1 — INR 50.00"));
            assertTrue(!displayed.contains("Add Cheese?"));
            assertTrue(!displayed.contains("Add Extra Patty?"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void declinedPaymentIsShownAndCartRemainsAvailable() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var input = new ByteArrayInputStream("2\n1\n1\nn\nn\n4\n0\n\n\n\n1\n3\n0\n"
                .getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli(decliningPaymentOptions()).run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Checkout failed: Card payment declined"));
            assertTrue(displayed.contains("Burger x1 — INR 120.00"));
            assertFalse(displayed.contains("Order: "));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void cliCanUpdateAnOrderStatusAndFindTheUpdatedStatus() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var orderService = new OrderService();
        var cart = new Cart();
        cart.add(orderService.findMenuItem(1), 1);
        var order = orderService.placeOrder(cart);
        var input = new ByteArrayInputStream(("6\n" + order.id() + "\n1\n5\n"
                + order.id() + "\n0\n").getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli(orderService, approvedPaymentOptions()).run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Order status updated: PREPARING"));
            assertTrue(displayed.contains("Status: PREPARING"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void cliReportsAnInvalidStatusTransitionAndKeepsTheStatus() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var orderService = new OrderService();
        var cart = new Cart();
        cart.add(orderService.findMenuItem(1), 1);
        var order = orderService.placeOrder(cart);
        var input = new ByteArrayInputStream(("6\n" + order.id() + "\n2\n5\n"
                + order.id() + "\n0\n").getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli(orderService, approvedPaymentOptions()).run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Error: Cannot dispatch an order in PLACED state"));
            assertTrue(displayed.contains("Status: PLACED"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void cliPrintsAKitchenTicketForAnExistingOrder() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var orderService = new OrderService();
        var cart = new Cart();
        cart.add(orderService.findMenuItem(1), 2);
        var order = orderService.placeOrder(
                cart,
                new NoDiscountStrategy(),
                "Asha",
                "555-0100",
                "Leave at reception"
        );
        var input = new ByteArrayInputStream(("11\n" + order.id() + "\n0\n")
                .getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli(orderService, approvedPaymentOptions()).run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("KITCHEN TICKET"));
            assertTrue(displayed.contains("Burger x2"));
            assertTrue(displayed.contains("Instructions: Leave at reception"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void customerCannotRefundAnOrderThroughTheCli() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var orderService = new OrderService();
        Order order = createOrder(orderService);
        var input = new ByteArrayInputStream(("9\n" + order.id() + "\n50.00\n1\n0\n")
                .getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli(orderService, approvedPaymentOptions()).run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Error: Only an admin can issue refunds"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void adminCanRefundAnOrderThroughTheCli() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var orderService = new OrderService();
        Order order = createOrder(orderService);
        var input = new ByteArrayInputStream(("9\n" + order.id() + "\n50.00\n2\n0\n")
                .getBytes(StandardCharsets.UTF_8));

        try {
            System.setIn(input);
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            newCli(orderService, approvedPaymentOptions()).run();

            String displayed = output.toString(StandardCharsets.UTF_8);
            assertTrue(displayed.contains("Refund approved: Refund is approved"));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    private static List<PaymentOption> approvedPaymentOptions() {
        return List.of(
                new PaymentOption("Card", new CardProcessorAdapter(new MockCardProcessor(true))),
                new PaymentOption("Wallet", new WalletProviderAdapter(new MockWalletClient(true)))
        );
    }

    private static List<PaymentOption> decliningPaymentOptions() {
        return List.of(
                new PaymentOption("Card", new CardProcessorAdapter(new MockCardProcessor(false))),
                new PaymentOption("Wallet", new WalletProviderAdapter(new MockWalletClient(true)))
        );
    }

    private static FoodOrderingCli newCli() {
        return newCli(approvedPaymentOptions());
    }

    private static FoodOrderingCli newCli(List<PaymentOption> paymentOptions) {
        var orderService = new OrderService();
        return newCli(orderService, paymentOptions);
    }

    private static FoodOrderingCli newCli(OrderService orderService, List<PaymentOption> paymentOptions) {
        return new FoodOrderingCli(orderService, new CheckoutFacade(orderService), paymentOptions,
                new AdminRefundProxy(new RefundServiceImpl()));
    }

    private static Order createOrder(OrderService orderService) {
        var cart = new Cart();
        cart.add(orderService.findMenuItem(1), 1);
        return orderService.placeOrder(cart);
    }
}
