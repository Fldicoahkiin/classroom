package org.example.demo5.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.demo5.dto.SelectNoticeDto;
import org.example.demo5.mapper.Notice.NoticeImageMapper;
import org.example.demo5.mapper.Notice.NoticeMapper;
import org.example.demo5.model.Notice.Notice;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class NoticeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NoticeMapper noticeMapper;
    @MockBean
    private NoticeImageMapper noticeImageMapper;

    @Test
    @DisplayName("GET /notice/page - 分页查询公告")
    void page() throws Exception {
        IPage<Notice> page = new Page<>(1, 10, 1);
        page.setRecords(Collections.singletonList(new Notice()));
        when(noticeMapper.selectPage(any(), any())).thenReturn(page);

        mockMvc.perform(get("/notice/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("title", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.current").value(1))
                .andExpect(jsonPath("$.data.size").value(10));
    }

    @Test
    @DisplayName("GET /notice/list - 列表查询公告")
    void list() throws Exception {
        List<Notice> list = Collections.singletonList(new Notice());
        when(noticeMapper.findList(any(SelectNoticeDto.class))).thenReturn(list);

        mockMvc.perform(get("/notice/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /notice/{noticeId} - 查询公告详情")
    void detail() throws Exception {
        Notice notice = new Notice();
        notice.setNoticeId("N001");
        when(noticeMapper.selectOne(any())).thenReturn(notice);
        when(noticeImageMapper.selectList(any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/notice/{noticeId}", "N001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.noticeId").value("N001"));
    }

    @Test
    @DisplayName("POST /notice - 新增公告")
    void create() throws Exception {
        Notice notice = new Notice();
        notice.setTitle("New Notice");
        // Mock a successful insertion
        when(noticeMapper.insert(any(Notice.class))).thenAnswer(invocation -> {
            Notice n = invocation.getArgument(0);
            n.setNoticeId("N002"); // Simulate setting the business key
            return 1;
        });

        mockMvc.perform(post("/notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("N002"));
    }

    @Test
    @DisplayName("PUT /notice/{noticeId} - 修改公告")
    void updateTest() throws Exception {
        Notice existingNotice = new Notice();
        existingNotice.setId(1L);
        Notice updatedNotice = new Notice();
        updatedNotice.setTitle("Updated Title");

        when(noticeMapper.selectOne(any())).thenReturn(existingNotice);
        when(noticeMapper.updateById(any(Notice.class))).thenReturn(1);

        mockMvc.perform(put("/notice/{noticeId}", "N001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedNotice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("DELETE /notice/{noticeId} - 删除公告")
    void deleteTest() throws Exception {
        Notice existingNotice = new Notice();
        existingNotice.setId(1L);

        when(noticeMapper.selectOne(any())).thenReturn(existingNotice);
        when(noticeImageMapper.delete(any())).thenReturn(1);
        when(noticeMapper.deleteById(1L)).thenReturn(1);

        mockMvc.perform(delete("/notice/{noticeId}", "N001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}