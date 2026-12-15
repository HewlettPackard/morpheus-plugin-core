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

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

/**
 * The outcome of {@code NetworkProvider.MvmLayoutMigrationFacet#realizeHostNetworks} or
 * {@code removeLegacyHostNetworks} on one host: the libvirt networks created, kept, removed and failed. The
 * appliance writes it to the host network step's process event. It is a value class serialized to JSON.
 *
 * <p>A host network step result on a host with one Management, one Compute and one Data network:</p>
 * <pre>{@code
 * { "created": ["hvmnet0", "hvmnet1"], "kept": ["data-storage"], "removed": ["ovs-mgmt", "ovs-compute"], "failed": [] }
 * }</pre>
 * <p>A failure: {@code { "created": ["hvmnet0"], "failed": [{ "name": "hvmnet1", "reason": "bridge hvmbr1 not found" }] }}</p>
 *
 * @since 1.7.0
 */
public class LayoutMigrationHostResult {

	protected List<String> created = new ArrayList<>();
	protected List<String> kept = new ArrayList<>();
	protected List<String> removed = new ArrayList<>();
	protected List<Failure> failed = new ArrayList<>();

	/**
	 * One libvirt network that could not be created or removed, with the reason.
	 */
	public static class Failure {
		protected String name;
		protected String reason;

		public Failure() {
		}

		public Failure(String name, String reason) {
			this.name = name;
			this.reason = reason;
		}

		/**
		 * @return the libvirt network name
		 */
		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getReason() {
			return reason;
		}

		public void setReason(String reason) {
			this.reason = reason;
		}
	}

	/**
	 * @return the libvirt networks defined and started by this call
	 */
	public List<String> getCreated() {
		return created;
	}

	public void setCreated(List<String> created) {
		this.created = created;
	}

	/**
	 * @return the libvirt networks that already matched the map and were left as they were
	 */
	public List<String> getKept() {
		return kept;
	}

	public void setKept(List<String> kept) {
		this.kept = kept;
	}

	/**
	 * @return the legacy libvirt networks undefined by this call
	 */
	public List<String> getRemoved() {
		return removed;
	}

	public void setRemoved(List<String> removed) {
		this.removed = removed;
	}

	/**
	 * @return the libvirt networks that could not be created or removed, each with a reason
	 */
	public List<Failure> getFailed() {
		return failed;
	}

	public void setFailed(List<Failure> failed) {
		this.failed = failed;
	}

	/**
	 * @return true when at least one network failed
	 */
	@JsonIgnore
	public boolean hasFailures() {
		return failed != null && !failed.isEmpty();
	}
}
