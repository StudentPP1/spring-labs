package com.example.lab2.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Long createTask(Task task) {
        Objects.requireNonNull(task, "Task must not be null");
        return taskRepository.save(task).getId();
    }

    @Override
    public Task getTaskById(Long id) {
        Objects.requireNonNull(id, "Id must not be null");
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task with id " + id + " not found"));
    }

    @Override
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    @Override
    public void updateTask(Task task) {
        Objects.requireNonNull(task, "Task must not be null");
        if (!taskRepository.existsById(task.getId())) {
            throw new TaskNotFoundException("Task with id " + task.getId() + " not found");
        }
        taskRepository.save(task);
    }

    @Override
    public void deleteTask(Long id) {
        Objects.requireNonNull(id, "Id must not be null");
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task with id " + id + " not found");
        }
        taskRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void markAsCompleted(Long id) {
        Task task = getTaskById(id);
        if (task.isCompleted()) {
            return;
        }

        task.setCompleted(true);
        taskRepository.save(task);

        createNextRecurringTask(task);
    }

    @Override
    @Transactional
    public void markAsCompletedWithPossibleError(Long id, boolean forceError) {
        Task task = getTaskById(id);
        task.setCompleted(true);
        taskRepository.save(task);

        if (forceError) {
            throw new RuntimeException("Simulated error to demonstrate transaction rollback");
        }

        createNextRecurringTask(task);
    }

    private void createNextRecurringTask(Task task) {
        RecursiveType type = RecursiveType.fromValue(task.getRecursiveType());
        if (type == RecursiveType.NONE) {
            return;
        }

        Task nextTask = new Task();
        nextTask.setTitle(task.getTitle());
        nextTask.setDescription(task.getDescription());
        nextTask.setPriority(task.getPriority());
        nextTask.setRecursiveType(task.getRecursiveType());
        nextTask.setCategory(task.getCategory());
        nextTask.setDate(calculateNextDate(task.getDate(), type));
        nextTask.setCompleted(false);
        taskRepository.save(nextTask);
    }

    private LocalDate calculateNextDate(LocalDate currentDate, RecursiveType type) {
        return switch (type) {
            case DAY -> currentDate.plusDays(1);
            case WEEK -> currentDate.plusWeeks(1);
            case NONE -> currentDate;
        };
    }

    @Override
    public List<Task> filterTasks(Integer priority, Boolean completed, String sort) {
        List<Task> tasks;
        if (priority != null && completed != null) {
            tasks = taskRepository.findByPriorityAndCompleted(priority, completed);
        } else if (priority != null) {
            tasks = taskRepository.findByPriority(priority);
        } else if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        } else {
            tasks = taskRepository.findAll();
        }

        return switch (sort == null ? "" : sort) {
            case "priority" -> tasks.stream().sorted(Comparator.comparingInt(Task::getPriority)).toList();
            case "date" -> tasks.stream().sorted(Comparator.comparing(Task::getDate)).toList();
            default -> tasks;
        };
    }

    @Override
    public List<Task> getTasksBetween(LocalDate from, LocalDate to) {
        return taskRepository.findByDateBetweenWithQuery(from, to).stream()
                .sorted(Comparator.comparingInt(Task::getPriority).reversed())
                .toList();
    }

    @Override
    public List<Task> searchByTitle(String title) {
        return taskRepository.findByTitleNamed(title);
    }
}
