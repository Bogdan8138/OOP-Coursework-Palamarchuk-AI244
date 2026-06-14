package ua.opnu.labwork2.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.opnu.labwork2.model.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByNameContainingIgnoreCaseOrCityContainingIgnoreCaseOrAddressContainingIgnoreCase(
            String nameQuery, String cityQuery, String addressQuery);
}
