package kr.co.heavyorder.api.web.dto.worklog;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class WorkLogDTO {
    @NotBlank
    private String location;

    private Double latitude;

    private Double longitude;

    @NotNull
    private LocalDateTime dateTime;

    @Size(max = 1000)
    private String description;

    @NotNull
    @DecimalMin("0.0")
    @Digits(integer = 6, fraction = 1)
    private BigDecimal workingHour;

    private Long excavatorModelId;

    private boolean isBreaker = false;
}
