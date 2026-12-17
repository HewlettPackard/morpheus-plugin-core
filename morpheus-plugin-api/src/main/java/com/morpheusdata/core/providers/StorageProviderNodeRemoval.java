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

import com.morpheusdata.model.StorageOperation;
import com.morpheusdata.model.StorageServer;
import com.morpheusdata.model.StorageServerNode;
import com.morpheusdata.request.StorageOperationRequest;
import com.morpheusdata.response.ServiceResponse;

/**
 * Optional facet for a {@link StorageProvider} that can remove a {@link StorageServerNode} from a
 * software-defined or scale-out storage cluster.
 * <p>
 * A provider implements this facet only when its storage system supports removing nodes, and implements
 * every method of it. Morpheus checks for the facet before dispatching and reports the operation as not
 * supported where the provider does not implement it.
 * <p>
 * The steps reported in {@link StorageOperation#getOpEntry()} are {@code draining}, {@code evacuating},
 * {@code removing} and {@code releasing}. A dry run returns them with fault tolerance headroom,
 * controller quorum impact, and the drives and reservations that would be released without changing
 * anything.
 *
 * @since 1.7.0
 * @see StorageProviderNodeAddition
 * @see StorageProviderNodeRole
 * @see StorageOperationRequest
 * @see StorageOperation
 */
public interface StorageProviderNodeRemoval {

	/**
	 * Removes a node from the storage cluster.
	 * <p>
	 * With {@link StorageOperationRequest.OpType#DRY_RUN} it judges whether the node can safely leave
	 * the storage cluster (checking fault tolerance headroom, controller quorum, and active rebuilds)
	 * without changing anything. With {@link StorageOperationRequest.OpType#UPDATE} it re-runs those
	 * checks, drains and evacuates the node, removes it from the storage cluster, releases claimed
	 * drives and host reservations, and returns once the storage system accepts; progress is read with
	 * {@link #refreshNodeRemoval}.
	 *
	 * @param storageServer the storage cluster
	 * @param node the node leaving the storage cluster
	 * @param request whether to judge or perform the removal, and how it is tracked
	 * @return the operation with its steps; a refusal is an unsuccessful response
	 */
	ServiceResponse<StorageOperation> removeNode(StorageServer storageServer, StorageServerNode node, StorageOperationRequest request);

	/**
	 * Reports how far the node removal has run.
	 *
	 * @param storageServer the storage cluster
	 * @param operation the operation returned by {@link #removeNode}
	 * @return the operation with its current state and steps
	 */
	ServiceResponse<StorageOperation> refreshNodeRemoval(StorageServer storageServer, StorageOperation operation);
}
