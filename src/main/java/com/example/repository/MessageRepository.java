package com.example.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Message;

/** Provides Spring Data JPA message operations, including filtering by author. */
public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findMessagesByPostedBy(int postedBy);
}
