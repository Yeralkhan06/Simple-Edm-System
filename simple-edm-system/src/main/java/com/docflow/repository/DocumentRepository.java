package com.docflow.repository;

import com.docflow.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByRecipient(String recipient);
    List<Document> findByAuthor(String author);
}
