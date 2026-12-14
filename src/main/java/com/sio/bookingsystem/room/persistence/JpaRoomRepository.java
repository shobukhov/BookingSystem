package com.sio.bookingsystem.room.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaRoomRepository extends JpaRepository<RoomEntity, Long> {
    boolean existsByName(String name);
}