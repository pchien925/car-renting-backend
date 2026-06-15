package com.base.dto.payment;

import com.base.dto.booking.BookingDto;
import com.base.dto.transaction.TransactionDto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundRequestDto {
    private BookingDto booking;
    private TransactionDto refundTransaction;
}