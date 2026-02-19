package com.fernando.backend.tesloshop.backend_tesloshop.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.AdminOrderAddressResponse;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CreateOrderDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.CreateOrderItemDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.dto.PayOrderDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.AdminOrderResponse;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Country;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Order;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.OrderAddress;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.OrderItem;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.Product;
import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderAddressResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderItemResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.models.request.OrderResponseDto;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.*;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepositorie userRepository;
    private final ProductRepositorie productRepository;
    private final CountryRepositorie countryRepository;
    private final PayPalService payPalService;

    public OrderService(
            OrderRepository orderRepository,
            UserRepositorie userRepository,
            ProductRepositorie productRepository,
            CountryRepositorie countryRepository,
            PayPalService payPalService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.countryRepository = countryRepository;
        this.payPalService = payPalService;
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public OrderResponseDto mapToDto(Order order) {

        OrderResponseDto dto = new OrderResponseDto();

        dto.setId(order.getId());
        dto.setSubTotal(order.getSubTotal());
        dto.setTax(order.getTax());
        dto.setTotal(order.getTotal());
        dto.setItemsInOrder(order.getItemsInOrder());
        dto.setIsPaid(order.getIsPaid());
        dto.setPaidAt(order.getPaidAt());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setPaypalOrderId(order.getPaypalOrderId());
        dto.setPaypalCaptureId(order.getPaypalCaptureId());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setPaymentCurrency(order.getPaymentCurrency());
        dto.setAmountPaid(order.getAmountPaid());

        // USER
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
        }

        // ITEMS
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            dto.setItems(
                    order.getOrderItems().stream().map(item -> {

                        OrderItemResponseDto itemDto = new OrderItemResponseDto();

                        if (item.getProduct() != null) {
                            itemDto.setProductId(item.getProduct().getId());
                            itemDto.setProductName(item.getProduct().getTitle());
                        }

                        itemDto.setQuantity(item.getQuantity());
                        itemDto.setPrice(item.getPrice());
                        itemDto.setImage(item.getImage());

                        if (item.getSize() != null) {
                            itemDto.setSize(item.getSize().name());
                        }

                        return itemDto;

                    }).toList());
        }

        // ADDRESS
        if (order.getOrderAddress() != null) {

            OrderAddressResponseDto addressDto = new OrderAddressResponseDto();

            addressDto.setFirstName(order.getOrderAddress().getFirstName());
            addressDto.setLastName(order.getOrderAddress().getLastName());
            addressDto.setAddress(order.getOrderAddress().getAddress());
            addressDto.setAddress2(order.getOrderAddress().getAddress2());
            addressDto.setCity(order.getOrderAddress().getCity());
            addressDto.setPostalCode(order.getOrderAddress().getPostalCode());
            addressDto.setPhone(order.getOrderAddress().getPhone());

            // country (string)
            if (order.getOrderAddress().getCountry() != null) {
                addressDto.setCountry(order.getOrderAddress().getCountry().getName());
            }

            dto.setAddress(addressDto);
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public OrderResponseDto getOrderById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
        return mapToDto(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUser_Id(userId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponseDto getOrderByIdAndUser(String id, Long userId) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("No tienes permiso para ver esta orden");
        }

        return mapToDto(order);
    }

    // =========================
    // CREATE ORDER
    // =========================
    @Transactional
    public Order createOrder(CreateOrderDto dto, Long userId) {

        // 1) Usuario
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 2) Validar que vengan items
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new RuntimeException("La orden no tiene items");
        }

        // 3) Validar stock ANTES de crear la orden
        for (CreateOrderItemDto itemDto : dto.getItems()) {

            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemDto.getProductId()));

            if (itemDto.getQuantity() == null || itemDto.getQuantity() <= 0) {
                throw new RuntimeException("Cantidad inválida para el producto: " + product.getId());
            }

            // 🔥 validar stock
            if (product.getInStock() < itemDto.getQuantity()) {
                throw new RuntimeException(
                        "Stock insuficiente para: " + product.getTitle() +
                                " (stock=" + product.getInStock() +
                                ", solicitado=" + itemDto.getQuantity() + ")");
            }
        }

        // 4) Crear orden
        Order order = new Order();
        order.setUser(user);
        order.setSubTotal(dto.getSubTotal());
        order.setTax(dto.getTax());
        order.setTotal(dto.getTotal());
        order.setItemsInOrder(dto.getItemsInOrder());
        order.setIsPaid(false);

        // 5) Items + descuento de stock
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderItemDto itemDto : dto.getItems()) {

            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemDto.getProductId()));

            // 5.1) Crear item
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(itemDto.getPrice());
            item.setSize(itemDto.getSize());
            item.setImage(itemDto.getImage());

            item.setOrder(order);
            items.add(item);

            // 5.2) 🔥 Descontar inventario
            product.setInStock(product.getInStock() - itemDto.getQuantity());
            productRepository.save(product);
        }

        order.getOrderItems().addAll(items);

        // 6) Dirección
        Country country = countryRepository.findById(dto.getAddress().getCountryId())
                .orElseThrow(() -> new RuntimeException("País no encontrado"));

        OrderAddress address = new OrderAddress();
        address.setFirstName(dto.getAddress().getFirstName());
        address.setLastName(dto.getAddress().getLastName());
        address.setAddress(dto.getAddress().getAddress());
        address.setAddress2(dto.getAddress().getAddress2());
        address.setCity(dto.getAddress().getCity());
        address.setPostalCode(dto.getAddress().getPostalCode());
        address.setPhone(dto.getAddress().getPhone());
        address.setCountry(country);

        address.setOrder(order);
        order.setOrderAddress(address);

        // 7) Guardar (CASCADE)
        return orderRepository.save(order);
    }

    @Transactional
    public OrderResponseDto payOrder(String orderId, PayOrderDto dto, Long userId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("No tienes permiso para pagar esta orden");
        }

        if (Boolean.TRUE.equals(order.getIsPaid())) {
            return mapToDto(order);
        }

        // 1) Validar contra PayPal
        JsonNode capture = payPalService.getCaptureDetails(dto.getPaypalCaptureId());

        String status = capture.get("status").asText(); // COMPLETED
        String currency = capture.get("amount").get("currency_code").asText();
        double paidValue = capture.get("amount").get("value").asDouble();

        if (!status.equals("COMPLETED")) {
            throw new RuntimeException("Pago no completado en PayPal. Status=" + status);
        }

        // 2) Validar moneda
        // (tu orden debería tener currency fija, ejemplo USD)
        if (!currency.equalsIgnoreCase("USD")) {
            throw new RuntimeException("Moneda inválida. Esperado=USD, recibido=" + currency);
        }

        // 3) Validar monto exacto
        double total = order.getTotal();

        if (Math.abs(total - paidValue) > 0.01) {
            throw new RuntimeException("Monto inválido. Esperado=" + total + ", recibido=" + paidValue);
        }

        // 4) Guardar datos + marcar pagada
        order.setPaypalOrderId(dto.getPaypalOrderId());
        order.setPaypalCaptureId(dto.getPaypalCaptureId());

        order.setPaymentMethod("PAYPAL");
        order.setPaymentCurrency(currency);
        order.setAmountPaid(paidValue);

        order.setIsPaid(true);
        order.setPaidAt(LocalDateTime.now());

        orderRepository.save(order);

        return mapToDto(order);
    }

    @Transactional
    public OrderResponseDto setPaypalOrderId(String orderId, String paypalOrderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

        order.setPaypalOrderId(paypalOrderId);

        orderRepository.save(order);

        return mapToDto(order);
    }

    public Order markOrderAsPaid(String orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setIsPaid(true);
        order.setPaidAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<AdminOrderResponse> getAllOrdersAdmin() {

        return orderRepository.findAllAdmin()
                .stream()
                .map(order -> {
                    AdminOrderAddressResponse addressDto = null;

                    if (order.getOrderAddress() != null) {
                        addressDto = new AdminOrderAddressResponse(
                                order.getOrderAddress().getFirstName(),
                                order.getOrderAddress().getLastName());
                    }

                    return new AdminOrderResponse(
                            order.getId(),
                            order.getIsPaid(),
                            order.getPaidAt(),
                            order.getTotal(),
                            order.getCreatedAt(),
                            order.getUser().getEmail(),
                            addressDto);
                })
                .toList();
    }
}
