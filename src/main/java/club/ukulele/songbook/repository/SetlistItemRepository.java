package club.ukulele.songbook.repository;

import club.ukulele.songbook.model.SetlistItem;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository
public interface SetlistItemRepository extends JpaRepository<SetlistItem, String> {

    List<SetlistItem> findBySetlistIdOrderByPositionAsc(String setlistId);

    List<SetlistItem> findBySongId(String songId);

    long countBySetlistId(String setlistId);
}
