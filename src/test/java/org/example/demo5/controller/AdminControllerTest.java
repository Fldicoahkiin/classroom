// language: java
package org.example.demo5.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.demo5.service.User.StudentService;
import org.example.demo5.service.User.TeacherService;
import org.example.demo5.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // 禁用 Spring Security 过滤器，避免 401
class AdminControllerTest {
    private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJ1aWQiOiI1NTBlODQwMjIiLCJyb2xl" +
            "IjoiQURNSU4iLCJuYW1lIjoi5p2O5ZubIiwidXVpZCI6IjAxNTU1MDlhYjU5ODQ1OGM5ODgwODBiOGI1ZmE1Y" +
            "mEwIiwic3ViIjoiNTUwZTg0MDIyIiwiaWF0IjoxNzYw" +
            "NDEyODE1LCJleHAiOjE3NjA0MTY0MTV9.2-O4d6X7a_qIPrgV2OTdRllbkjzOyaNdJRZcNox3Bdk";
    private MockHttpServletRequestBuilder withAuth(MockHttpServletRequestBuilder builder) {
        return builder.header("Authorization", "Bearer " + TOKEN);
    }
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private JwtUtil jwtUtil;
    @MockBean
    private StudentService studentService;

    @MockBean
    private TeacherService teacherService;

    /* ==================== Student ==================== */

    @Test
    @DisplayName("POST /api/admin/students -> boolean")
    void addStu_ok() throws Exception {
        when(studentService.addOne(any())).thenReturn(true);

        mockMvc.perform(post("/api/admin/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(studentService, times(1)).addOne(any());
    }

    @Test
    @DisplayName("PUT /api/admin/students -> boolean")
    void updStu_ok() throws Exception {
        when(studentService.updOne(any())).thenReturn(true);

        mockMvc.perform(put("/api/admin/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(studentService, times(1)).updOne(any());
    }

    @Test
    @DisplayName("GET /api/admin/students/{id} -> Student|null")
    void getStu_ok() throws Exception {
        when(studentService.getOne(1)).thenReturn(null);

        mockMvc.perform(get("/api/admin/students/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(studentService, times(1)).getOne(1);
    }

    @Test
    @DisplayName("POST /api/admin/students/batch -> int")
    void addStuBatch_ok() throws Exception {
        when(studentService.addBatch(anyList())).thenReturn(2);

        mockMvc.perform(post("/api/admin/students/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));

        verify(studentService, times(1)).addBatch(anyList());
    }

    @Test
    @DisplayName("DELETE /api/admin/students/batch -> int")
    void delStuBatch_ok() throws Exception {
        when(studentService.delBatch(anyList())).thenReturn(2);

        mockMvc.perform(delete("/api/admin/students/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2]"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));

        verify(studentService, times(1)).delBatch(anyList());
    }

    @Test
    @DisplayName("PUT /api/admin/students/batch -> int")
    void updStuBatch_ok() throws Exception {
        when(studentService.updBatch(anyList())).thenReturn(3);

        mockMvc.perform(put("/api/admin/students/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));

        verify(studentService, times(1)).updBatch(anyList());
    }

    @Test
    @DisplayName("GET /api/admin/students/batch/ids -> []")
    void listStuByIds_ok() throws Exception {
        when(studentService.listByIds(anyList())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/students/batch/ids")
                        .param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(studentService, times(1)).listByIds(ArgumentMatchers.anyList());
    }

    @Test
    @DisplayName("GET /api/admin/students/batch/uids -> []")
    void listStuByUids_ok() throws Exception {
        when(studentService.listByUids(anyList())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/students/batch/uids")
                        .param("uids", "u1", "u2"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(studentService, times(1)).listByUids(ArgumentMatchers.anyList());
    }

    @Test
    @DisplayName("GET /api/admin/students/page -> Page json")
    void getStuPage_ok() throws Exception {
        Page<?> page = new Page<>(0, 10);
        page.setTotal(0);
        page.setRecords(Collections.emptyList());
        when(studentService.getPage(0, 10)).thenReturn((Page) page);

        mockMvc.perform(get("/api/admin/students/page")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.current").value(1));

        verify(studentService, times(1)).getPage(0, 10);
    }

    /* ==================== Teacher ==================== */

    @Test
    @DisplayName("POST /api/admin/teachers -> boolean")
    void addTea_ok() throws Exception {
        when(teacherService.addOne(any())).thenReturn(true);

        mockMvc.perform(post("/api/admin/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(teacherService, times(1)).addOne(any());
    }

    @Test
    @DisplayName("PUT /api/admin/teachers -> boolean")
    void updTea_ok() throws Exception {
        when(teacherService.updOne(any())).thenReturn(true);

        mockMvc.perform(put("/api/admin/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(teacherService, times(1)).updOne(any());
    }

    @Test
    @DisplayName("GET /api/admin/teachers/{id} -> Teacher|null")
    void getTea_ok() throws Exception {
        when(teacherService.getOne(1)).thenReturn(null);

        mockMvc.perform(get("/api/admin/teachers/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(teacherService, times(1)).getOne(1);
    }

    @Test
    @DisplayName("GET /api/admin/teachers/batch/ids -> []")
    void listTeaByIds_ok() throws Exception {
        when(teacherService.listByIds(anyList())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/admin/teachers/batch/ids")
                        .param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(teacherService, times(1)).listByIds(ArgumentMatchers.anyList());
    }

    @Test
    @DisplayName("GET /api/admin/teachers/page -> Page json")
    void getTeaPage_ok() throws Exception {
        Page<?> page = new Page<>(0, 10);
        page.setTotal(0);
        page.setRecords(Collections.emptyList());
        when(teacherService.getPage(0, 10)).thenReturn((Page) page);

        mockMvc.perform(get("/api/admin/teachers/page")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.current").value(1));

        verify(teacherService, times(1)).getPage(0, 10);
    }
}