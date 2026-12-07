package com.toast.delivery

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@Import(TestcontainersConfiguration::class)
@SpringBootTest
class ToastDeliveryApplicationTests {

	@Test
	fun contextLoads() {
	}

}
