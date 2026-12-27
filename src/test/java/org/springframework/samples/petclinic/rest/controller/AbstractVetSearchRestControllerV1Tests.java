/*
 * Copyright 2016-2018 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.rest.controller;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.rest.controller.v1.VetRestControllerV1;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.method.HandlerMethod;

import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the optional {@code name} filter on {@code GET /api/vets},
 * run against each persistence profile. The vets list endpoint exists in v1 only.
 */
abstract class AbstractVetSearchRestControllerV1Tests {

	@Autowired
	protected VetRestControllerV1 vetRestControllerV1;

	@Autowired
	protected ClinicService clinicService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUpMockMvc() {
		this.mockMvc = MockMvcBuilders.standaloneSetup(this.vetRestControllerV1)
			.setControllerAdvice(new ExceptionControllerAdvice())
			.build();
	}

	private ResultActions requestVets(String name) throws Exception {
		MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.get("/api/vets")
			.accept(MediaType.APPLICATION_JSON);
		if (name != null) {
			builder = builder.param("name", name);
		}
		return this.mockMvc.perform(builder);
	}

	private Method handlerOf(String name) throws Exception {
		MvcResult result = requestVets(name).andExpect(status().isOk()).andReturn();
		assertThat(result.getHandler()).isInstanceOf(HandlerMethod.class);
		return ((HandlerMethod) result.getHandler()).getMethod();
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> readVets(MvcResult result) throws Exception {
		return new ObjectMapper().readValue(result.getResponse().getContentAsString(), List.class);
	}

	private Map<String, Object> findVet(List<Map<String, Object>> vets, String firstName, String lastName) {
		return vets.stream()
			.filter(vet -> firstName.equals(vet.get("firstName")) && lastName.equals(vet.get("lastName")))
			.findFirst()
			.orElse(null);
	}

	private List<String> specialtyNames(Map<String, Object> vet) {
		List<?> specialties = (List<?>) vet.get("specialties");
		return specialties.stream()
			.map(specialty -> (String) ((Map<?, ?>) specialty).get("name"))
			.toList();
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldListAllVetsWithoutNameParameter() throws Exception {
		MvcResult result = requestVets(null).andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andReturn();
		List<Map<String, Object>> vets = readVets(result);
		assertThat(vets).hasSize(6);
		assertThat(vets).extracting(vet -> vet.get("lastName"))
			.containsExactlyInAnyOrder("Carter", "Leary", "Douglas", "Ortega", "Stevens", "Jenkins");
		assertThat(vets).allSatisfy(vet -> assertThat(vet)
			.containsOnlyKeys("id", "firstName", "lastName", "specialties"));
		assertThat(findVet(vets, "James", "Carter")).isNotNull();
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldReturnSameResponseWhenNameIsEmptyOrBlank() throws Exception {
		MvcResult fullList = requestVets(null).andExpect(status().isOk()).andReturn();
		MvcResult emptyName = requestVets("").andExpect(status().isOk()).andReturn();
		MvcResult blankName = requestVets("   ").andExpect(status().isOk()).andReturn();
		String fullBody = fullList.getResponse().getContentAsString();
		assertThat(emptyName.getResponse().getStatus()).isEqualTo(fullList.getResponse().getStatus());
		assertThat(blankName.getResponse().getStatus()).isEqualTo(fullList.getResponse().getStatus());
		assertThat(emptyName.getResponse().getContentAsString()).isEqualTo(fullBody);
		assertThat(blankName.getResponse().getContentAsString()).isEqualTo(fullBody);
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldHandleAllVetListVariantsWithOneHandler() throws Exception {
		Method withoutName = handlerOf(null);
		assertThat(handlerOf("")).isEqualTo(withoutName);
		assertThat(handlerOf("   ")).isEqualTo(withoutName);
		assertThat(handlerOf("jam")).isEqualTo(withoutName);
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldFilterByFirstNameContainingIgnoringCase() throws Exception {
		for (String term : new String[] { "jam", "Jam", "JAM", "jAm" }) {
			List<Map<String, Object>> vets = readVets(requestVets(term).andExpect(status().isOk()).andReturn());
			assertThat(vets).hasSize(1);
			Map<String, Object> james = findVet(vets, "James", "Carter");
			assertThat(james).isNotNull();
			assertThat(james).containsOnlyKeys("id", "firstName", "lastName", "specialties");
			assertThat(james.get("id")).isEqualTo(1);
			assertThat(((List<?>) james.get("specialties")).size()).isZero();
		}
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldFilterByLastNameContainingIgnoringCase() throws Exception {
		List<Map<String, Object>> byLastName = readVets(requestVets("art").andExpect(status().isOk()).andReturn());
		assertThat(byLastName).hasSize(1);
		assertThat(findVet(byLastName, "James", "Carter")).isNotNull();

		List<Map<String, Object>> byUpperCase = readVets(requestVets("DOUGLAS").andExpect(status().isOk()).andReturn());
		assertThat(byUpperCase).hasSize(1);
		Map<String, Object> douglas = findVet(byUpperCase, "Linda", "Douglas");
		assertThat(douglas).isNotNull();
		assertThat(douglas).containsOnlyKeys("id", "firstName", "lastName", "specialties");
		assertThat(specialtyNames(douglas)).containsExactlyInAnyOrder("surgery", "dentistry");
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldMatchSubstringNotOnlyPrefix() throws Exception {
		List<Map<String, Object>> vets = readVets(requestVets("mes").andExpect(status().isOk()).andReturn());
		assertThat(vets).hasSize(1);
		assertThat(findVet(vets, "James", "Carter")).isNotNull();
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldReturnVetMatchingBothNamesOnlyOnce() throws Exception {
		List<Map<String, Object>> vets = readVets(requestVets("le").andExpect(status().isOk()).andReturn());
		assertThat(vets).hasSize(1);
		Map<String, Object> helen = findVet(vets, "Helen", "Leary");
		assertThat(helen).isNotNull();
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldReturnEmptyArrayWhenNoVetMatches() throws Exception {
		requestVets("zzz").andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	@WithMockUser(roles = "VET_ADMIN")
	void shouldTreatLikeWildcardsAsLiteralCharacters() throws Exception {
		for (String term : new String[] { "%", "Jam%", "_" }) {
			requestVets(term).andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$").isEmpty());
		}
	}

	@Test
	void shouldKeepOwnerLastNamePrefixSearchUnchanged() {
		assertThat(this.clinicService.findOwnerByLastName("Dav")).hasSize(2);
		assertThat(this.clinicService.findOwnerByLastName("avis")).isEmpty();
	}

}
