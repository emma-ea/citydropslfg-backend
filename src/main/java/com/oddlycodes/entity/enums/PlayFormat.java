/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.entity.enums;

/**
 *
 * @author root
 */
public enum PlayFormat {
    
    DUO(2), TRIO(3), SQUAD(4);
    
    private final int count;
    
    PlayFormat(int count) {
        this.count = count;
    }
    
    public int getCount() {
        return count;
    }
}
