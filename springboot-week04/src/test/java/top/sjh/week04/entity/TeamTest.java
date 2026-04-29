package top.sjh.week04.entity;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Slf4j
class TeamTest {
    @Resource
    private Team team;


    @Test
    void testTime() {
        log.info("team: {}", team);
        assertTrue(team.getLeader().length() >= 2 && team.getLeader().length() <= 10);
        assertTrue(team.getAge() >= 30 && team.getAge() <= 60);
        assertTrue(team.getEmail().matches("^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$"));
        assertTrue(team.getPhone().matches("^[0-9]{11}$"));
        assertTrue(team.getCreateTime().isBefore(LocalDate.now()));


    }
}