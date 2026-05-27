/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Objects;

/**
 *
 * @author root
 */
@Converter(autoApply = true)
public class BooleanFieldConverter implements AttributeConverter<Boolean, String> {

    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        return Objects.equals(attribute, Boolean.TRUE) ? "TRUE" : "FALSE";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return dbData != null && !dbData.isBlank() && dbData.toUpperCase().equals("TRUE");
    }
    
}
