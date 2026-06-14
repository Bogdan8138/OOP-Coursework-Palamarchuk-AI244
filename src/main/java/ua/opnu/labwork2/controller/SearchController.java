package ua.opnu.labwork2.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.dto.CustomerResponse;
import ua.opnu.labwork2.dto.ReservationResponse;
import ua.opnu.labwork2.dto.RestaurantResponse;
import ua.opnu.labwork2.service.CustomerService;
import ua.opnu.labwork2.service.ReservationService;
import ua.opnu.labwork2.service.RestaurantService;

@RestController
@RequestMapping("/search")
public class SearchController {
    private final RestaurantService restaurantService;
    private final CustomerService customerService;
    private final ReservationService reservationService;

    public SearchController(RestaurantService restaurantService, CustomerService customerService,
                            ReservationService reservationService) {
        this.restaurantService = restaurantService;
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantResponse>> searchRestaurants(@RequestParam String query) {
        return ResponseEntity.ok(restaurantService.search(query));
    }

    @GetMapping("/customers")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(@RequestParam String query) {
        return ResponseEntity.ok(customerService.search(query));
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> searchReservations(@RequestParam String query) {
        return ResponseEntity.ok(reservationService.search(query));
    }
}
