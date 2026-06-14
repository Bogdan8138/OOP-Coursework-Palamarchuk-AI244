package ua.opnu.labwork2.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.TableTypeAnalyticsResponse;
import ua.opnu.labwork2.repository.TableTypeRepository;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {
    private final RestaurantService restaurantService;
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final TableTypeRepository tableTypeRepository;

    public AnalyticsService(RestaurantService restaurantService, CustomerService customerService,
                            ReservationService reservationService, TableTypeRepository tableTypeRepository) {
        this.restaurantService = restaurantService;
        this.customerService = customerService;
        this.reservationService = reservationService;
        this.tableTypeRepository = tableTypeRepository;
    }

    public long countRestaurants() { return restaurantService.count(); }
    public long countCustomers() { return customerService.count(); }
    public long countActiveReservations() { return reservationService.countActive(); }
    public long countCompletedReservations() { return reservationService.countCompleted(); }

    public List<TableTypeAnalyticsResponse> countTablesByType() {
        return tableTypeRepository.countTablesByType().stream()
                .map(item -> new TableTypeAnalyticsResponse(item.getTypeName(), item.getTableCount()))
                .toList();
    }
}
