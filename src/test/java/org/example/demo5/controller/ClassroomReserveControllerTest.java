package org.example.demo5.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demo5.dto.ClassroomReserveDto;
import org.example.demo5.model.Classroom.Reservations;
import org.example.demo5.service.Classroom.ClassroomReserveService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ClassroomReserveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClassroomReserveService classroomReserveService;

    @Test
    @DisplayName("POST /classroom-reserve/batch - 批量新增预约")
    void batchInsert() throws Exception {
        List<ClassroomReserveDto> dtoList = Collections.singletonList(new ClassroomReserveDto());
        when(classroomReserveService.batchInsertReservations(anyList())).thenReturn(1);

        mockMvc.perform(post("/classroom-reserve/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(1));
    }

    @Test
    @DisplayName("PUT /classroom-reserve/batch - 批量更新预约")
    void batchUpdate() throws Exception {
        List<ClassroomReserveDto> dtoList = Collections.singletonList(new ClassroomReserveDto());
        when(classroomReserveService.batchUpdateReservations(anyList())).thenReturn(1);

        mockMvc.perform(put("/classroom-reserve/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(1));
    }

    @Test
    @DisplayName("PATCH /classroom-reserve/batch - 批量选择性更新预约")
    void batchSelectiveUpdate() throws Exception {
        List<ClassroomReserveDto> dtoList = Collections.singletonList(new ClassroomReserveDto());
        when(classroomReserveService.batchSelectiveUpdate(anyList())).thenReturn(1);

        mockMvc.perform(patch("/classroom-reserve/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(1));
    }

    @Test
    @DisplayName("DELETE /classroom-reserve/batch - 批量删除预约")
    void batchDelete() throws Exception {
        List<Long> idList = Collections.singletonList(1L);
        when(classroomReserveService.batchDeleteReservations(anyList())).thenReturn(1);

        mockMvc.perform(delete("/classroom-reserve/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(idList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(1));
    }

    @Test
    @DisplayName("GET /classroom-reserve/{id} - 查询单个预约")
    void getOne() throws Exception {
        Reservations reservation = new Reservations();
        reservation.setId(1L);
        when(classroomReserveService.getById(1L)).thenReturn(reservation);

        mockMvc.perform(get("/classroom-reserve/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    @DisplayName("POST /classroom-reserve/list-by-ids - 批量查询预约")
    void listByIds() throws Exception {
        List<Long> idList = Collections.singletonList(1L);
        List<Reservations> reservations = Collections.singletonList(new Reservations());
        when(classroomReserveService.listByIds(anyList())).thenReturn(reservations);

        mockMvc.perform(post("/classroom-reserve/list-by-ids")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(idList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }
}