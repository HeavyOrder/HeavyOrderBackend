package kr.co.heavyorder.api.infra;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private static final List<String> ALLOWED_FORMATS = List.of("jpg", "jpeg", "png", "webp");

    private final Cloudinary cloudinary;

    public String upload(MultipartFile file, String folder) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase()
                : "";

        if (!ALLOWED_FORMATS.contains(extension)) {
            throw new IllegalArgumentException("허용되지 않는 파일 형식입니다. (jpg, jpeg, png, webp만 허용)");
        }

        Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), Map.of(
                "folder", folder,
                "public_id", UUID.randomUUID().toString(),
                "resource_type", "image"
        ));

        return (String) result.get("secure_url");
    }
}
