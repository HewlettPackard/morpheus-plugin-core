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
import com.morpheusdata.model.event.Event;
import com.morpheusdata.model.provisioning.NetworkConfiguration;
import com.morpheusdata.model.provisioning.RemoveWorkloadRequest;
import com.morpheusdata.model.provisioning.WorkloadRequest;
import com.morpheusdata.response.PrepareWorkloadResponse;
import com.morpheusdata.response.RemoveWorkloadResponse;
import com.morpheusdata.response.ServiceResponse;
import com.morpheusdata.views.HTMLResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * Provides a standard set of methods for interacting with networks.
 * This includes creating, editing, etc.
 *
 * @since 0.15.1
 * @author Bob Whiton, Dustin DeYoung
 */
public interface NetworkProvider extends PluginProvider, UIExtensionProvider {

	/** Network provider hooks for the per-host OS update lifecycle. */
	interface OsUpdateLifecycleFacet extends PluginProvider.OsUpdateLifecycleFacet {}

	/**
	 * Some older clouds have a network server type code that is the exact same as the cloud code. This allows one to set it
	 * to match and in doing so the provider will be fetched via the cloud providers {@link CloudProvider#getDefaultNetworkServerTypeCode()} method.
	 * @return code for overriding the ProvisionType record code property
	 */
	default String getNetworkServerTypeCode() {
		return getCode();
	}

	/**
	 * The CloudProvider code that this NetworkProvider should be attached to.
	 * When this NetworkProvider is registered with Morpheus, all Clouds that match this code will have a
	 * NetworkServer of this type attached to them. Network actions will then be handled via this provider.
	 * @return String Code of the Cloud type
	 */
	default String getCloudProviderCode() {return null;}

	/**
	 * The GenericProvider code that this NetworkProvider should be attached to. Should be used when there is no CloudProvider.
	 * @return String Code of the Cloud type
	 */
	default String getGenericProviderCode() {return null;}


	/**
	 * Grabs the description for the NetworkProvider
	 * @return String
	 */
	String getDescription();

	/**
	 * Provides a Collection of NetworkTypes that can be managed by this provider
	 * @return Collection of NetworkType
	 */
	Collection<NetworkType> getNetworkTypes();

	/**
	 * Provides a Collection of Router Types that can be managed by this provider
	 * @return Collection of NetworkRouterType
	 */
	Collection<NetworkRouterType> getRouterTypes();

	/**
	 * Provides a Collection Maps containing String key value pairs for available port types (e.g.):
	 *  [
	 *  	[id:'TCP', name:'TCP'],
	 *      [id:'UDP', name:'UDP']
	 *  ]
	 *
	 * @return Collection of Maps
	 */
	default Collection<Map> getPortTypes() {
		return new ArrayList<>();
	}

	Collection<OptionType> getOptionTypes();

	default Boolean isUserVisible() { return false; }

	/**
	 * A NetworkProvider should be marked as creatable if a network server
	 * integration can be added independently of a Cloud integration
	 * @return whether this NetworkProvider is creatable
	 */
	default Boolean getCreatable() { return false; }

	/**
	 * Returns the Network Integration logo for display when a user needs to view or add this integration
	 * @since 1.2.6
	 * @return Icon representation of assets stored in the src/assets of the project.
	 */
	default Icon getIcon() { return null; };

	default Collection<OptionType> getScopeOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getSwitchOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getNetworkOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getGatewayOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getRouterOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getLoadBalancerOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getRouteTableOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getSecurityGroupOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getRuleOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getFirewallGroupOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getEdgeClusterOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getDhcpServerOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getDhcpRelayOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<OptionType> getGroupOptionTypes() {
		return new ArrayList<>();
	}

	default Collection<SecurityGroupRuleTargetType> getSecurityGroupRuleIngressSourceTypes() { return  new ArrayList<>(); }

	default Collection<SecurityGroupRuleTargetType> getSecurityGroupRuleEgressSourceTypes() { return new ArrayList<>(); }

	default Collection<SecurityGroupRuleTargetType> getSecurityGroupRuleIngressDestTypes() { return new ArrayList<>(); }

	default Collection<SecurityGroupRuleTargetType> getSecurityGroupRuleEgressDestTypes() { return new ArrayList<>(); }

	default SecurityGroupProvider getSecurityGroupProvider() { return null; }

	default Collection<NetworkSwitchType> getNetworkSwitchTypes() { return new ArrayList<>(); }

	/**
	 * Returns whether or not this network implementation supports {@link NetworkSwitch}.  If true,
	 * this will enabled the Network Switch management panel in the user interface
	 * @return
	 */
	default Boolean hasSwitches() { return false; }

	/**
	 * Gets the {@link SwitchesProvider} used to list and manage switches and their ports. Only consulted when
	 * {@link #hasSwitches()} returns true.
	 * @return the SwitchesProvider, or null if switches are not supported
	 */
	default SwitchesProvider getSwitchesProvider() { return null; }

	/**
	 * Gets the floating ip provider
	 * @return FloatingIpProvider
	 */
	default FloatingIpProvider getFloatingIpProvider() { return null; }

	@Deprecated
	default ServiceResponse refresh() { return ServiceResponse.success(); }

	/**
	 * This method is triggered on a schedule to update entity information from the network integration itself.
	 * @param networkServer
	 * @return
	 */
	default ServiceResponse refresh(NetworkServer networkServer) { return ServiceResponse.success(networkServer); }

	/**
	 * This method is triggered on a schedule (once a day) to allow the network integration to perform operations
	 * critical to the health/stability of the integration.
	 * @since 1.2.11
	 * @param networkServer
	 * @return
	 */
	default ServiceResponse refreshDaily(NetworkServer networkServer) { return ServiceResponse.success(networkServer); }

	/**
	 * Validates the submitted network server information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param networkServer Network server information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse validateNetworkServer(NetworkServer networkServer, Map opts) { return ServiceResponse.success(); }

	/**
	 * Prepare the network information before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param network Network information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<Network> prepareNetwork(Network network, Map opts) {
		return ServiceResponse.success(network);
	}

	/**
	 * Validates the submitted network information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param network Network information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse validateNetwork(Network network, Map opts) {
		return ServiceResponse.success();
	}

	/**
	 * Creates the Network submitted
	 * @param network Network information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	ServiceResponse<Network> createNetwork(Network network, Map opts);

	/**
	 * Updates the Network submitted
	 * @param network Network information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	ServiceResponse<Network> updateNetwork(Network network, Map opts);

	/**
	 * Deletes the Network submitted
	 * @param network Network information
	 * @return ServiceResponse
	 */
	ServiceResponse deleteNetwork(Network network, Map opts);

	/**
	 * Prepare the subnet information before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param subnet NetworkSubnet information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkSubnet> prepareSubnet(NetworkSubnet subnet, Network network, Map opts) {
		return ServiceResponse.success(subnet);
	}

	/**
	 * Validates the submitted subnet information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param subnet NetworkSubnet information
	 * @param network Network to create the NetworkSubnet on
	 * @param opts additional configuration options. Mode value will be 'update' for validations during an update vs
	 * creation
	 * @return ServiceResponse
	 */
	default ServiceResponse validateSubnet(NetworkSubnet subnet, Network network, Map opts) {
		return ServiceResponse.success();
	}

	/**
	 * Creates the NetworkSubnet submitted
	 * @param subnet Network information
	 * @param network Network to create the NetworkSubnet on
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	ServiceResponse<NetworkSubnet> createSubnet(NetworkSubnet subnet, Network network, Map opts);

	/**
	 * Updates the NetworkSubnet submitted
	 * @param subnet NetworkSubnet information
	 * @param opts additional configuration options
	 * @param network Network that this NetworkSubnet is attached to
	 * @return ServiceResponse
	 */
	ServiceResponse<NetworkSubnet> updateSubnet(NetworkSubnet subnet, Network network, Map opts);

	/**
	 * Deletes the NetworkSubnet submitted
	 * @param subnet NetworkSubnet information
	 * @param network Network that this NetworkSubnet is attached to
	 * @return ServiceResponse
	 */
	ServiceResponse deleteSubnet(NetworkSubnet subnet, Network network, Map opts);

	/**
	 * Prepare the route information before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param network Network information
	 * @param networkRoute NetworkRoute to prepare
	 * @param routeConfig configuration options for the NetworkRoute
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRoute> prepareNetworkRoute(Network network, NetworkRoute networkRoute, Map routeConfig, Map opts) { return ServiceResponse.success(networkRoute); };

	/**
	 * Validate the submitted NetworkRoute information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param network Network information
	 * @param networkRoute NetworkRoute information
	 * @param opts additional configuration options. Mode value will be 'update' for validations during an update vs
	 * creation
	 * @return ServiceResponse
	 */
	default ServiceResponse validateNetworkRoute(Network network, NetworkRoute networkRoute, Map opts) { return ServiceResponse.success(); };

	/**
	 * Create the NetworkRoute submitted
	 * @param network Network information
	 * @param networkRoute NetworkRoute information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRoute> createNetworkRoute(Network network, NetworkRoute networkRoute, Map opts) { return ServiceResponse.success(networkRoute); };

	/**
	 * Update the NetworkRoute submitted
	 * @param network Network information
	 * @param networkRoute NetworkRoute information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRoute> updateNetworkRoute(Network network, NetworkRoute networkRoute, Map opts) { return ServiceResponse.success(networkRoute); };

	/**
	 * Delete the NetworkRoute submitted
	 * @param networkRoute NetworkRoute information
	 * @return ServiceResponse
	 */
	default ServiceResponse deleteNetworkRoute(NetworkRoute networkRoute, Map opts) { return ServiceResponse.success(); };


	/**
	 * Prepare the router information before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param router NetworkRouter information
	 * @param routerConfig router configuration options
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRouter> prepareRouter(NetworkRouter router, Map routerConfig, Map opts) {
		return ServiceResponse.success(router);
	}

	/**
	 * Validate the submitted NetworkRouter information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param router NetworkRouter information
	 * @param opts additional configuration options. Mode value will be 'update' for validations during an update vs
	 * creation
	 * @return ServiceResponse
	 */
	default ServiceResponse validateRouter(NetworkRouter router, Map opts) { return ServiceResponse.success(); };

	/**
	 * Create the NetworkRouter submitted
	 * @param router NetworkRouter information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRouter> createRouter(NetworkRouter router, Map opts) { return ServiceResponse.success(router); };

	/**
	 * Update the NetworkRouter submitted
	 * @param router NetworkRouter information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRouter> updateRouter(NetworkRouter router, Map opts) { return ServiceResponse.success(router); };

	/**
	 * Delete the NetworkRouter submitted
	 * @param router NetworkRouter information
	 * @return ServiceResponse
	 */
	default ServiceResponse deleteRouter(NetworkRouter router, Map opts) { return ServiceResponse.success(); };


	/**
	 * Prepare the route information before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param router NetworkRouter information
	 * @param route NetworkRoute to prepare
	 * @param routeConfig configuration options for the NetworkRoute
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRoute> prepareRouterRoute(NetworkRouter router, NetworkRoute route, Map routeConfig, Map opts) { return ServiceResponse.success(route); };

	/**
	 * Validate the submitted NetworkRoute information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param router NetworkRouter information
	 * @param route NetworkRoute information
	 * @param opts additional configuration options. Mode value will be 'update' for validations during an update vs
	 * creation
	 * @return ServiceResponse
	 */
	default ServiceResponse validateRouterRoute(NetworkRouter router, NetworkRoute route, Map opts) { return ServiceResponse.success(); };

	/**
	 * Create the NetworkRoute submitted
	 * @param router NetworkRouter information
	 * @param route NetworkRoute information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRoute> createRouterRoute(NetworkRouter router, NetworkRoute route, Map opts) { return ServiceResponse.success(route); };

	/**
	 * Update the NetworkRoute submitted
	 * @param router NetworkRouter information
	 * @param route NetworkRoute information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<NetworkRoute> updateRouterRoute(NetworkRouter router, NetworkRoute route, Map opts) { return ServiceResponse.success(route); };

	/**
	 * Delete the NetworkRoute submitted
	 * @param router NetworkRouter information
	 * @param route NetworkRoute information
	 * @return ServiceResponse
	 */
	default ServiceResponse deleteRouterRoute(NetworkRouter router, NetworkRoute route, Map opts) { return ServiceResponse.success(); };


	/**
	 * Prepare the security group before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param securityGroup SecurityGroup information
	 * @param opts additional configuration options including all form data
	 * @return ServiceResponse
	 */
	default ServiceResponse<SecurityGroup> prepareSecurityGroup(SecurityGroup securityGroup, Map opts) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.prepareSecurityGroup(securityGroup, opts);
		} else {
			return ServiceResponse.success(securityGroup);
		}
	}

	/**
	 * Validates the submitted security group information.
	 * If a {@link ServiceResponse} is not marked as successful the validation results will be
	 * bubbled up to the user.
	 * @param securityGroup SecurityGroup information
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse validateSecurityGroup(SecurityGroup securityGroup, Map opts) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.validateSecurityGroup(securityGroup, opts);
		} else {
			return ServiceResponse.success(securityGroup);
		}
	}

	/**
	 * Creates a {@link SecurityGroupLocation } from the submitted {@link SecurityGroup }
	 * @param securityGroup SecurityGroup object
	 * @param opts additional configuration options
	 * @return ServiceResponse containing the resulting {@link SecurityGroupLocation } including the information (externalId, etc.)
	 *  which identifies the security group within the current context (usually a cloud).
	 */
	default ServiceResponse<SecurityGroupLocation> createSecurityGroup(SecurityGroup securityGroup, Map opts) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.createSecurityGroup(securityGroup, opts);
		} else {
			return ServiceResponse.success(new SecurityGroupLocation());
		}
	}

	/**
	 * Update the security group
	 * @param securityGroup SecurityGroup object
	 * @param opts additional configuration options
	 * @return ServiceResponse
	 */
	default ServiceResponse<SecurityGroup> updateSecurityGroup(SecurityGroup securityGroup, Map opts) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.updateSecurityGroup(securityGroup, opts);
		} else {
			return ServiceResponse.success(securityGroup);
		}
	}

	/**
	 * Delete a {@link SecurityGroup}
	 * @param securityGroup SecurityGroup object
	 * @return ServiceResponse
	 */
	default ServiceResponse deleteSecurityGroup(SecurityGroup securityGroup) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.deleteSecurityGroup(securityGroup);
		} else {
			return ServiceResponse.success();
		}
	}

	/**
	 * Delete a {@link SecurityGroupLocation}
	 * @param securityGroupLocation SecurityGroupLocation information
	 * @return ServiceResponse
	 */
	default ServiceResponse deleteSecurityGroupLocation(SecurityGroupLocation securityGroupLocation) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.deleteSecurityGroupLocation(securityGroupLocation);
		} else {
			return ServiceResponse.success();
		}
	}


	/**
	 * Prepare the security group rule before validate, create, and update.
	 * If a {@link ServiceResponse} is not marked as successful the parent process will be terminated
	 * and the results may be presented to the user.
	 * @param securityGroupRule SecurityGroupRule object
	 * @param opts additional configuration options including all form data
	 * @return ServiceResponse
	 */
	default ServiceResponse<SecurityGroupRule> prepareSecurityGroupRule(SecurityGroupRule securityGroupRule, Map opts) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.prepareSecurityGroupRule(securityGroupRule, opts);
		} else {
			return ServiceResponse.success(securityGroupRule);
		}
	}

	/**
	 * Validate the submitted security group rule object.
	 * If a {@link ServiceResponse} is not marked as successful the validation results in the <i>errors</i> and <i>msg</i> properties will be
	 * surfaced to the user interface.
	 * @param securityGroupRule SecurityGroupRule object
	 * @return ServiceResponse
	 */
	default ServiceResponse<SecurityGroupRule> validateSecurityGroupRule(SecurityGroupRule securityGroupRule) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.validateSecurityGroupRule(securityGroupRule);
		} else {
			return ServiceResponse.success(securityGroupRule);
		}
	}

	/**
	 * Creates a {@link SecurityGroupRuleLocation } from the submitted {@link SecurityGroupRule }
	 * @param securityGroupRule SecurityGroupRule object
	 * @return ServiceResponse containing the resulting {@link SecurityGroupRuleLocation } including the information (externalId, etc.)
	 *  which identifies the security group rule within the current context (usually a cloud).
	 */
	default ServiceResponse<SecurityGroupRuleLocation> createSecurityGroupRule(SecurityGroupLocation securityGroupLocation, SecurityGroupRule securityGroupRule) {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.createSecurityGroupRule(securityGroupLocation, securityGroupRule);
		} else {
			return ServiceResponse.success(new SecurityGroupRuleLocation());
		}
	}

	/**
	 * Update the security group rule
	 * @param securityGroupLocation the {@link SecurityGroupLocation }
	 * @param originalRule the rule before any updates were applied.
	 * @param updatedRule the rule with all updates applied
	 * @return {@link ServiceResponse }
	 */
	default ServiceResponse<SecurityGroupRule> updateSecurityGroupRule(SecurityGroupLocation securityGroupLocation, SecurityGroupRule originalRule, SecurityGroupRule updatedRule)  {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.updateSecurityGroupRule(securityGroupLocation, originalRule, updatedRule);
		} else {
			return ServiceResponse.success(updatedRule);
		}
	}

	/**
	 * Delete a {@link SecurityGroupRule}
	 * @param securityGroupLocation SecurityGroupLocation object
	 * @param rule SecurityGroupRule to be deleted
	 * @return ServiceResponse
	 */
	default ServiceResponse deleteSecurityGroupRule(SecurityGroupLocation securityGroupLocation, SecurityGroupRule rule)  {
		SecurityGroupProvider provider = getSecurityGroupProvider();
		if(provider != null) {
			return provider.deleteSecurityGroupRule(securityGroupLocation, rule);
		} else {
			return ServiceResponse.success();
		}
	}

	/**
	 * This method is called just before a workload is provisioned.  This can be used to perform any pre network
	 * initialization tasks prior to a VM/Container gets provisioned
	 * @param workloadRequest
	 * @return PrepareWorkloadResponse
	 */
	@Deprecated
	default PrepareWorkloadResponse prepareWorkload(WorkloadRequest workloadRequest) {
		return new PrepareWorkloadResponse();
	}

	/**
	 * This method is called right AFTER a workload has been removed from cloud/cluster.  This can be used to perform
	 * any post network cleanup operations required once a workload is removed.
	 * @param workloadRequest
	 * @return RemoveWorkloadResponse
	 */
	@Deprecated
	default RemoveWorkloadResponse deleteWorkload(RemoveWorkloadRequest workloadRequest) {
		return new RemoveWorkloadResponse();
	}

	/**
	 * Called for additional validation of of the bgp neighbor input parameters that the provider may require
	 * @param router {@link NetworkRouter}
	 * @param neighbor {@link NetworkRouterBgpNeighbor}
	 * @return An instance of {@link ServiceResponse}
	 */
	default ServiceResponse validateBgpNeighbor(NetworkRouter router, NetworkRouterBgpNeighbor neighbor) {
		return ServiceResponse.success();
	}

	/**
	 * This configuration stage is called before the actual bgp neighbor creation phase in case any pre initialization
	 * work needs to be done on the network infrastructure
	 * @param router {@link NetworkRouter}
	 * @param neighbor {@link NetworkRouterBgpNeighbor}
	 * @param config {@link Map} which contains additional configuration information provided by the framework
	 * @return An instance of {@link ServiceResponse}
	 */
	default ServiceResponse configureBgpNeighbor(NetworkRouter router, NetworkRouterBgpNeighbor neighbor, Map config) {
		return ServiceResponse.success();
	}

	/**
	 * This is called post configure and validation and is where you execute the necessary work on the underlying
	 * network infrastructure for bgp neighbor creation
	 * @param router {@link NetworkRouter}
	 * @param neighbor {@link NetworkRouterBgpNeighbor}
	 * @return An instance of {@link ServiceResponse}
	 */
	default ServiceResponse createBgpNeighbor(NetworkRouter router, NetworkRouterBgpNeighbor neighbor) {
		return ServiceResponse.success();
	}

	/**
	 * Execution step for updating the details of a bgp neighbor
	 * @param router {@link NetworkRouter}
	 * @param neighbor {@link NetworkRouterBgpNeighbor}
	 * @return An instance of {@link ServiceResponse}
	 */
	default ServiceResponse updateBgpNeighbor(NetworkRouter router, NetworkRouterBgpNeighbor neighbor) {
		return ServiceResponse.success();
	}

	/**
	 * Execution step for removing a bgp neighbor
	 * @param router {@link NetworkRouter}
	 * @param neighbor {@link NetworkRouterBgpNeighbor}
	 * @return An instance of {@link ServiceResponse}
	 */
	default ServiceResponse deleteBgpNeighbor(NetworkRouter router, NetworkRouterBgpNeighbor neighbor) {
		return ServiceResponse.success();
	}

	/**
	 * Integration details provided to your rendering engine
	 * @param networkServer details of a network server
	 * @return result of rendering a template
	 */
	default HTMLResponse renderTemplate(NetworkServer networkServer) {
		return null;
	}

	/**
	 * Some ProvisionProvider implementations may need to prepare something on the network server before the interface can be usable.
	 * For example, a BareMetal plugin may need to call these methods to enable switch port configurations via the server API so that they
	 * can be used.
	 *
	 * @author David Estes
	 * @since 1.2.4
	 */
	public interface ComputeServerInterfaceOperationFacet {
		/**
		 * Prepare the compute server interfaces for the Network Provider/Server before provisioning kicks off.
		 * @param server the workload server being deployed
		 * @param interfaces the interfaces on the server that are assigned to a network associated with this NetworkProvider.
		 * @return the success state of the operation
		 */
		public ServiceResponse<Void> prepareComputeServerInterfacesForServer(NetworkServer networkServer, ComputeServer server, List<ComputeServerInterface> interfaces);

		/**
		 * Release the compute server interfaces for the Network Provider/Server before teardown completes.
		 * @param server the workload server being deployed
		 * @param interfaces the interfaces on the server that are assigned to a network associated with this NetworkProvider.
		 * @return the success state of the operation
		 */
		public ServiceResponse<Void> releaseComputeServerInterfacesFromServer(NetworkServer networkServer, ComputeServer server, List<ComputeServerInterface> interfaces);
	}


	/**
	 * This interface is used to provide hooks for the HVM cluster provisioning for network providers to intercept workloads
	 * and manipulate them prior to the actual defining of the VM itself.  Useful for performing some network prep and/or
	 * metadata prep on the VM definition itself.
	 * @since 1.2.13
	 */
	public interface MvmProvisionFacet {
		/**
		 * This method is called just before a workload is provisioned.  This can be used to perform any pre network
		 * initialization tasks prior to a VM/Container gets provisioned
		 * @param workload the {@link Workload} being provisioned
		 * @param workloadRequest the {@link WorkloadRequest} containing provisioning details
		 * @param networkServer the {@link NetworkServer} the workload is being provisioned alongside
		 * @return {@link MvmWorkloadResponse}
		 */
		MvmWorkloadResponse prepareWorkload(Workload workload, WorkloadRequest workloadRequest, NetworkServer networkServer);

		/**
		 * This method is called right AFTER a workload has been removed from cloud/cluster.  This can be used to perform
		 * any post network cleanup operations required once a workload is removed.
		 * @param workload the {@link Workload} being removed
		 * @param workloadRequest the {@link RemoveWorkloadRequest} containing removal details
		 * @param networkServer the {@link NetworkServer} the workload is being removed from
		 * @return {@link MvmWorkloadResponse}
		 */
		MvmWorkloadResponse deleteWorkload(Workload workload, RemoveWorkloadRequest workloadRequest, NetworkServer networkServer);


		/**
		 * This hook is called prior to an HVM live migration operation.  Allows a network provider to perform any
		 * necessary pre-migration steps such as prepping network interfaces, etc.
		 * @param networkServer {@link NetworkServer} The network device tied to the VM network
		 * @param vm {@link ComputeServer} The VM being migrated between hosts
		 * @param sourceHost {@link ComputeServer} The source host the VM is migrating from
		 * @param targetHost {@link ComputeServer} The target host the VM is migrating to
		 * @return {@link ServiceResponse}
		 */
		default ServiceResponse preMigrationHook(NetworkServer networkServer, ComputeServer vm, ComputeServer sourceHost, ComputeServer targetHost) {
			return ServiceResponse.success();
		}

		/**
		 * This hook is called after an HVM live migration operation.  Allows a network provider to perform any
		 * necessary post-migration steps such as reconfiguring network interfaces, etc.
		 * @param networkServer {@link NetworkServer} The network device tied to the VM network
		 * @param vm {@link ComputeServer} The VM being migrated between hosts
		 * @param sourceHost {@link ComputeServer} The source host the VM is migrating from
		 * @param targetHost {@link ComputeServer} The target host the VM is migrating to
		 * @return {@link ServiceResponse}
		 */
		default ServiceResponse postMigrationHook(NetworkServer networkServer, ComputeServer vm, ComputeServer sourceHost, ComputeServer targetHost) {
			return ServiceResponse.success();
		}

		/**
		 * Data structure for holding MVM meta data configuration such as pre/post start scripts and placement info
		 */
		public static class MvmMetaDataConfig {
			public List<String> preStartScripts = new ArrayList<>();
			public List<String> postCleanupScripts = new ArrayList<>();
			public String placement;
		}

		/**
		 * Data structure for holding MVM workload response information
		 */
		public static class MvmWorkloadResponse {
			public Workload workload = null;
			public MvmMetaDataConfig mvmMetaDataConfig = null;
		}

		//TODO: add JAVADOC
		public interface FirewallGroupFacet {
			ServiceResponse deleteFirewallGroup(Account account, NetworkRouter router, ReferenceData group);
			ServiceResponse createFirewallGroup(Account account, NetworkRouter router, FirewallGroupConfig createConfig);
			ServiceResponse validateFirewallGroup(Account account, NetworkRouter router, FirewallGroupConfig createConfig);
		}
		public interface AppPortProfileFacet {
			ServiceResponse deleteAppPortProfile(Account account, NetworkRouter router, ReferenceData profile);
			ServiceResponse createAppPortProfile(Account account, NetworkRouter router, AppPortProfileConfig createConfig);
			ServiceResponse validateAppPortProfile(Account account, NetworkRouter router, AppPortProfileConfig createConfig);
		}
		public interface NATFacet {
			ServiceResponse validateNAT(Account account, NetworkRouter router, NATConfig createConfig);
			ServiceResponse createNAT(Account account, NetworkRouter router, NetworkRouterNAT nat, NATConfig createConfig);
			ServiceResponse updateNAT(Account account, NetworkRouter router, NetworkRouterNAT nat, NATConfig updateConfig);
			ServiceResponse deleteNAT(Account account, NetworkRouter router, NetworkRouterNAT nat);
		}

		public static class FirewallGroupConfig {
			public String name;
			public String description;
			public String groupType;
			public List<String> ipRange = new ArrayList<>();
		}

		public static class AppPortProfileConfig {
			public String name;
			public String description;
			public String protocol;
			public List<String> portRange = new ArrayList<>();
		}

		public static class NATConfig {
			//TODO: define properties
		}


	}

	/**
	 * Optional facet for the HVM Cluster Layout upgrade (Layout 1.3 OVS to Layout 2.0 Linux bridge). A network
	 * provider that owns network types on an HVM cluster implements it to describe how each of its networks is
	 * backed before and after the migration, and to create, remove and verify one host's libvirt networks from
	 * that description.
	 *
	 * <p>The appliance resolves this facet at the call site with {@code instanceof}, exactly as it does for
	 * {@link MvmProvisionFacet}. A provider that does not implement it builds and runs unchanged; the appliance
	 * then has no Layout 2.0 backing for that provider's network types, and a VM attached to such a network is
	 * reported as a pre-check blocker.</p>
	 *
	 * <p>All four operations return a {@link ServiceResponse}. The appliance calls them at these points of the
	 * migration:</p>
	 * <ul>
	 *   <li>Pre-check, before Start and again under the update lock at Start:
	 *   {@link #buildNetworkMapEntries(ComputeServerGroup, Collection)}. The appliance assembles the returned entries
	 *   into one {@link LayoutMigrationNetworkMap} per cluster and stores it on the cluster's maintenance-window
	 *   marker, so every host, every run and every VM migration uses the same map.</li>
	 *   <li>Host network step, on one host whose switches were just converted to Linux bridge, while it is in
	 *   maintenance: {@link #realizeHostNetworks(ComputeServer, LayoutMigrationNetworkMap)} then
	 *   {@link #removeLegacyHostNetworks(ComputeServer, LayoutMigrationNetworkMap)}.</li>
	 *   <li>Host post-check, right after that step, and cluster post-check, after the last host:
	 *   {@link #verifyHostNetworks(ComputeServer, LayoutMigrationNetworkMap)}.</li>
	 * </ul>
	 *
	 * @since 1.7.0
	 */
	public interface MvmLayout2MigrationFacet {

		/**
		 * Pre-check, read-only. Returns one {@link LayoutMigrationNetworkEntry} per network of this provider's types on
		 * the cluster: its legacy host backing, its Layout 2.0 backing, the VM definition change a guest NIC needs,
		 * and a blocker when the network has no Layout 2.0 path while VMs use it (for example an Overlay network,
		 * blocker code {@link LayoutMigrationNetworkEntry.BlockerCode#OVERLAY_IN_USE}). Reserved Layout 2.0 names
		 * are not known yet at this point; the appliance reserves them per imported switch and records them on the
		 * map at Start, so an entry names the switch and segment it targets rather than a counter.
		 *
		 * <p>This operation must not change anything on the appliance or the hosts. It is called on every pre-check
		 * run, from the dry run in the dialog and from the preflight under the update lock.</p>
		 *
		 * @param cluster the HVM cluster being migrated
		 * @param importedSwitches the {@link VirtualSwitch} records the operator imported for this cluster, the
		 *                         targets of the migrated networks
		 * @return the entries, or an error response whose message names the network that could not be mapped
		 */
		ServiceResponse<List<LayoutMigrationNetworkEntry>> buildNetworkMapEntries(ComputeServerGroup cluster, Collection<VirtualSwitch> importedSwitches);

		/**
		 * Host network step, idempotent. Defines, starts and marks autostart each Layout 2.0 libvirt network of one host from
		 * the map: the reserved bridge or libvirt network of its virtual switch, with its port groups and VLANs. A
		 * network that already exists and matches the map is left as it is and reported under
		 * {@link LayoutMigrationHostResult#getKept() kept}, so a run that failed part way can be repeated on the
		 * same host.
		 *
		 * <p>A failure response fails the host: the appliance leaves it in maintenance in its last safe state, and
		 * the next run calls this operation again. The result carried by a failure response should still list what
		 * was {@link LayoutMigrationHostResult#getCreated() created} and what
		 * {@link LayoutMigrationHostResult#getFailed() failed}, with a reason per failed network.</p>
		 *
		 * @param host a host whose switches have been converted to Linux bridge, in maintenance
		 * @param map the cluster's network map, with the names reserved per switch
		 * @return the networks created, kept and failed on this host
		 */
		ServiceResponse<LayoutMigrationHostResult> realizeHostNetworks(ComputeServer host, LayoutMigrationNetworkMap map);

		/**
		 * Host network step. Undefines each legacy OVS libvirt network and port group of one host that the map's legacy
		 * backings name. A network that is already gone is not a failure and is not reported under
		 * {@link LayoutMigrationHostResult#getFailed() failed}. Called after
		 * {@link #realizeHostNetworks(ComputeServer, LayoutMigrationNetworkMap)} succeeded on the same host.
		 *
		 * @param host the same converted host, in maintenance
		 * @param map the cluster's network map
		 * @return the networks removed and failed on this host
		 */
		ServiceResponse<LayoutMigrationHostResult> removeLegacyHostNetworks(ComputeServer host, LayoutMigrationNetworkMap map);

		/**
		 * Host and cluster post-checks, read-only. Checks one host against the map: each mapped libvirt network exists, is
		 * active and sits on the bridge the map names, and no libvirt network on the host still references an OVS
		 * bridge. Returns one {@link LayoutMigrationCheckResult} per failed finding, with the codes
		 * {@link LayoutMigrationCheckResult#CODE_NETWORK_MISSING},
		 * {@link LayoutMigrationCheckResult#CODE_NETWORK_ON_WRONG_BRIDGE} and
		 * {@link LayoutMigrationCheckResult#CODE_LEGACY_NETWORK_PRESENT}. An empty list means the host passes; any
		 * finding fails the host's post-check item.
		 *
		 * <p>This operation must not change anything on the host. It is not part of the pre-check, which only calls
		 * {@link #buildNetworkMapEntries(ComputeServerGroup, Collection)}.</p>
		 *
		 * @param host the host to verify
		 * @param map the cluster's network map
		 * @return the findings for this host; a failure response means the host could not be checked at all
		 */
		ServiceResponse<List<LayoutMigrationCheckResult>> verifyHostNetworks(ComputeServer host, LayoutMigrationNetworkMap map);
	}

	/**
	 * Enables remote update operations on Network Servers such as network switches or appliances.
	 *
	 * <p><strong>Update lifecycle:</strong> {@code validateUpdate} → {@code executeUpdate} → {@code postUpdate}.
	 * If {@code executeUpdate} or {@code postUpdate} fail, the appliance calls {@code rollbackUpdate}.
	 * {@code refreshUpdate} is used only to poll the status of a long-running async operation — it is
	 * <strong>not</strong> part of the rollback path.</p>
	 *
	 * <p><strong>Parameter ordering note:</strong> {@code NetworkUpdateFacet} takes {@code (NetworkServer, UpdateDefinition)}
	 * — the server instance comes first. This is the opposite of {@code ComputeUpdateFacet}, which takes
	 * {@code (UpdateDefinition, ComputeServer...)}. Keep this in mind when implementing across resource types.</p>
	 *
	 * <p>{@link com.morpheusdata.model.UpdateDefinition} describes the <em>available update</em> (what to apply),
	 * scoped to a resource type via {@code refType}/{@code refId}. {@link com.morpheusdata.model.UpdateOperation}
	 * describes the <em>in-progress execution</em> on a specific instance, and is what {@code refreshUpdate}
	 * and {@code rollbackUpdate} operate against.</p>
	 */
	public interface NetworkUpdateFacet extends UpdateFacet<NetworkServer> {

		/**
		 * Perform a validation of the update against the target network server. Check prerequisites,
		 * compatibility, or other conditions to ensure the update can be applied successfully.
		 *
		 * @param networkServer the target device to be updated
		 * @param update the update definition containing the details of the update to be applied
		 * @return a ServiceResponse with any errors if validation failed or a success response if validation passed
		 */
		ServiceResponse<UpdateOperation> validateUpdate(NetworkServer networkServer, UpdateDefinition update);

		/**
		 * Execute the update on the target network server. Called after {@code validateUpdate} succeeds.
		 * On failure, the appliance will call {@code rollbackUpdate}.
		 *
		 * @param networkServer the target device to be updated
		 * @param update the update definition containing the details of the update to be applied
		 * @return a ServiceResponse indicating the success or failure of the update operation
		 */
		ServiceResponse<UpdateOperation> executeUpdate(NetworkServer networkServer, UpdateDefinition update);

		/**
		 * Poll the status of a long-running update operation. Called by the appliance when an
		 * {@code UpdateOperation} is in a pending/in-progress state and needs a status refresh.
		 * This method is <strong>not</strong> called as part of the rollback path — use {@code rollbackUpdate}
		 * for failure recovery.
		 *
		 * @param networkServer the target device being updated
		 * @param updateOperation the in-progress operation whose status should be refreshed
		 * @return a ServiceResponse with the updated operation state
		 */
		ServiceResponse<UpdateOperation> refreshUpdate(NetworkServer networkServer, UpdateOperation updateOperation);

		/**
		 * Post-update operations: cleanup, verification, or other finalization steps. Called after
		 * {@code executeUpdate} completes successfully. On failure, the appliance will call {@code rollbackUpdate}.
		 *
		 * @param networkServer the target device that was updated
		 * @param update the update definition
		 * @return a ServiceResponse indicating the success or failure of post-update steps
		 */
		ServiceResponse<UpdateOperation> postUpdate(NetworkServer networkServer, UpdateDefinition update);

		/**
		 * Roll back the update on the target network server. Called by the appliance when {@code executeUpdate}
		 * or {@code postUpdate} returns a failure response. Implement idempotent cleanup here.
		 *
		 * @param networkServer the target device to roll back
		 * @param update the update definition for the operation being rolled back
		 * @return a ServiceResponse indicating the success or failure of the rollback operation
		 */
		ServiceResponse<UpdateOperation> rollbackUpdate(NetworkServer networkServer, UpdateDefinition update);
	}

	public interface NetworkConfigurationDriftCheckFacet extends ConfigurationDriftCheckFacet<NetworkServer> {

		/**
		 * Perform a configuration drift check on the target device.  This is useful for ensuring that the
		 * configuration within Morpheus matches the actual configuration on the target device.
		 *
		 * @param networkServer the target device to check for configuration drift
		 * @param checkLevel the level of the drift check to perform (e.g., all, update)
		 * @return a ServiceResponse with any errors if drift is detected or a success response if no drift is detected
		 */
		ServiceResponse<DriftState> runConfigurationDriftCheck(NetworkServer networkServer, CheckLevel checkLevel);

		/**
		 * Retrieve details about the configuration that is required by a System plugin to crosscheck data against a whole system.
		 *
		 * @param networkServer the target device to check
		 * @return a ServiceResponse containing details about the configuration drift
		 */
		ServiceResponse<DriftState> getConfigurationDriftDetails(NetworkServer networkServer, DriftState driftState);
	}
}
