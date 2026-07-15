package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.dto.eggtype.EggTypeDtos.EggTypeRequest;
import com.yusbarix.hatchery.dto.eggtype.EggTypeDtos.EggTypeResponse;
import com.yusbarix.hatchery.exception.BadRequestException;
import com.yusbarix.hatchery.exception.ResourceNotFoundException;
import com.yusbarix.hatchery.model.EggType;
import com.yusbarix.hatchery.repository.EggTypeRepository;
import com.yusbarix.hatchery.repository.IncubationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EggTypeService {

    private final EggTypeRepository eggTypeRepository;
    private final IncubationRecordRepository incubationRecordRepository;

    public List<EggTypeResponse> findAll(boolean activeOnly) {
        List<EggType> types = activeOnly
                ? eggTypeRepository.findAllByActiveTrueOrderByNameAsc()
                : eggTypeRepository.findAllByOrderByNameAsc();
        return types.stream().map(this::toResponse).toList();
    }

    @Transactional
    public EggTypeResponse create(EggTypeRequest request) {
        if (eggTypeRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BadRequestException("This egg type already exists");
        }
        EggType eggType = new EggType();
        eggType.setName(request.getName().trim());
        eggType.setPrice(request.getPrice());
        eggType.setActive(request.isActive());
        return toResponse(eggTypeRepository.save(eggType));
    }

    @Transactional
    public EggTypeResponse update(Long id, EggTypeRequest request) {
        EggType eggType = eggTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Egg type not found: " + id));
        eggType.setName(request.getName().trim());
        eggType.setPrice(request.getPrice());
        eggType.setActive(request.isActive());
        return toResponse(eggTypeRepository.save(eggType));
    }

    @Transactional
    public void delete(Long id) {
        if (!eggTypeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Egg type not found: " + id);
        }
        if (incubationRecordRepository.countByEggTypeId(id) > 0) {
            throw new BadRequestException(
                    "This egg type is referenced by existing incubation records. Mark it inactive instead of deleting it.");
        }
        try {
            eggTypeRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException("Cannot delete this egg type because it is still in use.");
        }
    }

    private EggTypeResponse toResponse(EggType e) {
        return new EggTypeResponse(e.getId(), e.getName(), e.getPrice(), e.isActive());
    }
}
