/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.open_ended_lab;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class FileHandler {

    private static final String FILE_NAME = "tasks.txt";

    public static void saveTasks(List<Task> tasks) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME));
        for (Task t : tasks) {
            writer.write(t.getTitle() + "|" + t.getDescription() + "|" + t.getDueDate() + "|" +
                    t.getCategory().getName() + "|" + (t instanceof PriorityTask ?
                    ((PriorityTask) t).getPriority() : "NONE") + "|" + t.isCompleted());
            writer.newLine();
        }
        writer.close();
    }

    public static List<Task> loadTasks() throws IOException {
        List<Task> tasks = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return tasks;

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            String[] data = line.split("\\|");
            String title = data[0];
            String desc = data[1];
            LocalDate date = LocalDate.parse(data[2]);
            Category cat = new Category(data[3]);
            String priority = data[4];
            boolean completed = Boolean.parseBoolean(data[5]);

            Task t = priority.equals("NONE") ?
                    new Task(title, desc, date, cat)
                    : new PriorityTask(title, desc, date, cat, PriorityTask.PriorityLevel.valueOf(priority));
            if (completed) t.markCompleted();
            tasks.add(t);
        }
        reader.close();
        return tasks;
    }
}
