package com.morpheusdata.model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.exc.InvalidFormatException
import com.fasterxml.jackson.databind.exc.ValueInstantiationException
import groovy.json.JsonSlurper
import spock.lang.Specification

/**
 * The layout migration models are stored as JSON on the cluster window marker and sent to the agents, so they must
 * round-trip through Jackson with the tokens the design document fixes.
 */
class LayoutMigrationModelsSpec extends Specification {

	ObjectMapper mapper = new ObjectMapper()

	static final String STANDARD_ENTRY_JSON = '''
	{
	  "networkId": 412, "networkName": "Compute", "networkTypeCode": "ovsPortGroup",
	  "legacyBacking": { "kind": "ovsPortGroup", "bridge": "compute", "vlan": 220, "libvirtNetwork": "ovs-compute" },
	  "targetBacking": { "kind": "portGroup", "virtualSwitch": "virtSwitch1", "segment": "compute",
	                     "libvirtNetwork": "hvmnet1", "bridge": "hvmbr1", "portGroup": "Compute" },
	  "guestNicChange": { "networkName": "hvmnet1", "portGroup": "Compute", "removeVirtualport": true },
	  "blocker": null
	}
	'''

	def "the design document's Standard network entry deserializes and re-serializes unchanged"() {
		when:
		LayoutMigrationNetworkEntry entry = mapper.readValue(STANDARD_ENTRY_JSON, LayoutMigrationNetworkEntry)

		then:
		entry.networkId == 412L
		entry.networkName == 'Compute'
		entry.networkTypeCode == 'ovsPortGroup'
		entry.legacyBacking.kind == LayoutMigrationNetworkEntry.LegacyBackingKind.OVS_PORT_GROUP
		entry.legacyBacking.bridge == 'compute'
		entry.legacyBacking.vlan == 220
		entry.legacyBacking.libvirtNetwork == 'ovs-compute'
		entry.targetBacking.kind == LayoutMigrationNetworkEntry.TargetBackingKind.PORT_GROUP
		entry.targetBacking.virtualSwitch == 'virtSwitch1'
		entry.targetBacking.segment == 'compute'
		entry.targetBacking.libvirtNetwork == 'hvmnet1'
		entry.targetBacking.bridge == 'hvmbr1'
		entry.targetBacking.portGroup == 'Compute'
		entry.guestNicChange.networkName == 'hvmnet1'
		entry.guestNicChange.portGroup == 'Compute'
		entry.guestNicChange.removeVirtualport
		entry.blocker == null

		when:
		def written = new JsonSlurper().parseText(mapper.writeValueAsString(entry))
		def expected = new JsonSlurper().parseText(STANDARD_ENTRY_JSON)

		then:
		written == expected
	}

	def "an Overlay entry in use carries the overlayInUse blocker and no target"() {
		given:
		def entry = new LayoutMigrationNetworkEntry(networkId: 77L, networkName: 'Overlay1', networkTypeCode: 'hvmPortGroupOverlayNetwork')
		entry.legacyBacking = new LayoutMigrationNetworkEntry.LegacyBacking(kind: LayoutMigrationNetworkEntry.LegacyBackingKind.OVS_VXLAN, bridge: 'overlay')
		entry.targetBacking = new LayoutMigrationNetworkEntry.TargetBacking(kind: LayoutMigrationNetworkEntry.TargetBackingKind.NONE)
		entry.blocker = new LayoutMigrationNetworkEntry.Blocker(code: LayoutMigrationNetworkEntry.BlockerCode.OVERLAY_IN_USE, reason: 'Layout 2.0 has no Overlay path')

		when:
		def wire = new JsonSlurper().parseText(mapper.writeValueAsString(entry))

		then:
		wire.legacyBacking.kind == 'ovsVxlan'
		wire.targetBacking.kind == 'none'
		wire.blocker == [code: 'overlayInUse', reason: 'Layout 2.0 has no Overlay path']
		wire.guestNicChange == null

		and:
		mapper.readValue(mapper.writeValueAsString(entry), LayoutMigrationNetworkEntry).blocker.code == LayoutMigrationNetworkEntry.BlockerCode.OVERLAY_IN_USE
	}

	def "every backing kind token round-trips"() {
		expect:
		LayoutMigrationNetworkEntry.LegacyBackingKind.values()*.code == ['ovsPortGroup', 'linuxVlan', 'macvtap', 'ovsVxlan', 'sriov']
		LayoutMigrationNetworkEntry.TargetBackingKind.values()*.code == ['portGroup', 'segmentBridge', 'segmentVlan', 'unchanged', 'none']
		LayoutMigrationNetworkEntry.LegacyBackingKind.values().every { LayoutMigrationNetworkEntry.LegacyBackingKind.fromCode(it.code) == it }
		LayoutMigrationNetworkEntry.TargetBackingKind.values().every { LayoutMigrationNetworkEntry.TargetBackingKind.fromCode(it.code) == it }
	}

	def "an unknown backing kind token is rejected instead of silently dropped"() {
		when:
		mapper.readValue('{"legacyBacking": {"kind": "OVS_PORT_GROUP"}}', LayoutMigrationNetworkEntry)

		then:
		thrown(ValueInstantiationException)
	}

	def "a full network map round-trips with its switches, hosts and version"() {
		given:
		def map = new LayoutMigrationNetworkMap(clusterId: 15L, version: 3L)
		map.entries << mapper.readValue(STANDARD_ENTRY_JSON, LayoutMigrationNetworkEntry)
		map.switches['virtSwitch1'] = new LayoutMigrationNetworkMap.SwitchNames(counter: 1, bridge: 'hvmbr1', uplink: 'hvmup1', libvirtNetwork: 'hvmnet1')
		map.switches['mgmtSwitch'] = new LayoutMigrationNetworkMap.SwitchNames(counter: 0, bridge: 'hvmbr0', uplink: 'hvmup0', libvirtNetwork: 'hvmnet0')
		map.hosts['101'] = new LayoutMigrationNetworkMap.HostState(converted: true)
		map.hosts['102'] = new LayoutMigrationNetworkMap.HostState(converted: false)

		when:
		String json = mapper.writeValueAsString(map)
		def wire = new JsonSlurper().parseText(json)
		LayoutMigrationNetworkMap back = mapper.readValue(json, LayoutMigrationNetworkMap)

		then:
		wire.keySet() == ['clusterId', 'entries', 'switches', 'hosts', 'version'] as Set
		wire.switches.virtSwitch1 == [counter: 1, bridge: 'hvmbr1', uplink: 'hvmup1', libvirtNetwork: 'hvmnet1']
		wire.hosts == ['101': [converted: true], '102': [converted: false]]
		wire.version == 3

		and:
		back.clusterId == 15L
		back.version == 3L
		back.entries.size() == 1
		back.switches.keySet() as List == ['virtSwitch1', 'mgmtSwitch']
		back.switches.mgmtSwitch.counter == 0
		back.findEntryByNetworkId(412L).targetBacking.libvirtNetwork == 'hvmnet1'
		back.findEntryByNetworkId(999L) == null
		back.isHostConverted(101L)
		!back.isHostConverted(102L)
		!back.isHostConverted(103L)
	}

	def "an empty map serializes its collections, never nulls"() {
		when:
		def wire = new JsonSlurper().parseText(mapper.writeValueAsString(new LayoutMigrationNetworkMap()))

		then:
		wire.entries == []
		wire.switches == [:]
		wire.hosts == [:]
		wire.version == null
	}

	def "a host result round-trips, including failures with reasons"() {
		given:
		def result = new LayoutMigrationHostResult(created: ['hvmnet0'], kept: ['data-storage'], removed: ['ovs-mgmt'])
		result.failed << new LayoutMigrationHostResult.Failure('hvmnet1', 'bridge hvmbr1 not found')

		when:
		String json = mapper.writeValueAsString(result)
		def wire = new JsonSlurper().parseText(json)
		LayoutMigrationHostResult back = mapper.readValue(json, LayoutMigrationHostResult)

		then:
		wire == [created: ['hvmnet0'], kept: ['data-storage'], removed: ['ovs-mgmt'], failed: [[name: 'hvmnet1', reason: 'bridge hvmbr1 not found']]]
		back.hasFailures()
		back.failed[0].name == 'hvmnet1'
		back.failed[0].reason == 'bridge hvmbr1 not found'
		!new LayoutMigrationHostResult().hasFailures()
	}

	def "the design document's phase 8 result JSON deserializes"() {
		when:
		def back = mapper.readValue('{ "created": ["hvmnet0", "hvmnet1"], "kept": ["data-storage"], "removed": ["ovs-mgmt", "ovs-compute"], "failed": [] }', LayoutMigrationHostResult)

		then:
		back.created == ['hvmnet0', 'hvmnet1']
		back.kept == ['data-storage']
		back.removed == ['ovs-mgmt', 'ovs-compute']
		!back.hasFailures()
	}

	def "a check result round-trips with its status token"() {
		given:
		def check = new LayoutMigrationCheckResult(LayoutMigrationCheckResult.CODE_NETWORK_ON_WRONG_BRIDGE, LayoutMigrationCheckResult.Status.BLOCKER, 101L, 'hvmnet1 is on bridge compute, expected hvmbr1', 'Run the update again')

		when:
		String json = mapper.writeValueAsString(check)
		def wire = new JsonSlurper().parseText(json)
		LayoutMigrationCheckResult back = mapper.readValue(json, LayoutMigrationCheckResult)

		then:
		wire == [code: 'networkOnWrongBridge', status: 'blocker', hostId: 101, detail: 'hvmnet1 is on bridge compute, expected hvmbr1', fix: 'Run the update again']
		back.status == LayoutMigrationCheckResult.Status.BLOCKER
		back.code == 'networkOnWrongBridge'
		back.hostId == 101L
	}

	def "check status tokens are the design document's lower-case words"() {
		expect:
		LayoutMigrationCheckResult.Status.values()*.code == ['pass', 'blocker', 'warning', 'info']
		mapper.readValue('{"code":"networkMissing","status":"warning"}', LayoutMigrationCheckResult).status == LayoutMigrationCheckResult.Status.WARNING

		when:
		mapper.readValue('{"code":"networkMissing","status":"BLOCKER"}', LayoutMigrationCheckResult)

		then:
		thrown(ValueInstantiationException)
	}
}
