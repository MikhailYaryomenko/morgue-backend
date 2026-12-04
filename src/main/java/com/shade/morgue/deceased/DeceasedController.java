package com.shade.morgue.deceased;

import com.shade.morgue.deceased.dto.CreateDeceasedRequest;
import com.shade.morgue.deceased.dto.DeceasedResponse;
import com.shade.morgue.deceased.dto.UpdateDeceasedRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// TODO: Disallow duplicates of deceasedId
// Only allow if all previous copies are requested for deletion

// TODO: Implement pagination for lists rendering

@RestController
@RequestMapping("/deceased")
public class DeceasedController {

    private final DeceasedRepository deceasedRepository;
    private final DeceasedService deceasedService;
    private final DeceasedMapper deceasedMapper;

    private DeceasedController(
            DeceasedRepository deceasedRepository,
            DeceasedService deceasedService,
            DeceasedMapper deceasedMapper
    ) {
        this.deceasedRepository = deceasedRepository;
        this.deceasedService = deceasedService;
        this.deceasedMapper = deceasedMapper;
    }
    
    @PostMapping
    public ResponseEntity<DeceasedResponse> createDeceased(@RequestBody CreateDeceasedRequest request) {
        Deceased deceased = new Deceased(request.deceasedId());
        Deceased savedDeceased = deceasedRepository.save(deceased);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(deceasedMapper.toResponse(savedDeceased));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeceasedResponse> findById(@PathVariable UUID id) {
        return deceasedRepository.findById(id)
                .map(deceased -> ResponseEntity.ok(deceasedMapper.toResponse(deceased)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Page<DeceasedResponse> findAll(Pageable pageable) {
        Page<Deceased> page = deceasedRepository.findAll(pageable);
        return page.map(deceasedMapper::toResponse);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeceasedResponse> updateDeceased(
            @PathVariable UUID id,
            @RequestBody UpdateDeceasedRequest request
    ) {
        Deceased updatedDeceased = deceasedService.update(id, request);
        return ResponseEntity.ok(deceasedMapper.toResponse(updatedDeceased));
    }
}
