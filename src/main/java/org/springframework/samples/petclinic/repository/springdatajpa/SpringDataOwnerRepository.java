/*
 * Copyright 2002-2013 the original author or authors.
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
package org.springframework.samples.petclinic.repository.springdatajpa;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.repository.LastNameNormalizer;
import org.springframework.samples.petclinic.repository.OwnerRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data JPA specialization of the {@link OwnerRepository} interface
 *
 * @author Michael Isvy
 * @since 15.1.2013
 */

@Profile("spring-data-jpa")
public interface SpringDataOwnerRepository extends OwnerRepository, Repository<Owner, Integer> {

    @Override
    default Collection<Owner> findByLastName(String lastName) {
        String normalized = LastNameNormalizer.normalizeLastName(lastName);
        List<Owner> owners = new ArrayList<>();
        for (Owner owner : findAll()) {
            if (LastNameNormalizer.matchesLastName(owner.getLastName(), normalized)) {
                owners.add(owner);
            }
        }
        owners.sort(Comparator.comparing(Owner::getId));
        return owners;
    }

    @Override
    default Page<Owner> findByLastName(String lastName, Pageable pageable) {
        String normalized = LastNameNormalizer.normalizeLastName(lastName);
        List<Owner> owners = new ArrayList<>();
        for (Owner owner : findAll()) {
            if (LastNameNormalizer.matchesLastName(owner.getLastName(), normalized)) {
                owners.add(owner);
            }
        }
        owners.sort(Comparator.comparing(Owner::getId));
        int from = (int) pageable.getOffset();
        int to = Math.min(from + pageable.getPageSize(), owners.size());
        List<Owner> content = from >= owners.size() ? Collections.emptyList() : owners.subList(from, to);
        return new PageImpl<>(content, pageable, owners.size());
    }

    @Override
    @Query(
        value = "SELECT owner FROM Owner owner",
        countQuery = "SELECT COUNT(owner) FROM Owner owner")
    Page<Owner> findAll(Pageable pageable);

    @Override
    @Transactional(readOnly = true, noRollbackFor = DataRetrievalFailureException.class)
    default Owner findById(int id) {
        return findOwnerById(id)
            .orElseThrow(() -> new ObjectRetrievalFailureException(Owner.class, id));
    }

    @Query("SELECT owner FROM Owner owner left join fetch owner.pets WHERE owner.id =:id")
    Optional<Owner> findOwnerById(@Param("id") int id);
}
