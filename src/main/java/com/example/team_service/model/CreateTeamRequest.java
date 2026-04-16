package com.example.team_service.model;

import lombok.Data;

@Data
public class CreateTeamRequest {
    private String name;
    private Long ownerId;
    private Long editorId;
}