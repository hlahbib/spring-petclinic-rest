package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.mapper.OwnerMapper;
import org.springframework.samples.petclinic.mapper.PetMapper;
import org.springframework.samples.petclinic.mapper.VisitMapper;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.rest.controller.v1.OwnerRestControllerV1;
import org.springframework.samples.petclinic.rest.controller.v2.OwnerRestControllerV2;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OwnerRestControllerNotFoundTests {

    private static final int MISSING_OWNER_ID = 999;

    private static final int EXISTING_OWNER_ID = 1;

    private ClinicService clinicService;

    private OwnerMapper ownerMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        clinicService = mock(ClinicService.class);
        ownerMapper = mock(OwnerMapper.class);
        OwnerRestControllerV1 ownerRestControllerV1 = new OwnerRestControllerV1(clinicService, ownerMapper,
                mock(PetMapper.class), mock(VisitMapper.class));
        OwnerRestControllerV2 ownerRestControllerV2 = new OwnerRestControllerV2(clinicService, ownerMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(ownerRestControllerV1, ownerRestControllerV2)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/owners/999", "/api/v2/owners/999" })
    void missingOwnerThrownAsObjectRetrievalFailureReturns404(String path) throws Exception {
        given(clinicService.findOwnerById(MISSING_OWNER_ID))
            .willThrow(new ObjectRetrievalFailureException(Owner.class, MISSING_OWNER_ID));

        mockMvc.perform(get(path))
            .andExpect(status().isNotFound())
            .andExpect(content().string(""));

        verify(clinicService).findOwnerById(MISSING_OWNER_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/owners/999", "/api/v2/owners/999" })
    void missingOwnerThrownAsEmptyResultReturns404(String path) throws Exception {
        given(clinicService.findOwnerById(MISSING_OWNER_ID))
            .willThrow(new EmptyResultDataAccessException(1));

        mockMvc.perform(get(path))
            .andExpect(status().isNotFound())
            .andExpect(content().string(""));

        verify(clinicService).findOwnerById(MISSING_OWNER_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/owners/999", "/api/v2/owners/999" })
    void missingOwnerReturnedAsNullReturns404(String path) throws Exception {
        given(clinicService.findOwnerById(MISSING_OWNER_ID)).willReturn(null);

        mockMvc.perform(get(path))
            .andExpect(status().isNotFound())
            .andExpect(content().string(""));

        verify(clinicService).findOwnerById(MISSING_OWNER_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/owners/1", "/api/v2/owners/1" })
    void existingOwnerStillReturns200WithOwner(String path) throws Exception {
        Owner owner = new Owner();
        owner.setId(EXISTING_OWNER_ID);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        OwnerDto ownerDto = new OwnerDto().id(EXISTING_OWNER_ID).firstName("George").lastName("Franklin");
        given(clinicService.findOwnerById(EXISTING_OWNER_ID)).willReturn(owner);
        given(ownerMapper.toOwnerDto(owner)).willReturn(ownerDto);

        mockMvc.perform(get(path).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(EXISTING_OWNER_ID))
            .andExpect(jsonPath("$.firstName").value("George"))
            .andExpect(jsonPath("$.lastName").value("Franklin"));

        verify(clinicService).findOwnerById(EXISTING_OWNER_ID);
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/owners/999", "/api/v2/owners/999" })
    void unexpectedFailureStillReturns500(String path) throws Exception {
        given(clinicService.findOwnerById(MISSING_OWNER_ID))
            .willThrow(new IllegalStateException("database is unavailable"));

        mockMvc.perform(get(path))
            .andExpect(status().isInternalServerError());

        verify(clinicService).findOwnerById(MISSING_OWNER_ID);
    }

}
