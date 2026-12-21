package com.morpheusdata.core.providers

import com.morpheusdata.core.MorpheusContext
import com.morpheusdata.core.Plugin
import com.morpheusdata.model.Icon
import com.morpheusdata.model.StorageServer
import com.morpheusdata.model.StorageServerType
import com.morpheusdata.response.ServiceResponse
import com.morpheusdata.views.Renderer
import spock.lang.Specification

class StorageProviderPostDeleteSpec extends Specification {

	void "existing storage providers inherit a successful no-op callback"() {
		expect:
		new ExistingProvider().postDeleteStorageServer(new StorageServer(id: 1L), [:]).success
	}

	private static class ExistingProvider implements StorageProvider {
		MorpheusContext getMorpheus() { null }
		Plugin getPlugin() { null }
		String getCode() { 'existing' }
		String getName() { 'Existing' }
		String getDescription() { null }
		Icon getIcon() { null }
		Renderer<?> getRenderer() { null }
		StorageServerType getStorageServerType() { null }
		ServiceResponse verifyStorageServer(StorageServer server, Map opts) { ServiceResponse.success() }
		ServiceResponse initializeStorageServer(StorageServer server, Map opts) { ServiceResponse.success() }
		ServiceResponse refreshStorageServer(StorageServer server, Map opts) { ServiceResponse.success() }
	}
}
