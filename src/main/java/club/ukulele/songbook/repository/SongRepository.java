package club.ukulele.songbook.repository;

import club.ukulele.songbook.model.Song;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song, String> {

    List<Song> findByOwnerIdOrderByUpdatedAtDesc(String ownerId);

    Optional<Song> findByIdAndOwnerId(String id, String ownerId);
}
