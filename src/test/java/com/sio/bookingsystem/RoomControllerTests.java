package com.sio.bookingsystem;

import com.sio.bookingsystem.room.Room;
import com.sio.bookingsystem.room.RoomController;
import com.sio.bookingsystem.room.RoomService;
import com.sio.bookingsystem.room.exceptions.RoomNotFoundException;
import com.sio.bookingsystem.room.exceptions.RoomAlreadyExistsException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
public class RoomControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomService service;

    @DisplayName("Проверка поиска всех комнат")
    @Test
    void checkFindAllRoom() throws Exception {
        // given
        Room room1 = new Room(1L, "B330", 2);
        Room room2 = new Room(2L, "B331", 4);
        Room room3 = new Room(3L, "B332", 6);
        List<Room> list = List.of(room1, room2, room3);
        when(service.findAll()).thenReturn(list);
        // when & then
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("B330"))
                .andExpect(jsonPath("$[0].capacity").value(2))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("B331"))
                .andExpect(jsonPath("$[1].capacity").value(4))
                .andExpect(jsonPath("$[2].id").value(3L))
                .andExpect(jsonPath("$[2].name").value("B332"))
                .andExpect(jsonPath("$[2].capacity").value(6));
        verify(service).findAll();
    }

    @DisplayName("Проверка поиска всех комнат, когда репозиторий пуст")
    @Test
    void checkFindAllRoomWhenRepoEmpty() throws Exception {
        // given
        when(service.findAll()).thenReturn(new ArrayList<>());
        // when & then
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        verify(service).findAll();
    }

    @DisplayName("Проверка поиска существующей комнаты")
    @Test
    void checkFindExistingRoom() throws Exception {
        // given
        Room room = new Room(1L, "B332", 6);
        when(service.findById(1L)).thenReturn(room);
        // when & then
        mockMvc.perform(get("/api/rooms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("B332"))
                .andExpect(jsonPath("$.capacity").value(6));

        verify(service).findById(1L);
    }

    @DisplayName("Проверка поиска несуществующей комнаты")
    @Test
    void checkFindNonExistingRoom() throws Exception {
        // given
        when(service.findById(33L))
                .thenThrow(new RoomNotFoundException(33L));
        // when & then
        mockMvc.perform(get("/api/rooms/33"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Room with ID 33 not found"));

        verify(service).findById(33L);
    }

    @DisplayName("Проверка создания новой комнаты")
    @Test
    void checkCreateRoom() throws Exception {
        // given
        Room room = new Room(1L, "B332", 6);
        when(service.create("B332", 6)).thenReturn(room);
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B332",
                                "capacity": 6
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("B332"))
                .andExpect(jsonPath("$.capacity").value(6));

        verify(service).create("B332", 6);
    }

    @DisplayName("Проверка создания комнаты с дублирующимся названием")
    @Test
    void checkCreateExistsRoom() throws Exception {
        // given
        when(service.create("B332", 6))
                .thenThrow(new RoomAlreadyExistsException("B332"));
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B332",
                                "capacity": 6
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("Room B332 already exists"));

        verify(service).create("B332", 6);
    }

    @DisplayName("Проверка создания комнаты с пустым названием")
    @Test
    void checkCreateRoomWithEmptyName() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "",
                                "capacity": 10
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка создания комнаты с отрицательной вместимостью")
    @Test
    void checkCreateRoomWithInvalidCapacity() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B332",
                                "capacity": -1
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка создания комнаты с пустой вместимостью")
    @Test
    void checkCreateRoomWithoutCapacity() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B332"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка создания комнаты без названия")
    @Test
    void checkCreateRoomWithoutName() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "capacity": 13
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка создания комнаты с названием только из пробелов")
    @Test
    void checkCreateRoomWithBlankName() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "    ",
                                "capacity": 10
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка создания комнаты с нулевой вместимостью")
    @Test
    void checkCreateRoomWithZeroCapacity() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B422",
                                "capacity": 0
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка обновления комнаты")
    @Test
    void checkUpdateRoom() throws Exception {
        // given
        Room room = new Room(1L, "B990", 2);
        when(service.update(1L, "B990", 2)).thenReturn(room);
        // when & then
        mockMvc.perform(put("/api/rooms/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "B990",
                              "capacity": 2
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("B990"))
                .andExpect(jsonPath("$.capacity").value(2));

        verify(service).update(1L,"B990", 2);
    }

    @DisplayName("Проверка обновления несуществующей комнаты")
    @Test
    void checkUpdateNonExistingRoom() throws Exception {
        // given
        when(service.update(10L,"B990", 2))
                .thenThrow(new RoomNotFoundException(10L));
        // when & then
        mockMvc.perform(put("/api/rooms/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "B990",
                              "capacity": 2
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Room with ID 10 not found"));

        verify(service).update(10L,"B990", 2);
    }

    @DisplayName("Проверка обновления комнаты на существующее название")
    @Test
    void checkUpdateRoomWithExistsName() throws Exception {
        // given
        when(service.update(10L,"B990", 2))
                .thenThrow(new RoomAlreadyExistsException("B990"));
        // when & then
        mockMvc.perform(put("/api/rooms/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "B990",
                              "capacity": 2
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("Room B990 already exists"));

        verify(service).update(10L,"B990", 2);
    }

    @DisplayName("Проверка обновления комнаты с некорректной вместимостью")
    @Test
    void checkUpdateRoomWithInvalidCapacity() throws Exception {
        // when & then
        mockMvc.perform(put("/api/rooms/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B990",
                                "capacity": -10
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка обновления комнаты пустым именем")
    @Test
    void checkUpdateRoomWithoutName() throws Exception {
        // when & then
        mockMvc.perform(put("/api/rooms/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "capacity": 10
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка обновления комнаты пустой вместимостью")
    @Test
    void checkUpdateRoomWithoutCapacity() throws Exception {
        // when & then
        mockMvc.perform(put("/api/rooms/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "B777"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка удаления существующей комнаты")
    @Test
    void checkDeleteExistingRoom() throws Exception {
        // when & then
        mockMvc.perform(delete("/api/rooms/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).delete(1L);
    }

    @DisplayName("Проверка удаления несуществующей комнаты")
    @Test
    void checkDeleteNonExistingRoom() throws Exception {
        // given
        doThrow(new RoomNotFoundException(33L))
                .when(service).delete(33L);
        // when & then
        mockMvc.perform(delete("/api/rooms/33"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Room with ID 33 not found"));

        verify(service).delete(33L);
    }

    @DisplayName("Проверка поиска комнаты с некорректным ID")
    @Test
    void checkFindRoomWithInvalidId() throws Exception {
        // when & then
        mockMvc.perform(get("/api/rooms/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @DisplayName("Проверка создания комнаты с некорректным JSON")
    @Test
    void checkCreateRoomWithMalformedJson() throws Exception {
        // when & then
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}