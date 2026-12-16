package com.morpheusdata.core.providers

import com.morpheusdata.model.ComputeServer
import com.morpheusdata.model.Instance
import com.morpheusdata.model.Workload
import com.morpheusdata.request.ResizeRequest
import com.morpheusdata.request.ResizeV2Request
import com.morpheusdata.response.ConfigChange
import com.morpheusdata.response.ConfigChangeResponse
import com.morpheusdata.response.ResizeV2WorkloadResponse
import com.morpheusdata.response.ServiceResponse
import spock.lang.Specification

/**
 * Verifies the additive structured config-change contracts and the unchanged boolean resize guard.
 */
class ResizeFacetHasConfigChangesSpec extends Specification {

	void "HostProvisionProvider V1 getConfigChanges defaults to empty success and hasConfigChanges stays false"() {
		given:
		def provider = new V1HostResizeProvider()
		def request = new ResizeRequest(maxMemory: 4096L, maxCores: 2L, coresPerSocket: 1L)
		def response = provider.getConfigChanges(new ComputeServer(), request, [:])

		expect:
		!provider.hasConfigChanges(new ComputeServer(), request, [:])
		response.success
		response.data instanceof ConfigChangeResponse
		response.data.changes == []
	}

	void "HostProvisionProvider V2 getConfigChanges defaults to empty success and hasConfigChanges stays false"() {
		given:
		def provider = new V2HostResizeProvider()
		def request = new ResizeV2Request()
		def response = provider.getConfigChanges(new ComputeServer(), request, [:])

		expect:
		!provider.hasConfigChanges(new ComputeServer(), request, [:])
		response.success
		response.data instanceof ConfigChangeResponse
		response.data.changes == []
	}

	void "WorkloadProvisionProvider V1 getConfigChanges defaults to empty success and hasConfigChanges stays false"() {
		given:
		def provider = new V1WorkloadResizeProvider()
		def request = new ResizeRequest(maxMemory: 4096L, maxCores: 2L, coresPerSocket: 1L)
		def response = provider.getConfigChanges(new Instance(), new Workload(), request, [:])

		expect:
		!provider.hasConfigChanges(new Instance(), new Workload(), request, [:])
		response.success
		response.data instanceof ConfigChangeResponse
		response.data.changes == []
	}

	void "WorkloadProvisionProvider V2 getConfigChanges defaults to empty success and hasConfigChanges stays false"() {
		given:
		def provider = new V2WorkloadResizeProvider()
		def request = new ResizeV2Request()
		def response = provider.getConfigChanges(new Instance(), new Workload(), request, [:])

		expect:
		!provider.hasConfigChanges(new Instance(), new Workload(), request, [:])
		response.success
		response.data instanceof ConfigChangeResponse
		response.data.changes == []
	}

	void "legacy V1 boolean-only host provider remains compatible"() {
		given:
		def provider = new LegacyV1HostResizeProvider()
		def request = new ResizeRequest(maxMemory: 4096L, maxCores: 2L, coresPerSocket: 1L)

		expect:
		provider.hasConfigChanges(new ComputeServer(), request, [:])
		provider.getConfigChanges(new ComputeServer(), request, [:]).data.changes == []
	}

	void "legacy V2 boolean-only host provider remains compatible"() {
		given:
		def provider = new LegacyV2HostResizeProvider()
		def request = new ResizeV2Request()

		expect:
		provider.hasConfigChanges(new ComputeServer(), request, [:])
		provider.getConfigChanges(new ComputeServer(), request, [:]).data.changes == []
	}

	void "legacy V1 boolean-only workload provider remains compatible"() {
		given:
		def provider = new LegacyV1WorkloadResizeProvider()
		def request = new ResizeRequest(maxMemory: 4096L, maxCores: 2L, coresPerSocket: 1L)

		expect:
		provider.hasConfigChanges(new Instance(), new Workload(), request, [:])
		provider.getConfigChanges(new Instance(), new Workload(), request, [:]).data.changes == []
	}

	void "legacy V2 boolean-only workload provider remains compatible"() {
		given:
		def provider = new LegacyV2WorkloadResizeProvider()
		def request = new ResizeV2Request()

		expect:
		provider.hasConfigChanges(new Instance(), new Workload(), request, [:])
		provider.getConfigChanges(new Instance(), new Workload(), request, [:]).data.changes == []
	}

	void "config response models support public-field construction"() {
		when:
		def response = new ConfigChangeResponse(changes: [new ConfigChange(
			field: 'biosWorkloadProfile', currentValue: 'Profile B', requestedValue: 'Profile A')])

		then:
		response.changes.size() == 1
		response.changes[0].field == 'biosWorkloadProfile'
		response.changes[0].currentValue == 'Profile B'
		response.changes[0].requestedValue == 'Profile A'
		new ConfigChangeResponse().changes.empty
	}

	static class V1HostResizeProvider implements HostProvisionProvider.ResizeFacet {
		@Override
		ServiceResponse resizeServer(ComputeServer server, ResizeRequest resizeRequest, Map opts) {
			ServiceResponse.success()
		}
	}

	static class V2HostResizeProvider implements HostProvisionProvider.ResizeV2Facet {
		@Override
		ServiceResponse<ResizeV2WorkloadResponse> resizeServer(ComputeServer server, ResizeV2Request resizeRequest, Map opts) {
			ServiceResponse.success(new ResizeV2WorkloadResponse())
		}
	}

	static class V1WorkloadResizeProvider implements WorkloadProvisionProvider.ResizeFacet {
		@Override
		ServiceResponse resizeWorkload(Instance instance, Workload workload, ResizeRequest resizeRequest, Map opts) {
			ServiceResponse.success()
		}
	}

	static class V2WorkloadResizeProvider implements WorkloadProvisionProvider.ResizeV2Facet {
		@Override
		ServiceResponse<ResizeV2WorkloadResponse> resizeWorkload(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts) {
			ServiceResponse.success(new ResizeV2WorkloadResponse())
		}
	}

	static class LegacyV1HostResizeProvider extends V1HostResizeProvider {
		@Override
		boolean hasConfigChanges(ComputeServer server, ResizeRequest resizeRequest, Map opts) {
			true
		}
	}

	static class LegacyV2HostResizeProvider extends V2HostResizeProvider {
		@Override
		boolean hasConfigChanges(ComputeServer server, ResizeV2Request resizeRequest, Map opts) {
			true
		}
	}

	static class LegacyV1WorkloadResizeProvider extends V1WorkloadResizeProvider {
		@Override
		boolean hasConfigChanges(Instance instance, Workload workload, ResizeRequest resizeRequest, Map opts) {
			true
		}
	}

	static class LegacyV2WorkloadResizeProvider extends V2WorkloadResizeProvider {
		@Override
		boolean hasConfigChanges(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts) {
			true
		}
	}
}
