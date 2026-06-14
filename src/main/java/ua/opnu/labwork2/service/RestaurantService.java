package ua.opnu.labwork2.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.RestaurantCreateRequest;
import ua.opnu.labwork2.dto.RestaurantResponse;
import ua.opnu.labwork2.dto.RestaurantUpdateRequest;
import ua.opnu.labwork2.dto.TableResponse;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Restaurant;
import ua.opnu.labwork2.model.ReservationStatus;
import ua.opnu.labwork2.repository.ReservationRepository;
import ua.opnu.labwork2.repository.RestaurantRepository;

@Service
@Transactional
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    public RestaurantResponse create(RestaurantCreateRequest request) {
        Restaurant restaurant = new Restaurant();
        applyRequest(restaurant, request);
        try {
            return toResponse(restaurantRepository.save(restaurant));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to create restaurant", exception);
        }
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAll() {
        return restaurantRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    public RestaurantResponse update(Long id, RestaurantUpdateRequest request) {
        Restaurant restaurant = getEntity(id);
        applyRequest(restaurant, request);
        try {
            return toResponse(restaurantRepository.save(restaurant));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to update restaurant", exception);
        }
    }

    public void delete(Long id) {
        if (reservationRepository.existsByRestaurantIdAndStatusIn(id, List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED))) {
            throw new ConflictOperationException("Cannot delete restaurant with active reservations");
        }
        restaurantRepository.delete(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getTables(Long id) {
        Restaurant restaurant = getEntity(id);
        return restaurant.getTables().stream()
                .sorted(Comparator.comparing(ua.opnu.labwork2.model.Table::getId))
                .map(TableService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> search(String query) {
        return restaurantRepository
                .findByNameContainingIgnoreCaseOrCityContainingIgnoreCaseOrAddressContainingIgnoreCase(query, query, query)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return restaurantRepository.count();
    }

    @Transactional(readOnly = true)
    public Restaurant getEntity(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant with id " + id + " not found"));
    }

    private void applyRequest(Restaurant restaurant, RestaurantCreateRequest request) {
        restaurant.setName(request.getName().trim());
        restaurant.setCity(request.getCity().trim());
        restaurant.setAddress(request.getAddress().trim());
        restaurant.setRating(request.getRating());
    }

    private void applyRequest(Restaurant restaurant, RestaurantUpdateRequest request) {
        restaurant.setName(request.getName().trim());
        restaurant.setCity(request.getCity().trim());
        restaurant.setAddress(request.getAddress().trim());
        restaurant.setRating(request.getRating());
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        return new RestaurantResponse(restaurant.getId(), restaurant.getName(), restaurant.getCity(),
                restaurant.getAddress(), restaurant.getRating());
    }
}
