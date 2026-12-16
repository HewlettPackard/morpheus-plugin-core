/*
 *  Copyright 2024 Morpheus Data, LLC.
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

import com.morpheusdata.model.*;
import com.morpheusdata.model.provisioning.RemoveWorkloadRequest;
import com.morpheusdata.model.provisioning.WorkloadRequest;
import com.morpheusdata.request.ImportWorkloadRequest;
import com.morpheusdata.request.ResizeRequest;
import com.morpheusdata.request.ResizeV2Request;
import com.morpheusdata.response.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Provides methods for interacting with the provisioning engine of Morpheus. This is akin to dealing with requests made
 * from "Add Instance" or from Application Blueprints
 *
 * @since 0.15.3
 * @author Alex Clement
 */
public interface WorkloadProvisionProvider extends ComputeProvisionProvider {


	/**
	 * Validates the provided provisioning options of a workload. A return of success = false will halt the
	 * creation and display errors
	 * @param opts options
	 * @return Response from API. Errors should be returned in the errors Map with the key being the field name and the error
	 * message as the value.
	 */
	ServiceResponse validateWorkload(Map opts);


	/**
	 * This method is called before runWorkload and provides an opportunity to perform action or obtain configuration
	 * that will be needed in runWorkload. At the end of this method, if deploying a ComputeServer with a VirtualImage,
	 * the sourceImage on ComputeServer should be determined and saved.
	 * @param workload the Workload object we intend to provision along with some of the associated data needed to determine
	 *                 how best to provision the workload
	 * @param workloadRequest the RunWorkloadRequest object containing the various configurations that may be needed
	 *                        in running the Workload. This will be passed along into runWorkload
	 * @param opts additional configuration options that may have been passed during provisioning
	 * @return Response from API
	 */
	default ServiceResponse<PrepareWorkloadResponse> prepareWorkload(Workload workload, WorkloadRequest workloadRequest, Map opts) {
		return ServiceResponse.success();
	}

	/**
	 * This method is a key entry point in provisioning a workload. This could be a vm, a container, or something else.
	 * Information associated with the passed Workload object is used to kick off the workload provision request
	 * @param workload the Workload object we intend to provision along with some of the associated data needed to determine
	 *                 how best to provision the workload
	 * @param workloadRequest the RunWorkloadRequest object containing the various configurations that may be needed
	 *                        in running the Workload
	 * @param opts additional configuration options that may have been passed during provisioning
	 * @return Response from API
	 */
	ServiceResponse<ProvisionResponse> runWorkload(Workload workload, WorkloadRequest workloadRequest, Map opts);

	/**
	 * This method is called after successful completion of runWorkload and provides an opportunity to perform some final
	 * actions during the provisioning process. For example, ejected CDs, cleanup actions, etc
	 * @param workload the Workload object that has been provisioned
	 * @return Response from the API
	 */
	ServiceResponse finalizeWorkload(Workload workload);

	/**
	 * Issues the remote calls necessary top stop a workload element from running.
	 * @param workload the Workload we want to shut down
	 * @return Response from API
	 */
	ServiceResponse stopWorkload(Workload workload);

	/**
	 * Issues the remote calls necessary to start a workload element for running.
	 * @param workload the Workload we want to start up.
	 * @return Response from API
	 */
	ServiceResponse startWorkload(Workload workload);


	/**
	 * Issues the remote calls necessary to suspend a workload element.
	 * @param workload the Workload we want to suspend.
	 * @return Response from API
	 */
	default ServiceResponse suspendWorkload(Workload workload) { return ServiceResponse.error(); };


	/**
	 * Issues the remote calls to restart a workload element. In some cases this is just a simple alias call to do a stop/start,
	 * however, in some cases cloud providers provide a direct restart call which may be preferred for speed.
	 * @param workload the Workload we want to restart.
	 * @return Response from API
	 */
	ServiceResponse restartWorkload(Workload workload);

	/**
	 * This is the key method called to destroy / remove a workload. This should make the remote calls necessary to remove any assets
	 * associated with the workload.
	 * @deprecated Use {@link #removeWorkload(Workload, RemoveWorkloadRequest)} instead. Morpheus now calls the typed
	 *             variant {@link #removeWorkload(Workload, RemoveWorkloadRequest)}, and this method will only be
	 *             invoked if called explicitly by the typed variant. Otherwise, it is ignored.
	 * @param workload to remove
	 * @param opts map of options
	 * @return Response from API
	 */
	@Deprecated(since = "1.2.6")
	default ServiceResponse removeWorkload(Workload workload, Map opts) {
		return ServiceResponse.success();
	}

	/**
	 * This is the key method called to destroy / remove a workload. This should make the remote calls necessary to remove any assets
	 * associated with the workload.
	 * @param workload to remove
	 * @param removeWorkloadRequest the RemoveWorkloadRequest object containing the various configurations that may be needed
	 * 	                            in removing the Workload
	 * @return A {@link RemoveWorkloadResponse}
	 */
	default ServiceResponse<RemoveWorkloadResponse> removeWorkload(Workload workload, RemoveWorkloadRequest removeWorkloadRequest) {
		return removeWorkload(workload, new LinkedHashMap<>());
	}

	/**
	 * Issues the remote calls necessary to eject all ejectable disks from a workload
	 * @param workload the Workload we want to eject disks from
	 * @param opts map of options
	 * @return Response from API
	 */
	default ServiceResponse ejectAllDisksFromWorkload(Workload workload, Map opts) { return ServiceResponse.error(); };

	/**
	 * Method called after a successful call to runWorkload to obtain the details of the ComputeServer. Implementations
	 * should not return until the server is successfully created in the underlying cloud or the server fails to
	 * create.
	 * @param server to check status
	 * @return Response from API. The publicIp and privateIp set on the WorkloadResponse will be utilized to update the ComputeServer
	 */
	ServiceResponse<ProvisionResponse> getServerDetails(ComputeServer server);

	/**
	 * This is the method called when a server's metadata tags are updated in Morpheus. Should return success if tags are updated
	 * and fail if tags are not/can't be updated.
	 * @param server server object with updated metadata field
	 * @param opts map of options
	 * @return Response from API
	 */
	default ServiceResponse updateMetadataTags(ComputeServer server, Map opts) {
		return ServiceResponse.error();
	}

	/**
	 * Method called before runWorkload to allow implementers to create resources required before runWorkload is called
	 * @param workload that will be provisioned
	 * @param opts additional options
	 * @return Response from API
	 */
	ServiceResponse createWorkloadResources(Workload workload, Map opts);

	/**
	 * Allows the workload to be resized
	 *
	 * @since 0.15.3
	 * @author Alex Clement
	 */
	public interface ResizeFacet {

		/**
		 * Request to scale the size of the Workload. Most likely, the implementation will follow that of resizeServer
		 * as the Workload usually references a ComputeServer. It is up to implementations to create the volumes, set the memory, etc
		 * on the underlying ComputeServer in the cloud environment. In addition, implementations of this method should
		 * add, remove, and update the StorageVolumes, StorageControllers, ComputeServerInterface in the cloud environment with the requested attributes
		 * and then save these attributes on the models in Morpheus. This requires adding, removing, and saving the various
		 * models to the ComputeServer using the appropriate contexts. The ServicePlan, memory, cores, coresPerSocket, maxStorage values
		 * defined on ResizeRequest will be set on the Workload and ComputeServer upon return of a successful ServiceResponse
		 * @param instance to resize
		 * @param workload to resize
		 * @param resizeRequest the resize requested parameters
		 * @param opts additional options
		 * @return Response from API
		 */
		ServiceResponse resizeWorkload(Instance instance, Workload workload, ResizeRequest resizeRequest, Map opts);

		/**
		 * Validates the provided resize options of an instance's workload. A return of success = false will halt the
		 * resize and display errors.
		 * <p>
		 * Note: this functionality in the UI is called 'Reconfigure'.
		 * @param instance to resize
		 * @param workload to resize
		 * @param resizeRequest the resize requested parameters
		 * @param opts raw + additional options
		 * @return Response from API. Errors should be returned in the errors Map with the key being the field name and the error
		 * message as the value. The possible field names are: "networkInterface", "plan", "volume". Each will result
		 * in an error for the entire section.
		 * <p>
		 * For example, an invalid configuration in the volumes section could be specified like this:
		 * <pre><code>
		 *	return ServiceResponse.error('Failed to resize', [volume:'Your error message here.'])
		 * </code></pre>
		 * @since 1.2.12
		 */
		default ServiceResponse<ValidateResizeWorkloadResponse> validateResizeWorkload(Instance instance, Workload workload, ResizeRequest resizeRequest, Map opts) {
			ValidateResizeWorkloadResponse response = new ValidateResizeWorkloadResponse();
			response.allowed = true;
			response.hotResize = false;
			return new ServiceResponse<>(true, null, null, response);
		}

		/**
		 * Whether the submitted resize/reconfigure options contain a provider-specific configuration change
		 * (distinct from the plan/memory/cores/volume/network changes core already detects on its own) that
		 * requires {@link #resizeWorkload} to be invoked even though none of those other values changed.
		 * <p>
		 * Core only calls {@code resizeWorkload} when it detects a memory/core/socket/volume/controller/network
		 * change; a resize/reconfigure request that only changes a provider-specific config value (with no other
		 * change) would otherwise be silently dropped before ever reaching the plugin. Providers that have such a
		 * config value should override this method to compare the submitted value
		 * in {@code opts} against the workload's currently configured value and return {@code true} when they
		 * differ.
		 * <p>
		 * Defaults to {@code false}, so providers that don't override this method see no change in behavior.
		 * @param instance to resize
		 * @param workload to resize
		 * @param resizeRequest the resize requested parameters
		 * @param opts raw + additional options
		 * @return true if the plugin has detected a provider-specific configuration change that requires
		 * resizeWorkload to run
		 * @since 1.5.1
		 */
		default boolean hasConfigChanges(Instance instance, Workload workload, ResizeRequest resizeRequest, Map opts) {
			return false;
		}

		/**
		 * Reports provider-specific configuration differences for a workload resize request.
		 * This is separate from {@link #hasConfigChanges(Instance, Workload, ResizeRequest, Map)}, which remains an
		 * apply-time check for submitted workload resize options.
		 * <p>
		 * A successful response contains a {@link ConfigChangeResponse} with {@link ConfigChange} entries for the
		 * provider-specific {@code field}, its {@code currentValue}, and the {@code requestedValue}. Core knows the target workload and server from this
		 * call, so entries do not need to repeat those identifiers. Consumers must preserve an unsuccessful provider
		 * response rather than treating it as an empty successful change list.
		 * @param instance the instance whose workload is being compared
		 * @param workload the workload whose current configuration is being compared
		 * @param resizeRequest the resize requested parameters
		 * @param opts raw + additional options used to perform the comparison
		 * @return a successful response containing an empty {@code changes} list unless overridden by the provider
		 * @since 1.6.1
		 */
		default ServiceResponse<ConfigChangeResponse> getConfigChanges(Instance instance, Workload workload, ResizeRequest resizeRequest, Map opts) {
			return ServiceResponse.success(new ConfigChangeResponse());
		}
	}

	/**
	 * Allows the workload to be resized with assistance in core for common concerns like adding/removing models, IPAM,
	 * storage and network provider hooks.
	 *
	 * @since 1.2.13
	 * @author Mike Carlin
	 */
	interface ResizeV2Facet {
		/**
		 * Validates the provided resize options of an instance's workload. A return of success = false will halt the
		 * resize and display errors.
		 * <p>
		 * Note: this functionality in the UI is called 'Reconfigure'.
		 * @param instance to resize
		 * @param workload to resize
		 * @param resizeRequest the resize requested parameters
		 * @param opts raw + additional options
		 * @return Response from API.Errors should be returned in the errors Map with the key being the field name and the error
		 * message as the value. The possible field names are: "networkInterface", "plan", "volume". Each will result
		 * in an error for the entire section.
		 * <p>
		 * For example, an invalid configuration in the volumes section could be specified like this:
		 * <pre><code>
		 *	return ServiceResponse.error('Failed to resize', [volume:'Your error message here.'])
		 * </code></pre>
		 * @since 1.2.13
		 */
		default ServiceResponse<ValidateResizeV2WorkloadResponse> validateResizeWorkload(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts) {
			ValidateResizeV2WorkloadResponse response = new ValidateResizeV2WorkloadResponse();
			response.allowed = true;
			response.hotResize = false;
			return new ServiceResponse<>(true, null, null, response);
		}

		/**
		 * Prepares the resize operation.
		 * <p>
		 * This gives the plugin a chance to modify anything about the request before core initiates IPAM,
		 * storage provider, and network provider calls.
		 * @param instance The parent instance for the workload
		 * @param workload The workload to resize
		 * @param resizeRequest The request containing what's to be done in the resize operation
		 * @param opts raw + additional options. This will be passed to each call along in the resize flow and can
		 *             be used to carry state between calls.
		 * @return Response indicating success of operation
		 */
		default ServiceResponse<PrepareResizeV2WorkloadResponse> prepareResizeWorkload(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts) {
			return ServiceResponse.success(new PrepareResizeV2WorkloadResponse());
		}

		/**
		 * Whether the submitted resize/reconfigure options contain a provider-specific configuration change
		 * (distinct from the plan/memory/cores/volume/network changes core already detects on its own) that
		 * requires {@link #resizeWorkload} to be invoked even though none of those other values changed.
		 * <p>
		 * Core only calls {@code resizeWorkload} when it detects a memory/core/socket/volume/controller/network
		 * change; a resize/reconfigure request that only changes a provider-specific config value (with no other
		 * change) would otherwise be silently dropped before ever reaching the plugin. Providers that have such a
		 * config value should override this method to compare the submitted value
		 * in {@code opts} against the workload's currently configured value and return {@code true} when they
		 * differ.
		 * <p>
		 * Defaults to {@code false}, so providers that don't override this method see no change in behavior.
		 * @param instance to resize
		 * @param workload to resize
		 * @param resizeRequest the resize requested parameters
		 * @param opts raw + additional options
		 * @return true if the plugin has detected a provider-specific configuration change that requires
		 * resizeWorkload to run
		 * @since 1.5.1
		 */
		default boolean hasConfigChanges(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts) {
			return false;
		}

		/**
		 * Reports provider-specific configuration differences for a workload resize request.
		 * This is separate from {@link #hasConfigChanges(Instance, Workload, ResizeV2Request, Map)}, which remains an
		 * apply-time check for submitted workload resize options.
		 * <p>
		 * A successful response contains a {@link ConfigChangeResponse} with {@link ConfigChange} entries for the
		 * provider-specific {@code field}, its {@code currentValue}, and the {@code requestedValue}. Core knows the target workload and server from this
		 * call, so entries do not need to repeat those identifiers. Consumers must preserve an unsuccessful provider
		 * response rather than treating it as an empty successful change list.
		 * @param instance the instance whose workload is being compared
		 * @param workload the workload whose current configuration is being compared
		 * @param resizeRequest the resize requested parameters
		 * @param opts raw + additional options used to perform the comparison
		 * @return a successful response containing an empty {@code changes} list unless overridden by the provider
		 * @since 1.6.1
		 */
		default ServiceResponse<ConfigChangeResponse> getConfigChanges(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts) {
			return ServiceResponse.success(new ConfigChangeResponse());
		}

		/**
		 * Request to scale the size of the Workload.
		 * <p>
		 * This is a chance for the plugin to take care of anything host related when adding/updating/deleting the volumes/nics/controllers.
		 * Any updates can be persisted into the models. With the return of a successful response, the following will occur:
		 * <ul>
		 *    <li>The ServicePlan, memory, cores, coresPerSocket, maxStorage values defined on ResizeRequest will be
		 *        set on the Workload and ComputeServer</li>
		 *    <li>Any model deletions specified in the resize request will cleaned up with their respective providers/IPAM
		 *        and deleted from the database. There is no need for the plugin to make calls to remove them.</li>
		 * </ul>
		 * @param instance The parent instance for the workload
		 * @param workload The workload to resize
		 * @param resizeRequest The request containing what's to be done in the resize operation
		 * @param opts raw + additional options.
		 * @return Response indicating success of operation
		 */
		ServiceResponse<ResizeV2WorkloadResponse> resizeWorkload(Instance instance, Workload workload, ResizeV2Request resizeRequest, Map opts);
	}


	public interface ImportWorkloadFacet {
		/**
		 * Import a workload to an image
		 * @param importWorkloadRequest The {@link ImportWorkloadRequest} containing the workload, source image, target image, image base path, and storage bucket
		 * @return A ServiceResponse indicating success or failure
		 */
		ServiceResponse<ImportWorkloadResponse> importWorkload(ImportWorkloadRequest importWorkloadRequest);
	}
}
