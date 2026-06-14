package ua.opnu.labwork2.repository;

import java.util.Collection;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import ua.opnu.labwork2.model.Reservation;
import ua.opnu.labwork2.model.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByStatusIn(Collection<ReservationStatus> statuses);

    @Query("select r from Reservation r join r.customer c join r.restaurant res join r.table t "
            + "where lower(c.firstName) like lower(concat('%', :query, '%')) "
            + "or lower(c.lastName) like lower(concat('%', :query, '%')) "
            + "or lower(res.name) like lower(concat('%', :query, '%')) "
            + "or lower(t.number) like lower(concat('%', :query, '%'))")
    List<Reservation> searchByQuery(@Param("query") String query);

    boolean existsByTableIdAndReservationTimeAndStatusIn(Long tableId, LocalDateTime reservationTime,
                                                          Collection<ReservationStatus> statuses);

    boolean existsByTableIdAndReservationTimeAndStatusInAndIdNot(Long tableId, LocalDateTime reservationTime,
                                                                  Collection<ReservationStatus> statuses, Long id);

    boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<ReservationStatus> statuses);

    boolean existsByRestaurantIdAndStatusIn(Long restaurantId, Collection<ReservationStatus> statuses);

    boolean existsByTableIdAndStatusIn(Long tableId, Collection<ReservationStatus> statuses);

    boolean existsByTableTableTypesIdAndStatusIn(Long tableTypeId, Collection<ReservationStatus> statuses);
}
