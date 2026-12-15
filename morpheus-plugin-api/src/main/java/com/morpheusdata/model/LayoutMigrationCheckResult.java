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

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * One finding of {@code NetworkProvider.MvmLayoutMigrationFacet#verifyHostNetworks}: a graded check result with the
 * host, the detail and the fix. The appliance shows it in the pre-check dialog and the post-checks. It is a plain
 * value class.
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
	protected Status status;
	protected Long hostId;
	protected String detail;
	protected String fix;

	/**
	 * The grade of a check result. The grade is carried per finding rather than derived from the code: the
	 * plugin that made the finding decides it, so the same code can be a blocker on one host and a warning on
	 * another (for example a legacy network that is still defined but inactive and unused), and the appliance
	 * does not need to know every plugin's codes to grade a result.
	 */
	public enum Status {
		/** The check passed. */
		PASS("pass"),
		/** The migration cannot continue until this is fixed. */
		BLOCKER("blocker"),
		/** The migration can continue; the operator should know. */
		WARNING("warning"),
		/** For information only. */
		INFO("info");

		private final String code;

		Status(String code) {
			this.code = code;
		}

		/**
		 * @return the token used in JSON, for example {@code blocker}
		 */
		@JsonValue
		public String getCode() {
			return code;
		}

		/**
		 * Resolves the JSON token of a status.
		 * @param code the token, for example {@code blocker}
		 * @return the status
		 * @throws IllegalArgumentException when the token is not a known status
		 */
		@JsonCreator
		public static Status fromCode(String code) {
			for(Status status : values()) {
				if(status.code.equals(code)) {
					return status;
				}
			}
			throw new IllegalArgumentException("Unknown check status: " + code);
		}
	}

	public LayoutMigrationCheckResult() {
	}

	public LayoutMigrationCheckResult(String code, Status status, Long hostId, String detail, String fix) {
		this.code = code;
		this.status = status;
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

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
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
