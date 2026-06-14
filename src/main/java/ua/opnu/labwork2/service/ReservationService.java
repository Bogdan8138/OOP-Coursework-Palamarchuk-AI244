package ua.opnu.labwork2.service;

import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.ReservationCreateRequest;
import ua.opnu.labwork2.dto.ReservationResponse;
import ua.opnu.labwork2.dto.ReservationUpdateRequest;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Reservation;
import ua.opnu.labwork2.model.ReservationStatus;
import ua.opnu.labwork2.model.Table;
import ua.opnu.labwork2.repository.ReservationRepository;

@Service
@Transactional
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    private final TableService tableService;

    public ReservationService(ReservationRepository reservationRepository, CustomerService customerService,
                              RestaurantService restaurantService, TableService tableService) {
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
        this.tableService = tableService;
    }

    public ReservationResponse create(ReservationCreateRequest request) {
        Reservation reservation = new Reservation();
        applyRequest(reservation, request, null);
        try {
            return toResponse(reservationRepository.save(reservation));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to create reservation", exception);
        }
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAll() {
        return reservationRepository.findAll().stream().map(ReservationService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    public ReservationResponse update(Long id, ReservationUpdateRequest request) {
        Reservation reservation = getEntity(id);
        applyRequest(reservation, request, id);
        try {
            return toResponse(reservationRepository.save(reservation));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to update reservation", exception);
        }
    }

    public ReservationResponse cancel(Long id) {
        Reservation reservation = getEntity(id);
        if (reservation.getStatus() == ReservationStatus.CANCELLED
                || reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictOperationException("Only active reservations can be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getActive() {
        return reservationRepository.findByStatusIn(List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED))
                .stream()
                .map(ReservationService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> search(String query) {
        return reservationRepository.searchByQuery(query).stream()
                .map(ReservationService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return reservationRepository.findByStatusIn(List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED)).size();
    }

    @Transactional(readOnly = true)
    public long countCompleted() {
        return reservationRepository.findByStatusIn(List.of(ReservationStatus.COMPLETED)).size();
    }

    @Transactional(readOnly = true)
    public Reservation getEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation with id " + id + " not found"));
    }

    private void applyRequest(Reservation reservation, ReservationCreateRequest request, Long currentReservationId) {
        Table table = tableService.getEntity(request.getTableId());
        Long restaurantId = request.getRestaurantId();
        validateReservationRules(request.getStatus(), request.getTableId(), request.getReservationTime(), currentReservationId);
        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new BadRequestException("Table does not belong to the selected restaurant");
        }
        if (request.getGuestsCount() != null && table.getCapacity() != null
                && request.getGuestsCount() > table.getCapacity()) {
            throw new BadRequestException("Guests count exceeds table capacity");
        }
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuestsCount(request.getGuestsCount());
        reservation.setStatus(request.getStatus() == null ? ReservationStatus.CREATED : request.getStatus());
        reservation.setCustomer(customerService.getEntity(request.getCustomerId()));
        reservation.setRestaurant(restaurantService.getEntity(restaurantId));
        reservation.setTable(table);
    }

    private void applyRequest(Reservation reservation, ReservationUpdateRequest request,
                              Long currentReservationId) {
        Table table = tableService.getEntity(request.getTableId());
        Long restaurantId = request.getRestaurantId();
        validateReservationRules(request.getStatus(), request.getTableId(), request.getReservationTime(), currentReservationId);
        if (!table.getRestaurant().getId().equals(restaurantId)) {
            throw new BadRequestException("Table does not belong to the selected restaurant");
        }
        if (request.getGuestsCount() != null && table.getCapacity() != null
                && request.getGuestsCount() > table.getCapacity()) {
            throw new BadRequestException("Guests count exceeds table capacity");
        }
        reservation.setReservationTime(request.getReservationTime());
        reservation.setGuestsCount(request.getGuestsCount());
        reservation.setStatus(request.getStatus());
        reservation.setCustomer(customerService.getEntity(request.getCustomerId()));
        reservation.setRestaurant(restaurantService.getEntity(restaurantId));
        reservation.setTable(table);
    }

    private void validateReservationRules(ReservationStatus status, Long tableId, java.time.LocalDateTime reservationTime,
                                          Long currentReservationId) {
        if (status == ReservationStatus.COMPLETED || status == ReservationStatus.CANCELLED) {
            throw new BadRequestException("Cannot create or update reservation directly with COMPLETED/CANCELLED status");
        }
        List<ReservationStatus> activeStatuses = List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED);
        boolean duplicateExists = currentReservationId == null
                ? reservationRepository.existsByTableIdAndReservationTimeAndStatusIn(tableId, reservationTime, activeStatuses)
                : reservationRepository.existsByTableIdAndReservationTimeAndStatusInAndIdNot(
                        tableId, reservationTime, activeStatuses, currentReservationId
                );
        if (duplicateExists) {
            throw new ConflictOperationException("Active reservation already exists for this table and time");
        }
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(reservation.getId(), reservation.getReservationTime(),
                reservation.getGuestsCount(), reservation.getStatus(), reservation.getCustomer().getId(),
                reservation.getRestaurant().getId(), reservation.getTable().getId());
    }
}
