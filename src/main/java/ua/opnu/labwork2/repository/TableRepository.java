package ua.opnu.labwork2.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.opnu.labwork2.model.Table;

public interface TableRepository extends JpaRepository<Table, Long> {

    List<Table> findByRestaurantId(Long restaurantId);
}
