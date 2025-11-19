package com.example.crisismap.client;

import com.example.crisismap.model.Tweet;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class MockTwitterClient {
    public List<Tweet> fetchMockTweets() {
        Tweet t1 = new Tweet();
        t1.setId(12345L);
        t1.setAuthorId(111L);
        t1.setRawText("I'm stuck near Bandra station, need medical help!");
        t1.setCreatedAt(OffsetDateTime.parse("2025-11-18T02:34:00Z"));
        t1.setRawJson("{}");

        Tweet t2 = new Tweet();
        t2.setId(12346L);
        t2.setAuthorId(222L);
        t2.setRawText("Help needed, flooded basement in Indore");
        t2.setCreatedAt(OffsetDateTime.parse("2025-11-18T02:40:00Z"));
        t2.setRawJson("{}");

        Tweet t3 = new Tweet();
        t3.setId(12347L);
        t3.setAuthorId(333L);
        t3.setRawText("Just a random tweet about coffee");
        t3.setCreatedAt(OffsetDateTime.parse("2025-11-18T02:41:00Z"));
        t3.setRawJson("{}");

        return List.of(t1, t2, t3);
    }
}
