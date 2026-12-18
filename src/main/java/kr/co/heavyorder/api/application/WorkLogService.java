package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.event.WorkLogSavedEvent;
import kr.co.heavyorder.api.domain.excavator.ExcavatorModel;
import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.work.WorkLog;
import kr.co.heavyorder.api.domain.work.WorkLogPhoto;
import kr.co.heavyorder.api.domain.work.WorkLogPhotoType;
import kr.co.heavyorder.api.exception.ResourceNotFound;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.exception.WrongRequestException;
import kr.co.heavyorder.api.infra.CloudinaryService;
import kr.co.heavyorder.api.infra.repository.ExcavatorModelRepository;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.WorkLogPhotoRepository;
import kr.co.heavyorder.api.infra.repository.WorkLogRepository;
import kr.co.heavyorder.api.web.dto.worklog.WorkLogDTO;
import kr.co.heavyorder.api.web.dto.worklog.WorkLogPhotoResponse;
import kr.co.heavyorder.api.web.dto.worklog.WorkLogResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class WorkLogService {
    private static final int MAX_PHOTOS_PER_REQUEST = 10;
    private static final String PHOTO_FOLDER = "work-logs";

    private final WorkLogRepository workLogRepository;
    private final WorkLogPhotoRepository workLogPhotoRepository;
    private final CloudinaryService cloudinaryService;
    private final MemberRepository memberRepository;
    private final ExcavatorModelRepository excavatorModelRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Long create(Member writer, WorkLogDTO dto) {
        ExcavatorModel model = resolveModel(writer, dto.getExcavatorModelId());
        WorkLog workLog = WorkLog.builder()
                .writer(writer)
                .location(dto.getLocation())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .dateTime(dto.getDateTime())
                .description(dto.getDescription())
                .workingHour(dto.getWorkingHour())
                .excavatorModel(model)
                .isBreaker(dto.isBreaker())
                .build();
        workLogRepository.save(workLog);
        if (model != null) {
            eventPublisher.publishEvent(new WorkLogSavedEvent(writer.getId(), model.getId(), dto.getWorkingHour(), dto.isBreaker()));
        }
        return workLog.getId();
    }

    @Transactional(readOnly = true)
    public WorkLogResponse findById(Long id, Member loginMember) {
        WorkLog workLog = getOwnedWorkLog(id, loginMember);
        return WorkLogResponse.from(workLog);
    }

    @Transactional(readOnly = true)
    public Page<WorkLogResponse> findMine(Member writer, LocalDate from, LocalDate to, Pageable pageable) {
        LocalDate today = LocalDate.now();
        LocalDate effectiveFrom = from != null ? from : today.withDayOfMonth(1);
        LocalDate effectiveTo = to != null ? to : today;
        LocalDateTime start = effectiveFrom.atStartOfDay();
        LocalDateTime end = effectiveTo.atTime(23, 59, 59);
        return workLogRepository
                .findByWriterIdAndDateTimeBetween(writer.getId(), start, end, pageable)
                .map(WorkLogResponse::from);
    }

    public WorkLogResponse update(Long id, Member loginMember, WorkLogDTO dto) {
        WorkLog workLog = getOwnedWorkLog(id, loginMember);
        ExcavatorModel model = resolveModel(loginMember, dto.getExcavatorModelId());
        workLog.updateContents(dto.getLocation(), dto.getLatitude(), dto.getLongitude(), dto.getDateTime(), dto.getDescription(), dto.getWorkingHour(), model, dto.isBreaker());
        if (model != null) {
            eventPublisher.publishEvent(new WorkLogSavedEvent(loginMember.getId(), model.getId(), dto.getWorkingHour(), dto.isBreaker()));
        }
        return WorkLogResponse.from(workLog);
    }

    public void delete(Long id, Member loginMember) {
        WorkLog workLog = getOwnedWorkLog(id, loginMember);
        workLogRepository.delete(workLog);
    }

    public List<WorkLogPhotoResponse> addPhotos(Long id, Member loginMember, List<MultipartFile> files, WorkLogPhotoType type) throws IOException {
        if (files == null || files.isEmpty())
            throw new WrongRequestException("업로드할 사진이 없습니다.");
        if (files.size() > MAX_PHOTOS_PER_REQUEST)
            throw new WrongRequestException("한 번에 최대 " + MAX_PHOTOS_PER_REQUEST + "장까지 업로드할 수 있습니다.");

        WorkLog workLog = getOwnedWorkLog(id, loginMember);

        List<WorkLogPhoto> added = new java.util.ArrayList<>();
        for (MultipartFile file : files) {
            String url = cloudinaryService.upload(file, PHOTO_FOLDER);
            WorkLogPhoto photo = WorkLogPhoto.builder()
                    .url(url)
                    .type(type)
                    .takenAt(LocalDateTime.now())
                    .build();
            workLog.addPhoto(photo);
            added.add(photo);
        }
        workLogRepository.flush();
        return added.stream().map(WorkLogPhotoResponse::from).toList();
    }

    public void removePhoto(Long photoId, Member loginMember) {
        WorkLogPhoto photo = workLogPhotoRepository.findWithWorkLogById(photoId)
                .orElseThrow(() -> new ResourceNotFound("사진 정보가 존재하지 않습니다."));
        if (!photo.isOwnedBy(loginMember))
            throw new UnauthorizedException("삭제 권한이 없습니다.");
        photo.getWorkLog().removePhoto(photo);
    }

    private ExcavatorModel resolveModel(Member writer, Long modelId) {
        if (modelId != null) {
            return excavatorModelRepository.findById(modelId)
                    .orElseThrow(() -> new ResourceNotFound("존재하지 않는 굴착기 기종입니다."));
        }
        Member freshWriter = memberRepository.findById(writer.getId())
                .orElseThrow(() -> new ResourceNotFound("회원 정보를 찾을 수 없습니다."));
        return freshWriter.getExcavatorModel();
    }

    private WorkLog getOwnedWorkLog(Long id, Member loginMember) {
        WorkLog workLog = workLogRepository.findWithPhotosById(id)
                .orElseThrow(() -> new ResourceNotFound("작업일지 정보가 존재하지 않습니다."));
        if (!workLog.isOwnedBy(loginMember))
            throw new UnauthorizedException("접근 권한이 없습니다.");
        return workLog;
    }
}
