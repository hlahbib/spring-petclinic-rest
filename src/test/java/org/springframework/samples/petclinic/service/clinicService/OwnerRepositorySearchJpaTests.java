package org.springframework.samples.petclinic.service.clinicService;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({ "jpa", "hsqldb" })
class OwnerRepositorySearchJpaTests extends AbstractOwnerRepositorySearchNormalizationTests {

}
