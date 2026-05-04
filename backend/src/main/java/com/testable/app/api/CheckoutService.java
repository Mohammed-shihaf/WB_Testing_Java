package com.testable.app.api;

import com.testable.app.api.dto.OrderResponse;
import com.testable.app.api.dto.PlaceOrderLineRequest;
import com.testable.app.api.dto.PlaceOrderRequest;
import com.testable.app.domain.Customer;
import com.testable.app.domain.OrderLine;
import com.testable.app.domain.OrderStatus;
import com.testable.app.domain.Product;
import com.testable.app.domain.SalesOrder;
import com.testable.app.repository.CustomerRepository;
import com.testable.app.repository.ProductRepository;
import com.testable.app.repository.SalesOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final SalesOrderRepository salesOrderRepository;

    public CheckoutService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            SalesOrderRepository salesOrderRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.salesOrderRepository = salesOrderRepository;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        Customer customer = customerRepository
                .findByEmailIgnoreCase(request.customerEmail())
                .orElseGet(() -> customerRepository.save(new Customer(
                        request.customerEmail(),
                        request.customerFullName() != null && !request.customerFullName().isBlank()
                                ? request.customerFullName()
                                : request.customerEmail())));

        SalesOrder order = new SalesOrder(customer);
        long total = 0;

        for (PlaceOrderLineRequest lineReq : request.lines()) {
            Product product = productRepository
                    .findBySkuIgnoreCase(lineReq.sku())
                    .orElseThrow(() -> new IllegalArgumentException("Unknown SKU: " + lineReq.sku()));

            if (!product.isActive()) {
                throw new IllegalArgumentException("SKU inactive: " + lineReq.sku());
            }
            if (product.getStockQty() < lineReq.qty()) {
                throw new IllegalArgumentException("Insufficient stock for " + lineReq.sku());
            }

            long unit = product.getPriceCents();
            total += unit * lineReq.qty();

            product.setStockQty(product.getStockQty() - lineReq.qty());
            productRepository.save(product);

            order.addLine(new OrderLine(product, lineReq.qty(), unit));
        }

        order.setStatus(OrderStatus.PAID);
        SalesOrder saved = salesOrderRepository.save(order);
        return new OrderResponse(saved.getId(), saved.getStatus(), total);
    }
}
