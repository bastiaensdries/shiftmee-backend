package fact.it.eventservice;

import static org.assertj.core.api.Assertions.assertThat;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

@SpringBootTest
@Testcontainers
class EventServiceApplicationIT {

    @Container @ServiceConnection
    static final MongoDBContainer MONGODB = new MongoDBContainer("mongo:8");

    // De driver verbindt pas bij het eerste gebruik, dus opstarten alleen bewijst niets.
    @Test
    void application_starts_connectsToMongoDb(@Autowired MongoTemplate mongoTemplate) {
        Document result = mongoTemplate.executeCommand("{ ping: 1 }");

        assertThat(result.get("ok")).isEqualTo(1.0);
    }
}
