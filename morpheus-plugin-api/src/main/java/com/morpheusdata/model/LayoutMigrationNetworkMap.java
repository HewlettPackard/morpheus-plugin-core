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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The network map of one HVM cluster in the Layout 1.3 to 2.0 migration: the {@link LayoutMigrationNetworkEntry
 * entries} the network providers returned, the Layout 2.0 names the appliance reserved per imported virtual switch,
 * the conversion state of each host, and a version.
 *
 * <p>The appliance owns the map: it builds it in the pre-check, keeps it for the run and passes it to every
 * {@code NetworkProvider.MvmLayoutMigrationFacet} operation that works on one host. It is a value class serialized
 * to JSON, not a database record.</p>
 *
 * @since 1.7.0
 */
public class LayoutMigrationNetworkMap {

	protected Long clusterId;
	protected List<LayoutMigrationNetworkEntry> entries = new ArrayList<>();
	protected Map<String, SwitchNames> switches = new LinkedHashMap<>();
	protected Map<String, HostState> hosts = new LinkedHashMap<>();
	protected Long version;

	/**
	 * The Layout 2.0 names reserved for one imported virtual switch, from the cluster's shared interface counter.
	 * The appliance records them when it reserves the counters and resolves each entry's reserved-name fields
	 * ({@code targetBacking.libvirtNetwork}, {@code targetBacking.bridge}, {@code guestNicChange.networkName}) from
	 * the entry's {@code targetBacking.virtualSwitch}.
	 */
	public static class SwitchNames {
		protected Integer counter;
		protected String bridge;
		protected String uplink;
		protected String libvirtNetwork;

		/**
		 * @return the reserved interface counter, for example {@code 1}
		 */
		public Integer getCounter() {
			return counter;
		}

		public void setCounter(Integer counter) {
			this.counter = counter;
		}

		/**
		 * @return the reserved bridge name, for example {@code hvmbr1}
		 */
		public String getBridge() {
			return bridge;
		}

		public void setBridge(String bridge) {
			this.bridge = bridge;
		}

		/**
		 * @return the reserved uplink name, for example {@code hvmup1}
		 */
		public String getUplink() {
			return uplink;
		}

		public void setUplink(String uplink) {
			this.uplink = uplink;
		}

		/**
		 * @return the reserved libvirt network name, for example {@code hvmnet1}
		 */
		public String getLibvirtNetwork() {
			return libvirtNetwork;
		}

		public void setLibvirtNetwork(String libvirtNetwork) {
			this.libvirtNetwork = libvirtNetwork;
		}
	}

	/**
	 * The migration state of one host. The appliance maintains it: it adds every host as not converted when it
	 * builds the map, sets {@code converted} after {@code realizeHostNetworks} and {@code removeLegacyHostNetworks}
	 * succeeded on that host, and publishes the updated map under a new {@link LayoutMigrationNetworkMap#getVersion()
	 * version}. Plugins read it; they do not write it.
	 */
	public static class HostState {
		protected Boolean converted;

		/**
		 * @return true once the host runs the Layout 2.0 networks
		 */
		public Boolean getConverted() {
			return converted;
		}

		public void setConverted(Boolean converted) {
			this.converted = converted;
		}
	}

	/**
	 * @return the id of the {@link ComputeServerGroup} this map belongs to
	 */
	public Long getClusterId() {
		return clusterId;
	}

	public void setClusterId(Long clusterId) {
		this.clusterId = clusterId;
	}

	public List<LayoutMigrationNetworkEntry> getEntries() {
		return entries;
	}

	public void setEntries(List<LayoutMigrationNetworkEntry> entries) {
		this.entries = entries;
	}

	/**
	 * @return the reserved names per imported virtual switch, keyed by the {@link VirtualSwitch} name
	 */
	public Map<String, SwitchNames> getSwitches() {
		return switches;
	}

	public void setSwitches(Map<String, SwitchNames> switches) {
		this.switches = switches;
	}

	/**
	 * @return the state per host, keyed by the host {@link ComputeServer} id as a string
	 */
	public Map<String, HostState> getHosts() {
		return hosts;
	}

	public void setHosts(Map<String, HostState> hosts) {
		this.hosts = hosts;
	}

	/**
	 * @return the map version; the appliance raises it on each change and the agents report the version they hold
	 */
	public Long getVersion() {
		return version;
	}

	public void setVersion(Long version) {
		this.version = version;
	}

	/**
	 * Finds the entry of a network.
	 * @param networkId the {@link Network} id
	 * @return the entry, or null when the map has none for that network
	 */
	@JsonIgnore
	public LayoutMigrationNetworkEntry findEntryByNetworkId(Long networkId) {
		if(networkId == null || entries == null) {
			return null;
		}
		for(LayoutMigrationNetworkEntry entry : entries) {
			if(networkId.equals(entry.getNetworkId())) {
				return entry;
			}
		}
		return null;
	}

	/**
	 * @param hostId the host {@link ComputeServer} id
	 * @return true when the map records the host as converted; false for an unconverted or unknown host
	 */
	@JsonIgnore
	public boolean isHostConverted(Long hostId) {
		if(hostId == null || hosts == null) {
			return false;
		}
		HostState state = hosts.get(String.valueOf(hostId));
		return state != null && Boolean.TRUE.equals(state.getConverted());
	}
}
