package com.morpheusdata.core.providers

import com.morpheusdata.model.*
import com.morpheusdata.response.ServiceResponse
import spock.lang.Specification
import spock.lang.Unroll

class OsUpdateProviderSpec extends Specification {
	@Unroll
	void "OS update SPI preserves the typed signature of #name"() {
		when:
		def method = OsUpdateProvider.getDeclaredMethod(name, parameterTypes as Class[])

		then:
		method.genericReturnType.typeName == returnType
		method.varArgs == varargs
		!method.default

		where:
		name                           | parameterTypes                              | returnType                                                          | varargs
		'getSupportedClusterTypeCodes' | []                                          | "${Collection.name}<${String.name}>"                                 | false
		'validateOsUpdate'             | [UpdateDefinition, ComputeServer[]]         | "${ServiceResponse.name}<${UpdateOperation.name}>"                   | true
		'executeOsUpdate'              | [UpdateDefinition, ComputeServer[]]         | "${ServiceResponse.name}<${UpdateOperation.name}>"                   | true
		'postOsUpdate'                 | [UpdateDefinition, ComputeServer[]]         | "${ServiceResponse.name}<${UpdateOperation.name}>"                   | true
		'rollbackOsUpdate'             | [UpdateDefinition, ComputeServer[]]         | "${ServiceResponse.name}<${UpdateOperation.name}>"                   | true
		'refreshOsUpdate'              | [UpdateOperation, ComputeServer[]]          | "${ServiceResponse.name}<${UpdateOperation.name}>"                   | true
		'collectInventory'             | [ComputeServer]                             | "${ServiceResponse.name}<${HostSoftwareInventory.name}>"             | false
		'getAvailableUpdates'          | [ComputeServerGroup]                        | "${ServiceResponse.name}<${List.name}<${UpdateDefinition.name}>>"    | false
		'checkConformance'             | [ComputeServer, OsProfile]                  | "${ServiceResponse.name}<${ConformanceResult.name}>"                 | false
		'runPrecheck'                  | [ComputeServerGroup, List]                  | "${ServiceResponse.name}<${PrecheckReport.name}>"                    | false
		'enterMaintenanceMode'         | [ComputeServer]                             | "${ServiceResponse.name}<${MaintenanceResult.name}>"                 | false
		'exitMaintenanceMode'          | [ComputeServer]                             | "${ServiceResponse.name}<${MaintenanceResult.name}>"                 | false
		'reboot'                      | [ComputeServer]                             | "${ServiceResponse.name}<${RebootResult.name}>"                      | false
		'stageUpdate'                 | [ComputeServer, UpdateDefinition]           | "${ServiceResponse.name}<${StageResult.name}>"                       | false
		'getUpdateStrategy'           | [ComputeServerGroup]                        | OsProfile.UpdateStrategy.name                                        | false
	}

	void "precheck takes a list of hosts and provider can also implement firmware SPI"() {
		expect:
		OsUpdateProvider.getDeclaredMethod('runPrecheck', ComputeServerGroup, List)
			.genericParameterTypes[1].typeName == "${List.name}<${ComputeServer.name}>"
		PluginProvider.isAssignableFrom(OsUpdateProvider)
		OsUpdateProvider.isAssignableFrom(CombinedProvider)
		ServerFirmwareProvider.isAssignableFrom(CombinedProvider)
	}

	private static abstract class CombinedProvider implements OsUpdateProvider, ServerFirmwareProvider {}
}
