package org.acme.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import org.acme.dto.request.CustomerRequest;
import org.acme.dto.response.CustomerResponse;
import org.acme.entity.Customer;
import org.acme.exception.CustomerException;
import org.acme.mapper.CustomerMapper;
import org.acme.respository.BookingRepository;
import org.acme.respository.CustomerRepository;
import org.hibernate.exception.ConstraintViolationException;

@ApplicationScoped
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final BookingRepository bookingRepository;

    @Inject
    public CustomerService(CustomerRepository customerRepository,
                           CustomerMapper customerMapper,
                           BookingRepository bookingRepository) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
        this.bookingRepository = bookingRepository;
    }

    public CustomerResponse getCustomerById(String id){
        try {
            Customer customer = customerRepository.findById(Long.valueOf(id));

            if(customer == null) throw new CustomerException(404, "Customer with id " + id + " was not found");
            return customerMapper.map(customer);
        }catch (NumberFormatException e){
            throw new CustomerException(Response.Status.BAD_REQUEST.getStatusCode(), "Id " + id + " is not a number");
        }
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest customerRequest){
        Customer customer = customerMapper.map(customerRequest);

        try {
            // Flush here so DB constraint violations are raised in this method and can be mapped.
            customerRepository.persistAndFlush(customer);
            return customerMapper.map(customer);
        } catch (PersistenceException e) {
            throw  mapPersistenceException(e, "creating");
        }
    }

    @Transactional
    public CustomerResponse updateCustomer(String id, CustomerRequest customerRequest) {
        Customer customer;

        try {
            customer = customerRepository.findById(Long.valueOf(id));
        } catch (NumberFormatException e) {
            throw new CustomerException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }

        if (customer == null) {
            throw new CustomerException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Customer with id " + id + " was not found");
        }

        // Update managed entity fields in place — Hibernate detects the changes and issues UPDATE
        customerMapper.update(customer, customerRequest);

        try {
            // Flush so DB constraint violations (unique email/passport) are caught here
            customerRepository.flush();
            return customerMapper.map(customer);
        } catch (PersistenceException e) {
            throw mapPersistenceException(e, "updating");
        }
    }

    @Transactional
    public void deleteCustomer(String id) {
        Customer customer;

        try {
            customer = customerRepository.findById(Long.valueOf(id));
        } catch (NumberFormatException e) {
            throw new CustomerException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Id " + id + " is not a number");
        }

        if (customer == null) {
            throw new CustomerException(Response.Status.NOT_FOUND.getStatusCode(),
                    "Customer with id " + id + " was not found");
        }

        if (bookingRepository.hasActiveBookingsForCustomer(customer.getId())) {
            throw new CustomerException(Response.Status.CONFLICT.getStatusCode(),
                    "Customer with id " + id + " has active bookings");
        }

        customerRepository.delete(customer);
    }

    private CustomerException mapPersistenceException(PersistenceException e, String operation) {
        ConstraintViolationException constraintViolation = findConstraintViolationCause(e);

        if (constraintViolation == null) {
            return new CustomerException(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                    "Unexpected persistence error while " + operation + " customer", e);
        }

        String sqlState = constraintViolation.getSQLState();

        if ("23502".equals(sqlState)) {
            return new CustomerException(Response.Status.BAD_REQUEST.getStatusCode(),
                    "Customer payload is missing required fields", e);
        }

        if ("23505".equals(sqlState)) {
            return new CustomerException(Response.Status.CONFLICT.getStatusCode(),
                    "Customer already exists with the same email or passport number", e);
        }


        return new CustomerException(Response.Status.BAD_REQUEST.getStatusCode(),
                "Customer payload violates database constraints", e);
    }

    private ConstraintViolationException findConstraintViolationCause(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof ConstraintViolationException) {
                return (ConstraintViolationException) current;
            }
            current = current.getCause();
        }

        return null;
    }
}
