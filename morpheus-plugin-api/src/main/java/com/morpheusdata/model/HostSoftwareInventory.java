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

/** Software inventory and the latest conformance verdict for one host. */
public class HostSoftwareInventory {
	protected Long hostId;
	protected Long clusterId;
	protected String baseOs;
	/** Installed OS release, or null if unknown. */
	protected String installedVersion;
	/** Running kernel version, which may differ from the installed kernel package. */
	protected String kernelVersion;
	/** Configured update channel, or null if unknown. */
	protected String channel;
	/** Distinguishes a confirmed missing channel from an unknown channel. */
	protected ChannelStatus channelStatus = ChannelStatus.UNKNOWN;
	/** Time the host reported this inventory. */
	protected Date reportedAt;
	/** Null if unavailable; an empty list means no packages were reported. */
	protected List<SoftwarePackage> packages;
	/** Profile used for the verdict; this and the following fields are set by the conformance engine. */
	protected Long osProfileId;
	protected OsConformanceState state = OsConformanceState.UNKNOWN;
	protected List<String> driftReasons;
	/** Time the conformance verdict was evaluated. */
	protected Date evaluatedAt;

	public Long getHostId() { return hostId; }
	public void setHostId(Long hostId) { this.hostId = hostId; }
	public Long getClusterId() { return clusterId; }
	public void setClusterId(Long clusterId) { this.clusterId = clusterId; }
	public String getBaseOs() { return baseOs; }
	public void setBaseOs(String baseOs) { this.baseOs = baseOs; }
	public String getInstalledVersion() { return installedVersion; }
	public void setInstalledVersion(String installedVersion) { this.installedVersion = installedVersion; }
	public String getKernelVersion() { return kernelVersion; }
	public void setKernelVersion(String kernelVersion) { this.kernelVersion = kernelVersion; }
	public String getChannel() { return channel; }
	public void setChannel(String channel) { this.channel = channel; }
	public ChannelStatus getChannelStatus() { return channelStatus; }
	public void setChannelStatus(ChannelStatus channelStatus) { this.channelStatus = channelStatus; }
	public Date getReportedAt() { return reportedAt; }
	public void setReportedAt(Date reportedAt) { this.reportedAt = reportedAt; }
	/** Null means package inventory is unavailable; an empty list means no packages were reported. */
	public List<SoftwarePackage> getPackages() { return packages; }
	public void setPackages(List<SoftwarePackage> packages) { this.packages = packages; }
	public Long getOsProfileId() { return osProfileId; }
	public void setOsProfileId(Long osProfileId) { this.osProfileId = osProfileId; }
	public OsConformanceState getState() { return state; }
	public void setState(OsConformanceState state) { this.state = state; }
	public List<String> getDriftReasons() { return driftReasons; }
	public void setDriftReasons(List<String> driftReasons) { this.driftReasons = driftReasons; }
	public Date getEvaluatedAt() { return evaluatedAt; }
	public void setEvaluatedAt(Date evaluatedAt) { this.evaluatedAt = evaluatedAt; }
}
