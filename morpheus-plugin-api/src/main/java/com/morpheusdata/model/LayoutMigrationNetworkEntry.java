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

import java.util.ArrayList;
import java.util.List;

/**
 * One network of an HVM cluster in the Layout 1.3 to 2.0 migration network map: how the network is backed on a
 * legacy (OVS) host, how it is backed on a converted (Linux bridge) host, the change a guest NIC definition needs
 * when its VM moves to a converted host, and the blocker that stops the migration while the network has no
 * Layout 2.0 path.
 *
 * <p>Returned by {@code NetworkProvider.MvmLayoutMigrationFacet#buildNetworkMapEntries} and stored, as JSON, inside a
 * {@link LayoutMigrationNetworkMap}. It is a plain value class: it is not persisted as a database record.</p>
 *
 * <p>A Standard network entry, as the HVM network plugin returns it:</p>
 * <pre>{@code
 * {
 *   "networkId": 412, "networkName": "Compute", "networkTypeCode": "ovsPortGroup",
 *   "legacyBacking": { "kind": "ovsPortGroup", "bridge": "compute", "vlan": 220, "libvirtNetwork": "ovs-compute" },
 *   "targetBacking": { "kind": "portGroup", "virtualSwitch": "virtSwitch1", "segment": "compute",
 *                      "libvirtNetwork": "hvmnet1", "bridge": "hvmbr1", "portGroup": "Compute" },
 *   "vmXmlChange": { "networkName": "hvmnet1", "portGroup": "Compute", "removeVirtualport": true },
 *   "blocker": null
 * }
 * }</pre>
 *
 * @since 1.7.0
 */
public class LayoutMigrationNetworkEntry {

	protected Long networkId;
	protected String networkName;
	protected String networkTypeCode;
	protected LegacyBacking legacyBacking;
	protected TargetBacking targetBacking;
	protected VmXmlChange vmXmlChange;
	protected Blocker blocker;

	/**
	 * How a network is backed on a Layout 1.3 host.
	 */
	public enum LegacyBackingKind {
		/** A port group on an OVS libvirt network (Management guest NICs, Standard networks). */
		OVS_PORT_GROUP("ovsPortGroup"),
		/** A Linux VLAN interface and bridge with no host IP (Data networks). */
		LINUX_VLAN("linuxVlan"),
		/** A macvtap device on a bond VLAN (Private networks). */
		MACVTAP("macvtap"),
		/** OVS with VXLAN (Overlay networks). */
		OVS_VXLAN("ovsVxlan"),
		/** An SR-IOV virtual function. */
		SRIOV("sriov");

		private final String code;

		LegacyBackingKind(String code) {
			this.code = code;
		}

		/**
		 * @return the token used in JSON, for example {@code ovsPortGroup}
		 */
		@JsonValue
		public String getCode() {
			return code;
		}

		/**
		 * Resolves the JSON token of a kind.
		 * @param code the token, for example {@code ovsPortGroup}
		 * @return the kind
		 * @throws IllegalArgumentException when the token is not a known kind
		 */
		@JsonCreator
		public static LegacyBackingKind fromCode(String code) {
			for(LegacyBackingKind kind : values()) {
				if(kind.code.equals(code)) {
					return kind;
				}
			}
			throw new IllegalArgumentException("Unknown legacy backing kind: " + code);
		}
	}

	/**
	 * How a network is backed on a Layout 2.0 host.
	 */
	public enum TargetBackingKind {
		/** A port group on the virtual switch's libvirt network ({@code hvmnetN}). */
		PORT_GROUP("portGroup"),
		/** The bridge of a virtual switch segment, for example a data bridge {@code hvmbrN.<vlan>}. */
		SEGMENT_BRIDGE("segmentBridge"),
		/** A VLAN on the virtual switch bridge. */
		SEGMENT_VLAN("segmentVlan"),
		/** The backing does not change (SR-IOV). */
		UNCHANGED("unchanged"),
		/** The network has no Layout 2.0 path (Overlay). */
		NONE("none");

		private final String code;

		TargetBackingKind(String code) {
			this.code = code;
		}

		/**
		 * @return the token used in JSON, for example {@code portGroup}
		 */
		@JsonValue
		public String getCode() {
			return code;
		}

		/**
		 * Resolves the JSON token of a kind.
		 * @param code the token, for example {@code portGroup}
		 * @return the kind
		 * @throws IllegalArgumentException when the token is not a known kind
		 */
		@JsonCreator
		public static TargetBackingKind fromCode(String code) {
			for(TargetBackingKind kind : values()) {
				if(kind.code.equals(code)) {
					return kind;
				}
			}
			throw new IllegalArgumentException("Unknown target backing kind: " + code);
		}
	}

	/**
	 * The legacy (Layout 1.3) host backing of a network.
	 */
	public static class LegacyBacking {
		protected LegacyBackingKind kind;
		protected String bridge;
		protected Integer vlan;
		protected String libvirtNetwork;

		public LegacyBackingKind getKind() {
			return kind;
		}

		public void setKind(LegacyBackingKind kind) {
			this.kind = kind;
		}

		/**
		 * @return the OVS or Linux bridge name on the legacy host, for example {@code compute}
		 */
		public String getBridge() {
			return bridge;
		}

		public void setBridge(String bridge) {
			this.bridge = bridge;
		}

		/**
		 * @return the VLAN tag of the legacy backing, or null when untagged
		 */
		public Integer getVlan() {
			return vlan;
		}

		public void setVlan(Integer vlan) {
			this.vlan = vlan;
		}

		/**
		 * @return the legacy libvirt network name, for example {@code ovs-compute}
		 */
		public String getLibvirtNetwork() {
			return libvirtNetwork;
		}

		public void setLibvirtNetwork(String libvirtNetwork) {
			this.libvirtNetwork = libvirtNetwork;
		}
	}

	/**
	 * The Layout 2.0 host backing of a network.
	 * <p>The plugin's {@code buildNetworkMapEntries} fills the reference fields: {@code kind}, {@code virtualSwitch}
	 * (the imported switch's name), {@code segment} and {@code portGroup}, plus {@code libvirtNetwork} only where
	 * the legacy libvirt network keeps its name (Data, Private). The reserved names do not exist in phase 0: the
	 * appliance fills {@code libvirtNetwork} and {@code bridge} (for a {@code segmentBridge} target,
	 * {@code hvmbrN.<vlan>}) from the map's {@link LayoutMigrationNetworkMap#getSwitches() switches} once it has
	 * reserved the interface counters. Plugins must tolerate both fields being null.</p>
	 */
	public static class TargetBacking {
		protected TargetBackingKind kind;
		protected String virtualSwitch;
		protected String segment;
		protected String libvirtNetwork;
		protected String bridge;
		protected String portGroup;

		public TargetBackingKind getKind() {
			return kind;
		}

		public void setKind(TargetBackingKind kind) {
			this.kind = kind;
		}

		/**
		 * @return the name of the imported {@link VirtualSwitch} this network lands on
		 */
		public String getVirtualSwitch() {
			return virtualSwitch;
		}

		public void setVirtualSwitch(String virtualSwitch) {
			this.virtualSwitch = virtualSwitch;
		}

		/**
		 * @return the traffic segment of the virtual switch this network lands on
		 */
		public String getSegment() {
			return segment;
		}

		public void setSegment(String segment) {
			this.segment = segment;
		}

		/**
		 * @return the Layout 2.0 libvirt network name, for example {@code hvmnet1}
		 */
		public String getLibvirtNetwork() {
			return libvirtNetwork;
		}

		public void setLibvirtNetwork(String libvirtNetwork) {
			this.libvirtNetwork = libvirtNetwork;
		}

		/**
		 * @return the Layout 2.0 bridge name, for example {@code hvmbr1}
		 */
		public String getBridge() {
			return bridge;
		}

		public void setBridge(String bridge) {
			this.bridge = bridge;
		}

		/**
		 * @return the port group name on the libvirt network, when the kind is {@link TargetBackingKind#PORT_GROUP}
		 */
		public String getPortGroup() {
			return portGroup;
		}

		public void setPortGroup(String portGroup) {
			this.portGroup = portGroup;
		}
	}

	/**
	 * The change a guest NIC definition needs when its VM moves to a converted host. Null when a VM on this network
	 * needs no change.
	 * <p>The plugin fills {@code portGroup} and {@code removeVirtualport}. {@code networkName} is the reserved
	 * libvirt network name of the target switch ({@code hvmnetN}); the appliance fills it from the map's
	 * {@link LayoutMigrationNetworkMap#getSwitches() switches} once the counters are reserved, so it is null in
	 * the entries the plugin returns.</p>
	 */
	public static class VmXmlChange {
		protected String networkName;
		protected String portGroup;
		protected Boolean removeVirtualport;

		/**
		 * @return the libvirt network name to write into the NIC's {@code source}
		 */
		public String getNetworkName() {
			return networkName;
		}

		public void setNetworkName(String networkName) {
			this.networkName = networkName;
		}

		/**
		 * @return the port group to write into the NIC's {@code source}, or null to keep none
		 */
		public String getPortGroup() {
			return portGroup;
		}

		public void setPortGroup(String portGroup) {
			this.portGroup = portGroup;
		}

		/**
		 * @return true when the OVS {@code <virtualport type='openvswitch'/>} element must be removed
		 */
		public Boolean getRemoveVirtualport() {
			return removeVirtualport;
		}

		public void setRemoveVirtualport(Boolean removeVirtualport) {
			this.removeVirtualport = removeVirtualport;
		}
	}

	/**
	 * A reason the migration cannot start while this network is in use. Null when the network does not block.
	 */
	public static class Blocker {
		/** The network is an Overlay network, which has no Layout 2.0 path, and VMs use it. */
		public static final String CODE_OVERLAY_IN_USE = "overlayInUse";

		protected String code;
		protected String reason;
		protected List<Long> vmIds = new ArrayList<>();

		/**
		 * @return the blocker code, for example {@link #CODE_OVERLAY_IN_USE}
		 */
		public String getCode() {
			return code;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public String getReason() {
			return reason;
		}

		public void setReason(String reason) {
			this.reason = reason;
		}

		/**
		 * @return the ids of the VMs ({@link ComputeServer}) attached to the network
		 */
		public List<Long> getVmIds() {
			return vmIds;
		}

		public void setVmIds(List<Long> vmIds) {
			this.vmIds = vmIds;
		}
	}

	/**
	 * @return the id of the {@link Network}
	 */
	public Long getNetworkId() {
		return networkId;
	}

	public void setNetworkId(Long networkId) {
		this.networkId = networkId;
	}

	public String getNetworkName() {
		return networkName;
	}

	public void setNetworkName(String networkName) {
		this.networkName = networkName;
	}

	/**
	 * @return the {@link NetworkType#getCode() code} of the network's type, for example {@code ovsPortGroup} for an
	 * HVM Standard network. This is the Morpheus network type, not the backing kind: a Standard network's type code
	 * happens to equal {@link LegacyBackingKind#OVS_PORT_GROUP}'s token.
	 */
	public String getNetworkTypeCode() {
		return networkTypeCode;
	}

	public void setNetworkTypeCode(String networkTypeCode) {
		this.networkTypeCode = networkTypeCode;
	}

	public LegacyBacking getLegacyBacking() {
		return legacyBacking;
	}

	public void setLegacyBacking(LegacyBacking legacyBacking) {
		this.legacyBacking = legacyBacking;
	}

	public TargetBacking getTargetBacking() {
		return targetBacking;
	}

	public void setTargetBacking(TargetBacking targetBacking) {
		this.targetBacking = targetBacking;
	}

	public VmXmlChange getVmXmlChange() {
		return vmXmlChange;
	}

	public void setVmXmlChange(VmXmlChange vmXmlChange) {
		this.vmXmlChange = vmXmlChange;
	}

	public Blocker getBlocker() {
		return blocker;
	}

	public void setBlocker(Blocker blocker) {
		this.blocker = blocker;
	}
}
