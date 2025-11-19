# 🌍 CrisisMap – Real-Time Distress Detection (Backend)

CrisisMap is a backend system designed to detect real-time distress situations such as floods, earthquakes, accidents, or violent incidents by monitoring help-seeking posts from social media.  
The backend processes these messages, classifies their urgency, assigns a location, and makes the data available for map-based visualization and emergency response.

---

## 🚀 Features

### ✔ Mock Twitter Feed
Simulates real-time tweets using **MockTwitterClient** to mimic how the system would behave with actual Twitter/X API integration.

### ✔ Automated Scheduler
A Spring Boot `@Scheduled` job (`TweetIngestScheduler`) periodically:
- Fetches tweets  
- Processes them  
- Stores them in the database  

This creates a **real-time data pipeline**.

### ✔ Processing Pipeline
Each tweet goes through:
1. **Severity Classification (Mock ML Model)**
   - HIGH / MEDIUM / LOW urgency
2. **Geocoding**
   - Dummy latitude & longitude generation for map placement

### ✔ Database Integration
Uses **PostgreSQL** to store:
- Raw tweets  
- Processed tweets (severity + geolocation)

### ✔ REST API
Exposes API for the frontend to fetch processed tweets:
