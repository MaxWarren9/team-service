package com.example.team_service.repository.mapper;

import com.example.team_service.model.Team;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TeamRowMapper implements RowMapper<Team> {

    @Override
    public Team mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Team.builder()
                   .id(rs.getLong("id"))
                   .name(rs.getString("name"))
                   .ownerId(rs.getLong("owner_id"))
                   .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                   .updatedAt(
                           rs.getTimestamp("updated_at") != null
                                   ? rs.getTimestamp("updated_at").toLocalDateTime()
                                   : null
                   )
                   .build();
    }
}
