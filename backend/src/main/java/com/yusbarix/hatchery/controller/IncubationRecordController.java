package com.yusbarix.hatchery.controller;

import com.yusbarix.hatchery.dto.record.IncubationRecordDtos.IncubationRecordRequest;
import com.yusbarix.hatchery.dto.record.IncubationRecordDtos.IncubationRecordResponse;
import com.yusbarix.hatchery.security.UserPrincipal;
import com.yusbarix.hatchery.service.IncubationRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class IncubationRecordController {

    private final IncubationRecordService recordService;

    @GetMapping
    public List<IncubationRecordResponse> findByDateRange(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "false") boolean all) {
        if (all || from == null || to == null) {
            return recordService.findAll();
        }
        return recordService.findByDateRange(from, to);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncubationRecordResponse create(@Valid @RequestBody IncubationRecordRequest request,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        return recordService.create(request, principal.getUser());
    }

    @PutMapping("/{id}")
    public IncubationRecordResponse update(@PathVariable Long id, @Valid @RequestBody IncubationRecordRequest request) {
        return recordService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        recordService.delete(id);
    }
}
