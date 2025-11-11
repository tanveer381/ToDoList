/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.open_ended_lab;

import java.util.*;

public class TaskManager {
    private List<Task> tasks = new ArrayList<>();

    public void addTask(Task t) {
        tasks.add(t);
    }

    public void removeTask(Task t) {
        tasks.remove(t);
    }

    public List<Task> getAllTasks() {
        return tasks;
    }

    public List<Task> getTasksByCategory(Category category) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getCategory().equals(category)) {
                result.add(t);
            }
        }
        return result;
    }

    public void clearAll() {
        tasks.clear();
    }
}
