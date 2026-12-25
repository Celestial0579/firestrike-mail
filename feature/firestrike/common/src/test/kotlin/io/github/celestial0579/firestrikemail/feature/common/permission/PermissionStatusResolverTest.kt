package io.github.celestial0579.firestrikemail.feature.common.permission

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class PermissionStatusResolverTest {

    @Test
    fun `granted permission shows the content, whatever else is known`() {
        for (requestedBefore in listOf(false, true)) {
            for (rationale in listOf(false, true)) {
                val status = PermissionStatusResolver.onOpen(
                    isGranted = true,
                    wasRequestedBefore = requestedBefore,
                    shouldShowRationale = rationale,
                )

                assertThat(status).isEqualTo(PermissionStatus.Granted)
            }
        }
    }

    @Test
    fun `first open of the screen requests the permission`() {
        val status = PermissionStatusResolver.onOpen(
            isGranted = false,
            wasRequestedBefore = false,
            shouldShowRationale = false,
        )

        assertThat(status).isEqualTo(PermissionStatus.RequestNeeded)
    }

    @Test
    fun `later open after a decline does not request again by itself`() {
        val status = PermissionStatusResolver.onOpen(
            isGranted = false,
            wasRequestedBefore = true,
            shouldShowRationale = true,
        )

        assertThat(status).isEqualTo(PermissionStatus.Denied)
    }

    @Test
    fun `later open when Android no longer shows its dialog points to the settings`() {
        val status = PermissionStatusResolver.onOpen(
            isGranted = false,
            wasRequestedBefore = true,
            shouldShowRationale = false,
        )

        assertThat(status).isEqualTo(PermissionStatus.DeniedPermanently)
    }

    @Test
    fun `dialog result granted`() {
        val status = PermissionStatusResolver.onResult(isGranted = true, shouldShowRationale = false)

        assertThat(status).isEqualTo(PermissionStatus.Granted)
    }

    @Test
    fun `dialog result declined once`() {
        val status = PermissionStatusResolver.onResult(isGranted = false, shouldShowRationale = true)

        assertThat(status).isEqualTo(PermissionStatus.Denied)
    }

    @Test
    fun `dialog result declined for good`() {
        val status = PermissionStatusResolver.onResult(isGranted = false, shouldShowRationale = false)

        assertThat(status).isEqualTo(PermissionStatus.DeniedPermanently)
    }
}
