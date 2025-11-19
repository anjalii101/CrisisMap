package com.example.crisismap.repo;

import com.example.crisismap.model.ProcessedTweet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProcessedTweetRepository extends JpaRepository<ProcessedTweet, Long> {
    @Query("SELECT p FROM ProcessedTweet p WHERE p.geoLat BETWEEN :south AND :north AND p.geoLon BETWEEN :west AND :east ORDER BY p.severityScore DESC")
    List<ProcessedTweet> findInBoundingBox(@Param("south") double south, @Param("north") double north, @Param("west") double west, @Param("east") double east);
}
