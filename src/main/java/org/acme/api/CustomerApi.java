package org.acme.api;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.acme.dto.request.CustomerRequest;
import org.acme.dto.response.CustomerResponse;
import org.acme.service.CustomerService;

@Slf4j
@Path("airline-engineering-sandbox/customer")
public class CustomerApi {
    private final CustomerService customerService;

    @Inject
    public CustomerApi(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GET
    @Path("/{id}")
    public Response getCustomer(@PathParam("id") String id){
        CustomerResponse customerResponse = customerService.getCustomerById(id);

        return Response.status(Response.Status.OK)
                .entity(customerResponse)
                .build();
    }

    @POST
    public Response createCustomer(@Valid CustomerRequest customerRequest){
        CustomerResponse customerResponse = customerService.createCustomer(customerRequest);

        return Response.status(Response.Status.CREATED)
                .entity(customerResponse)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updateCustomer(@PathParam("id") String id, @Valid CustomerRequest customerRequest){
        CustomerResponse customerResponse = customerService.updateCustomer(id, customerRequest);

        return Response.status(Response.Status.OK)
                .entity(customerResponse)
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCustomer(@PathParam("id") String id){
        // TODO Phase 1 follow-up: block deletion when the customer has active bookings.
        // For now, bookings are intentionally out of scope and the API only delegates deletion.
        customerService.deleteCustomer(id);

        return Response.status(Response.Status.NO_CONTENT).build();
    }
}
