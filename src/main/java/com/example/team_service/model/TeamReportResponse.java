package com.example.team_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class TeamReportResponse {
    private Long teamId;
    private String teamName;
    private String from;
    private String to;
    private int totalTasks;
    private Map<String, Long> tasksByStatus;
    private List<ActiveMemberDto> mostActiveMembers;
    private Double averageCompletionTimeHours;
}