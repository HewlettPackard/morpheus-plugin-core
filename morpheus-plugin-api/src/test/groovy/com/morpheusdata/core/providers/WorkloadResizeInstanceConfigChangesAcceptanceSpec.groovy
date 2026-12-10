package com.morpheusdata.core.providers

import com.morpheusdata.model.ComputeServer
import com.morpheusdata.model.Instance
import com.morpheusdata.model.Workload
import com.morpheusdata.request.ResizeRequest
import com.morpheusdata.request.ResizeV2Request
import com.morpheusdata.response.ConfigChangeResponse
import com.morpheusdata.response.ResizeV2WorkloadResponse
import com.morpheusdata.response.ServiceResponse
import spock.lang.Specification

class WorkloadResizeInstanceConfigChangesAcceptanceSpec extends Specification {

	def "AC-6 V1 and V2 workload and host structured hooks default to empty success"() {
		given:
		Instance instance = new Instance(id: 1L)
		Workload workload = new Workload(id: 2L)
		ComputeServer server = new ComputeServer(id: 3L)
		ResizeRequest v1Request = new ResizeRequest()
		ResizeV2Request v2Request = new ResizeV2Request()

		when:
		ServiceResponse<ConfigChangeResponse> v1Workload = new V1WorkloadProvider().getConfigChanges(instance, workload, v1Request, [:])
		ServiceResponse<ConfigChangeResponse> v2Workload = new V2WorkloadProvider().getConfigChanges(instance, workload, v2Request, [:])
		ServiceResponse<ConfigChangeResponse> v1Host = new V1HostProvider().getConfigChanges(server, v1Request, [:])
		ServiceResponse<ConfigChangeResponse> v2Host = new V2HostProvider().getConfigChanges(server, v2Request, [:])

		then:
		[v1Workload, v2Workload, v1Host, v2Host].every { ServiceResponse<ConfigChangeResponse> response ->
			response.success &&
				response.data instanceof ConfigChangeResponse &&
				response.data.changes instanceof List &&
				response.data.changes == []
		}
	}

	def "AC-6 released boolean-only V1 and V2 providers remain compatible with option-only apply"() {
		given:
		Instance instance = new Instance(id: 1L)
		Workload workload = new Workload(id: 2L)
		ComputeServer server = new ComputeServer(id: 3L)
		ResizeRequest v1Request = new ResizeRequest()
		ResizeV2Request v2Request = new ResizeV2Request()
		Map opts = [config: [providerOption: 'selected']]

		when:
		boolean v1WorkloadApply = new LegacyV1WorkloadProvider().hasConfigChanges(instance, workload, v1Request, opts)
		ServiceResponse<ConfigChangeResponse> v1Workload = new LegacyV1WorkloadProvider().getConfigChanges(instance, workload, v1Request, opts)
		boolean v2WorkloadApply = new LegacyV2WorkloadProvider().hasConfigChanges(instance, workload, v2Request, opts)
		ServiceResponse<ConfigChangeResponse> v2Workload = new LegacyV2WorkloadProvider().getConfigChanges(instance, workload, v2Request, opts)
		boolean v1HostApply = new LegacyV1HostProvider().hasConfigChanges(server, v1Request, opts)
		ServiceResponse<ConfigChangeResponse> v1Host = new LegacyV1HostProvider().getConfigChanges(server, v1Request, opts)
		boolean v2HostApply = new LegacyV2HostProvider().hasConfigChanges(server, v2Request, opts)
		ServiceResponse<ConfigChangeResponse> v2Host = new LegacyV2HostProvider().getConfigChanges(server, v2Request, opts)

		then:
		[v1WorkloadApply, v2WorkloadApply, v1HostApply, v2HostApply].every()
		[v1Workload, v2Workload, v1Host, v2Host].every { ServiceResponse<ConfigChangeResponse> response ->
			response.success &&
				response.data instanceof ConfigChangeResponse &&
				response.data.changes instanceof List &&
				response.data.changes == []
		}
	}

	private static class V1WorkloadProvider implements WorkloadProvisionProvider.ResizeFacet {
		ServiceResponse resizeWorkload(Instance instance, Workload workload, ResizeRequest request, Map opts) {
			ServiceResponse.success()
		}
	}

	private static class V2WorkloadProvider implements WorkloadProvisionProvider.ResizeV2Facet {
		ServiceResponse<ResizeV2WorkloadResponse> resizeWorkload(Instance instance, Workload workload, ResizeV2Request request, Map opts) {
			ServiceResponse.success(new ResizeV2WorkloadResponse())
		}
	}

	private static class V1HostProvider implements HostProvisionProvider.ResizeFacet {
		ServiceResponse resizeServer(ComputeServer server, ResizeRequest request, Map opts) {
			ServiceResponse.success()
		}
	}

	private static class V2HostProvider implements HostProvisionProvider.ResizeV2Facet {
		ServiceResponse<ResizeV2WorkloadResponse> resizeServer(ComputeServer server, ResizeV2Request request, Map opts) {
			ServiceResponse.success(new ResizeV2WorkloadResponse())
		}
	}

	private static class LegacyV1WorkloadProvider extends V1WorkloadProvider {
		boolean hasConfigChanges(Instance instance, Workload workload, ResizeRequest request, Map opts) {
			opts?.config?.providerOption == 'selected'
		}
	}

	private static class LegacyV2WorkloadProvider extends V2WorkloadProvider {
		boolean hasConfigChanges(Instance instance, Workload workload, ResizeV2Request request, Map opts) {
			opts?.config?.providerOption == 'selected'
		}
	}

	private static class LegacyV1HostProvider extends V1HostProvider {
		boolean hasConfigChanges(ComputeServer server, ResizeRequest request, Map opts) {
			opts?.config?.providerOption == 'selected'
		}
	}

	private static class LegacyV2HostProvider extends V2HostProvider {
		boolean hasConfigChanges(ComputeServer server, ResizeV2Request request, Map opts) {
			opts?.config?.providerOption == 'selected'
		}
	}
}
