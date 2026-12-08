/*
 *  Copyright 2026 HPE Development Company, L.P.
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
import com.morpheusdata.model.ComputeServerGroup;
import com.morpheusdata.model.ConformanceResult;
import com.morpheusdata.model.HostSoftwareInventory;
import com.morpheusdata.model.MaintenanceResult;
import com.morpheusdata.model.OsProfile;
import com.morpheusdata.model.PrecheckReport;
import com.morpheusdata.model.RebootResult;
import com.morpheusdata.model.StageResult;
import com.morpheusdata.model.UpdateDefinition;
import com.morpheusdata.model.UpdateOperation;
import com.morpheusdata.response.ServiceResponse;

import java.util.Collection;
import java.util.List;

/**
 * Drives the operating system update of the hosts in a cluster.
 *
 * Morpheus keeps the UI, the REST API, persistence, conformance state and the audit
 * trail. The provider decides how a host is taken out of service, updated and
 * returned to service.
 *
 * Services are reached through getMorpheus(). Work on a host goes through
 * MorpheusContext.executeCommandOnServer(), which runs over the morpheus-agent.
 *
 * The contract is written against ComputeServerGroup rather than against HVM, so
 * another cluster type such as HKS can register its own implementation.
 *
 * A successful {@link ServiceResponse} contains a result. A successful pre-check
 * call can still report failed checks. Failed calls return an error response with
 * a diagnostic and must not be interpreted as successful lifecycle steps.
 */
public interface OsUpdateProvider extends PluginProvider {
	/** The cluster type codes this provider updates. A cluster resolves to one provider. */
	Collection<String> getSupportedClusterTypeCodes();

	/**
	 * Applies the OS payload to a host. The five phases follow {@code UpdateFacet<ComputeServer>},
	 * declared here under their own names so they never collide with ComputeUpdateFacet
	 * or with the firmware provider.
	 *
	 * Method names are distinct from the firmware provider so that one plugin class can
	 * implement both providers.
	 *
	 * Parameter order follows ComputeUpdateFacet: the definition first, then the hosts.
	 * The orchestrator passes the hosts of one wave, which is one host unless the
	 * strategy allows more.
	 */
	ServiceResponse<UpdateOperation> validateOsUpdate(UpdateDefinition update, ComputeServer... hosts);

	/** Apply the OS payload to the hosts in this update wave. */
	ServiceResponse<UpdateOperation> executeOsUpdate(UpdateDefinition update, ComputeServer... hosts);

	/** Perform post-update work on the hosts in this update wave. */
	ServiceResponse<UpdateOperation> postOsUpdate(UpdateDefinition update, ComputeServer... hosts);

	/** Roll back the OS update on the hosts in this update wave. */
	ServiceResponse<UpdateOperation> rollbackOsUpdate(UpdateDefinition update, ComputeServer... hosts);

	/** Poll a long-running operation. Not a rollback. */
	ServiceResponse<UpdateOperation> refreshOsUpdate(UpdateOperation operation, ComputeServer... hosts);

	/** Collect software inventory from one host. Called on a schedule and on demand. */
	ServiceResponse<HostSoftwareInventory> collectInventory(ComputeServer host);

	/** List the updates available to this cluster, from a repository or from a staged bundle. */
	ServiceResponse<List<UpdateDefinition>> getAvailableUpdates(ComputeServerGroup cluster);

	/**
	 * Compare the host inventory against the cluster OS profile. Returns one of the
	 * conformance states: current, update-available, drifted, updating, reboot-pending,
	 * error, unknown.
	 */
	ServiceResponse<ConformanceResult> checkConformance(ComputeServer host, OsProfile desiredState);

	/** Run the pre-checks. Failures or incomplete checks block the operation; warnings do not. */
	ServiceResponse<PrecheckReport> runPrecheck(ComputeServerGroup cluster, List<ComputeServer> hosts);

	/** Cordon the host and evacuate its VMs; successful entry requires a verified zero remaining VM count. */
	ServiceResponse<MaintenanceResult> enterMaintenanceMode(ComputeServer host);

	/** Uncordon the host and return it to service. */
	ServiceResponse<MaintenanceResult> exitMaintenanceMode(ComputeServer host);

	/** Reboot the host and verify that the reboot was observed, the agent is online, and the host is healthy. */
	ServiceResponse<RebootResult> reboot(ComputeServer host);

	/** Pre-download the update content; a successful call with staged=false does not establish readiness. */
	ServiceResponse<StageResult> stageUpdate(ComputeServer host, UpdateDefinition update);

	/** The strategy to run with. Defaults to the one on the cluster OsProfile. */
	OsProfile.UpdateStrategy getUpdateStrategy(ComputeServerGroup cluster);
}
