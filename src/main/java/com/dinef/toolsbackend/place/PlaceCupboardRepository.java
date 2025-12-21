// PlaceCupboardRepository.java
package com.dinef.toolsbackend.place;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceCupboardRepository extends JpaRepository<PlaceCupboard, Long> {
    List<PlaceCupboard> findByRoomId(Long roomId);
}