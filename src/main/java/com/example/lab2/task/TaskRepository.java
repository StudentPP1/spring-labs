package com.example.lab2.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByPriority(int priority);

    List<Task> findByCompleted(boolean completed);

    List<Task> findByPriorityAndCompleted(int priority, boolean completed);

    @Query("SELECT t FROM Task t WHERE t.date BETWEEN :from AND :to ORDER BY t.date, t.priority DESC")
    List<Task> findByDateBetweenWithQuery(@Param("from") LocalDate from,
                                          @Param("to") LocalDate to);

    @Query("SELECT t FROM Task t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :titlePart, '%')) ORDER BY t.id")
    List<Task> findByTitleContainingWithQuery(@Param("titlePart") String titlePart);

    @org.springframework.data.jpa.repository.Query(name = "Task.findByTitleNamed")
    List<Task> findByTitleNamed(@Param("titlePart") String titlePart);
}
