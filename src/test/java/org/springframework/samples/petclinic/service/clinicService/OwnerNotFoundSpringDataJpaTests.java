package org.springframework.samples.petclinic.service.clinicService;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles({ "hsqldb", "spring-data-jpa" })
@TestPropertySource(properties = { "spring.sql.init.platform=hsqldb" })
class OwnerNotFoundSpringDataJpaTests extends AbstractOwnerNotFoundStorageTests {

}
