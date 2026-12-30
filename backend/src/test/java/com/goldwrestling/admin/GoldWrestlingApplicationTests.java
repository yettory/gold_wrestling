package com.goldwrestling.admin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 애플리케이션 컨텍스트 로딩 확인.
 * 로컬 PostgreSQL(docker compose)이 실행 중이어야 한다.
 */
@SpringBootTest
@ActiveProfiles("local")
class GoldWrestlingApplicationTests {

    @Test
    void contextLoads() {
    }
}
