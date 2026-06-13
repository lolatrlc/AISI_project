package com.example.OnlineBookStore.Controller;

import com.example.OnlineBookStore.Model.Book;
import com.example.OnlineBookStore.Repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/database")
public class DatabaseController {
    @Autowired
    private BookRepository bookRepository;

    private static final String BACKUP_DIR = "backup/";


    @PostMapping("/backup")
    public ResponseEntity<String> backupDatabase(){
        try{
            List<Book> books = bookRepository.findAll();

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            String json = objectMapper.writeValueAsString(books);

            Files.createDirectories(Paths.get(BACKUP_DIR));

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String backupFile = BACKUP_DIR + "books_backup_" + timestamp + ".json";

            try (FileWriter writer = new FileWriter(backupFile)) {
                writer.write(json);
            }

            return ResponseEntity.ok("Backup successful. File saved at : " + backupFile);
        }

        catch (IOException e){
            return ResponseEntity.internalServerError().body("Error during backup : " + e.getMessage());
        }
    }


    @PostMapping("/restore")
    public ResponseEntity<String> restoreDatabase(){
        try{
            //find the + recent backup file
            File backupDir = new File(BACKUP_DIR);
            File[] files = backupDir.listFiles((dir, name) -> name.endsWith(".json"));

            if (files == null || files.length == 0) {
                return ResponseEntity.badRequest().body("No backup files found.");
            }

            //sort by last modified date, most recent first
            File latestFile = Arrays.stream(files)
                    .max(Comparator.comparingLong(File::lastModified))
                    .get();

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());

            List<Book> bookList = objectMapper.readValue(latestFile,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Book.class)
            );

            if (bookList == null || bookList.isEmpty()) {
                return ResponseEntity.badRequest().body("Backup file is empty or invalid.");
            }

            bookRepository.deleteAll();

            bookList.forEach(book -> book.setId(null));
            bookRepository.saveAll(bookList);

            return ResponseEntity.ok("Restore successful from file : " + latestFile.getName()
                    + " — " + bookList.size() + " books restored.");        }
        catch (IOException e){
            return ResponseEntity.internalServerError().body("Error during restore : " + e.getMessage());
        }
    }
}
