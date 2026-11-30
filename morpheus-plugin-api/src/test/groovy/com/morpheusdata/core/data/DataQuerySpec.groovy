package com.morpheusdata.core.data

import com.morpheusdata.model.Account
import com.morpheusdata.model.User
import spock.lang.Specification

class DataQuerySpec extends Specification {
	void 'clone preserves query options while isolating parameter and collection changes'() {
		given:
		Account account = new Account(id: 7L)
		User user = new User(id: 3L, account: account)
		DataFilter filter = new DataFilter('name', 'cloud')
		Map options = [scope: 'all']
		DataQuery query = new DataQuery(
			user: user,
			account: account,
			phrase: 'cloud',
			max: 25L,
			offset: 2L,
			sort: 'name',
			order: DataQuery.SortOrder.desc,
			propertyList: ['id']
		).withFilter(filter).withJoin('account')
		query.parameters.putAll([isExport: true, options: options])

		when:
		DataQuery copy = query.clone()

		then:
		!copy.is(query)
		copy.user.is(user)
		copy.account.is(account)
		copy.phrase == query.phrase
		copy.max == query.max
		copy.offset == query.offset
		copy.sort == query.sort
		copy.order == query.order
		copy.parameters == query.parameters
		!copy.parameters.is(query.parameters)
		copy.parameters.options.is(options)
		copy.filters == query.filters
		!copy.filters.is(query.filters)
		copy.filters.first().is(filter)
		copy.joins == query.joins
		!copy.joins.is(query.joins)
		copy.propertyList == query.propertyList
		!copy.propertyList.is(query.propertyList)

		when:
		copy.max = 1L
		copy.parameters.isExport = false
		copy.withFilter('active', true)
		copy.withJoin('owner')
		copy.propertyList.add('name')

		then:
		query.max == 25L
		query.parameters == [isExport: true, options: options]
		query.filters == [filter]
		query.joins == ['account']
		query.propertyList == ['id']
		copy.filters.size() == 2
		copy.joins == ['account', 'owner']
		copy.propertyList == ['id', 'name']
	}

	void 'clone preserves subclass type and fields'() {
		given:
		DatasetQuery query = new DatasetQuery(
			namespace: 'catalog',
			key: 'clouds',
			valueField: 'id',
			max: 25L
		)

		when:
		DataQuery copy = query.clone()

		then:
		!copy.is(query)
		copy instanceof DatasetQuery
		copy.namespace == 'catalog'
		copy.key == 'clouds'
		copy.valueField == 'id'
		copy.max == 25L
	}

	void 'clone preserves null query containers'() {
		given:
		DataQuery query = new DataQuery(parameters: null, filters: null, joins: null, propertyList: null)

		when:
		DataQuery copy = query.clone()

		then:
		!copy.is(query)
		copy.parameters == null
		copy.filters == null
		copy.joins == null
		copy.propertyList == null
	}
}
