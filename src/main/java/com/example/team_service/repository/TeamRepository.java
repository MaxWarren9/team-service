package com.example.team_service.repository;

import com.example.team_service.model.Team;
import com.example.team_service.repository.mapper.TeamRowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TeamRepository {

    private final JdbcTemplate jdbcTemplate;
    private final TeamRowMapper mapper = new TeamRowMapper();
    private static final String SAVE = """
            INSERT INTO team_service.teams(name, owner_id, created_at)
            VALUES (?, ?, ?)
            RETURNING *
            """;
    private static final String FIND_BY_ID = """
            SELECT * FROM team_service.teams
            WHERE id = ?
            """;
    private static final String FIND_ALL = """
            SELECT * FROM team_service.teams
            ORDER BY id
            """;

    public Team save(Team team) {
        return jdbcTemplate.queryForObject(SAVE, mapper,
                team.getName(),
                team.getOwnerId(),
                team.getCreatedAt()
        );
    }

    public Optional<Team> findById(Long id) {
        return jdbcTemplate.query(FIND_BY_ID, mapper, id)
                           .stream()
                           .findFirst();
    }

    public List<Team> findAll() {
        return jdbcTemplate.query(FIND_ALL, mapper);
    }
}
