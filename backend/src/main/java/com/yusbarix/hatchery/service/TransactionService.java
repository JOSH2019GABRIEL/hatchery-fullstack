package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.dto.transaction.TransactionDtos.TransactionRequest;
import com.yusbarix.hatchery.dto.transaction.TransactionDtos.TransactionResponse;
import com.yusbarix.hatchery.exception.BadRequestException;
import com.yusbarix.hatchery.exception.ResourceNotFoundException;
import com.yusbarix.hatchery.model.Transaction;
import com.yusbarix.hatchery.model.User;
import com.yusbarix.hatchery.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public List<TransactionResponse> findByDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new BadRequestException("The start date must be before the end date");
        }
        return transactionRepository.findByDateBetweenOrderByDateAscIdAsc(from, to).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll() {
        return transactionRepository.findAllByOrderByDateDescIdDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request, User createdBy) {
        Transaction t = new Transaction();
        applyRequest(t, request);
        t.setCreatedBy(createdBy);
        return toResponse(transactionRepository.save(t));
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction t = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
        applyRequest(t, request);
        return toResponse(transactionRepository.save(t));
    }

    @Transactional
    public void delete(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transaction not found: " + id);
        }
        transactionRepository.deleteById(id);
    }

    private void applyRequest(Transaction t, TransactionRequest request) {
        t.setType(request.getType());
        t.setName(request.getName().trim());
        t.setAmount(request.getAmount());
        t.setDate(request.getDate());
        t.setRemarks(request.getRemarks());
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getName(), t.getAmount(), t.getDate(), t.getRemarks());
    }
}
