package kr.co.heavyorder.api.web.dto.maintenance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class MaintenanceRecordRequest {

    @NotBlank
    private String partCode;

    @NotNull
    private Long excavatorModelId;

    @NotNull
    private LocalDateTime replacedAt;

    private String note;
}
