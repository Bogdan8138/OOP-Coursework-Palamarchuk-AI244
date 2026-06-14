package ua.opnu.labwork2.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.opnu.labwork2.dto.ReservationResponse;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.model.Customer;
import ua.opnu.labwork2.model.Reservation;
import ua.opnu.labwork2.model.ReservationStatus;
import ua.opnu.labwork2.model.Restaurant;
import ua.opnu.labwork2.model.Table;
import ua.opnu.labwork2.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private RestaurantService restaurantService;

    @Mock
    private TableService tableService;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void cancelRejectsCompletedReservation() {
        Reservation reservation = reservationWithRelations(1L, ReservationStatus.COMPLETED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictOperationException.class, () -> reservationService.cancel(1L));

        verify(reservationRepository, never()).save(reservation);
    }

    @Test
    void toResponseIncludesLinkedEntityIds() {
        Reservation reservation = reservationWithRelations(10L, ReservationStatus.CREATED);

        ReservationResponse response = ReservationService.toResponse(reservation);

        assertEquals(10L, response.id());
        assertEquals(3L, response.customerId());
        assertEquals(2L, response.restaurantId());
        assertEquals(7L, response.tableId());
    }

    private Reservation reservationWithRelations(Long id, ReservationStatus status) {
        Customer customer = new Customer();
        customer.setId(3L);
        Restaurant restaurant = new Restaurant();
        restaurant.setId(2L);
        Table table = new Table();
        table.setId(7L);

        Reservation reservation = new Reservation();
        reservation.setId(id);
        reservation.setReservationTime(LocalDateTime.now().plusDays(1));
        reservation.setGuestsCount(4);
        reservation.setStatus(status);
        reservation.setCustomer(customer);
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        return reservation;
    }
}
