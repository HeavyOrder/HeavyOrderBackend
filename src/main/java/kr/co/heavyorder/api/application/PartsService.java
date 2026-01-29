package kr.co.heavyorder.api.application;

import kr.co.heavyorder.api.domain.member.Member;
import kr.co.heavyorder.api.domain.product.Product;
import kr.co.heavyorder.api.infra.repository.MemberRepository;
import kr.co.heavyorder.api.infra.repository.ProductRepository;
import kr.co.heavyorder.api.web.dto.PartResponseDTO;
import kr.co.heavyorder.api.web.dto.ProductSearchDTO;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.function.Function;

import static java.util.stream.Collectors.toList;

@RequiredArgsConstructor
@Service
public class PartsService {
    private final ProductRepository productRepository;

    public List<PartResponseDTO> getAllParts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private PartResponseDTO toResponseDTO(Product part) {
        return PartResponseDTO.of(part.getSupplier().getBusinessName(), part.getName(), part.getDescription(), part.getPrice());
    }

    public List<PartResponseDTO> searchPart(ProductSearchDTO searchCond) {
        return productRepository.searchProducts(searchCond.getKeyword(), searchCond.getSupplier())
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }
}
