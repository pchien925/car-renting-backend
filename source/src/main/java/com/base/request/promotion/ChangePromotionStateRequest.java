package com.base.request.promotion;

import com.base.validation.PromotionState;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ChangePromotionStateRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotNull(message = "State cannot be null")
    @PromotionState(message = "Promotion state is invalid. Valid states are: 1 (PENDING), 2 (ACTIVE), 3 (PAUSED), 4 (OUT_OF_STOCK), 5 (FINISHED)")
    private Integer state; // 1: PENDING, 2: ACTIVE, 3: PAUSED, 4: OUT_OF_STOCK, 5: FINISHED
}

