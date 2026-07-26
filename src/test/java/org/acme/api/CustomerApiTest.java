package org.acme.api;

import jakarta.ws.rs.core.Response;
import org.acme.dto.request.CustomerRequest;
import org.acme.dto.response.CustomerResponse;
import org.acme.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerApiTest {

    @Mock
    CustomerService customerService;

    @InjectMocks
    CustomerApi customerApi;

    @Test
    void getCustomerShouldReturnOkWithCustomerResponse() {
        CustomerResponse expectedResponse = customerResponse();

        when(customerService.getCustomerById("1")).thenReturn(expectedResponse);

        try (Response response = customerApi.getCustomer("1")) {
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(customerService).getCustomerById("1");
    }

    @Test
    void updateCustomerShouldReturnOkWithUpdatedCustomerResponse() {
        CustomerRequest request = customerRequest();
        CustomerResponse expectedResponse = customerResponse();

        when(customerService.updateCustomer("1", request)).thenReturn(expectedResponse);

        try (Response response = customerApi.updateCustomer("1", request)) {
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(customerService).updateCustomer("1", request);
    }

    @Test
    void deleteCustomerShouldReturnNoContent() {
        try (Response response = customerApi.deleteCustomer("1")) {
            assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        }

        verify(customerService).deleteCustomer("1");
    }

    private CustomerRequest customerRequest() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Alice Johnson");
        request.setPassportNumber("A12345678");
        request.setEmail("alice@example.com");
        request.setPhone("123456789");
        return request;
    }

    private CustomerResponse customerResponse() {
        CustomerResponse response = new CustomerResponse();
        response.setId(1L);
        response.setName("Alice Johnson");
        response.setEmail("alice@example.com");
        response.setPhone("123456789");
        return response;
    }
}


