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

/** Host state after entering or exiting maintenance. */
public class MaintenanceResult {
	/** Successful entry requires true; successful exit requires false. */
	protected boolean cordoned;
	/** Required and zero on successful entry; null if not checked on exit. */
	protected Integer remainingVmCount;
	/** Optional diagnostic or explanation. */
	protected String statusMessage;

	public boolean isCordoned() { return cordoned; }
	public void setCordoned(boolean cordoned) { this.cordoned = cordoned; }
	/** Required on entry; null if not checked on exit. */
	public Integer getRemainingVmCount() { return remainingVmCount; }
	public void setRemainingVmCount(Integer remainingVmCount) { this.remainingVmCount = remainingVmCount; }
	public String getStatusMessage() { return statusMessage; }
	public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
}
