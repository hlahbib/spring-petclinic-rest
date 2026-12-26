/*
 * Copyright 2002-2017 the original author or authors.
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
package org.springframework.samples.petclinic.repository;

import java.util.Locale;

/**
 * Normalization helpers for owner last name searches.
 */
public final class LastNameNormalizer {

	private LastNameNormalizer() {
	}

	public static String normalizeLastName(String lastName) {
		if (lastName == null) {
			return "";
		}
		return lastName.trim().toLowerCase(Locale.ROOT);
	}

	public static boolean matchesLastName(String ownerLastName, String normalizedLastName) {
		if (normalizedLastName.isEmpty()) {
			return true;
		}
		return ownerLastName != null
				&& ownerLastName.toLowerCase(Locale.ROOT).startsWith(normalizedLastName);
	}

}
