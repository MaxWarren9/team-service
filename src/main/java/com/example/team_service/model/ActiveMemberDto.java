package com.example.team_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ActiveMemberDto {
    private Long userId;
    private Long taskCount;
}