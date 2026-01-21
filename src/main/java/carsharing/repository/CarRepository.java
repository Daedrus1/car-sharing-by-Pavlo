package carsharing.repository;

import java.util.Optional;
import carsharing.model.Car;
import carsharing.model.CarTypeName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
    Optional<Car> findByBrandAndModelAndTypeAndIsDeletedFalse(
            String brand,
            String model,
            CarTypeName type
    );
}
