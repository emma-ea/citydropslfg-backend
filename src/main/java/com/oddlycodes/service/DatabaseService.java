/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.entity.AbstractEntity;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.util.List;

/**
 *
 * @author root
 */
@Stateless
public class DatabaseService {

    @PersistenceContext(unitName = "citydropPU")
    private EntityManager em;

    public EntityManager getEm() {
        return em;
    }
    
    public List fetch(Class entity) {
        Query query = em.createQuery("SELECT e FROM " + entity.getSimpleName() + " e "
                + "WHERE e.deleted = FALSE OR e.deleted IS NULL "
                + "ORDER BY e.createdAt DESC");
        return query.getResultList();
    }
    
    public List fetchById(Class entity, String id) {
        Query query = em.createQuery("SELECT e FROM " + entity.getSimpleName() + " e "
                + "WHERE e.id = :entityId AND (e.deleted = FALSE OR e.deleted IS NULL) "
                + "ORDER BY e.createdAt DESC");
        query.setParameter("entityId", id);
        return query.getResultList();
    }

}
