package org.springframework.samples.petclinic.service.clinicService;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.repository.OwnerRepository;

import static org.assertj.core.api.Assertions.assertThat;

abstract class AbstractOwnerRepositorySearchNormalizationTests {

	@Autowired
	protected OwnerRepository ownerRepository;

	private List<Integer> ids(Collection<Owner> owners) {
		return owners.stream().map(Owner::getId).sorted().toList();
	}

	@Test
	void shouldSearchOwnersByLastNameIgnoringCase() {
		assertThat(ids(this.ownerRepository.findByLastName("dav"))).containsExactly(2, 4);
		assertThat(ids(this.ownerRepository.findByLastName("DAV"))).containsExactly(2, 4);
		assertThat(ids(this.ownerRepository.findByLastName("DaV"))).containsExactly(2, 4);
	}

	@Test
	void shouldTrimLastNameBeforeSearching() {
		assertThat(ids(this.ownerRepository.findByLastName(" Davis "))).containsExactly(2, 4);
		assertThat(ids(this.ownerRepository.findByLastName("  dav  "))).containsExactly(2, 4);
	}

	@Test
	void shouldReturnAllOwnersForEmptyOrBlankLastName() {
		assertThat(ids(this.ownerRepository.findByLastName(""))).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
		assertThat(ids(this.ownerRepository.findByLastName("   "))).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
	}

	@Test
	void shouldReturnAllOwnersForNullLastName() {
		assertThat(ids(this.ownerRepository.findByLastName(null))).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
	}

	@Test
	void shouldReturnEmptyListWhenNoOwnerMatches() {
		assertThat(this.ownerRepository.findByLastName("Zzz")).isEmpty();
	}

	@Test
	void shouldApplySameNormalizationToPaginatedSearch() {
		Page<Owner> firstPage = this.ownerRepository.findByLastName(" dav ",
				PageRequest.of(0, 1, Sort.by("id")));
		assertThat(firstPage.getTotalElements()).isEqualTo(2);
		assertThat(firstPage.getTotalPages()).isEqualTo(2);
		assertThat(firstPage.getContent()).extracting(Owner::getId).containsExactly(2);

		Page<Owner> secondPage = this.ownerRepository.findByLastName("DAV",
				PageRequest.of(1, 1, Sort.by("id")));
		assertThat(secondPage.getTotalElements()).isEqualTo(2);
		assertThat(secondPage.getContent()).extracting(Owner::getId).containsExactly(4);
	}

	@Test
	void shouldReturnAllOwnersForBlankLastNameInPaginatedSearch() {
		Page<Owner> page = this.ownerRepository.findByLastName("   ",
				PageRequest.of(0, 3, Sort.by("id")));
		assertThat(page.getTotalElements()).isEqualTo(10);
		assertThat(page.getTotalPages()).isEqualTo(4);
		assertThat(page.getContent()).extracting(Owner::getId).containsExactly(1, 2, 3);
	}

	@Test
	void shouldReturnEmptyPageWhenNoOwnerMatches() {
		Page<Owner> page = this.ownerRepository.findByLastName("Zzz",
				PageRequest.of(0, 3, Sort.by("id")));
		assertThat(page.getTotalElements()).isZero();
		assertThat(page.getContent()).isEmpty();
	}

}
