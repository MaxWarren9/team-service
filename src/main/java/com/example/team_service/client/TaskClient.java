package com.example.team_service.client;

import com.example.team_service.exceptions.TeamException;
import com.example.team_service.model.TaskDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TaskClient {

    private final RestTemplate restTemplate;

    @Value("${integration.task-service.url}")
    private String taskServiceUrl;

    public List<TaskDto> getTasksByTeamId(Long teamId) {
        try {
            TaskDto[] response = restTemplate.getForObject(
                    taskServiceUrl + "/tasks?teamId=" + teamId,
                    TaskDto[].class
            );

            return response == null
                    ? List.of()
                    : Arrays.asList(response);
        } catch (Exception ex) {
            throw new TeamException("Task service is unavailable", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
