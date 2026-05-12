package com.docflow.controller;

import com.docflow.entity.Document;
import com.docflow.repository.DocumentRepository;
import com.docflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.util.UUID;

@Controller
public class DocumentController {

    @Autowired private DocumentRepository documentRepository;
    @Autowired private UserRepository userRepository;

    @GetMapping("/")
    public String index(@RequestParam(name = "folder", defaultValue = "inbox") String folder,
                        Model model, Principal principal) {
        String currentUser = principal.getName();
        var allDocs = documentRepository.findAll();

        var filtered = allDocs.stream().filter(d -> {
            if ("trash".equals(folder)) return d.isDeleted() && (currentUser.equals(d.getAuthor()) || currentUser.equals(d.getRecipient()));
            if (d.isDeleted()) return false;
            return switch (folder) {
                case "inbox" -> currentUser.equals(d.getRecipient()) && "SENT".equals(d.getStatus());
                case "sent" -> currentUser.equals(d.getAuthor()) && "SENT".equals(d.getStatus());
                case "drafts" -> currentUser.equals(d.getAuthor()) && "DRAFT".equals(d.getStatus());
                default -> false;
            };
        }).toList();

        model.addAttribute("documents", filtered);
        model.addAttribute("currentFolderName", folder);
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("username", currentUser);
        return "index";
    }

    // Получение данных для редактирования (JSON)
    @GetMapping("/documents/{id}")
    @ResponseBody
    public Document getDocument(@PathVariable Long id) {
        return documentRepository.findById(id).orElse(null);
    }

    @PostMapping("/documents")
    public String saveDocument(@ModelAttribute Document document,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               @RequestParam String action,
                               Principal principal) throws IOException {

        Document docToSave;

        if (document.getId() != null) {
            // Редактирование существующего
            docToSave = documentRepository.findById(document.getId()).orElse(new Document());
            docToSave.setTitle(document.getTitle());
            docToSave.setContent(document.getContent());
            docToSave.setRecipient(document.getRecipient());
        } else {
            // Создание нового
            docToSave = document;
            docToSave.setAuthor(principal.getName());
        }

        // Обработка файла
        if (file != null && !file.isEmpty()) {
            String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String uniqueName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            file.transferTo(new File(uploadDir + uniqueName));

            docToSave.setFileName(file.getOriginalFilename());
            docToSave.setFilePath(uniqueName);
        }

        docToSave.setStatus("send".equals(action) ? "SENT" : "DRAFT");
        documentRepository.save(docToSave);
        return "redirect:/";
    }

    @PostMapping("/documents/approve/{id}")
    public String approveDocument(@PathVariable Long id) {
        documentRepository.findById(id).ifPresent(d -> { d.setStatus("APPROVED"); documentRepository.save(d); });
        return "redirect:/";
    }

    @PostMapping("/documents/reject/{id}")
    public String rejectDocument(@PathVariable Long id, @RequestParam String comment) {
        documentRepository.findById(id).ifPresent(d -> { d.setStatus("REJECTED"); d.setComment(comment); documentRepository.save(d); });
        return "redirect:/";
    }

    @PostMapping("/documents/register/{id}")
    public String registerDocument(@PathVariable Long id) {
        documentRepository.findById(id).ifPresent(d -> {
            d.setRegNumber("REG-" + LocalDate.now().getYear() + "-" + String.format("%03d", d.getId()));
            documentRepository.save(d);
        });
        return "redirect:/";
    }

    @PostMapping("/documents/delete/{id}")
    public String deleteDocument(@PathVariable Long id) {
        documentRepository.findById(id).ifPresent(d -> { d.setDeleted(true); documentRepository.save(d); });
        return "redirect:/";
    }
}