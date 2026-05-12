package com.docflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String author;
    private String recipient;
    private String status = "DRAFT"; // DRAFT, SENT, APPROVED, REJECTED
    private boolean deleted = false;
    private String comment;
    private String regNumber;

    // Поля для файлов
    private String fileName;
    private String filePath;
}