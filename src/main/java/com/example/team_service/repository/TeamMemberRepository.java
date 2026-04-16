package com.example.team_service.repository;

import com.example.team_service.model.TeamMember;
import com.example.team_service.repository.mapper.TeamMemberRowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TeamMemberRepository {

    private final JdbcTemplate jdbcTemplate;
    private final TeamMemberRowMapper mapper = new TeamMemberRowMapper();
    private static final String SAVE = """
                INSERT INTO team_service.team_members(team_id, user_id, created_at)
                VALUES (?, ?, ?)
                RETURNING *
                """;
    private static final String FIND_BY_TEAM_ID = """
                SELECT * FROM team_service.team_members
                WHERE team_id = ?
                ORDER BY id
                """;
    private static final String DELETE_BY_TEAM_USER_ID = """
                DELETE FROM team_service.team_members
                WHERE team_id = ? AND user_id = ?
                """;
    private static final String EXISTS_BY_ID = """
                SELECT EXISTS(
                    SELECT 1
                    FROM team_service.team_members
                    WHERE team_id = ? AND user_id = ?
                )
                """;


    public TeamMember save(TeamMember teamMember) {

        return jdbcTemplate.queryForObject(SAVE, mapper,
                teamMember.getTeamId(),
                teamMember.getUserId(),
                teamMember.getCreatedAt()
        );
    }

    public List<TeamMember> findByTeamId(Long teamId) {
        return jdbcTemplate.query(FIND_BY_TEAM_ID, mapper, teamId);
    }

    public void deleteByTeamIdAndUserId(Long teamId, Long userId) {
        jdbcTemplate.update(DELETE_BY_TEAM_USER_ID, teamId, userId);
    }

    public boolean existsByTeamIdAndUserId(Long teamId, Long userId) {
        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(EXISTS_BY_ID, Boolean.class, teamId, userId)
        );
    }
}