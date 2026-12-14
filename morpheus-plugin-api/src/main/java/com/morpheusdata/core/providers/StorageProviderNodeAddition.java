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

package com.morpheusdata.core.providers;

import com.morpheusdata.model.ComputeServer;
import com.morpheusdata.model.HostDrive;
import com.morpheusdata.model.NodeRoleOption;
import com.morpheusdata.model.StorageOperation;
import com.morpheusdata.model.StorageServer;
import com.morpheusdata.request.StorageOperationRequest;
import com.morpheusdata.response.ServiceResponse;

import java.util.Collection;
import java.util.Map;

/**
 * Optional facet for a {@link StorageProvider} that can admit a {@link ComputeServer} as a new
 * {@link com.morpheusdata.model.StorageServerNode} in a software-defined or scale-out storage cluster.
 * <p>
 * A provider implements this facet only when its storage system supports adding nodes, and implements
 * every method of it. Morpheus checks for the facet before dispatching and reports the operation as not
 * supported where the provider does not implement it.
 * <p>
 * The storage provider owns persisting the resulting {@link com.morpheusdata.model.StorageServerNode}
 * and its claimed {@link com.morpheusdata.model.StorageServerNodeDisk} records through the Morpheus
 * storage node context services once the storage system admits the host.
 * <p>
 * The steps reported in {@link StorageOperation#getOpEntry()} are {@code reserving}, {@code claiming},
 * {@code joining} and {@code rebalancing}. A dry run returns them with the reservation the host lands
 * on, the drives to claim, and the resulting cluster topology without changing anything.
 *
 * @since 1.7.0
 * @see StorageProviderNodeRemoval
 * @see StorageProviderNodeRole
 * @see StorageOperationRequest
 * @see StorageOperation
 */
public interface StorageProviderNodeAddition {

	/**
	 * Reports which roles the compute server may take when joining the storage cluster. A role the
	 * host or cluster cannot take now is returned unavailable with the reason, so a picker can show
	 * it disabled before the operator commits.
	 *
	 * @param storageServer the storage cluster
	 * @param computeServer the compute server being considered for addition
	 * @param opts additional options
	 * @return every role with its availability
	 */
	ServiceResponse<Collection<NodeRoleOption>> getNodeAdditionRoleConstraints(StorageServer storageServer, ComputeServer computeServer, Map opts);

	/**
	 * Reads the host and gives the candidacy verdict on every drive it reports that could be claimed
	 * when adding this compute server to the storage cluster.
	 *
	 * @param storageServer the storage cluster
	 * @param computeServer the compute server being considered for addition
	 * @param opts additional options
	 * @return the candidate drives with {@code candidate}, {@code eligible} and {@code candidacyReason} filled
	 */
	ServiceResponse<Collection<HostDrive>> listCandidateDrives(StorageServer storageServer, ComputeServer computeServer, Map opts);

	/**
	 * Adds a compute server to the storage cluster with the requested role and drives.
	 * <p>
	 * With {@link StorageOperationRequest.OpType#DRY_RUN} it judges whether the host can join the
	 * storage cluster with the requested role and drives, reporting reservations, drive candidacy
	 * and cluster impact without changing anything. With {@link StorageOperationRequest.OpType#UPDATE}
	 * it re-runs those checks, admits the host to the storage cluster, and returns once the storage
	 * system accepts; progress is read with {@link #refreshNodeAddition}.
	 *
	 * @param storageServer the storage cluster
	 * @param computeServer the compute server joining the storage cluster
	 * @param role the role code; one of the {@link com.morpheusdata.model.StorageServerNodePersona} names
	 * @param driveIds the {@code uniqueId} of each drive to claim; may be empty when the role claims no drives
	 * @param request whether to judge or perform the addition, how it is tracked, and any additional per-node configuration
	 * @return the operation with its steps; a refusal is an unsuccessful response
	 */
	ServiceResponse<StorageOperation> addNode(StorageServer storageServer, ComputeServer computeServer, String role, Collection<String> driveIds, StorageOperationRequest request);

	/**
	 * Reports how far the node addition has run.
	 *
	 * @param storageServer the storage cluster
	 * @param operation the operation returned by {@link #addNode}
	 * @return the operation with its current state and steps
	 */
	ServiceResponse<StorageOperation> refreshNodeAddition(StorageServer storageServer, StorageOperation operation);
}
