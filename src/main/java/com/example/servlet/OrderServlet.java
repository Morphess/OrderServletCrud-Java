package com.example.servlet;

import com.example.model.Order;
import com.example.model.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    private final Map<Integer, Order> orders = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OrderServlet() {
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Order order = objectMapper.readValue(request.getReader(), Order.class);

        int id = idGenerator.getAndIncrement();
        order.setId(id);
        order.setDate(LocalDate.now());
        order.setCost(calculateTotalCost(order));

        orders.put(id, order);

        response.setStatus(HttpServletResponse.SC_CREATED);
        response.setContentType("application/json");
        objectMapper.writeValue(response.getWriter(), order);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Integer id = getIdFromRequest(request, response);
        if (id == null) {
            return;
        }

        Order order = orders.get(id);

        if (order == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Order not found");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        objectMapper.writeValue(response.getWriter(), order);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Integer id = getIdFromRequest(request, response);
        if (id == null) {
            return;
        }

        if (!orders.containsKey(id)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Order not found");
            return;
        }

        Order updatedOrder = objectMapper.readValue(request.getReader(), Order.class);
        updatedOrder.setId(id);
        updatedOrder.setDate(LocalDate.now());
        updatedOrder.setCost(calculateTotalCost(updatedOrder));

        orders.put(id, updatedOrder);

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        objectMapper.writeValue(response.getWriter(), updatedOrder);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Integer id = getIdFromRequest(request, response);
        if (id == null) {
            return;
        }

        Order removedOrder = orders.remove(id);

        if (removedOrder == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Order not found");
            return;
        }

        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private Integer getIdFromRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Parameter id is required");
            return null;
        }

        try {
            return Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Invalid id format");
            return null;
        }
    }

    private double calculateTotalCost(Order order) {
        if (order.getProducts() == null) {
            return 0;
        }

        double total = 0;

        for (Product product : order.getProducts()) {
            total += product.getCost();
        }

        return total;
    }
}