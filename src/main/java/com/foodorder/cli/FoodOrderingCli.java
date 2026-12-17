package com.foodorder.cli;

import com.foodorder.command.AddItemCommand;
import com.foodorder.command.CartCommandHistory;
import com.foodorder.command.RemoveItemCommand;
import com.foodorder.meal.MealFactory;
import com.foodorder.meal.NonVegetarianMealFactory;
import com.foodorder.meal.VegetarianFactory;
import com.foodorder.model.*;
import com.foodorder.payment.PaymentOption;
import com.foodorder.pricing.DiscountStrategy;
import com.foodorder.pricing.FlatDiscountStrategy;
import com.foodorder.pricing.NoDiscountStrategy;
import com.foodorder.pricing.PercentageDiscountStrategy;
import com.foodorder.config.AppConfig;
import com.foodorder.refund.RefundResult;
import com.foodorder.refund.RefundService;
import com.foodorder.refund.UserRole;
import com.foodorder.receipt.CustomerReceiptPrinter;
import com.foodorder.receipt.KitchenReceiptPrinter;
import com.foodorder.receipt.OrderReceiptPrinter;
import com.foodorder.service.CheckoutFacade;
import com.foodorder.service.CheckoutResult;
import com.foodorder.service.OrderService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.UUID;

public class FoodOrderingCli {
    private final OrderService service;
    private final CheckoutFacade checkoutFacade;
    private final List<PaymentOption> paymentOptions;
    private final RefundService refundService;
    private final Cart cart = new Cart();
    private final CartCommandHistory cartCommandHistory = new CartCommandHistory();
    private final Scanner input = new Scanner(System.in);

    private final AppConfig config = AppConfig.INSTANCE;
    private final OrderReceiptPrinter customerReceiptPrinter =
            new CustomerReceiptPrinter(System.out);
    private final OrderReceiptPrinter kitchenReceiptPrinter =
            new KitchenReceiptPrinter(System.out);

    public FoodOrderingCli(OrderService service, CheckoutFacade checkoutFacade,
                           List<PaymentOption> paymentOptions, RefundService refundService) {
        this.service = Objects.requireNonNull(service, "Order service is required");
        this.checkoutFacade = Objects.requireNonNull(checkoutFacade, "Checkout facade is required");
        this.paymentOptions = List.copyOf(paymentOptions);
        this.refundService = Objects.requireNonNull(refundService, "Refund service is required");
        if (this.paymentOptions.isEmpty()) {
            throw new IllegalArgumentException("At least one payment option is required");
        }
    }

    public void run() {
        System.out.printf(
                "Welcome to %s! Prices are in %s.%n",
                config.appName(),
                config.currencyCode()
        );
        while (true) {
            System.out.println("\n1. View menu\n2. Add item\n3. View cart\n4. Place order\n5. Find order\n6. Update order status\n7. Remove cart line\n8. Undo cart action\n9. Refund order\n10. Add meal bundle\n11. Print kitchen ticket\n0. Exit");
            System.out.print("> ");
            if (!input.hasNextLine()) return;
            try {
                switch (input.nextLine().trim()) {
                    case "1" -> System.out.println(
                            service.menuStructure().render(config, 0)
                    );
                    case "2" -> addItem();
                    case "3" -> {
                        printItems(cart.items());
                        System.out.printf("Total: %s%n", config.formatMoney(cart.total()));
                    }
                    case "4" -> {
                        Order order = checkout();
                        if (order != null) {
                            cartCommandHistory.clear();
                            customerReceiptPrinter.print(order);
                        }
                    }
                    case "5" -> findOrder();
                    case "6" -> updateOrderStatus();
                    case "7" -> removeCartLine();
                    case "8" -> undoCartAction();
                    case "9" -> refundOrder();
                    case "10" -> addMealBundle();
                    case "11" -> printKitchenTicket();
                    case "0" -> { return; }
                    default -> System.out.println("Choose an option from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private DiscountStrategy selectDiscountStrategy() {
        System.out.println("Discount: 0. None  1. Percentage  2. Flat amount");
        System.out.print("> ");
        String choice = input.nextLine().trim();
        return switch (choice) {
            case "0" -> new NoDiscountStrategy();
            case "1" -> {
                System.out.print("Percentage (0-100): ");
                yield new PercentageDiscountStrategy(new BigDecimal(input.nextLine().trim()));
            }
            case "2" -> {
                System.out.printf("Discount amount (%s): ", config.currencyCode());
                yield new FlatDiscountStrategy(new BigDecimal(input.nextLine().trim()));
            }
            default -> throw new IllegalArgumentException("Choose 0, 1, or 2 for the discount");
        };
    }

    private Order checkout() {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty");
        }
        DiscountStrategy discountStrategy = selectDiscountStrategy();
        String customerName = readOptional("Customer name (optional): ");
        String contactPerson = readOptional("Contact person or phone (optional): ");
        String deliveryInstructions = readOptional("Delivery instructions (optional): ");

        PaymentOption paymentOption = selectPaymentOption();

        CheckoutResult checkoutResult = checkoutFacade.checkout(
                cart,
                discountStrategy,
                paymentOption.gateway(),
                customerName,
                contactPerson,
                deliveryInstructions);
        if (!checkoutResult.completed()) {
            System.out.println("Checkout failed: " + checkoutResult.message());
            return null;
        }
        System.out.println(checkoutResult.message());
        return checkoutResult.order();
    }

    private PaymentOption selectPaymentOption() {
        System.out.println("Payment method:");
        for (int i = 0; i < paymentOptions.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, paymentOptions.get(i).name());
        }
        System.out.print("> ");
        int choice = Integer.parseInt(input.nextLine().trim());
        if (choice < 1 || choice > paymentOptions.size()) {
            throw new IllegalArgumentException("Choose a listed payment method");
        }
        return paymentOptions.get(choice - 1);
    }

    private String readOptional(String prompt) {
        System.out.print(prompt);
        String value = input.nextLine().trim();
        return value.isEmpty() ? null : value;
    }

    private void addItem() {
        System.out.print("Item ID: ");
        int id = Integer.parseInt(input.nextLine().trim());
        System.out.print("Quantity: ");
        int quantity = Integer.parseInt(input.nextLine().trim());

        MenuItem menuItem = service.findMenuItem(id);
        PricedItem item = menuItem;
        for (MenuAddOn addOn : menuItem.availableAddOns()) {
            if (confirm("Add " + addOn.label() + "? (y/n): ")) {
                item = addOn.applyTo(item);
            }
        }

        cartCommandHistory.execute(new AddItemCommand(cart, item, quantity));
        System.out.println("Added to cart.");
    }

    private void addMealBundle() {
        System.out.println("Meal type: 1. Vegetarian  2. Non-vegetarian");
        System.out.print("> ");
        MealFactory factory;
        String mealName;
        switch (input.nextLine().trim()) {
            case "1" -> {
                factory = new VegetarianFactory();
                mealName = "Vegetarian Meal";
            }
            case "2" -> {
                factory = new NonVegetarianMealFactory();
                mealName = "Non-vegetarian Meal";
            }
            default -> throw new IllegalArgumentException("Choose 1 or 2 for the meal type");
        }

        PricedItem meal = factory.createMeal(mealName);

        System.out.print("Quantity: ");
        int quantity = Integer.parseInt(input.nextLine().trim());
        cartCommandHistory.execute(new AddItemCommand(cart, meal, quantity));
        System.out.printf("Added %s to cart for %s each.%n",
                meal.name(), config.formatMoney(meal.price()));
    }

    private void removeCartLine() {
        List<CartItem> items = cart.items();
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty");
        }

        printItems(items);
        System.out.print("Cart line number to remove: ");
        int lineNumber = Integer.parseInt(input.nextLine().trim());
        cartCommandHistory.execute(new RemoveItemCommand(cart, lineNumber - 1));
        System.out.println("Cart line removed.");
    }

    private void undoCartAction() {
        if (cartCommandHistory.undo()) {
            System.out.println("Last cart action undone.");
            printItems(cart.items());
            System.out.printf("Total: %s%n", config.formatMoney(cart.total()));
        } else {
            System.out.println("There is no cart action to undo.");
        }
    }

    private boolean confirm(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim().equalsIgnoreCase("y");
    }

    private void findOrder() {
        System.out.print("Order UUID: ");
        service.findOrder(UUID.fromString(input.nextLine().trim()))
                .ifPresentOrElse(customerReceiptPrinter::print,
                        () -> System.out.println("Order not found."));
    }

    private void printKitchenTicket() {
        System.out.print("Order UUID: ");
        service.findOrder(UUID.fromString(input.nextLine().trim()))
                .ifPresentOrElse(kitchenReceiptPrinter::print,
                        () -> System.out.println("Order not found."));
    }

    private void updateOrderStatus() {
        System.out.print("Order UUID: ");
        UUID id = UUID.fromString(input.nextLine().trim());
        Order order = service.findOrder(id).orElse(null);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.println("Current status: " + order.status());
        System.out.println("Action: 1. Prepare  2. Dispatch  3. Deliver  4. Cancel");
        System.out.print("> ");
        switch (input.nextLine().trim()) {
            case "1" -> order.prepare();
            case "2" -> order.dispatch();
            case "3" -> order.deliver();
            case "4" -> order.cancel();
            default -> throw new IllegalArgumentException("Choose an action from 1 to 4");
        }
        System.out.println("Order status updated: " + order.status());
    }

    private void refundOrder() {
        System.out.print("Order UUID: ");
        UUID id = UUID.fromString(input.nextLine().trim());
        Order order = service.findOrder(id).orElse(null);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.printf("Refund amount (%s): ", config.currencyCode());
        BigDecimal amount = new BigDecimal(input.nextLine().trim());
        UserRole requesterRole = selectRefundRole();
        RefundResult result = refundService.refund(order, amount, requesterRole);
        System.out.println((result.approved() ? "Refund approved: " : "Refund declined: ")
                + result.message());
    }

    private UserRole selectRefundRole() {
        System.out.println("Simulated caller role: 1. Customer  2. Admin");
        System.out.print("> ");
        return switch (input.nextLine().trim()) {
            case "1" -> UserRole.CUSTOMER;
            case "2" -> UserRole.ADMIN;
            default -> throw new IllegalArgumentException("Choose role 1 or 2");
        };
    }

    private void printItems(java.util.List<CartItem> items) {
        if (items.isEmpty()) System.out.println("No items yet.");
        items.forEach(line -> System.out.printf("%s x%d — %s%n",
                line.item().name(), line.quantity(), config.formatMoney(line.subtotal())));
    }
}
