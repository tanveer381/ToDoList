/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.open_ended_lab;


import java.time.LocalDate;

public class PriorityTask extends Task {
    public enum PriorityLevel { HIGH, MEDIUM, LOW }
    private PriorityLevel priority;

    public PriorityTask(String title, String desc, LocalDate due, Category category, PriorityLevel priority) {
        super(title, desc, due, category);
        this.priority = priority;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return super.toString() + " [Priority: " + priority + "]";
    }
}
