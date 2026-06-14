package ua.opnu.labwork2.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ua.opnu.labwork2.model.TableType;

public interface TableTypeRepository extends JpaRepository<TableType, Long> {

    @Query("select tt.name as typeName, count(t.id) as tableCount "
            + "from TableType tt left join tt.tables t "
            + "group by tt.id, tt.name order by tt.name")
    List<TableTypeCountView> countTablesByType();
}
