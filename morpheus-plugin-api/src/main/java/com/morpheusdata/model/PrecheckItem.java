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

/** Outcome of a cluster-wide or host-specific pre-check. */
public class PrecheckItem {
	/** Stable identifier for this check. */
	protected String code;
	/** Null identifies a cluster-wide check rather than a host-specific check. */
	protected Long hostId;
	protected PrecheckOutcome outcome;
	protected String message;

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }
	/** Null for a cluster-wide check. */
	public Long getHostId() { return hostId; }
	public void setHostId(Long hostId) { this.hostId = hostId; }
	public PrecheckOutcome getOutcome() { return outcome; }
	public void setOutcome(PrecheckOutcome outcome) { this.outcome = outcome; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}
