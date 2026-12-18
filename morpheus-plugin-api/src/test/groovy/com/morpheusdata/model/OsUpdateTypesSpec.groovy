package com.morpheusdata.model

import spock.lang.Specification

class OsUpdateTypesSpec extends Specification {
	void "provider data models expose the specified fields and types"() {
		expect:
		fieldTypes(HostSoftwareInventory) == [
			hostId: Long, clusterId: Long, baseOs: String, installedVersion: String,
			kernelVersion: String, channel: String, channelStatus: ChannelStatus,
			reportedAt: Date, packages: List, osProfileId: Long, state: OsConformanceState,
			driftReasons: List, evaluatedAt: Date
		]
		fieldTypes(SoftwarePackage) == [name: String, version: String, origin: String]
		fieldTypes(ConformanceResult) == [
			state: OsConformanceState, installedVersion: String, targetVersion: String,
			checkedAt: Date, driftReasons: List, statusMessage: String
		]
		fieldTypes(PrecheckReport) == [checks: List]
		fieldTypes(PrecheckItem) == [code: String, hostId: Long, outcome: PrecheckOutcome, message: String]
		fieldTypes(MaintenanceResult) == [cordoned: Boolean.TYPE, remainingVmCount: Integer, statusMessage: String]
		fieldTypes(RebootResult) == [
			rebootObserved: Boolean.TYPE, agentOnline: Boolean.TYPE, healthy: Boolean.TYPE, statusMessage: String
		]
		HostSoftwareInventory.getDeclaredField('packages').genericType.typeName == "${List.name}<${SoftwarePackage.name}>"
		PrecheckReport.getDeclaredField('checks').genericType.typeName == "${List.name}<${PrecheckItem.name}>"
	}

	void "profile strategy starts with safe defaults"() {
		given:
		def profile = new OsProfile()
		def strategy = new OsProfile.UpdateStrategy()

		expect:
		!profile.autoUpdate
		strategy.mode == OsProfile.UpdateMode.ROLLING
		strategy.maxConcurrent == 1
		strategy.failureAction == OsProfile.FailureAction.PAUSE
		strategy.rebootPolicy == OsProfile.RebootPolicy.IF_REQUIRED
	}

	void "inventory distinguishes missing package data from an empty package list"() {
		given:
		def inventory = new HostSoftwareInventory()

		expect:
		inventory.packages == null
		inventory.state == OsConformanceState.UNKNOWN
		inventory.channelStatus == ChannelStatus.UNKNOWN

		when:
		inventory.packages = []

		then:
		inventory.packages.isEmpty()
		new HostSoftwareInventory().packages == null
	}

	void "precheck, maintenance and reboot results retain unverified states"() {
		given:
		def report = new PrecheckReport()
		def item = new PrecheckItem(code: 'disk', hostId: 7L, outcome: PrecheckOutcome.ERROR, message: 'unavailable')
		def maintenance = new MaintenanceResult(cordoned: true)
		def reboot = new RebootResult(rebootObserved: true, agentOnline: true, healthy: false)

		expect:
		report.checks == null
		maintenance.remainingVmCount == null
		!reboot.healthy

		when:
		report.checks = [item]
		maintenance.remainingVmCount = 0

		then:
		report.checks[0].outcome == PrecheckOutcome.ERROR
		report.checks[0].hostId == 7L
		maintenance.remainingVmCount == 0
	}

	void "conformance verdict and inventory share the specified state type"() {
		given:
		def verdict = new ConformanceResult(state: OsConformanceState.DRIFTED,
			installedVersion: '1', targetVersion: '2', driftReasons: ['version mismatch'])
		def inventory = new HostSoftwareInventory(state: verdict.state)

		expect:
		inventory.state == verdict.state
		verdict.installedVersion == '1'
		verdict.targetVersion == '2'
		verdict.driftReasons == ['version mismatch']
	}

	private static Map<String, Class> fieldTypes(Class type) {
		type.declaredFields.findAll { !it.synthetic }.collectEntries { [(it.name): it.type] }
	}
}
