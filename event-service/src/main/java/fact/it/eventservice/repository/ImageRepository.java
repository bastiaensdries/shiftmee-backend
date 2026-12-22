package fact.it.eventservice.repository;

import fact.it.eventservice.model.Image;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ImageRepository extends MongoRepository<Image, String> {}
