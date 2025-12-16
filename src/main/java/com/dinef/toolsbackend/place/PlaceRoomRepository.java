package com.dinef.toolsbackend.place;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaceRoomRepository extends JpaRepository<PlaceRoom, Long> {

    List<PlaceRoom> findByBuildingId(Long buildingId);
}