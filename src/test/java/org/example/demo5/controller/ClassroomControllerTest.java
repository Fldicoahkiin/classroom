package org.example.demo5.controller;

           import com.fasterxml.jackson.databind.ObjectMapper;
           import org.example.demo5.dto.ClassroomDto;
           import org.example.demo5.dto.ResponseDto;
           import org.example.demo5.dto.SelectClassroomDto;
           import org.example.demo5.mapper.Classroom.ClassroomImagesMapper;
           import org.example.demo5.mapper.Classroom.ClassroomMapper;
           import org.example.demo5.model.Classroom.Classroom;
           import org.example.demo5.service.Classroom.ClassroomService;
           import org.junit.jupiter.api.DisplayName;
           import org.junit.jupiter.api.Test;
           import org.springframework.beans.factory.annotation.Autowired;
           import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
           import org.springframework.boot.test.context.SpringBootTest;
           import org.springframework.boot.test.mock.mockito.MockBean;
           import org.springframework.http.MediaType;
           import org.springframework.mock.web.MockMultipartFile;
           import org.springframework.test.web.servlet.MockMvc;
           import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
           import org.springframework.web.multipart.MultipartFile;

           import java.util.Collections;
           import java.util.List;
           import java.util.Map;

           import static org.mockito.ArgumentMatchers.any;
           import static org.mockito.ArgumentMatchers.anyString;
           import static org.mockito.Mockito.*;
           import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
           import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

           @SpringBootTest
           @AutoConfigureMockMvc(addFilters = false)
           class ClassroomControllerTest {

               @Autowired
               private MockMvc mockMvc;

               @Autowired
               private ObjectMapper objectMapper;

               @MockBean
               private ClassroomService classroomService;
               @MockBean
               private ClassroomMapper classroomMapper;
               @MockBean
               private ClassroomImagesMapper classroomImagesMapper;

               @Test
               @DisplayName("POST /api/classroom - 创建教室")
               void createClassroom() throws Exception {
                   ClassroomDto dto = new ClassroomDto();
                   dto.setName("新教室");
                   // 修正：返回 String 类型
                   doReturn("创建成功").when(classroomService).addClassroom(any(ClassroomDto.class));

                   mockMvc.perform(post("/api/classroom")
                                   .contentType(MediaType.APPLICATION_JSON)
                                   .content(objectMapper.writeValueAsString(dto)))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").value("创建成功"));
               }

               @Test
               @DisplayName("POST /api/classroom/{classroomId}/image - 上传图片")
               void uploadImage() throws Exception {
                   MockMultipartFile file = new MockMultipartFile("file", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "test".getBytes());
                   // 修正：返回 String 类型
                   doReturn("上传成功").when(classroomService).saveImage(anyString(), any(MultipartFile.class));

                   mockMvc.perform(multipart("/api/classroom/{classroomId}/image", "C101").file(file))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").value("上传成功"));
               }

               @Test
               @DisplayName("GET /api/classroom/page - 分页获取教室")
               void pageClassrooms() throws Exception {
                   List<Classroom> classrooms = Collections.singletonList(new Classroom());
                   List<String> urls = Collections.singletonList("http://example.com/img.jpg");

                   when(classroomService.pageByIdAsc(0)).thenReturn(classrooms);
                   when(classroomService.pageByUrl(classrooms)).thenReturn(urls);

                   mockMvc.perform(get("/api/classroom/page").param("page", "0"))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data.classrooms").isArray())
                           .andExpect(jsonPath("$.data.urls").isArray());
               }

               @Test
               @DisplayName("GET /api/classroom/{classroomId} - 查询单个教室")
               void selectClassroom() throws Exception {
                   String classroomId = "C101";
                   ResponseDto<Classroom> response = ResponseDto.success(new Classroom());
                   when(classroomService.selectClassroom(classroomId)).thenReturn(response);

                   mockMvc.perform(get("/api/classroom/{classroomId}", classroomId))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200));
               }

               @Test
               @DisplayName("DELETE /api/classroom/{classroomId} - 删除教室")
               void deleteClassroom() throws Exception {
                   String classroomId = "C101";
                   when(classroomImagesMapper.deleteByClassroomId(classroomId)).thenReturn(true);
                   when(classroomMapper.deleteByClassroomId(classroomId)).thenReturn(true);

                   mockMvc.perform(delete("/api/classroom/{classroomId}", classroomId))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").value("删除成功"));
               }

               @Test
               @DisplayName("PUT /api/classroom/{classroomId} - 更新教室")
               void updateClassroom() throws Exception {
                   Classroom classroom = new Classroom();
                   classroom.setClassroomId("C101");
                   when(classroomMapper.updatedByClassroom(any(Classroom.class))).thenReturn(true);

                   mockMvc.perform(put("/api/classroom/{classroomId}", "C101")
                                   .contentType(MediaType.APPLICATION_JSON)
                                   .content(objectMapper.writeValueAsString(classroom)))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").value("更新成功"));
               }

               @Test
               @DisplayName("POST /api/classroom/reserve - 预约教室")
               void reserveClassroom() throws Exception {
                   Classroom classroom = new Classroom();
                   when(classroomMapper.updatedByClassroom(any(Classroom.class))).thenReturn(true);

                   mockMvc.perform(post("/api/classroom/reserve")
                                   .contentType(MediaType.APPLICATION_JSON)
                                   .content(objectMapper.writeValueAsString(classroom)))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").value("预约成功"));
               }

               @Test
               @DisplayName("PUT /api/classroom/{classroomId}/image - 更新图片")
               void updateImage() throws Exception {
                   MockMultipartFile file = new MockMultipartFile("file", "update.jpg", MediaType.IMAGE_JPEG_VALUE, "update".getBytes());
                   // 修正：返回 String 类型
                   doReturn("更新成功").when(classroomService).saveImage(anyString(), any(MultipartFile.class));

                   mockMvc.perform(MockMvcRequestBuilders.multipart("/api/classroom/{classroomId}/image", "C101")
                                   .file(file)
                                   .with(request -> {
                                       request.setMethod("PUT");
                                       return request;
                                   }))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").value("更新成功"));
               }

               @Test
               @DisplayName("GET /api/classroom/search - 条件查询教室")
               void searchClassroom() throws Exception {
                   List<Classroom> classrooms = Collections.singletonList(new Classroom());
                   when(classroomMapper.findList(any(SelectClassroomDto.class))).thenReturn(classrooms);

                   mockMvc.perform(get("/api/classroom/search").param("name", "计算机"))
                           .andExpect(status().isOk())
                           .andExpect(jsonPath("$.code").value(200))
                           .andExpect(jsonPath("$.data").isArray());
               }
           }