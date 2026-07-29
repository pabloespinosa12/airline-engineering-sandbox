package org.acme.api;

import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import org.acme.dto.request.BookingRequest;
import org.acme.dto.response.BookingResponse;
import org.acme.entity.BookingStatus;
import org.acme.service.BookingService;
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
class BookingApiTest {

    @Mock
    BookingService bookingService;

    @InjectMocks
    BookingApi bookingApi;

    @Test
    void getBookingShouldReturnOkWithBookingResponse() {
        BookingResponse expectedResponse = bookingResponse();

        when(bookingService.getBookingById("1")).thenReturn(expectedResponse);

        try (Response response = bookingApi.getBooking("1")) {
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(bookingService).getBookingById("1");
    }

    @Test
    void createBookingShouldReturnCreatedWithBookingResponse() {
        BookingRequest request = bookingRequest();
        BookingResponse expectedResponse = bookingResponse();

        when(bookingService.createBooking(request)).thenReturn(expectedResponse);

        try (Response response = bookingApi.createBooking(request)) {
            assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
            assertSame(expectedResponse, response.getEntity());
        }

        verify(bookingService).createBooking(request);
    }

    @Test
    void cancelBookingShouldReturnNoContent() {
        try (Response response = bookingApi.cancelBooking("1")) {
            assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        }

        verify(bookingService).cancelBooking("1");
    }

    private BookingRequest bookingRequest() {
        BookingRequest request = new BookingRequest();
        request.setCustomerId(1L);
        request.setFlightId(1L);
        request.setBookingDate(LocalDateTime.of(2026, 7, 29, 10, 15));
        return request;
    }

    private BookingResponse bookingResponse() {
        BookingResponse response = new BookingResponse();
        response.setId(1L);
        response.setCustomerId(1L);
        response.setFlightId(1L);
        response.setBookingDate(LocalDateTime.of(2026, 7, 29, 10, 15));
        response.setStatus(BookingStatus.CONFIRMED);
        return response;
    }
}

