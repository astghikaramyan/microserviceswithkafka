org.springframework.cloud.contract.spec.Contract.make {
    description 'Create song metadata'
    request {
        method 'POST'
        url '/songs'
        headers {
            contentType(applicationJson())
        }
        body([
                id       : 1,
                name     : 'name',
                artist   : 'artist',
                album    : 'album',
                duration : '02:03',
                year     : '2020'
        ])
    }
    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body(
                id: 1
        )
    }
}


