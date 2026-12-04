package chnu.edu.websecurity26.repository;

import chnu.edu.websecurity26.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}
