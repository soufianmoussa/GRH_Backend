package com.example.sirh.controller.mouvement;

import com.example.sirh.criteria.mouvement.MouvementCriteria;
import com.example.sirh.dto.mouvement.MouvementDto;
import com.example.sirh.service.mouvement.MouvementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mouvements")
@RequiredArgsConstructor
public class MouvementController {

    private final MouvementService service;

    @GetMapping
    public List<MouvementDto> search(MouvementCriteria criteria) {
        return service.search(criteria);
    }

    @GetMapping("/me")
    public List<MouvementDto> searchMyMouvements(MouvementCriteria criteria) {
        return service.searchMyMouvements(criteria);
    }

    @GetMapping("/{id}")
    public MouvementDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public MouvementDto create(@RequestBody MouvementDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public MouvementDto update(
            @PathVariable Long id,
            @RequestBody MouvementDto dto
    ) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
