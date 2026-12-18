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

/** Verification after a requested host reboot. A successful reboot requires all three checks to be true. */
public class RebootResult {
	/** Whether the requested reboot was observed. */
	protected boolean rebootObserved;
	/** Whether the host's Morpheus agent came back online. */
	protected boolean agentOnline;
	/** Whether the host reported healthy after returning. */
	protected boolean healthy;
	/** Optional diagnostic or explanation. */
	protected String statusMessage;

	public boolean isRebootObserved() { return rebootObserved; }
	public void setRebootObserved(boolean rebootObserved) { this.rebootObserved = rebootObserved; }
	public boolean isAgentOnline() { return agentOnline; }
	public void setAgentOnline(boolean agentOnline) { this.agentOnline = agentOnline; }
	public boolean isHealthy() { return healthy; }
	public void setHealthy(boolean healthy) { this.healthy = healthy; }
	public String getStatusMessage() { return statusMessage; }
	public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
}
