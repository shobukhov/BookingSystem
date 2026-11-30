package com.sio.bookingsystem;

import com.sio.bookingsystem.room.Room;
import com.sio.bookingsystem.room.RoomRepository;
import com.sio.bookingsystem.room.RoomService;
import com.sio.bookingsystem.room.exceptions.RoomAlreadyExistsException;
import com.sio.bookingsystem.room.exceptions.RoomNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTests {
    @Mock
    private RoomRepository repository;

    @InjectMocks
    private RoomService service;

    @DisplayName("Проверка поиска всех комнат")
    @Test
    void checkFindAllRooms() {
        // given
        List<Room> list = new ArrayList<>(List.of(
                new Room(null, "B330", 6),
                new Room(null, "B331", 6),
                new Room(null, "B332", 6)
        ));
        when(repository.findAll()).thenReturn(list);
        // when
        List<Room> result = service.findAll();
        // then
        assertThat(result).isEqualTo(list);
        verify(repository).findAll();
    }

    @DisplayName("Проверка поиска существующей комнаты")
    @Test
    void checkFindExistingRoom() {
        // given
        Room room = new Room(1L, "B332", 6);
        when(repository.findById(1L)).thenReturn(Optional.of(room));
        // when
        Room result = service.findById(1L);
        // then
        assertThat(result).isEqualTo(room);
        verify(repository).findById(1L);
    }

    @DisplayName("Проверка поиска несуществующей комнаты")
    @Test
    void checkFindNonExistingRoom() {
        // given + when
        when(repository.findById(33L)).thenReturn(Optional.empty());
        // then
        assertThatThrownBy(() -> service.findById(33L))
                .isInstanceOf(RoomNotFoundException.class);
        verify(repository).findById(33L);
    }

    @DisplayName("Проверка создания новой комнаты с уникальным названием")
    @Test
    void checkCreateRoom() {
        // given
        Room newRoom = new Room(null, "B332", 6);
        Room savedRoom = new Room(1L, "B332", 6);
        when(repository.existsByName("B332")).thenReturn(false);
        when(repository.save(newRoom)).thenReturn(savedRoom);
        // when
        Room result = service.create("B332", 6);
        // then
        assertThat(result).isEqualTo(savedRoom);
        verify(repository).existsByName("B332");
        verify(repository).save(newRoom);
    }

    @DisplayName("Проверка создания новой комнаты c дублирующим названием")
    @Test
    void checkCreateDuplicateRoom() {
        // given + when
        when(repository.existsByName("B332")).thenReturn(true);
        // then
        assertThatThrownBy(() -> service.create("B332", 2))
                .isInstanceOf(RoomAlreadyExistsException.class);
        verify(repository, never()).save(any(Room.class));
    }

    @DisplayName("Проверка создания комнаты с дублирующимся названием, содержащим пробелы")
    @Test
    void checkCreateDuplicateRoomWithSpaces() {
        // given + when
        when(repository.existsByName("B332")).thenReturn(true);
        // then
        assertThatThrownBy(() -> service.create("    B332  ", 2))
                .isInstanceOf(RoomAlreadyExistsException.class);
        verify(repository, never()).save(any(Room.class));
    }

    @DisplayName("Проверка обновления существующей комнаты")
    @Test
    void checkUpdateRoom() {
        // given
        Room room = new Room(1L, "B332", 1);
        Room updatedRoom = new Room(1L, "B333", 5);
        when(repository.findById(1L)).thenReturn(Optional.of(room));
        when(repository.existsByName("B333")).thenReturn(false);
        when(repository.save(updatedRoom)).thenReturn(updatedRoom);
        // when
        Room result = service.update(1L, "B333", 5);
        // then
        assertThat(result).isEqualTo(updatedRoom);
        verify(repository).findById(1L);
        verify(repository).existsByName("B333");
        verify(repository).save(updatedRoom);
    }

    @DisplayName("Проверка обновления несуществующей комнаты")
    @Test
    void checkUpdateNonExistingRoom() {
        // given + when
        when(repository.findById(1L)).thenReturn(Optional.empty());
        // then
        assertThatThrownBy(() -> service.update(1L, "B332", 2))
                .isInstanceOf(RoomNotFoundException.class);
        verify(repository, never()).existsByName("B332");
        verify(repository, never()).save(any(Room.class));
    }

    @DisplayName("Проверка обновления вместимости комнаты")
    @Test
    void checkUpdateCapacityRoom() {
        // given
        Room room = new Room(1L, "B332", 1);
        Room updatedRoom = new Room(1L, "B332", 5);
        when(repository.findById(1L)).thenReturn(Optional.of(room));
        when(repository.save(updatedRoom)).thenReturn(updatedRoom);
        // when
        Room result = service.update(1L, "B332", 5);
        assertThat(result).isEqualTo(updatedRoom);
        verify(repository).save(updatedRoom);
        verify(repository, never()).existsByName("B332");
    }

    @DisplayName("Проверка обновления комнаты на подобии существующей комнаты")
    @Test
    void checkUpdateRoomWithDuplicateName() {
        // given + when
        Room room = new Room(10L, "B332", 1);
        when(repository.findById(10L)).thenReturn(Optional.of(room));
        when(repository.existsByName("B700")).thenReturn(true);
        // then
        assertThatThrownBy(() -> service.update(10L, "B700", 2))
                .isInstanceOf(RoomAlreadyExistsException.class);
        verify(repository, never()).save(any(Room.class));
    }

    @DisplayName("Проверка удаления существующей комнаты")
    @Test
    void checkDeleteExistingRoom() {
        // given
        when(repository.deleteById(1L)).thenReturn(true, false);
        // when & then
        assertThatCode(() -> service.delete(1L))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(RoomNotFoundException.class);
        verify(repository, times(2)).deleteById(1L);
    }

    @DisplayName("Проверка удаления несуществующей комнаты")
    @Test
    void checkDeleteNonExistingRoom() {
        // given + when
        when(repository.deleteById(1L)).thenReturn(false);
        // then
        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(RoomNotFoundException.class);
        verify(repository).deleteById(1L);
    }
}
