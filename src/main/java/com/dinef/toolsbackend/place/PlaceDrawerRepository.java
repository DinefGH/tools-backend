// PlaceDrawerRepository.java
package com.dinef.toolsbackend.place;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceDrawerRepository extends JpaRepository<PlaceDrawer, Long> {
    List<PlaceDrawer> findByCupboardId(Long roomId);
}