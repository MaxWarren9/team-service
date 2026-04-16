package com.example.team_service.controller;

import com.example.team_service.model.AddTeamMemberRequest;
import com.example.team_service.model.CreateTeamRequest;
import com.example.team_service.model.TaskDto;
import com.example.team_service.model.Team;
import com.example.team_service.model.TeamMember;
import com.example.team_service.model.TeamReportResponse;
import com.example.team_service.service.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService service;

    @PostMapping
    @Operation(summary = "Создать команду")
    public Team create(@RequestBody CreateTeamRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Получить все команды")
    public List<Team> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить команду по id")
    public Team getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "Получить участников команды")
    public List<TeamMember> getMembers(@PathVariable Long id) {
        return service.getMembers(id);
    }

    @PostMapping("/{id}/members")
    @Operation(summary = "Добавить участника в команду")
    public TeamMember addMember(@PathVariable Long id,
                                @RequestBody AddTeamMemberRequest request) {
        return service.addMember(id, request);
    }

    @DeleteMapping("/{id}/members/{userId}")
    @Operation(summary = "Удалить участника из команды")
    public Map<String, Boolean> removeMember(@PathVariable Long id,
                                             @PathVariable Long userId, @RequestParam Long editorId) {
        service.removeMember(id, userId, editorId);
        return Map.of("success", true);
    }

    @GetMapping("/{id}/tasks")
    @Operation(summary = "Получить задачи команды")
    public List<TaskDto> getTasks(@PathVariable Long id) {
        return service.getTeamTasks(id);
    }

    @GetMapping("/{id}/report")
    @Operation(summary = "Получить отчет по команде")
    public TeamReportResponse getReport(@PathVariable Long id,
                                        @RequestParam String from,
                                        @RequestParam String to) {
        return service.getReport(id, from, to);
    }
}
