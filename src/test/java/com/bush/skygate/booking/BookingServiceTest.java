package com.bush.skygate.booking;

import com.bush.skygate.booking.dto.BookingResponse;
import com.bush.skygate.booking.exception.BookingCancelledException;
import com.bush.skygate.booking.exception.BookingNotFoundException;
import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;
import com.bush.skygate.flight.FlightMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
    private static final UUID PUBLIC_ID = UUID.fromString("fc73dac2-f386-4cef-8a9d-921f26bcb751");

    @Mock BookingRepository bookingRepository;
    @Mock BookingMapper bookingMapper;

    @InjectMocks BookingService bookingService;

    @Test
    public void getByPublicId_returnsBooking_whenBookingExists(){
        BookingResponse response = aBookingResponse();
        Booking entity = aBookingEntity();

        when(bookingRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.of(entity));
        when(bookingMapper.toResponse(entity)).thenReturn(response);

        BookingResponse result = bookingService.getByPublicId(PUBLIC_ID);
        assertThat(result).isEqualTo(response);
    }
    @Test
    public void getByPublicId_throwBookingNotFoundError_whenBookingNotExists(){
        when(bookingRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getByPublicId(PUBLIC_ID))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.BOOKING_NOT_FOUND);

        verifyNoInteractions(bookingMapper);
    }
    //getBookingConfirmedOrThrow
    //przechdozi gladko ;

    // nie ma bookingu

    //sprawdz ze wywala blad na innych statusach niz confirmed ;

    @Test
    void getBookingConfirmedOrThrow_returnBooking_whenBookingExistsAndConfirmed(){
        Booking booking = aBookingEntity();

        when(bookingRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.of(booking));

        Booking result = bookingService.getBookingConfirmedOrThrow(PUBLIC_ID);

        assertThat(result).isSameAs(booking);
    }

    @Test
    void getBookingConfirmedOrThrow_throwBookingNotFoundException_whenBookingNotFound(){
        when(bookingRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> bookingService.getBookingConfirmedOrThrow(PUBLIC_ID))
                .isInstanceOf(BookingNotFoundException.class);
    }

    @ParameterizedTest
    @EnumSource(value = BookingStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "CONFIRMED")
    void getBookingConfirmedOrThrow_throwBookingCancelledException(BookingStatus status){
        Booking booking = aBookingEntity();
        ReflectionTestUtils.setField(booking, "status", status);

        when(bookingRepository.findByPublicId(PUBLIC_ID)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.getBookingConfirmedOrThrow(PUBLIC_ID))
                .isInstanceOf(BookingCancelledException.class);
    }

    private  BookingResponse aBookingResponse(){
        return new BookingResponse(PUBLIC_ID, "GG2XKW", BookingStatus.CONFIRMED,
                "MOBILE_APP", "anna@gmail.com", "Anna Jankowska", "+48927290773", BookingLanguage.pl);
    }

    private Booking aBookingEntity(){
        return new Booking(
                "MOBILE_APP", "Anna Jankowska", "anna@gmail.com",
                "+48927290773", BookingLanguage.pl, "GG2XKW");
    }
}
