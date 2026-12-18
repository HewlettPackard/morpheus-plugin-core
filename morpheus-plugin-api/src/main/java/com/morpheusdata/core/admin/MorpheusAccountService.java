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

package com.morpheusdata.core.admin;

import com.morpheusdata.core.MorpheusDataQueryService;
import com.morpheusdata.model.Account;

/**
 * Provides read-only query access to tenant {@link Account} records asynchronously (reactive).
 * Credential fields (api key, master password, master key, config) are never returned.
 * <p>
 * When the {@link com.morpheusdata.core.data.DataQuery} carries a user or account, results are scoped to it:
 * a master tenant sees every tenant, a subtenant sees only itself. A query with neither returns no tenants, so
 * {@code list()} with no arguments is always empty. Lookups by id ({@code get}, {@code listById}) are not scoped, matching
 * the other plugin data services. Plugins acting on behalf of an integration should pass the integration's account, for
 * example {@code new DataQuery(integration.account)}.
 * <p>
 * The only accepted query parameters are {@code mode} ({@code query} or {@code count}) and {@code isExport}; any other
 * parameter, a {@code group(...)} or {@code stats(...)} phrase, or a filter, sort or projection on a credential field
 * throws {@link IllegalArgumentException}.
 *
 * <p><strong>Example (Groovy):</strong></p>
 * <pre>{@code
 * Account tenant = morpheusContext.async.admin.account.find(
 *     new DataQuery(integration.account).withFilter('subdomain', 'acme')).blockingGet()
 * }</pre>
 *
 * @since 1.7.0
 */
public interface MorpheusAccountService extends MorpheusDataQueryService<Account> {
}
