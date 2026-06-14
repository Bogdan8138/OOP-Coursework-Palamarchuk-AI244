package ua.opnu.labwork2.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.TableCreateRequest;
import ua.opnu.labwork2.dto.TableResponse;
import ua.opnu.labwork2.dto.TableUpdateRequest;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Restaurant;
import ua.opnu.labwork2.model.ReservationStatus;
import ua.opnu.labwork2.model.Table;
import ua.opnu.labwork2.repository.ReservationRepository;
import ua.opnu.labwork2.repository.TableRepository;

@Service
@Transactional
public class TableService {
    private final TableRepository tableRepository;
    private final RestaurantService restaurantService;
    private final ReservationRepository reservationRepository;

    public TableService(TableRepository tableRepository, RestaurantService restaurantService,
                        ReservationRepository reservationRepository) {
        this.tableRepository = tableRepository;
        this.restaurantService = restaurantService;
        this.reservationRepository = reservationRepository;
    }

    public TableResponse create(TableCreateRequest request) {
        Table table = new Table();
        applyRequest(table, request);
        try {
            return toResponse(tableRepository.save(table));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to create table", exception);
        }
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getAll() {
        return tableRepository.findAll().stream()
                .sorted(Comparator.comparing(Table::getId))
                .map(TableService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TableResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    public TableResponse update(Long id, TableUpdateRequest request) {
        Table table = getEntity(id);
        applyRequest(table, request);
        try {
            return toResponse(tableRepository.save(table));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to update table", exception);
        }
    }

    public void delete(Long id) {
        if (reservationRepository.existsByTableIdAndStatusIn(id, List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED))) {
            throw new ConflictOperationException("Cannot delete table with active reservations");
        }
        tableRepository.delete(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getByRestaurant(Long restaurantId) {
        restaurantService.getEntity(restaurantId);
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .sorted(Comparator.comparing(Table::getId))
                .map(TableService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Table getEntity(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table with id " + id + " not found"));
    }

    private void applyRequest(Table table, TableCreateRequest request) {
        Restaurant restaurant = restaurantService.getEntity(request.getRestaurantId());
        table.setNumber(request.getNumber().trim());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);
    }

    private void applyRequest(Table table, TableUpdateRequest request) {
        Restaurant restaurant = restaurantService.getEntity(request.getRestaurantId());
        table.setNumber(request.getNumber().trim());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);
    }

    public static TableResponse toResponse(Table table) {
        return new TableResponse(table.getId(), table.getNumber(), table.getCapacity());
    }
}
