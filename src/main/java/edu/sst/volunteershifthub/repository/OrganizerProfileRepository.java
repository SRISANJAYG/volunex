package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {
    @Query("select distinct e from OrganizerProfile e join e.tags tag where lower(tag) = lower(:tag)")
    List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);

    @QueryHints(@jakarta.persistence.QueryHint(name = "org.hibernate.flushMode", value = "COMMIT"))
    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);
}
