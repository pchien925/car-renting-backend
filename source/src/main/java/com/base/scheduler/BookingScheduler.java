package com.base.scheduler;

import com.base.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingScheduler {

    private final BookingService bookingService;

    @Scheduled(fixedDelay = 120000)
    public void cancelExpiredUnpaidBookings() {
        bookingService.cancelExpiredBookings();
    }
}
