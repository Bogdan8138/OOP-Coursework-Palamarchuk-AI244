package ua.opnu.labwork2.service;

import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.TableResponse;
import ua.opnu.labwork2.dto.TableTypeCreateRequest;
import ua.opnu.labwork2.dto.TableTypeResponse;
import ua.opnu.labwork2.dto.TableTypeUpdateRequest;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Table;
import ua.opnu.labwork2.model.TableType;
import ua.opnu.labwork2.model.ReservationStatus;
import ua.opnu.labwork2.repository.ReservationRepository;
import ua.opnu.labwork2.repository.TableRepository;
import ua.opnu.labwork2.repository.TableTypeRepository;

@Service
@Transactional
public class TableTypeService {
    private final TableTypeRepository tableTypeRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public TableTypeService(TableTypeRepository tableTypeRepository, TableRepository tableRepository,
                            ReservationRepository reservationRepository) {
        this.tableTypeRepository = tableTypeRepository;
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    public TableTypeResponse create(TableTypeCreateRequest request) {
        TableType tableType = new TableType();
        tableType.setName(request.getName().trim());
        tableType.setDescription(request.getDescription().trim());
        try {
            return toResponse(tableTypeRepository.save(tableType));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to create table type", exception);
        }
    }

    public TableTypeResponse update(Long id, TableTypeUpdateRequest request) {
        TableType tableType = getEntity(id);
        tableType.setName(request.getName().trim());
        tableType.setDescription(request.getDescription().trim());
        try {
            return toResponse(tableTypeRepository.save(tableType));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to update table type", exception);
        }
    }

    @Transactional(readOnly = true)
    public List<TableTypeResponse> getAll() {
        return tableTypeRepository.findAll().stream().map(TableTypeService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TableTypeResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    public void delete(Long id) {
        if (reservationRepository.existsByTableTableTypesIdAndStatusIn(id, List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED))) {
            throw new ConflictOperationException("Cannot delete table type used in active reservations");
        }
        TableType tableType = getEntity(id);
        tableType.getTables().forEach(table -> table.getTableTypes().remove(tableType));
        tableTypeRepository.delete(tableType);
    }

    public TableResponse assignTypeToTable(Long tableId, Long typeId) {
        Table table = getTable(tableId);
        TableType tableType = getEntity(typeId);
        table.getTableTypes().add(tableType);
        tableType.getTables().add(table);
        return TableService.toResponse(tableRepository.save(table));
    }

    public TableResponse removeTypeFromTable(Long tableId, Long typeId) {
        Table table = getTable(tableId);
        TableType tableType = getEntity(typeId);
        table.getTableTypes().remove(tableType);
        tableType.getTables().remove(table);
        return TableService.toResponse(tableRepository.save(table));
    }

    @Transactional(readOnly = true)
    public TableType getEntity(Long id) {
        return tableTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table type with id " + id + " not found"));
    }

    public static TableTypeResponse toResponse(TableType tableType) {
        return new TableTypeResponse(tableType.getId(), tableType.getName(), tableType.getDescription());
    }

    private Table getTable(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table with id " + tableId + " not found"));
    }
}
