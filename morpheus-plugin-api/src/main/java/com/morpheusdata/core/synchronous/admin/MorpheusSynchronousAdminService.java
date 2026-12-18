/*
 *  Copyright 2024 Morpheus Data, LLC.
 *
 * Licensed under the PLUGIN CORE SOURCE LICENSE (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://raw.githubusercontent.com/gomorpheus/morpheus-plugin-core/v1.0.x/LICENSE
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.morpheusdata.core.synchronous.admin;

public interface MorpheusSynchronousAdminService {

	MorpheusSynchronousUserService getUser();

	MorpheusSynchronousApplianceService getAppliance();

	MorpheusSynchronousAuditLogService getAuditLog();

	MorpheusSynchronousApplianceHealthService getHealth();

	/**
	 * Returns the Appliance License Service for querying and managing the appliance license synchronously.
	 * @return an instance of the implementation of the {@link MorpheusSynchronousApplianceLicenseService}
	 */
	MorpheusSynchronousApplianceLicenseService getLicense();

	MorpheusSynchronousPluginService getPlugin();

	MorpheusSynchronousPackageService getPackage();

	/**
	 * Returns the Account Service for read-only tenant lookups synchronously.
	 * @return an instance of the implementation of the {@link MorpheusSynchronousAccountService}
	 * @throws UnsupportedOperationException if the appliance does not provide this service
	 * @since 1.7.0
	 */
	default MorpheusSynchronousAccountService getAccount() {
		throw new UnsupportedOperationException("Account service is not available on this appliance");
	}
}
