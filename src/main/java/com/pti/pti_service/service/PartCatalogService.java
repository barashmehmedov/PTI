package com.pti.pti_service.service;

import com.pti.pti_service.dao.PartRepository;
import com.pti.pti_service.dto.PartForm;
import com.pti.pti_service.dto.PartSummaryDto;
import com.pti.pti_service.exception.BusinessException;
import com.pti.pti_service.model.Part;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartCatalogService {

    private static final Logger log = LogManager.getLogger(PartCatalogService.class);

    private final PartRepository partRepository;

    public PartCatalogService(PartRepository partRepository) {
        this.partRepository = partRepository;
    }

    @Transactional(readOnly = true)
    public List<PartSummaryDto> getAllParts() {
        return partRepository.findAllByOrderByNameAsc().stream()
                .map(p -> new PartSummaryDto(
                        p.getId(),
                        p.getSku(),
                        p.getName(),
                        p.getUnitPrice(),
                        p.getStockQty()
                ))
                .toList();
    }

    @Transactional
    public void createPart(PartForm form, String actorUsername) {
        String sku = form.getSku().trim().toUpperCase(Locale.ROOT);
        if (partRepository.existsBySkuIgnoreCase(sku)) {
            throw new BusinessException("Част с каталожен номер \"" + sku + "\" вече съществува.");
        }

        Part part = new Part();
        part.setSku(sku);
        part.setName(form.getName().trim());
        part.setUnitPrice(form.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
        part.setStockQty(form.getStockQty());
        partRepository.save(part);

        log.info("Actor '{}' created part '{}' (price={}, stock={})",
                actorUsername, sku, part.getUnitPrice(), part.getStockQty());
    }

    @Transactional
    public void updatePart(Long partId, BigDecimal unitPrice, Integer stockQty, String actorUsername) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Единичната цена не може да е отрицателна.");
        }
        if (stockQty == null || stockQty < 0) {
            throw new BusinessException("Наличното количество не може да е отрицателно.");
        }

        Part part = partRepository.findById(partId)
                .orElseThrow(() -> new BusinessException("Резервната част не е намерена."));
        part.setUnitPrice(unitPrice.setScale(2, RoundingMode.HALF_UP));
        part.setStockQty(stockQty);
        partRepository.save(part);

        log.info("Actor '{}' updated part '{}' (price={}, stock={})",
                actorUsername, part.getSku(), part.getUnitPrice(), part.getStockQty());
    }
}