package com.example.todoapp.controller;

import com.example.todoapp.model.Task;
import com.example.todoapp.repository.TaskRepository;
import com.example.todoapp.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.CoreMatchers.is;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskController taskController;

    @Autowired
    private ObjectMapper objectMapper;

    private Task task1, task2;

    private List<Task> taskList = new ArrayList<>();

    private static final String API_ENDPOINT = "https://localhost:8080/api/v1/tasks";

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();

        task1 = new Task();
        task1.setTask("Sleep early");
        task1.setCompleted(true);

        task2 = new Task();
        task2.setTask("Read a book");
        task2.setCompleted(false);

        taskList.add(task1);
        taskList.add(task2);
    }

    @AfterEach
    void tearDown() {
    }


    @Test
    @DisplayName("JUnit test for getAllTasks method in TaskController")
    void getAllTasks() throws Exception {

        // Arrange
        taskRepository.saveAll(taskList);

        // Act
        ResultActions resultActions = mockMvc.perform(get(API_ENDPOINT.concat("/")));

        // Assert
        resultActions.andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.size()", is(taskList.size())));
    }


    @Test
    @DisplayName("JUnit test for getAllCompletedTasks method in TaskController")
    void getAllCompletedTasks() throws Exception {
        // Arrange
        taskRepository.saveAll(taskList);
        long completedCount = taskList.stream().filter(Task::isCompleted).count();

        // Act
        ResultActions resultActions = mockMvc.perform(get(API_ENDPOINT.concat("/completed")));

        // Assert
        resultActions.andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.size()", is((int) completedCount)));
    }


    @Test
    @DisplayName("JUnit test for getAllIncompleteTasks method in TaskController")
    void getAllIncompleteTasks() throws Exception {
        // Arrange
        taskRepository.saveAll(taskList);
        long incompleteCount = taskList.stream().filter(task -> !task.isCompleted()).count();

        // Act
        ResultActions resultActions = mockMvc.perform(get(API_ENDPOINT.concat("/incomplete")));

        // Assert
        resultActions.andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.size()", is((int) incompleteCount)));
    }


    @Test
    @DisplayName("JUnit test for createTask method in TaskController")
    void createTask() throws Exception {

        // Arrange
        String requestBody = objectMapper.writeValueAsString(task1);

        // Act
        ResultActions resultActions = mockMvc.perform(post(API_ENDPOINT.concat("/"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        resultActions.andExpect(status().isCreated())
                .andDo(print())
                .andExpect(jsonPath("$.task").value("Sleep early"))
                .andExpect(jsonPath("$.completed").value(true));
    }


    @Test
    @DisplayName("JUnit test for updateTask method in TaskController")
    void updateTask() throws Exception {

        // Arrange
        taskRepository.save(task2);
        Task task = taskRepository.findById(task2.getId()).get();

        task.setTask("Blah blah");
        task.setCompleted(true);

        String requestBody = objectMapper.writeValueAsString(task);

        // Act
        ResultActions resultActions = mockMvc.perform(put(API_ENDPOINT.concat("/{id}"), task2.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        resultActions.andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.task").value("Blah blah"))
                .andExpect(jsonPath("$.completed").value(true));
    }


    @Test
    @DisplayName("JUnit test for deleteTaskById method in TaskController")
    void deleteCustomerbyId() throws Exception {
        // Arrange
        taskRepository.save(task1);
        Long id = task1.getId();

        // Act
        ResultActions resultActions = mockMvc.perform(delete(API_ENDPOINT.concat("/{id}"), task1.getId()));

        // Assert
        resultActions.andExpect(status().isNoContent());
        assertFalse(taskRepository.findById(id).isPresent());
    }

    public MockMvc getMockMvc() {
        return mockMvc;
    }

    public void setMockMvc(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }
}