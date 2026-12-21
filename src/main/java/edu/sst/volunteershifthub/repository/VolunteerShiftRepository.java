package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {
    @Query("select distinct e from VolunteerShift e join e.tags tag where lower(tag) = lower(:tag)")
    List<VolunteerShift> findDistinctByTag(@Param("tag") String tag);
    List<VolunteerShift> findByOwner_Id(Long ownerId);
}
