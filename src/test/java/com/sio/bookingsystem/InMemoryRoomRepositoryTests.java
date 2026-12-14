package com.sio.bookingsystem;

import com.sio.bookingsystem.room.persistence.InMemoryRoomRepository;
import com.sio.bookingsystem.room.Room;
import com.sio.bookingsystem.room.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class InMemoryRoomRepositoryTests {
    private RoomRepository repository;
    
    @BeforeEach
    void setup() {
        repository = new InMemoryRoomRepository();
    }


    @DisplayName("Проверка, что репозиторий пуст после инициализации")
    @Test
    void shouldRepositoryInitiatedEmpty () {
        // given
        List<Room> list = repository.findAll();
        // then
        assertThat(list).isEmpty();
    }

    @DisplayName("Проверка, что ID комнат - автоинкремент")
    @Test
    void checkAutoincrementIDsRooms () {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        Room room4 = new Room(null, "B132", 6);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        repository.save(room4);
        List<Room> list = repository.findAll();
        // then
        assertThat(list).containsExactly(
                new Room(1L, "B432", 2),
                new Room(2L, "B232", 3),
                new Room(3L, "B332", 1),
                new Room(4L, "B132", 6)
        );
    }

    @DisplayName("Проверка, что при поиске выводятся все комнаты")
    @Test
    void checkSearchAllRooms () {
        // given
        Room room1 = new Room(33L, "B432", 2);
        Room room2 = new Room(34L, "B232", 3);
        Room room3 = new Room(35L, "B332", 1);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        List<Room> list = repository.findAll();
        // then
        assertThat(list).containsExactly(
                room1,
                room2,
                room3
        );
    }

    @DisplayName("Проверка поиска существующей комнаты")
    @Test
    void checkFindRoomByID() {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        // then
        assertThat(repository.findById(2L)).contains(new Room(2L, "B232", 3));
        assertThat(repository.findAll()).hasSize(3);
    }

    @DisplayName("Проверка поиска несуществующей комнаты")
    @Test
    void checkFindNonExistingRoom() {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        // then
        assertThat(repository.findById(33L)).isEmpty();
    }

    @DisplayName("Проверка обновления комнаты по ID")
    @Test
    void checkUpdateRoomByID() {
        // given
        Room room = repository.save(new Room(null, "B332", 1));
        // when
        Room updated = repository.save(new Room(room.id(), "B333", 5));
        // then
        assertThat(updated).isEqualTo(
                new Room(room.id(), "B333", 5)
        );
        assertThat(repository.findAll()).containsExactly(updated);
    }

    @DisplayName("Проверка поиска существующей комнаты по названию")
    @Test
    void checkExistsRoomByName() {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        Room room4 = new Room(null, "B132", 6);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        repository.save(room4);
        // then
        assertThat(repository.existsByName("B332")).isTrue();
    }

    @DisplayName("Проверка поиска несуществующей комнаты по названию")
    @Test
    void checkNonExistingRoomByName() {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        Room room4 = new Room(null, "B132", 6);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        repository.save(room4);
        // then
        assertThat(repository.existsByName("B777")).isFalse();
    }

    @DisplayName("Проверка удаления существующей комнаты")
    @Test
    void checkDeleteRoomByID() {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        // then
        assertThat(repository.deleteById(2L)).isTrue();
        assertThat(repository.findAll()).containsExactly(
                new Room(1L, "B432", 2),
                new Room(3L, "B332", 1)
        );
    }

    @DisplayName("Проверка удаления несуществующей комнаты")
    @Test
    void checkDeleteNonExistingRoom() {
        // given
        Room room1 = new Room(null, "B432", 2);
        Room room2 = new Room(null, "B232", 3);
        Room room3 = new Room(null, "B332", 1);
        // when
        repository.save(room1);
        repository.save(room2);
        repository.save(room3);
        // then
        assertThat(repository.deleteById(33L)).isFalse();
    }
}

