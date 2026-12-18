/*
 *  Copyright 2026 HPE Development Company, L.P.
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

package com.morpheusdata.model;

import java.util.List;

/** Results of all cluster and selected-host checks for one pre-check run. */
public class PrecheckReport {
	/** Include applicable cluster checks and checks for every selected host; missing required checks are not passes. */
	protected List<PrecheckItem> checks;

	public List<PrecheckItem> getChecks() { return checks; }
	public void setChecks(List<PrecheckItem> checks) { this.checks = checks; }
}
