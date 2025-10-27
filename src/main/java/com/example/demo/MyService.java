package com.example.demo;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MyService {

    private static final Logger logger = LoggerFactory.getLogger(MyService.class);

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private PersonRepository personRepository;

    /**
     * Create demo users for testing
     */
    @Transactional
    public void createDemoUsers() {
        logger.info("Creating demo users...");
        
        String[] usernames = {"john", "mary", "admin", "user1", "user2"};
        
        for (String username : usernames) {
            Person existingPerson = personRepository.findByUsername(username);
            
            if (existingPerson == null) {
                Person person = new Person();
                person.setUsername(username);
                person.setFirstName(username.substring(0, 1).toUpperCase() + username.substring(1));
                person.setLastName("Doe");
                personRepository.save(person);
                logger.info("✓ Created demo user: {}", username);
            } else {
                logger.info("○ Demo user already exists: {}", username);
            }
        }
        
        logger.info("Demo users creation completed!");
    }

    /**
     * Start a new process instance
     */
    @Transactional
    public ProcessInstance startProcess(String assignee) {
        // Find or create person
        Person person = personRepository.findByUsername(assignee);
        if (person == null) {
            person = new Person();
            person.setUsername(assignee);
            person.setFirstName(assignee);
            person.setLastName("User");
            person = personRepository.save(person);
        }

        // Prepare process variables
        Map<String, Object> variables = new HashMap<>();
        variables.put("person", person);
        variables.put("personId", person.getId());
        variables.put("assignee", assignee);

        // Start process instance
        ProcessInstance processInstance = runtimeService
                .startProcessInstanceByKey("oneTaskProcess", variables);

        logger.info("Process started with ID: {}", processInstance.getId());
        return processInstance;
    }

    /**
     * Get tasks for specific assignee
     */
    public List<Task> getTasks(String assignee) {
        return taskService.createTaskQuery()
                .taskAssignee(assignee)
                .list();
    }
}