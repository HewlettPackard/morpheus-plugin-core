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

import java.util.Date;
import java.util.List;

/** Conformance of one host against its cluster's desired OS profile. */
public class ConformanceResult {
	protected OsConformanceState state;
	/** Installed OS release, or null if unknown. */
	protected String installedVersion;
	/** Resolved desired release, or null if unknown. */
	protected String targetVersion;
	/** Assessment time; copied to the inventory's evaluatedAt by the conformance engine. */
	protected Date checkedAt;
	/** Reasons the host differs from its desired state. */
	protected List<String> driftReasons;
	/** Optional diagnostic or explanation. */
	protected String statusMessage;

	public OsConformanceState getState() { return state; }
	public void setState(OsConformanceState state) { this.state = state; }
	public String getInstalledVersion() { return installedVersion; }
	public void setInstalledVersion(String installedVersion) { this.installedVersion = installedVersion; }
	public String getTargetVersion() { return targetVersion; }
	public void setTargetVersion(String targetVersion) { this.targetVersion = targetVersion; }
	public Date getCheckedAt() { return checkedAt; }
	public void setCheckedAt(Date checkedAt) { this.checkedAt = checkedAt; }
	public List<String> getDriftReasons() { return driftReasons; }
	public void setDriftReasons(List<String> driftReasons) { this.driftReasons = driftReasons; }
	public String getStatusMessage() { return statusMessage; }
	public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
}
