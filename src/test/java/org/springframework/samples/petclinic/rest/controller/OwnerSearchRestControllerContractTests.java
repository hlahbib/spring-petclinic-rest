package org.springframework.samples.petclinic.rest.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.rest.controller.v1.OwnerRestControllerV1;
import org.springframework.samples.petclinic.rest.controller.v2.OwnerRestControllerV2;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.OwnerPageDto;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles({ "h2", "jdbc" })
@TestPropertySource(properties = {
		"spring.sql.init.platform=h2",
		"spring.h2.console.enabled=false"
})
class OwnerSearchRestControllerContractTests {

	@Autowired
	private OwnerRestControllerV1 ownerRestControllerV1;

	@Autowired
	private OwnerRestControllerV2 ownerRestControllerV2;

	@Test
	@WithMockUser(roles = "OWNER_ADMIN")
	void shouldSearchOwnersWithTrimmedCaseInsensitiveLastNameOnV1() {
		ResponseEntity<List<OwnerDto>> response = this.ownerRestControllerV1.listOwners(" DaV ");
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).extracting(OwnerDto::getLastName)
			.containsExactlyInAnyOrder("Davis", "Davis");
	}

	@Test
	@WithMockUser(roles = "OWNER_ADMIN")
	void shouldKeepV1ResponseFormatWhenNoOwnerMatches() {
		ResponseEntity<List<OwnerDto>> response = this.ownerRestControllerV1.listOwners("NoSuchOwner");
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(response.getBody()).isNull();
	}

	@Test
	@WithMockUser(roles = "OWNER_ADMIN")
	void shouldSearchOwnersWithTrimmedCaseInsensitiveLastNameOnV2() {
		ResponseEntity<OwnerPageDto> response = this.ownerRestControllerV2.listOwnersPage(" DaV ", 0, 20);
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getTotalElements()).isEqualTo(2);
		assertThat(response.getBody().getContent()).extracting(OwnerDto::getLastName)
			.containsExactlyInAnyOrder("Davis", "Davis");
	}

	@Test
	@WithMockUser(roles = "OWNER_ADMIN")
	void shouldReturnEmptyV2PageWhenNoOwnerMatches() {
		ResponseEntity<OwnerPageDto> response = this.ownerRestControllerV2.listOwnersPage("NoSuchOwner", 0, 20);
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getTotalElements()).isZero();
		assertThat(response.getBody().getContent()).isEmpty();
	}

}
