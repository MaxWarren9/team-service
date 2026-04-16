package com.example.team_service.service;

import com.example.team_service.client.TaskClient;
import com.example.team_service.client.UserClient;
import com.example.team_service.exceptions.TeamException;
import com.example.team_service.model.ActiveMemberDto;
import com.example.team_service.model.AddTeamMemberRequest;
import com.example.team_service.model.CreateTeamRequest;
import com.example.team_service.model.TaskDto;
import com.example.team_service.model.Team;
import com.example.team_service.model.TeamMember;
import com.example.team_service.model.TeamReportResponse;
import com.example.team_service.repository.TeamMemberRepository;
import com.example.team_service.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserClient userClient;
    private final TaskClient taskClient;

    public Team create(CreateTeamRequest request) {
        validateCreateRequest(request);

        userClient.validateManager(
                request.getEditorId(),
                "Only MANAGER can create team"
        );

        userClient.validateManager(
                request.getOwnerId(),
                "Only MANAGER can be team owner"
        );

        Team team = Team.builder()
                        .name(request.getName())
                        .ownerId(request.getOwnerId())
                        .createdAt(LocalDateTime.now())
                        .build();

        Team saved = teamRepository.save(team);

        if (!teamMemberRepository.existsByTeamIdAndUserId(saved.getId(), request.getOwnerId())) {
            teamMemberRepository.save(
                    TeamMember.builder()
                              .teamId(saved.getId())
                              .userId(request.getOwnerId())
                              .createdAt(LocalDateTime.now())
                              .build()
            );
        }

        return saved;
    }

    public Team getById(Long id) {
        return teamRepository.findById(id)
                             .orElseThrow(() -> new TeamException("Team not found", HttpStatus.NOT_FOUND));
    }

    public List<Team> getAll() {
        return teamRepository.findAll();
    }

    public List<TeamMember> getMembers(Long teamId) {
        getById(teamId);
        return teamMemberRepository.findByTeamId(teamId);
    }

    public TeamMember addMember(Long teamId, AddTeamMemberRequest request) {
        getById(teamId);

        if (request.getUserId() == null) {
            throw new TeamException("User id is required", HttpStatus.BAD_REQUEST);
        }

        if (request.getEditorId() == null) {
            throw new TeamException("Editor id is required", HttpStatus.BAD_REQUEST);
        }

        userClient.validateManager(
                request.getEditorId(),
                "Only MANAGER can edit team members"
        );

        userClient.getUserById(request.getUserId());

        if (teamMemberRepository.existsByTeamIdAndUserId(teamId, request.getUserId())) {
            throw new TeamException("User is already a member of this team", HttpStatus.BAD_REQUEST);
        }

        return teamMemberRepository.save(
                TeamMember.builder()
                          .teamId(teamId)
                          .userId(request.getUserId())
                          .createdAt(LocalDateTime.now())
                          .build()
        );
    }

    public void removeMember(Long teamId, Long userId, Long editorId) {
        Team team = getById(teamId);

        if (editorId == null) {
            throw new TeamException("Editor id is required", HttpStatus.BAD_REQUEST);
        }

        userClient.validateManager(
                editorId,
                "Only MANAGER can edit team members"
        );

        if (team.getOwnerId()
                .equals(userId)) {
            throw new TeamException("Cannot remove team owner", HttpStatus.BAD_REQUEST);
        }

        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new TeamException("User is not a member of this team", HttpStatus.NOT_FOUND);
        }


        teamMemberRepository.deleteByTeamIdAndUserId(teamId, userId);
    }

    public List<TaskDto> getTeamTasks(Long teamId) {
        getById(teamId);
        return taskClient.getTasksByTeamId(teamId);
    }

    public TeamReportResponse getReport(Long teamId, String from, String to) {
        Team team = getById(teamId);

        LocalDateTime fromDate = LocalDate.parse(from)
                                          .atStartOfDay();
        LocalDateTime toDate = LocalDate.parse(to)
                                        .atTime(23, 59, 59);

        List<TaskDto> tasks = taskClient.getTasksByTeamId(teamId);

        List<TaskDto> filteredTasks = tasks.stream()
                                           .filter(task -> {
                                               LocalDateTime createdAt = task.getCreatedAt();
                                               return createdAt != null
                                                      && !createdAt.isBefore(fromDate)
                                                      && !createdAt.isAfter(toDate);
                                           })
                                           .toList();

        int totalTasks = filteredTasks.size();

        Map<String, Long> tasksByStatus = filteredTasks.stream()
                                                       .collect(java.util.stream.Collectors.groupingBy(
                                                               TaskDto::getStatus,
                                                               java.util.stream.Collectors.counting()
                                                       ));

        Map<Long, Long> tasksByUser = filteredTasks.stream()
                                                   .filter(task -> task.getAssignee() != null)
                                                   .collect(java.util.stream.Collectors.groupingBy(
                                                           TaskDto::getAssignee,
                                                           java.util.stream.Collectors.counting()
                                                   ));

        List<ActiveMemberDto> mostActiveMembers = tasksByUser.entrySet()
                                                             .stream()
                                                             .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                                                             .limit(5)
                                                             .map(entry -> new ActiveMemberDto(entry.getKey(), entry.getValue()))
                                                             .toList();

        Double averageCompletionTimeHours = filteredTasks.stream()
                                                         .filter(task -> task.getCompletedAt() != null && task.getCreatedAt() != null)
                                                         .mapToLong(task -> java.time.Duration.between(task.getCreatedAt(), task.getCompletedAt())
                                                                                              .toHours())
                                                         .average()
                                                         .orElse(0.0);

        return TeamReportResponse.builder()
                                 .teamId(team.getId())
                                 .teamName(team.getName())
                                 .from(from)
                                 .to(to)
                                 .totalTasks(totalTasks)
                                 .tasksByStatus(tasksByStatus)
                                 .mostActiveMembers(mostActiveMembers)
                                 .averageCompletionTimeHours(averageCompletionTimeHours)
                                 .build();
    }

    private void validateCreateRequest(CreateTeamRequest request) {
        if (request.getName() == null || request.getName()
                                                .isBlank()) {
            throw new TeamException("Team name is required", HttpStatus.BAD_REQUEST);
        }

        if (request.getOwnerId() == null) {
            throw new TeamException("Owner id is required", HttpStatus.BAD_REQUEST);
        }
    }

}