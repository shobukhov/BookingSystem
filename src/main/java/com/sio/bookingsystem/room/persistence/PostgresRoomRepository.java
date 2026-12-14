package com.sio.bookingsystem.room.persistence;

import com.sio.bookingsystem.room.Room;
import com.sio.bookingsystem.room.RoomRepository;
import com.sio.bookingsystem.room.exceptions.RoomNotFoundException;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Primary
@Repository
public class PostgresRoomRepository implements RoomRepository {
    private final JpaRoomRepository repository;

    public PostgresRoomRepository(JpaRoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Room> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(entity -> new Room(entity.getId(), entity.getName(), entity.getCapacity()))
                .toList();
    }

    @Override
    public Optional<Room> findById(long id) {
        return repository.findById(id)
                .map(entity -> new Room(entity.getId(), entity.getName(), entity.getCapacity()));
    }

    @Override
    public boolean existsByName(String name) {
        return repository.existsByName(name);
    }

    @Override
    @Transactional
    public Room save(Room room) {
        RoomEntity entity;
        if (room.id() == null) {
            entity = new RoomEntity(room.name(), room.capacity());
        } else {
            entity = repository.findById(room.id())
                    .orElseThrow(() -> new RoomNotFoundException(room.id()));
            entity.setName(room.name());
            entity.setCapacity(room.capacity());
        }
        RoomEntity saved = repository.save(entity);
        return new Room(saved.getId(), saved.getName(), saved.getCapacity());
    }

    @Override
    @Transactional
    public boolean deleteById(long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
