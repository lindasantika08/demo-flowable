package com.example.demo;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/my-process")
public class MyRestController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private MyService myService;

    /**
     * Start a new process instance
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startProcess(@RequestParam String assignee) {
        try {
            ProcessInstance processInstance = myService.startProcess(assignee);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Process started successfully");
            response.put("processInstanceId", processInstance.getId());
            response.put("processDefinitionId", processInstance.getProcessDefinitionId());
            response.put("businessKey", processInstance.getBusinessKey());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get all tasks for specific assignee
     */
    @GetMapping("/tasks")
    public ResponseEntity<List<Map<String, Object>>> getTasks(@RequestParam String assignee) {
        try {
            List<Task> tasks = myService.getTasks(assignee);
            List<Map<String, Object>> taskList = new ArrayList<>();
            
            for (Task task : tasks) {
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("id", task.getId());
                taskInfo.put("name", task.getName());
                taskInfo.put("assignee", task.getAssignee());
                taskInfo.put("createTime", task.getCreateTime());
                taskInfo.put("processInstanceId", task.getProcessInstanceId());
                taskInfo.put("executionId", task.getExecutionId());
                taskInfo.put("processDefinitionId", task.getProcessDefinitionId());
                taskInfo.put("taskDefinitionKey", task.getTaskDefinitionKey());
                taskList.add(taskInfo);
            }
            
            return ResponseEntity.ok(taskList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }

    /**
     * Get ALL tasks (for debugging)
     */
    @GetMapping("/tasks/all")
    public ResponseEntity<List<Map<String, Object>>> getAllTasks() {
        try {
            List<Task> tasks = taskService.createTaskQuery().list();
            List<Map<String, Object>> taskList = new ArrayList<>();
            
            for (Task task : tasks) {
                Map<String, Object> taskInfo = new HashMap<>();
                taskInfo.put("id", task.getId());
                taskInfo.put("name", task.getName());
                taskInfo.put("assignee", task.getAssignee());
                taskInfo.put("createTime", task.getCreateTime());
                taskInfo.put("processInstanceId", task.getProcessInstanceId());
                taskList.add(taskInfo);
            }
            
            return ResponseEntity.ok(taskList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }

    /**
     * Complete a task
     */
    @PostMapping("/tasks/{taskId}/complete")
    public ResponseEntity<Map<String, String>> completeTask(@PathVariable String taskId) {
        try {
            Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
            
            if (task == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Cannot find task with id " + taskId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            taskService.complete(taskId);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Task completed successfully");
            response.put("taskId", taskId);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}