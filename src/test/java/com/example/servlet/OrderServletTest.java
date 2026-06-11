package com.example.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;

import static org.mockito.Mockito.*;

class OrderServletTest {

    private OrderServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new OrderServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);

        responseWriter = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    @Test
    void shouldCreateOrder() throws Exception {
        String json = """
                {
                  "products": [
                    {
                      "id": 1,
                      "name": "Phone",
                      "cost": 1000
                    },
                    {
                      "id": 2,
                      "name": "Case",
                      "cost": 50
                    }
                  ]
                }
                """;

        when(request.getReader()).thenReturn(
                new BufferedReader(new StringReader(json))
        );

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_CREATED);
        verify(response).setContentType("application/json");
    }

    @Test
    void shouldReturnBadRequestWhenIdIsMissing() throws Exception {
        when(request.getParameter("id")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        when(request.getParameter("id")).thenReturn("999");

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
    }

    @Test
    void shouldDeleteOrder() throws Exception {
        String json = """
                {
                  "products": [
                    {
                      "id": 1,
                      "name": "Phone",
                      "cost": 1000
                    }
                  ]
                }
                """;

        when(request.getReader()).thenReturn(
                new BufferedReader(new StringReader(json))
        );

        servlet.doPost(request, response);

        HttpServletRequest deleteRequest = mock(HttpServletRequest.class);
        HttpServletResponse deleteResponse = mock(HttpServletResponse.class);

        when(deleteRequest.getParameter("id")).thenReturn("1");
        when(deleteResponse.getWriter()).thenReturn(new PrintWriter(new StringWriter()));

        servlet.doDelete(deleteRequest, deleteResponse);

        verify(deleteResponse).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}