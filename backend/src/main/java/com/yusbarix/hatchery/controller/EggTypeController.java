package com.yusbarix.hatchery.controller;

import com.yusbarix.hatchery.dto.eggtype.EggTypeDtos.EggTypeRequest;
import com.yusbarix.hatchery.dto.eggtype.EggTypeDtos.EggTypeResponse;
import com.yusbarix.hatchery.service.EggTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/egg-types")
@RequiredArgsConstructor
public class EggTypeController {

    private final EggTypeService eggTypeService;

    @GetMapping
    public List<EggTypeResponse> findAll(@RequestParam(defaultValue = "false") boolean activeOnly) {
        return eggTypeService.findAll(activeOnly);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EggTypeResponse create(@Valid @RequestBody EggTypeRequest request) {
        return eggTypeService.create(request);
    }

    @PutMapping("/{id}")
    public EggTypeResponse update(@PathVariable Long id, @Valid @RequestBody EggTypeRequest request) {
        return eggTypeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        eggTypeService.delete(id);
    }
}
