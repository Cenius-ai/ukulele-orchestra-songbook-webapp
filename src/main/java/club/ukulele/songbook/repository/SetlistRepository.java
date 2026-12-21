package club.ukulele.songbook.repository;

import club.ukulele.songbook.model.Setlist;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetlistRepository extends JpaRepository<Setlist, String> {

    List<Setlist> findByOwnerIdOrderByCreatedAtDesc(String ownerId);

    Optional<Setlist> findByIdAndOwnerId(String id, String ownerId);

    long countByOwnerId(String ownerId);
}
