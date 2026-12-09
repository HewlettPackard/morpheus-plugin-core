package com.morpheusdata.core.providers

import com.morpheusdata.model.StorageOperation
import com.morpheusdata.model.StorageServer
import com.morpheusdata.model.StorageServerNode
import com.morpheusdata.request.StorageOperationRequest
import com.morpheusdata.response.ServiceResponse
import spock.lang.Specification

import java.lang.reflect.Modifier

class StorageProviderNodeRemovalSpec extends Specification {

	void "every facet method is abstract, so a provider implementing the facet implements all of it"() {
		when:
		def methods = StorageProviderNodeRemoval.declaredMethods.findAll { !it.synthetic }

		then:
		methods*.name as Set == ['removeNode', 'refreshNodeRemoval'] as Set
		methods.every { Modifier.isAbstract(it.modifiers) && !it.default }
	}

	void "a provider implementing the facet receives the node and request unchanged"() {
		given:
		def provider = new ImplementedNodeRemovalProvider()
		def storageServer = new StorageServer(id: 10L, name: 'sds-cluster')
		def node = new StorageServerNode(id: 15L, nodeId: 'node-4')
		def request = new StorageOperationRequest(opType: StorageOperationRequest.OpType.DRY_RUN, overridden: false)

		when:
		def removed = provider.removeNode(storageServer, node, request)
		def refreshed = provider.refreshNodeRemoval(storageServer, new StorageOperation(code: removed.data.code))

		then:
		removed.success
		removed.data.state == StorageOperation.OpState.READY
		removed.data.opEntry*.name == ['draining', 'evacuating', 'removing', 'releasing']
		provider.lastStorageServer.is(storageServer)
		provider.lastNode.is(node)
		provider.lastRequest.is(request)
		refreshed.success
		refreshed.data.code == 'node-remove-1'
		refreshed.data.state == StorageOperation.OpState.IN_PROGRESS
		refreshed.data.percentComplete == 40
	}

	private static class ImplementedNodeRemovalProvider implements StorageProviderNodeRemoval {
		StorageServer lastStorageServer
		StorageServerNode lastNode
		StorageOperationRequest lastRequest

		@Override
		ServiceResponse<StorageOperation> removeNode(StorageServer storageServer, StorageServerNode node, StorageOperationRequest request) {
			lastStorageServer = storageServer
			lastNode = node
			lastRequest = request
			def op = new StorageOperation(code: 'node-remove-1', state: StorageOperation.OpState.READY)
			op.opEntry = ['draining', 'evacuating', 'removing', 'releasing'].collect {
				new StorageOperation.OpEntry(name: it, state: StorageOperation.StepState.PASSED)
			}
			return ServiceResponse.success(op)
		}

		@Override
		ServiceResponse<StorageOperation> refreshNodeRemoval(StorageServer storageServer, StorageOperation operation) {
			operation.state = StorageOperation.OpState.IN_PROGRESS
			operation.percentComplete = 40
			return ServiceResponse.success(operation)
		}
	}
}
