package com.example.lab2.task;

import java.time.LocalDate;
import java.util.List;

public interface TaskService {
    Long createTask(Task task);
    Task getTaskById(Long id);
    List<Task> findAll();
    void updateTask(Task task);
    void deleteTask(Long id);
    void markAsCompleted(Long id);
    void markAsCompletedWithPossibleError(Long id, boolean forceError);
    List<Task> filterTasks(Integer priority, Boolean completed, String sort);
    List<Task> getTasksBetween(LocalDate from, LocalDate to);
    List<Task> searchByTitle(String title);
}
