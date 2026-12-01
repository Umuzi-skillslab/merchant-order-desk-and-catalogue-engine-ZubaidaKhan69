package com.paynestsystem.payment;

import com.paynestsystem.domain.Customer;
import com.paynestsystem.domain.Order;
import com.paynestsystem.domain.Product;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentMethodTest {
    @Test
    void checkoutCanUseDifferentPaymentMethods() {
        PaymentMethod card = new CardPayment();
        PaymentMethod wallet = new WalletPayment();
        PaymentMethod eft = new EftPayment();

        assertTrue(card.processPayment(13900));
        assertTrue(wallet.processPayment(13900));
        assertTrue(eft.processPayment(13900));

        assertEquals("CARD", card.getPaymentType());
        assertEquals("WALLET", wallet.getPaymentType());
        assertEquals("EFT", eft.getPaymentType());
    }

    @Test
    void checkoutShouldPassCalculatedTotalToPaymentMethod() {
        Customer customer = new Customer(1, "Test Customer", "test@test.com");
        Order order = new Order(1001, customer);
        Product laptop = new Product(1, "Laptop", 12000);

        order.addItem(laptop, 1);

        TestPaymentMethod testPaymentMethod = new TestPaymentMethod();

        order.checkout(testPaymentMethod);

        assertEquals(12000, testPaymentMethod.receivedAmount, 0.001);
    }
    @Test
    void checkoutShouldReturnFalseWhenPaymentFails() {
        Customer customer = new Customer(1, "Test Customer", "test@test.com");
        Order order = new Order(1001, customer);
        Product laptop = new Product(1, "Laptop", 12000);

        order.addItem(laptop, 1);

        PaymentMethod paymentMethod = new FailedPaymentMethod();

        assertFalse(order.checkout(paymentMethod));
    }
    private static class TestPaymentMethod implements PaymentMethod {
        private double receivedAmount;

        @Override
        public boolean processPayment(double amount) {
            receivedAmount = amount;
            return true;
        }

        @Override
        public String getPaymentType() {
            return "TEST";
        }
    }

    private static class FailedPaymentMethod implements PaymentMethod {
        @Override
        public boolean processPayment(double amount) {
            return false; // Simulate payment failure
        }

        @Override
        public String getPaymentType() {
            return "FAILED";
        }
    }
}
