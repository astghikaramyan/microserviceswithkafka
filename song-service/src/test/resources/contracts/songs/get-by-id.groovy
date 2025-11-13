org.springframework.cloud.contract.spec.Contract.make {
    description 'Get song metadata by id'
    request {
        method 'GET'
        url('/songs/1')
    }
    response {
        status OK()
        headers { contentType(applicationJson()) }
        body([
                id       : 1,
                name     : 'name',
                artist   : 'artist',
                album    : 'album',
                duration : '02:03',
                year     : '2020'
        ])
    }
}


