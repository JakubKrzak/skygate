package com.bush.skygate.booking;

import com.bush.skygate.booking.dto.BookingResponse;
import com.bush.skygate.booking.exception.BookingCancelledException;
import com.bush.skygate.booking.exception.BookingNotFoundException;
import com.bush.skygate.booking.utils.BookingReferenceGenerator;
import com.bush.skygate.common.error.BusinessRuleException;
import com.bush.skygate.common.error.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Business logic for bookings.
 * <p>
 * Read-only: bookings are looked up here, not created.
 */
@Service
@Transactional(readOnly = true)
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;

    public BookingService(BookingRepository bookingRepository,
                          BookingMapper bookingMapper){
        this.bookingRepository = bookingRepository;
        this.bookingMapper = bookingMapper;
    }

    /**
     * Finds a booking by its public identifier.
     *
     * @param publicId the externally visible UUID of the booking (not the database id)
     * @return the booking as a DTO
     * @throws BusinessRuleException with {@link ErrorCode#BOOKING_NOT_FOUND} if no booking has this id
     */
    public BookingResponse getByPublicId(UUID publicId){
         Booking booking = bookingRepository.findByPublicId(publicId)
                 .orElseThrow(() -> new BusinessRuleException(ErrorCode.BOOKING_NOT_FOUND, "Booking not found: publicId=" + publicId));
         return bookingMapper.toResponse(booking);
    }

    /**
     * Finds a booking by its human-readable reference.
     *
     * @param bookingReference the booking code, matched as given
     * @return the booking as a DTO
     * @throws BusinessRuleException with {@link ErrorCode#BOOKING_NOT_FOUND} if no booking has this reference
     */
    public BookingResponse getByBookingReference(String bookingReference){
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new BusinessRuleException(ErrorCode.BOOKING_NOT_FOUND, "Booking not found: booking reference=" + bookingReference));
        return bookingMapper.toResponse(booking);
    }

    /**
     * Returns the booking entity for use by other services, after checking it is still confirmed.
     *
     * @param publicId externally visible booking identifier
     * @return the managed booking entity
     * @throws BookingNotFoundException  if the booking does not exist
     * @throws BookingCancelledException if the booking is not confirmed
     */
    public Booking getBookingConfirmedOrThrow(UUID publicId){
        Booking booking = getBookingOrThrow(publicId);
        assertBookingConfirmed(booking);
        return booking;
    }

    private Booking getBookingOrThrow(UUID publicId){
        return bookingRepository.findByPublicId(publicId)
                .orElseThrow(() -> new BookingNotFoundException(publicId));
    }

    private void assertBookingConfirmed(Booking booking){
        BookingStatus bookingStatus = booking.getStatus();
        if(bookingStatus != BookingStatus.CONFIRMED){
            throw new BookingCancelledException(booking.getPublicId());
        }
    }
}
