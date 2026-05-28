package com.programmingtechie.product_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.programmingtechie.product_service.dto.ProductRequest;
import com.programmingtechie.product_service.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.shaded.com.fasterxml.jackson.core.JsonProcessingException;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductServiceApplicationTests {

	@Container
	static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:4.4.2");
	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;
	@Autowired
	private ProductRepository productRepository;

	@DynamicPropertySource
	static void setProperties(DynamicPropertyRegistry dynamicPropertyRegistry){
		dynamicPropertyRegistry.add("spring.data.mongodb.uri",mongoDBContainer::getReplicaSetUrl);
	}

	//TESTS

	@Test
	void shouldCreateProduct() throws Exception {

		ProductRequest productRequest = getProductReq();

		//note: convert prodreq to string cause .content() only takes string
		String productReqString = objectMapper.writeValueAsString(productRequest);

		int size = productRepository.findAll().size();

		mockMvc.perform(MockMvcRequestBuilders.post("/api/product")
				.contentType(MediaType.APPLICATION_JSON)
				.content(productReqString))
				.andExpect(status().isCreated());

        Assertions.assertEquals(size+1, productRepository.findAll().size());
	}

	//HELPER METHODS
	private ProductRequest getProductReq(){
		return ProductRequest.builder()
				.name("iPhone 13")
				.desc("Its an iPhone 13")
				.price(BigDecimal.valueOf(12333))
				.build();
	}

	@Test
	void shouldReturnAllProducts() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/api/product")
				).andExpect(status().isOk());
	}
}
