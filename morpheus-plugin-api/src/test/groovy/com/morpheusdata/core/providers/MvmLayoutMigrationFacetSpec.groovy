package com.morpheusdata.core.providers

import com.morpheusdata.model.ComputeServer
import com.morpheusdata.model.ComputeServerGroup
import com.morpheusdata.model.LayoutMigrationCheckResult
import com.morpheusdata.model.LayoutMigrationHostResult
import com.morpheusdata.model.LayoutMigrationNetworkEntry
import com.morpheusdata.model.LayoutMigrationNetworkMap
import com.morpheusdata.model.VirtualSwitch
import com.morpheusdata.response.ServiceResponse
import spock.lang.Specification

/**
 * The appliance resolves {@link NetworkProvider.MvmLayoutMigrationFacet} with {@code instanceof}; a provider that
 * does not implement it must keep working unchanged.
 */
class MvmLayoutMigrationFacetSpec extends Specification {

	def "a network provider without the facet is not resolved as one"() {
		given:
		NetworkProvider provider = Stub(NetworkProvider)

		expect:
		!(provider instanceof NetworkProvider.MvmLayoutMigrationFacet)
	}

	def "a network provider with the facet is resolved and its operations are callable"() {
		given:
		// Spy on an abstract class: the facet methods run for real, the rest of NetworkProvider is stubbed
		NetworkProvider provider = Spy(TestLayoutMigrationProvider)
		def cluster = new ComputeServerGroup(id: 15L)
		def host = new ComputeServer(id: 101L)
		def map = new LayoutMigrationNetworkMap(clusterId: 15L, version: 1L)

		expect:
		provider instanceof NetworkProvider.MvmLayoutMigrationFacet

		when:
		def facet = (NetworkProvider.MvmLayoutMigrationFacet) provider
		def entries = facet.buildNetworkMapEntries(cluster, [new VirtualSwitch(name: 'virtSwitch1')])
		def realized = facet.realizeHostNetworks(host, map)
		def removed = facet.removeLegacyHostNetworks(host, map)
		def verified = facet.verifyHostNetworks(host, map)

		then:
		entries.success
		entries.data*.networkId == [412L]
		realized.success
		realized.data.created == ['hvmnet1']
		removed.success
		removed.data.removed == ['ovs-compute']
		verified.success
		verified.data*.code == [LayoutMigrationCheckResult.CODE_NETWORK_MISSING]
	}

	/**
	 * Implements only the facet; the rest of the NetworkProvider surface stays abstract and is stubbed by Spock.
	 */
	static abstract class TestLayoutMigrationProvider implements NetworkProvider, NetworkProvider.MvmLayoutMigrationFacet {

		@Override
		ServiceResponse<List<LayoutMigrationNetworkEntry>> buildNetworkMapEntries(ComputeServerGroup cluster, Collection<VirtualSwitch> importedSwitches) {
			def entry = new LayoutMigrationNetworkEntry(networkId: 412L, networkName: 'Compute', networkTypeCode: 'ovsPortGroup')
			entry.targetBacking = new LayoutMigrationNetworkEntry.TargetBacking(kind: LayoutMigrationNetworkEntry.TargetBackingKind.PORT_GROUP, virtualSwitch: importedSwitches.first().name)
			return ServiceResponse.success([entry])
		}

		@Override
		ServiceResponse<LayoutMigrationHostResult> realizeHostNetworks(ComputeServer host, LayoutMigrationNetworkMap map) {
			return ServiceResponse.success(new LayoutMigrationHostResult(created: ['hvmnet1']))
		}

		@Override
		ServiceResponse<LayoutMigrationHostResult> removeLegacyHostNetworks(ComputeServer host, LayoutMigrationNetworkMap map) {
			return ServiceResponse.success(new LayoutMigrationHostResult(removed: ['ovs-compute']))
		}

		@Override
		ServiceResponse<List<LayoutMigrationCheckResult>> verifyHostNetworks(ComputeServer host, LayoutMigrationNetworkMap map) {
			return ServiceResponse.success([new LayoutMigrationCheckResult(LayoutMigrationCheckResult.CODE_NETWORK_MISSING, LayoutMigrationCheckResult.Status.BLOCKER, host.id, 'hvmnet0 missing', null)])
		}
	}
}
