package vn.amaz.loanremind.messaging

import org.junit.Assert.assertEquals
import org.junit.Test

class SmsGatewayTest {
    @Test fun fakeGatewayNeverUsesRealSms() {
        val gateway = FakeSmsGateway()
        assertEquals(SmsDispatchState.SUBMITTED, gateway.send(SmsSendRequest("id", "0900000000", "test")).map { SmsDispatchState.SUBMITTED }.getOrThrow())
        assertEquals(1, gateway.sentRequests.size)
    }

    @Test fun composerFallbackKeepsDestinationAndBody() {
        val intent = SmsComposerFallback.intent("0900000000", "Xin chào")
        assertEquals("smsto:0900000000", intent.data.toString())
        assertEquals("Xin chào", intent.getStringExtra("sms_body"))
    }
}
