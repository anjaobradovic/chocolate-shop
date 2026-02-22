package com.web.chocolateshop.service;

import com.web.chocolateshop.model.ProductSet;
import com.web.chocolateshop.model.SetTemplate;

import java.util.List;

public interface SetService {
    List<SetTemplate> listActiveTemplates();
    ProductSet createDraft(Long templateId, Long customerId);
    ProductSet getDraftForEdit(Long setId, Long customerId);
    ProductSet setSlotProduct(Long setId, Long customerId, int position, Long productId);
    ProductSet markReady(Long setId, Long customerId);
}