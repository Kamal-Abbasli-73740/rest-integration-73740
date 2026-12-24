package com.vistula.notesdemo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class NoteController {

    private final SqlNoteRepository sqlRepo;
    private final NoSqlNoteRepository noSqlRepo;
    private final RestClient restClient;

    @Value("${PARTNER_API_URL:}")
    private String partnerApiUrl;

    @Value("${APP_OWNER:Kamal Abbasli (73740)}")
    private String appOwner;

    public NoteController(SqlNoteRepository sqlRepo, NoSqlNoteRepository noSqlRepo) {
        this.sqlRepo = sqlRepo;
        this.noSqlRepo = noSqlRepo;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(6000);
        factory.setReadTimeout(6000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    // --- APP INFO ---

    @GetMapping("/info")
    public Map<String, String> getAppInfo() {
        return Map.of(
                "owner", appOwner,
                "partnerUrl", partnerApiUrl == null ? "" : partnerApiUrl
        );
    }

    // --- SQL ENDPOINTS (Local PostgreSQL / Supabase - Non-Recursive Provider) ---

    @GetMapping("/sql/notes")
    public List<SqlNote> getAllSqlNotes() {
        return sqlRepo.findAll();
    }

    @PostMapping("/sql/notes")
    public ResponseEntity<?> createSqlNote(@RequestBody SqlNote note) {
        if (note.getTitle() == null || note.getTitle().isBlank() ||
                note.getContent() == null || note.getContent().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title and content are required"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(sqlRepo.save(note));
    }

    @PutMapping("/sql/notes/{id}")
    public ResponseEntity<?> updateSqlNote(@PathVariable Long id, @RequestBody SqlNote note) {
        if (note.getTitle() == null || note.getTitle().isBlank() ||
                note.getContent() == null || note.getContent().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title and content are required"));
        }
        if (!sqlRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        note.setId(id);
        return ResponseEntity.ok(sqlRepo.save(note));
    }

    @DeleteMapping("/sql/notes/{id}")
    public ResponseEntity<Void> deleteSqlNote(@PathVariable Long id) {
        if (!sqlRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        sqlRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- NoSQL ENDPOINTS (Local MongoDB Atlas - Non-Recursive Provider) ---

    @GetMapping("/nosql/notes")
    public List<NoSqlNote> getAllNoSqlNotes() {
        return noSqlRepo.findAll();
    }

    @PostMapping("/nosql/notes")
    public ResponseEntity<?> createNoSqlNote(@RequestBody NoSqlNote note) {
        if (note.getTitle() == null || note.getTitle().isBlank() ||
                note.getContent() == null || note.getContent().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title and content are required"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(noSqlRepo.save(note));
    }

    @PutMapping("/nosql/notes/{id}")
    public ResponseEntity<?> updateNoSqlNote(@PathVariable String id, @RequestBody NoSqlNote note) {
        if (note.getTitle() == null || note.getTitle().isBlank() ||
                note.getContent() == null || note.getContent().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title and content are required"));
        }
        if (!noSqlRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        note.setId(id);
        return ResponseEntity.ok(noSqlRepo.save(note));
    }

    @DeleteMapping("/nosql/notes/{id}")
    public ResponseEntity<Void> deleteNoSqlNote(@PathVariable String id) {
        if (!noSqlRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        noSqlRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- CROSS-APPLICATION PARTNER ENDPOINT (Spring Boot RestClient + Graceful Fallback) ---

    @GetMapping("/partner/notes")
    public Map<String, Object> getPartnerNotes() {
        if (partnerApiUrl == null || partnerApiUrl.isBlank()) {
            return Map.of(
                    "status", "offline",
                    "message", "Partner API URL is not configured yet.",
                    "notes", List.of()
            );
        }

        String cleanUrl = partnerApiUrl.endsWith("/")
                ? partnerApiUrl.substring(0, partnerApiUrl.length() - 1)
                : partnerApiUrl;

        try {
            List<?> partnerNotes = restClient.get()
                    .uri(cleanUrl + "/api/sql/notes")
                    .retrieve()
                    .body(List.class);

            return Map.of(
                    "status", "online",
                    "source", cleanUrl,
                    "notes", partnerNotes != null ? partnerNotes : List.of()
            );
        } catch (Exception e) {
            return Map.of(
                    "status", "offline",
                    "message", "Partner server is sleeping or unreachable right now.",
                    "notes", List.of()
            );
        }
    }
}