package mate.academy.pavlocarsharingservice.repository;

import java.util.Optional;
import mate.academy.pavlocarsharingservice.model.Car;
import mate.academy.pavlocarsharingservice.model.CarTypeName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
    Optional<Car> findByBrandAndModelAndTypeAndIsDeletedFalse(
            String brand,
            String model,
            CarTypeName type
    );
}
