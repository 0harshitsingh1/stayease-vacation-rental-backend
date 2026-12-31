package com.AirBnb.projects.airbnb_app.service;

import com.AirBnb.projects.airbnb_app.entity.Booking;
import com.AirBnb.projects.airbnb_app.entity.enums.BookingStatus;
import com.AirBnb.projects.airbnb_app.repository.BookingRepository;
import com.AirBnb.projects.airbnb_app.repository.InventoryRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExpiredBookingService {

    private static final List<BookingStatus> UNPAID = List.of(
            BookingStatus.RESERVED, BookingStatus.GUEST_ADDED, BookingStatus.PAYMENT_PENDING);

    private final BookingRepository bookingRepository;
    private final InventoryRepository inventoryRepository;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(fixedDelay = 60_000)
    public void expireUnpaidBookings() {
        bookingRepository
                .findByBookingStatusInAndCreatedAtBefore(UNPAID, LocalDateTime.now().minusMinutes(11))
                .forEach(booking -> {
                    try {
                        transactionTemplate.executeWithoutResult(tx -> expire(booking.getId()));
                    } catch (Exception e) {
                        log.warn("Could not expire booking {}", booking.getId(), e);
                    }
                });
    }

    private void expire(Long bookingId) {
        Booking booking = bookingRepository.findAndLockById(bookingId).orElseThrow();
        if (!UNPAID.contains(booking.getBookingStatus())) return;

        if (booking.getPaymentSessionId() != null) {
            try {
                Session session = Session.retrieve(booking.getPaymentSessionId());
                // already paid: leave it for confirmation
                if ("complete".equals(session.getStatus())) return;
                if ("open".equals(session.getStatus())) session.expire();
            } catch (StripeException e) {
                throw new IllegalStateException("Stripe check failed", e);
            }
        }

        booking.setBookingStatus(BookingStatus.EXPIRED);
        inventoryRepository.releaseReservation(booking.getRoom().getId(), booking.getCheckInDate(),
                booking.getCheckOutDate().minusDays(1), booking.getRoomsCount());
        log.info("Expired unpaid booking {}", bookingId);
    }
}