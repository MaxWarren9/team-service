package com.example.team_service.repository.mapper;

import com.example.team_service.model.TeamMember;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TeamMemberRowMapper implements RowMapper<TeamMember> {

    @Override
    public TeamMember mapRow(ResultSet rs, int rowNum) throws SQLException {
        return TeamMember.builder()
                         .id(rs.getLong("id"))
                         .teamId(rs.getLong("team_id"))
                         .userId(rs.getLong("user_id"))
                         .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                         .build();
    }
}