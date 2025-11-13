org.springframework.cloud.contract.spec.Contract.make {
    description 'Delete songs by csv ids'
    request {
        method 'DELETE'
        url('/songs') {
            queryParameters {
                parameter 'id': value(consumer(regex('^\\d+(,\\d+)*$')), producer('1,2,3'))
            }
        }
    }
    response {
        status OK()
        headers { contentType(applicationJson()) }
        body([
                ids: [1,2,3]
        ])
    }
}


