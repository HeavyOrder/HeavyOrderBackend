package kr.co.heavyorder.api.web.controller;

import jakarta.validation.Valid;
import kr.co.heavyorder.api.application.WorkLogService;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.work.WorkLogPhotoType;
import kr.co.heavyorder.api.web.SessionConst;
import kr.co.heavyorder.api.web.dto.ApiResponse;
import kr.co.heavyorder.api.web.dto.worklog.WorkLogDTO;
import kr.co.heavyorder.api.web.dto.worklog.WorkLogPhotoResponse;
import kr.co.heavyorder.api.web.dto.worklog.WorkLogResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/worklog")
@RequiredArgsConstructor
public class WorkLogController {
    private final WorkLogService workLogService;

    @PostMapping
    public ApiResponse<Long> registerWorkLog(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @Valid @RequestBody WorkLogDTO dto
    ) {
        Long id = workLogService.create(member, dto);
        return ApiResponse.success(id);
    }

    @GetMapping
    public ApiResponse<Page<WorkLogResponse>> getMyWorkLogs(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = "dateTime", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ApiResponse.success(workLogService.findMine(member, from, to, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkLogResponse> getMyWorkLog(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @PathVariable Long id
    ) {
        return ApiResponse.success(workLogService.findById(id, member));
    }

    @PatchMapping("/{id}")
    public ApiResponse<WorkLogResponse> updateMyWorkLog(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @PathVariable Long id,
            @Valid @RequestBody WorkLogDTO dto
    ) {
        return ApiResponse.success(workLogService.update(id, member, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteMyWorkLog(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @PathVariable Long id
    ) {
        workLogService.delete(id, member);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/photos")
    public ApiResponse<List<WorkLogPhotoResponse>> uploadPhotos(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam WorkLogPhotoType type
    ) throws IOException {
        return ApiResponse.success(workLogService.addPhotos(id, member, files, type));
    }

    @DeleteMapping("/photos/{photoId}")
    public ApiResponse<Void> deletePhoto(
            @SessionAttribute(SessionConst.LOGIN_MEMBER) Member member,
            @PathVariable Long photoId
    ) {
        workLogService.removePhoto(photoId, member);
        return ApiResponse.success(null);
    }
}
