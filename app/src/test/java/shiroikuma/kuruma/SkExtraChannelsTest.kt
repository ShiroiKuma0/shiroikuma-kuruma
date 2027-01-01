package shiroikuma.kuruma

import aap_protobuf.service.ServiceOuterClass.Service
import aap_protobuf.service.inputsource.InputSourceServiceOuterClass.InputSourceService
import aap_protobuf.service.vendorextension.VendorExtensionServiceOuterClass.VendorExtensionService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkExtraChannelsTest {
    private fun vendor(name: String) = Service.newBuilder().setId(20).setVendorExtensionService(VendorExtensionService.newBuilder().setName(name)).build()

    @Test fun `inputs and Hotword are opened, another maker's extension is not`() {
        assertTrue(skExtraChannel(Service.newBuilder().setId(32).setInputSourceService(InputSourceService.newBuilder().addKeycodesSupported(84)).build()))
        assertTrue(skExtraChannel(vendor("com.google.android.projection.protocol.HotwordVendorExtension")))
        assertFalse(skExtraChannel(vendor("com.gm.vip")))
        assertFalse(skExtraChannel(Service.newBuilder().setId(1).build()))
    }

    @Test fun `one line a second of each kind, and an end to them`() {
        val limit = SkLineLimit(most = 3)
        assertEquals(0, limit.pass("a", 0))
        assertNull(limit.pass("a", 500))
        assertEquals(0, limit.pass("b", 500))
        assertEquals(1, limit.pass("a", 1000))
        assertNull(limit.pass("a", 9000))
    }
}
