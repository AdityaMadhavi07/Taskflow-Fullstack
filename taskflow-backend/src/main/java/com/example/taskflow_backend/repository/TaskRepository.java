package com.example.taskflow_backend.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.taskflow_backend.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // to get all tasks of specific user
    List<Task> findByUserId(Long userId);

    // to fetch tasks with sorting and pagination
    Page<Task> findByStatus(String status, Pageable pageable);

}
