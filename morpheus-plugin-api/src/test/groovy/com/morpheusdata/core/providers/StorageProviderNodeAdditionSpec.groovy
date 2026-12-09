package com.morpheusdata.core.providers

import com.morpheusdata.model.ComputeServer
import com.morpheusdata.model.HostDrive
import com.morpheusdata.model.NodeRoleOption
import com.morpheusdata.model.StorageOperation
import com.morpheusdata.model.StorageServer
import com.morpheusdata.request.StorageOperationRequest
import com.morpheusdata.response.ServiceResponse
import spock.lang.Specification

import java.lang.reflect.Modifier

class StorageProviderNodeAdditionSpec extends Specification {

	void "every facet method is abstract, so a provider implementing the facet implements all of it"() {
		when:
		def methods = StorageProviderNodeAddition.declaredMethods.findAll { !it.synthetic }

		then:
		methods*.name as Set == ['getNodeAdditionRoleConstraints', 'listCandidateDrives', 'addNode', 'refreshNodeAddition'] as Set
		methods.every { Modifier.isAbstract(it.modifiers) && !it.default }
	}

	void "a provider implementing the facet receives the compute server, role, drives and request unchanged"() {
		given:
		def provider = new ImplementedNodeAdditionProvider()
		def storageServer = new StorageServer(id: 10L, name: 'sds-cluster')
		def computeServer = new ComputeServer(id: 42L, name: 'hvm-host-4')
		def request = new StorageOperationRequest(opType: StorageOperationRequest.OpType.DRY_RUN, overridden: false)

		when:
		def options = provider.getNodeAdditionRoleConstraints(storageServer, computeServer, [:])
		def drives = provider.listCandidateDrives(storageServer, computeServer, [:])
		def added = provider.addNode(storageServer, computeServer, 'symmetric', ['d1', 'd2'], request)
		def refreshed = provider.refreshNodeAddition(storageServer, new StorageOperation(code: added.data.code))

		then:
		options.success
		options.data*.role == ['symmetric', 'controller']
		options.data.find { it.role == 'controller' }.available == false
		options.data.find { it.role == 'controller' }.reason == 'quorum limit reached'
		drives.success
		drives.data*.uniqueId == ['wwn-1']
		drives.data.first().eligible == true
		added.success
		added.data.state == StorageOperation.OpState.READY
		added.data.opEntry*.name == ['reserving', 'claiming', 'joining', 'rebalancing']
		provider.lastStorageServer.is(storageServer)
		provider.lastComputeServer.is(computeServer)
		provider.lastRole == 'symmetric'
		provider.lastDriveIds == ['d1', 'd2']
		provider.lastRequest.is(request)
		refreshed.success
		refreshed.data.code == 'node-add-1'
		refreshed.data.state == StorageOperation.OpState.IN_PROGRESS
		refreshed.data.percentComplete == 50
	}

	private static class ImplementedNodeAdditionProvider implements StorageProviderNodeAddition {
		StorageServer lastStorageServer
		ComputeServer lastComputeServer
		String lastRole
		Collection<String> lastDriveIds
		StorageOperationRequest lastRequest

		@Override
		ServiceResponse<Collection<NodeRoleOption>> getNodeAdditionRoleConstraints(StorageServer storageServer, ComputeServer computeServer, Map opts) {
			lastStorageServer = storageServer
			lastComputeServer = computeServer
			return ServiceResponse.success([
				new NodeRoleOption(role: 'symmetric', name: 'Symmetric', available: true, minimumDrives: 2),
				new NodeRoleOption(role: 'controller', name: 'Controller', available: false, reason: 'quorum limit reached', minimumDrives: 0)
			] as Collection<NodeRoleOption>)
		}

		@Override
		ServiceResponse<Collection<HostDrive>> listCandidateDrives(StorageServer storageServer, ComputeServer computeServer, Map opts) {
			lastStorageServer = storageServer
			lastComputeServer = computeServer
			def drive = new HostDrive()
			drive.uniqueId = 'wwn-1'
			drive.eligible = true
			return ServiceResponse.success([drive] as Collection<HostDrive>)
		}

		@Override
		ServiceResponse<StorageOperation> addNode(StorageServer storageServer, ComputeServer computeServer, String role, Collection<String> driveIds, StorageOperationRequest request) {
			lastStorageServer = storageServer
			lastComputeServer = computeServer
			lastRole = role
			lastDriveIds = driveIds
			lastRequest = request
			def op = new StorageOperation(code: 'node-add-1', state: StorageOperation.OpState.READY)
			op.opEntry = ['reserving', 'claiming', 'joining', 'rebalancing'].collect {
				new StorageOperation.OpEntry(name: it, state: StorageOperation.StepState.PASSED)
			}
			return ServiceResponse.success(op)
		}

		@Override
		ServiceResponse<StorageOperation> refreshNodeAddition(StorageServer storageServer, StorageOperation operation) {
			operation.state = StorageOperation.OpState.IN_PROGRESS
			operation.percentComplete = 50
			return ServiceResponse.success(operation)
		}
	}
}
