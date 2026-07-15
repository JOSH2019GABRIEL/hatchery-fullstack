package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.dto.record.IncubationRecordDtos.IncubationRecordRequest;
import com.yusbarix.hatchery.dto.record.IncubationRecordDtos.IncubationRecordResponse;
import com.yusbarix.hatchery.exception.BadRequestException;
import com.yusbarix.hatchery.exception.ResourceNotFoundException;
import com.yusbarix.hatchery.model.EggType;
import com.yusbarix.hatchery.model.IncubationRecord;
import com.yusbarix.hatchery.model.User;
import com.yusbarix.hatchery.repository.EggTypeRepository;
import com.yusbarix.hatchery.repository.IncubationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncubationRecordService {

    private final IncubationRecordRepository recordRepository;
    private final EggTypeRepository eggTypeRepository;

    @Transactional(readOnly = true)
    public List<IncubationRecordResponse> findByDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BadRequestException("The start date must be before the end date");
        }
        return recordRepository.findByDateOfIncubationBetweenOrderByDateOfIncubationAscSnAsc(from, to).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IncubationRecordResponse> findAll() {
        return recordRepository.findAllByOrderByDateOfIncubationDescSnDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public IncubationRecordResponse create(IncubationRecordRequest request, User createdBy) {
        IncubationRecord record = new IncubationRecord();
        record.setSn(recordRepository.nextSerialNumber());
        applyRequest(record, request);
        record.setCreatedBy(createdBy);
        return toResponse(recordRepository.save(record));
    }

    @Transactional
    public IncubationRecordResponse update(Long id, IncubationRecordRequest request) {
        IncubationRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incubation record not found: " + id));
        applyRequest(record, request);
        return toResponse(recordRepository.save(record));
    }

    @Transactional
    public void delete(Long id) {
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Incubation record not found: " + id);
        }
        recordRepository.deleteById(id);
    }

    private void applyRequest(IncubationRecord record, IncubationRecordRequest request) {
        EggType eggType = eggTypeRepository.findById(request.getEggTypeId())
                .orElseThrow(() -> new BadRequestException("Selected egg type does not exist"));

        record.setCustomerName(request.getCustomerName().trim());
        record.setEggCode(blankToNull(request.getEggCode()));
        record.setDateOfIncubation(request.getDateOfIncubation());
        record.setNumberOfEggs(request.getNumberOfEggs());
        record.setEngineNumber(blankToNull(request.getEngineNumber()));
        record.setEggType(eggType);
        record.setPhoneNumber(blankToNull(request.getPhoneNumber()));
        record.setFertile(request.getFertile());
        record.setInfertile(request.getInfertile());
        record.setLockdownDate(request.getLockdownDate());
        record.setSuccessfullyHatched(request.getSuccessfullyHatched());
        record.setDateHatched(request.getDateHatched());
        record.setDeposit(request.getDeposit());
        record.setModeOfPayment(blankToNull(request.getModeOfPayment()));
        record.setBalanceDate(request.getBalanceDate());
        record.setBalance(request.getBalance());
        record.setNotes(blankToNull(request.getNotes()));
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private IncubationRecordResponse toResponse(IncubationRecord r) {
        return IncubationRecordResponse.builder()
                .id(r.getId())
                .sn(r.getSn())
                .customerName(r.getCustomerName())
                .eggCode(r.getEggCode())
                .dateOfIncubation(r.getDateOfIncubation())
                .numberOfEggs(r.getNumberOfEggs())
                .engineNumber(r.getEngineNumber())
                .eggTypeId(r.getEggType() != null ? r.getEggType().getId() : null)
                .eggTypeName(r.getEggType() != null ? r.getEggType().getName() : null)
                .phoneNumber(r.getPhoneNumber())
                .fertile(r.getFertile())
                .infertile(r.getInfertile())
                .lockdownDate(r.getLockdownDate())
                .successfullyHatched(r.getSuccessfullyHatched())
                .dateHatched(r.getDateHatched())
                .deposit(r.getDeposit())
                .modeOfPayment(r.getModeOfPayment())
                .balanceDate(r.getBalanceDate())
                .balance(r.getBalance())
                .notes(r.getNotes())
                .hatchRatePercent(r.getHatchRatePercent())
                .build();
    }
}
