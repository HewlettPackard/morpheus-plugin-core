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
 * One network of an HVM cluster in the Layout 1.3 to 2.0 migration network map: how the network is backed on a
 * legacy (OVS) host, how it is backed on a converted (Linux bridge) host, the change a guest NIC definition needs
 * when its VM moves to a converted host, and the blocker that stops the migration while the network has no
 * Layout 2.0 path.
 *
 * <p>Returned by {@code NetworkProvider.MvmLayoutMigrationFacet#buildNetworkMapEntries} and carried, as JSON, inside a
 * {@link LayoutMigrationNetworkMap}. It is a value class serialized to JSON, not a database record.</p>
 *
 * <p>A Standard network entry as it sits in the map once the appliance has reserved the switch's names. The plugin
 * returns the same entry with {@code targetBacking.libvirtNetwork}, {@code targetBacking.bridge} and
 * {@code guestNicChange.networkName} null; the appliance fills those three from the map's switches:</p>
 * <pre>{@code
 * {
 *   "networkId": 412, "networkName": "Compute", "networkTypeCode": "ovsPortGroup",
 *   "legacyBacking": { "kind": "ovsPortGroup", "bridge": "compute", "vlan": 220, "libvirtNetwork": "ovs-compute" },
 *   "targetBacking": { "kind": "portGroup", "virtualSwitch": "virtSwitch1", "segment": "compute",
 *                      "libvirtNetwork": "hvmnet1", "bridge": "hvmbr1", "portGroup": "Compute" },
 *   "guestNicChange": { "networkName": "hvmnet1", "portGroup": "Compute", "removeVirtualPort": true },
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
	protected GuestNicChange guestNicChange;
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
	 * (the imported switch's name), {@code segment} and {@code portGroup}, plus {@code libvirtNetwork} where the
	 * legacy libvirt network keeps its name (Data, Private). The reserved names ({@code hvmnetN}, {@code hvmbrN})
	 * do not exist when the entries are built: for every other kind the appliance fills {@code libvirtNetwork} and
	 * {@code bridge} (for a {@code segmentBridge} target, {@code hvmbrN.<vlan>}) from the map's
	 * {@link LayoutMigrationNetworkMap#getSwitches() switches} once it has reserved the interface counters, and
	 * ignores any value the plugin returned in them. Plugins must tolerate both fields being null.</p>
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
	 * The change a guest NIC definition needs when its VM moves to a converted host: the libvirt network and port
	 * group the NIC's source must point at, and whether its OVS virtual port binding must go. Null when a VM on
	 * this network needs no change. How the change is applied to the guest definition is up to the component
	 * that applies it (the VM rename module, the agent during HA recovery).
	 * <p>The plugin fills {@code portGroup} and {@code removeVirtualPort}. {@code networkName} is the reserved
	 * libvirt network name of the target switch ({@code hvmnetN}), which does not exist when the plugin builds the
	 * entries: the appliance fills it from the map's {@link LayoutMigrationNetworkMap#getSwitches() switches} once
	 * the counters are reserved, and ignores any value the plugin returned.</p>
	 */
	public static class GuestNicChange {
		protected String networkName;
		protected String portGroup;
		protected Boolean removeVirtualPort;

		/**
		 * @return the libvirt network name the NIC's source must point at
		 */
		public String getNetworkName() {
			return networkName;
		}

		public void setNetworkName(String networkName) {
			this.networkName = networkName;
		}

		/**
		 * @return the port group the NIC's source must point at, or null to keep none
		 */
		public String getPortGroup() {
			return portGroup;
		}

		public void setPortGroup(String portGroup) {
			this.portGroup = portGroup;
		}

		/**
		 * @return true when the NIC's OVS virtual port binding must be removed, which is the case for every NIC whose
		 * {@link LegacyBacking#getKind() legacy backing} was OVS ({@link LegacyBackingKind#OVS_PORT_GROUP},
		 * {@link LegacyBackingKind#OVS_VXLAN}); carried explicitly so the component applying the change does not
		 * need the legacy backing
		 */
		public Boolean getRemoveVirtualPort() {
			return removeVirtualPort;
		}

		public void setRemoveVirtualPort(Boolean removeVirtualPort) {
			this.removeVirtualPort = removeVirtualPort;
		}
	}

	/**
	 * Why the migration cannot start while this network is in use.
	 * <p>
	 * This enum is open: later releases may add codes. Consumers that switch on the code
	 * should handle unknown values rather than assume the list is complete.
	 */
	public enum BlockerCode {
		/** The network is an Overlay network, which has no Layout 2.0 path, and VMs use it. */
		OVERLAY_IN_USE("overlayInUse");

		private final String code;

		BlockerCode(String code) {
			this.code = code;
		}

		/**
		 * @return the token used in JSON, for example {@code overlayInUse}
		 */
		@JsonValue
		public String getCode() {
			return code;
		}

		/**
		 * Resolves the JSON token of a blocker code.
		 * @param code the token, for example {@code overlayInUse}
		 * @return the blocker code
		 * @throws IllegalArgumentException when the token is not a known code
		 */
		@JsonCreator
		public static BlockerCode fromCode(String code) {
			for(BlockerCode blockerCode : values()) {
				if(blockerCode.code.equals(code)) {
					return blockerCode;
				}
			}
			throw new IllegalArgumentException("Unknown blocker code: " + code);
		}
	}

	/**
	 * A reason the migration cannot start while this network is in use. Null when the network does not block.
	 * <p>The blocker names the network through its entry; the appliance looks up the VMs attached to the network
	 * itself when it builds the pre-check row, as it does for a network whose provider has no facet.</p>
	 */
	public static class Blocker {
		protected BlockerCode code;
		protected String reason;

		public BlockerCode getCode() {
			return code;
		}

		public void setCode(BlockerCode code) {
			this.code = code;
		}

		/**
		 * @return a short operator-facing reason, for example {@code Layout 2.0 has no Overlay path}
		 */
		public String getReason() {
			return reason;
		}

		public void setReason(String reason) {
			this.reason = reason;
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

	public GuestNicChange getGuestNicChange() {
		return guestNicChange;
	}

	public void setGuestNicChange(GuestNicChange guestNicChange) {
		this.guestNicChange = guestNicChange;
	}

	public Blocker getBlocker() {
		return blocker;
	}

	public void setBlocker(Blocker blocker) {
		this.blocker = blocker;
	}
}
