package com.example.crisismap.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "processed_tweets")
public class ProcessedTweet {

    @Id
    private Long id;

    private String sentiment;
    private Double severityScore;
    private Double urgencyConfidence;

    @Column(columnDefinition = "text")
    private String locationText;

    private Double geoLat;
    private Double geoLon;

    /**
     * Use JdbcTypeCode(SqlTypes.JSON) so Hibernate binds the parameter as JSON/JSONB
     * when inserting into a jsonb column. Use String (raw JSON text) or a JsonNode/Object.
     */
    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String entities;

    private OffsetDateTime processedAt;

    // getters & setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public Double getSeverityScore() { return severityScore; }
    public void setSeverityScore(Double severityScore) { this.severityScore = severityScore; }

    public Double getUrgencyConfidence() { return urgencyConfidence; }
    public void setUrgencyConfidence(Double urgencyConfidence) { this.urgencyConfidence = urgencyConfidence; }

    public String getLocationText() { return locationText; }
    public void setLocationText(String locationText) { this.locationText = locationText; }

    public Double getGeoLat() { return geoLat; }
    public void setGeoLat(Double geoLat) { this.geoLat = geoLat; }

    public Double getGeoLon() { return geoLon; }
    public void setGeoLon(Double geoLon) { this.geoLon = geoLon; }

    public String getEntities() { return entities; }
    public void setEntities(String entities) { this.entities = entities; }

    public OffsetDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(OffsetDateTime processedAt) { this.processedAt = processedAt; }
}
