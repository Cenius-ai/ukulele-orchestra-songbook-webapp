package club.ukulele.songbook.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "songs", indexes = @Index(name = "idx_songs_owner", columnList = "owner_id"))
public class Song {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "owner_id", nullable = false, length = 36)
    private String ownerId;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "artist", nullable = false, length = 120)
    private String artist = "";

    @Column(name = "original_key", nullable = false, length = 3)
    private String originalKey;

    @Column(name = "sheet_body", nullable = false, length = 8000)
    private String sheetBody = "";

    @Column(name = "strumming_pattern", nullable = false, length = 64)
    private String strummingPattern = "";

    @Column(name = "tempo_bpm", nullable = false)
    private int tempoBpm = 90;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist == null ? "" : artist;
    }

    public String getOriginalKey() {
        return originalKey;
    }

    public void setOriginalKey(String originalKey) {
        this.originalKey = originalKey;
    }

    public String getSheetBody() {
        return sheetBody;
    }

    public void setSheetBody(String sheetBody) {
        this.sheetBody = sheetBody == null ? "" : sheetBody;
    }

    public String getStrummingPattern() {
        return strummingPattern;
    }

    public void setStrummingPattern(String strummingPattern) {
        this.strummingPattern = strummingPattern == null ? "" : strummingPattern;
    }

    public int getTempoBpm() {
        return tempoBpm;
    }

    public void setTempoBpm(int tempoBpm) {
        this.tempoBpm = tempoBpm;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
