package club.ukulele.songbook.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * One song inside a setlist. Only the semitone shift is stored: the effective key and the
 * transposed sheet are always derived from the song at read time so they can never go stale.
 */
@Entity
@Table(name = "setlist_items", indexes = {
        @Index(name = "idx_items_setlist", columnList = "setlist_id"),
        @Index(name = "idx_items_song", columnList = "song_id")
})
public class SetlistItem {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "setlist_id", nullable = false, length = 36)
    private String setlistId;

    @Column(name = "song_id", nullable = false, length = 36)
    private String songId;

    @Column(name = "position", nullable = false)
    private int position;

    @Column(name = "semitone_shift", nullable = false)
    private int semitoneShift;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSetlistId() {
        return setlistId;
    }

    public void setSetlistId(String setlistId) {
        this.setlistId = setlistId;
    }

    public String getSongId() {
        return songId;
    }

    public void setSongId(String songId) {
        this.songId = songId;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getSemitoneShift() {
        return semitoneShift;
    }

    public void setSemitoneShift(int semitoneShift) {
        this.semitoneShift = semitoneShift;
    }
}
