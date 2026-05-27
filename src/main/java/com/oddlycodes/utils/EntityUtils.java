/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.utils;

import com.oddlycodes.entity.AbstractEntity;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author root
 */
@Stateless
public class EntityUtils {
    
    public void idGenerator(AbstractEntity entity, String createdBy) {
        if (StringUtils.isBlank(entity.getId())) {
            entity.setId(UUID.randomUUID().toString().replace("-", ""));
            entity.setCreatedAt(LocalDateTime.now());
            entity.setCreatedBy(createdBy);
        } else {
            entity.setUpdatedAt(LocalDateTime.now());
            entity.setCreatedBy(createdBy);
        }
    }
    
    public void deleteEntity(AbstractEntity entity, String by) {
        entity.setDeletedAt(LocalDateTime.now());
        entity.setDeletedBy(by);
        entity.setDeleted(Boolean.TRUE);
    }
    
}
