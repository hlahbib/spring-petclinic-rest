package org.springframework.samples.petclinic.service.clinicService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.repository.OwnerRepository;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.rest.controller.v1.OwnerRestControllerV1;
import org.springframework.samples.petclinic.rest.controller.v2.OwnerRestControllerV2;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

abstract class AbstractOwnerNotFoundStorageTests {

    private static final int EXISTING_OWNER_ID = 1;

    private static final int MISSING_OWNER_ID = 999;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private ClinicService clinicService;

    @Autowired
    private OwnerRestControllerV1 ownerRestControllerV1;

    @Autowired
    private OwnerRestControllerV2 ownerRestControllerV2;

    private MockMvc mockMvc;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(ownerRestControllerV1, ownerRestControllerV2)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
    }

    @Test
    void ownerRepositoryFindByIdReturnsExistingOwner() {
        Owner owner = ownerRepository.findById(EXISTING_OWNER_ID);
        assertThat(owner).isNotNull();
        assertThat(owner.getFirstName()).isEqualTo("George");
        assertThat(owner.getLastName()).isEqualTo("Franklin");
    }

    @Test
    void ownerRepositoryFindByIdSignalsMissingOwnerWithDataRetrievalFailure() {
        assertThatThrownBy(() -> ownerRepository.findById(MISSING_OWNER_ID))
            .isInstanceOf(DataRetrievalFailureException.class);
    }

    @Test
    void clinicServiceFindOwnerByIdReturnsNullForMissingOwner() {
        assertThat(clinicService.findOwnerById(MISSING_OWNER_ID)).isNull();
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void v1ExistingOwnerReturns200() throws Exception {
        mockMvc.perform(get("/api/owners/" + EXISTING_OWNER_ID).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(EXISTING_OWNER_ID))
            .andExpect(jsonPath("$.firstName").value("George"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void v1MissingOwnerReturns404() throws Exception {
        mockMvc.perform(get("/api/owners/" + MISSING_OWNER_ID).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(content().string(""));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void v2ExistingOwnerReturns200() throws Exception {
        mockMvc.perform(get("/api/v2/owners/" + EXISTING_OWNER_ID).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(EXISTING_OWNER_ID))
            .andExpect(jsonPath("$.firstName").value("George"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void v2MissingOwnerReturns404() throws Exception {
        mockMvc.perform(get("/api/v2/owners/" + MISSING_OWNER_ID).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(content().string(""));
    }

}
