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

    public TeamMember save(TeamMember teamMember) {
        String sql = """
                INSERT INTO team_service.team_members(team_id, user_id, created_at)
                VALUES (?, ?, ?)
                RETURNING *
                """;

        return jdbcTemplate.queryForObject(sql, mapper,
                teamMember.getTeamId(),
                teamMember.getUserId(),
                teamMember.getCreatedAt()
        );
    }

    public List<TeamMember> findByTeamId(Long teamId) {
        String sql = """
                SELECT * FROM team_service.team_members
                WHERE team_id = ?
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, mapper, teamId);
    }

    public void deleteByTeamIdAndUserId(Long teamId, Long userId) {
        String sql = """
                DELETE FROM team_service.team_members
                WHERE team_id = ? AND user_id = ?
                """;

        jdbcTemplate.update(sql, teamId, userId);
    }

    public boolean existsByTeamIdAndUserId(Long teamId, Long userId) {
        String sql = """
                SELECT EXISTS(
                    SELECT 1
                    FROM team_service.team_members
                    WHERE team_id = ? AND user_id = ?
                )
                """;

        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(sql, Boolean.class, teamId, userId)
        );
    }
}