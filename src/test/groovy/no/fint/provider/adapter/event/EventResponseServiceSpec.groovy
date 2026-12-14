package no.fint.provider.adapter.event

import no.fint.event.model.Event
import no.fint.oauth.TokenService

import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.test.web.client.MockServerRestTemplateCustomizer
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate
import spock.lang.Specification

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess

class EventResponseServiceSpec extends Specification {
    private EventResponseService eventResponseService
    private FintAdapterProps props
    private RestTemplate restTemplate

    void setup() {
        props = Mock(FintAdapterProps)
        restTemplate = Mock(RestTemplate)
        eventResponseService = new EventResponseService(props: props, restTemplate: restTemplate)
    }

    def "Post response"() {
        given:
        def event = new Event(orgId: 'rogfk.no')

        when:
        eventResponseService.postResponse(event)

        then:
        1 * props.getResponseEndpoint() >> 'http://localhost'
        1 * restTemplate.exchange('http://localhost', HttpMethod.POST, _ as HttpEntity, Void) >> ResponseEntity.ok().build()
    }

    def "Post response with the configured OAuth bearer token"() {
        given:
        def customizer = new MockServerRestTemplateCustomizer()
        def builder = new RestTemplateBuilder().customizers(customizer)
        TokenService tokenService = Stub() {
            getAccessToken() >> 'local-test-token'
        }
        ObjectProvider<TokenService> tokenServices = Stub() {
            getIfAvailable() >> tokenService
        }
        def client = new ProviderHttpConfiguration().providerRestTemplate(builder, tokenServices)
        def server = customizer.getServer(client)
        server.expect(requestTo('http://localhost/provider/response'))
                .andExpect(header(HttpHeaders.AUTHORIZATION, 'Bearer local-test-token'))
                .andRespond(withSuccess())
        eventResponseService = new EventResponseService(props: props, restTemplate: client)

        when:
        eventResponseService.postResponse(new Event(orgId: 'rogfk.no'))

        then:
        1 * props.getResponseEndpoint() >> 'http://localhost/provider/response'
        server.verify()
    }
}
