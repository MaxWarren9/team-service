package com.example.team_service.model;

import lombok.Data;

@Data
public class AddTeamMemberRequest {
    private Long userId;
    private Long editorId;
}
