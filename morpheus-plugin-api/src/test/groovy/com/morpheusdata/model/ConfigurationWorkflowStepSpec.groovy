package com.morpheusdata.model

import spock.lang.Specification

class ConfigurationWorkflowStepSpec extends Specification {

	void "displayOrder defaults to null and marks property dirty"() {
		given:
		ConfigurationWorkflowStep step = new ConfigurationWorkflowStep()

		expect:
		step.displayOrder == null

		when:
		step.setDisplayOrder(4)

		then:
		step.displayOrder == 4
		step.dirtyProperties.contains("displayOrder")
		step.dirtyPropertyValues.get("displayOrder") == 4
	}
}
