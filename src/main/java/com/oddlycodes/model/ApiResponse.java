/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.model;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author root
 */
@NoArgsConstructor
@Data
public class ApiResponse {
    private String code;
    private String status;
    private Object data;
    private String message;
}
