/*
 *  Copyright 2026 Morpheus Data, LLC.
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
 * One failed finding of {@code NetworkProvider.MvmLayout2MigrationFacet#verifyHostNetworks}: what is wrong on the
 * host, with the detail and the fix. A host passes when the operation returns no finding; any finding fails the
 * host's post-check item, and the appliance records it on the post-check report.
 *
 * @since 1.7.0
 */
public class LayoutMigrationCheckResult {

	/** A libvirt network the map names does not exist or is not active on the host. */
	public static final String CODE_NETWORK_MISSING = "networkMissing";
	/** A libvirt network exists but sits on a different bridge than the map names. */
	public static final String CODE_NETWORK_ON_WRONG_BRIDGE = "networkOnWrongBridge";
	/** A libvirt network on the host still references an OVS bridge. */
	public static final String CODE_LEGACY_NETWORK_PRESENT = "legacyNetworkPresent";

	protected String code;
	protected Long hostId;
	protected String detail;
	protected String fix;

	public LayoutMigrationCheckResult() {
	}

	public LayoutMigrationCheckResult(String code, Long hostId, String detail, String fix) {
		this.code = code;
		this.hostId = hostId;
		this.detail = detail;
		this.fix = fix;
	}

	/**
	 * @return the check code, for example {@link #CODE_NETWORK_MISSING}
	 */
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	/**
	 * @return the id of the host {@link ComputeServer} the finding is about
	 */
	public Long getHostId() {
		return hostId;
	}

	public void setHostId(Long hostId) {
		this.hostId = hostId;
	}

	/**
	 * @return what was found, for example {@code hvmnet1 is on bridge compute, expected hvmbr1}
	 */
	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	/**
	 * @return how the operator fixes it, or null when the appliance repairs it on the next run
	 */
	public String getFix() {
		return fix;
	}

	public void setFix(String fix) {
		this.fix = fix;
	}
}
