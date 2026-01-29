package kr.co.heavyorder.api.web.controller;

import kr.co.heavyorder.api.application.PartsService;
import kr.co.heavyorder.api.web.dto.PartResponseDTO;
import kr.co.heavyorder.api.web.dto.ProductSearchDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parts")
@RequiredArgsConstructor
public class PartsController {
    private final PartsService partsService;

    @GetMapping()
    public List<PartResponseDTO> partsList() {
        return partsService.getAllParts();
    }

    @GetMapping("/search")
    public List<PartResponseDTO> searchParts(@ModelAttribute ProductSearchDTO search) {
        return partsService.searchPart(search);
    }
}
