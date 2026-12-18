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

/**
 * Public API projection of a cluster's desired OS state. Persistence and lifecycle
 * ownership remain with Morpheus; providers receive this value for conformance
 * checks and strategy selection.
 */
public class OsProfile {
	protected Long id;
	protected String code;
	protected String name;
	/** The cluster whose hosts are evaluated against this profile. */
	protected ComputeServerGroup cluster;
	/** Base operating system, for example {@code ubuntu-24.04}. */
	protected String baseOs;
	/** Update repository channel tracked by the cluster. */
	protected String targetChannel;
	/** Pinned release label; null means track the head of the channel. */
	protected String targetVersion;
	/** Desired firmware baseline, or null when no firmware provider is registered. */
	protected FirmwareBaseline firmwareBaseline;
	/** Whether updates apply without an operator starting them. */
	protected Boolean autoUpdate = false;
	protected MaintenanceWindow maintenanceWindow;
	protected UpdateStrategy updateStrategy;

	public enum UpdateMode { ROLLING, PARALLEL }
	public enum FailureAction { PAUSE, CONTINUE }
	public enum RebootPolicy { IF_REQUIRED, ALWAYS, NEVER }

	public static class MaintenanceWindow {
		protected String dayOfWeek;
		protected Integer startHour;
		protected Integer maxDurationHours;

		public String getDayOfWeek() { return dayOfWeek; }
		public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
		public Integer getStartHour() { return startHour; }
		public void setStartHour(Integer startHour) { this.startHour = startHour; }
		public Integer getMaxDurationHours() { return maxDurationHours; }
		public void setMaxDurationHours(Integer maxDurationHours) { this.maxDurationHours = maxDurationHours; }
	}

	public static class UpdateStrategy {
		/** How hosts are sequenced; defaults to a rolling update of one host at a time. */
		protected UpdateMode mode = UpdateMode.ROLLING;
		protected Integer maxConcurrent = 1;
		/** What happens after a host failure; defaults to the safer pause behavior. */
		protected FailureAction failureAction = FailureAction.PAUSE;
		protected RebootPolicy rebootPolicy = RebootPolicy.IF_REQUIRED;

		public UpdateMode getMode() { return mode; }
		public void setMode(UpdateMode mode) { this.mode = mode; }
		public Integer getMaxConcurrent() { return maxConcurrent; }
		public void setMaxConcurrent(Integer maxConcurrent) { this.maxConcurrent = maxConcurrent; }
		public FailureAction getFailureAction() { return failureAction; }
		public void setFailureAction(FailureAction failureAction) { this.failureAction = failureAction; }
		public RebootPolicy getRebootPolicy() { return rebootPolicy; }
		public void setRebootPolicy(RebootPolicy rebootPolicy) { this.rebootPolicy = rebootPolicy; }
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public ComputeServerGroup getCluster() { return cluster; }
	public void setCluster(ComputeServerGroup cluster) { this.cluster = cluster; }
	public String getBaseOs() { return baseOs; }
	public void setBaseOs(String baseOs) { this.baseOs = baseOs; }
	public String getTargetChannel() { return targetChannel; }
	public void setTargetChannel(String targetChannel) { this.targetChannel = targetChannel; }
	public String getTargetVersion() { return targetVersion; }
	public void setTargetVersion(String targetVersion) { this.targetVersion = targetVersion; }
	public FirmwareBaseline getFirmwareBaseline() { return firmwareBaseline; }
	public void setFirmwareBaseline(FirmwareBaseline firmwareBaseline) { this.firmwareBaseline = firmwareBaseline; }
	public Boolean getAutoUpdate() { return autoUpdate; }
	public void setAutoUpdate(Boolean autoUpdate) { this.autoUpdate = autoUpdate; }
	public MaintenanceWindow getMaintenanceWindow() { return maintenanceWindow; }
	public void setMaintenanceWindow(MaintenanceWindow maintenanceWindow) { this.maintenanceWindow = maintenanceWindow; }
	public UpdateStrategy getUpdateStrategy() { return updateStrategy; }
	public void setUpdateStrategy(UpdateStrategy updateStrategy) { this.updateStrategy = updateStrategy; }
}
