package com.base.dto.analytics;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingActionsDto {
    private Long pendingUserKYC;
    private Long pendingCarVerification;
    private Long openSupportTickets;
}
