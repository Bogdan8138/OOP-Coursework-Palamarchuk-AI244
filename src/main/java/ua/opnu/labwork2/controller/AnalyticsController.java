package ua.opnu.labwork2.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.dto.CountResponse;
import ua.opnu.labwork2.dto.TableTypeAnalyticsResponse;
import ua.opnu.labwork2.service.AnalyticsService;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/restaurants/count")
    public ResponseEntity<CountResponse> getRestaurantsCount() {
        return ResponseEntity.ok(new CountResponse(analyticsService.countRestaurants()));
    }

    @GetMapping("/customers/count")
    public ResponseEntity<CountResponse> getCustomersCount() {
        return ResponseEntity.ok(new CountResponse(analyticsService.countCustomers()));
    }

    @GetMapping("/reservations/active")
    public ResponseEntity<CountResponse> getActiveReservationsAnalytics() {
        return ResponseEntity.ok(new CountResponse(analyticsService.countActiveReservations()));
    }

    @GetMapping("/reservations/completed")
    public ResponseEntity<CountResponse> getCompletedReservationsAnalytics() {
        return ResponseEntity.ok(new CountResponse(analyticsService.countCompletedReservations()));
    }

    @GetMapping("/tables/by-type")
    public ResponseEntity<List<TableTypeAnalyticsResponse>> getTablesByType() {
        return ResponseEntity.ok(analyticsService.countTablesByType());
    }
}
