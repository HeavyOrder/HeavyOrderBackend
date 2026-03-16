package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.exception.UnauthorizedException;
import kr.co.heavyorder.api.infra.CloudinaryService;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.ProductRepository;
import kr.co.heavyorder.api.web.dto.product.PartDetailResponseDTO;
import kr.co.heavyorder.api.web.dto.product.PartRegisterDTO;
import kr.co.heavyorder.api.web.dto.product.PartResponseDTO;
import kr.co.heavyorder.api.web.dto.product.ProductSearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PartsService {
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;
    private final CloudinaryService cloudinaryService;

    public List<Product> getAllParts() {
        return productRepository.findAll();
    }

    public List<Product> searchPart(ProductSearchDTO searchCond) {
        return productRepository.searchProducts(searchCond.getKeyword(), searchCond.getSupplier());
    }

    public Product getPartDetailInfo(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new NoSuchElementException("존재하지 않는 상품입니다."));
    }

    @Transactional
    public Long registryPart(PartRegisterDTO partInfo, Member member) {
        Product product = new Product(member, partInfo.getName(), partInfo.getDescription(), partInfo.getPrice());
        Product savedProduct = productRepository.save(product);
        return savedProduct.getId();
    }

    @Transactional
    public String uploadPartImage(Long partId, MultipartFile image, Member member) throws IOException {
        Product product = productRepository.findById(partId)
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 상품입니다."));

        if (!product.getSupplier().getId().equals(member.getId())) {
            throw new UnauthorizedException("본인 상품에만 이미지를 업로드할 수 있습니다.");
        }

        String imageUrl = cloudinaryService.upload(image, "parts");
        product.updateImageUrl(imageUrl);
        return imageUrl;
    }
}
