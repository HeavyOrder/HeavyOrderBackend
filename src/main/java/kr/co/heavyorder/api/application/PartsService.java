package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.ProductRepository;
import kr.co.heavyorder.api.web.dto.product.PartDetailResponseDTO;
import kr.co.heavyorder.api.web.dto.product.PartRegisterDTO;
import kr.co.heavyorder.api.web.dto.product.PartResponseDTO;
import kr.co.heavyorder.api.web.dto.product.ProductSearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PartsService {
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;

    public List<PartResponseDTO> getAllParts() {
        return productRepository.findAll()
                .stream()
                .map(PartResponseDTO::from)
                .toList();
    }

    public List<PartResponseDTO> searchPart(ProductSearchDTO searchCond) {
        return productRepository.searchProducts(searchCond.getKeyword(), searchCond.getSupplier())
                .stream()
                .map(PartResponseDTO::from)
                .toList();
    }

    public PartDetailResponseDTO getPartDetailInfo(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new NoSuchElementException("존재하지 않는 상품입니다."));
        return PartDetailResponseDTO.from(product);
    }

    @Transactional
    public PartDetailResponseDTO registryPart(PartRegisterDTO partInfo, Member member) {
        Product product = new Product(member, partInfo.getName(), partInfo.getDescription(), partInfo.getPrice());
        productRepository.save(product);
        return PartDetailResponseDTO.from(product);
    }
}
