package org.acme.service;

import org.acme.dto.request.CustomerRequest;
import org.acme.dto.response.CustomerResponse;
import org.acme.entity.Customer;
import org.acme.exception.CustomerException;
import org.acme.mapper.CustomerMapper;
import org.acme.respository.BookingRepository;
import org.acme.respository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    CustomerRepository customerRepository;

    @Mock
    CustomerMapper customerMapper;

    @Mock
    BookingRepository bookingRepository;

    @InjectMocks
    CustomerService customerService;

    @Test
    void getCustomerByIdShouldReturnMappedCustomerWhenCustomerExists() {
        Customer customer = customer();
        CustomerResponse expectedResponse = customerResponse();

        when(customerRepository.findById(1L)).thenReturn(customer);
        when(customerMapper.map(customer)).thenReturn(expectedResponse);

        CustomerResponse result = customerService.getCustomerById("1");

        assertSame(expectedResponse, result);
        verify(customerRepository).findById(1L);
        verify(customerMapper).map(customer);
    }

    @Test
    void getCustomerByIdShouldThrowBadRequestWhenIdIsNotNumeric() {
        CustomerException exception = assertThrows(CustomerException.class,
                () -> customerService.getCustomerById("abc"));

        assertEquals(400, exception.getStatus());
        assertEquals("Id abc is not a number", exception.getDescription());
    }

    @Test
    void getCustomerByIdShouldThrowNotFoundWhenCustomerDoesNotExist() {
        when(customerRepository.findById(99L)).thenReturn(null);

        CustomerException exception = assertThrows(CustomerException.class,
                () -> customerService.getCustomerById("99"));

        assertEquals(404, exception.getStatus());
        assertEquals("Customer with id 99 was not found", exception.getDescription());
    }

    @Test
    void updateCustomerShouldUpdateManagedEntityAndReturnMappedResponse() {
        CustomerRequest request = updatedCustomerRequest();
        Customer managedCustomer = customer();
        CustomerResponse expectedResponse = updatedCustomerResponse();

        when(customerRepository.findById(1L)).thenReturn(managedCustomer);
        when(customerMapper.map(managedCustomer)).thenReturn(expectedResponse);

        CustomerResponse result = customerService.updateCustomer("1", request);

        assertSame(expectedResponse, result);
        verify(customerRepository).findById(1L);
        verify(customerMapper).update(managedCustomer, request);
        verify(customerRepository).flush();
        verify(customerMapper).map(managedCustomer);
    }

    @Test
    void updateCustomerShouldThrowBadRequestWhenIdIsNotNumeric() {
        CustomerRequest request = customerRequest();

        CustomerException exception = assertThrows(CustomerException.class,
                () -> customerService.updateCustomer("abc", request));

        assertEquals(400, exception.getStatus());
        assertEquals("Id abc is not a number", exception.getDescription());
    }

    @Test
    void updateCustomerShouldThrowNotFoundWhenCustomerDoesNotExist() {
        CustomerRequest request = customerRequest();
        when(customerRepository.findById(77L)).thenReturn(null);

        CustomerException exception = assertThrows(CustomerException.class,
                () -> customerService.updateCustomer("77", request));

        assertEquals(404, exception.getStatus());
        assertEquals("Customer with id 77 was not found", exception.getDescription());
    }

    @Test
    void deleteCustomerShouldDeleteWhenCustomerHasNoActiveBookings() {
        Customer managedCustomer = customer();
        when(customerRepository.findById(1L)).thenReturn(managedCustomer);
        when(bookingRepository.hasActiveBookingsForCustomer(1L)).thenReturn(false);

        customerService.deleteCustomer("1");

        verify(customerRepository).findById(1L);
        verify(bookingRepository).hasActiveBookingsForCustomer(1L);
        verify(customerRepository).delete(managedCustomer);
    }

    @Test
    void deleteCustomerShouldThrowConflictWhenCustomerHasActiveBookings() {
        Customer managedCustomer = customer();
        when(customerRepository.findById(1L)).thenReturn(managedCustomer);
        when(bookingRepository.hasActiveBookingsForCustomer(1L)).thenReturn(true);

        CustomerException exception = assertThrows(CustomerException.class,
                () -> customerService.deleteCustomer("1"));

        assertEquals(409, exception.getStatus());
        assertEquals("Customer with id 1 has active bookings", exception.getDescription());
        verify(customerRepository).findById(1L);
        verify(bookingRepository).hasActiveBookingsForCustomer(1L);
    }

    private CustomerRequest customerRequest() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Alice Johnson");
        request.setPassportNumber("A12345678");
        request.setEmail("alice@example.com");
        request.setPhone("123456789");
        return request;
    }

    private CustomerRequest updatedCustomerRequest() {
        CustomerRequest request = new CustomerRequest();
        request.setName("Alice Johnson");
        request.setPassportNumber("A12345678");
        request.setEmail("alice.updated@example.com");
        request.setPhone("987654321");
        return request;
    }

    private Customer customer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Alice Johnson");
        customer.setEmail("alice@example.com");
        customer.setPassportNumber("A12345678");
        customer.setPhone("123456789");
        return customer;
    }

    private CustomerResponse customerResponse() {
        CustomerResponse response = new CustomerResponse();
        response.setId(1L);
        response.setName("Alice Johnson");
        response.setEmail("alice@example.com");
        response.setPhone("123456789");
        return response;
    }

    private CustomerResponse updatedCustomerResponse() {
        CustomerResponse response = new CustomerResponse();
        response.setId(1L);
        response.setName("Alice Johnson");
        response.setEmail("alice.updated@example.com");
        response.setPhone("987654321");
        return response;
    }
}


