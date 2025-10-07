package com.learning.order_service.clients;


import com.learning.order_service.dto.ProductDTO;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ProductServiceClient {

    private final RestTemplate restTemplate;

    public ProductServiceClient(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    public ProductDTO getProductById(Long productId){

        //not the best way (need to use Service Discovery like Netflix Eureka)
//        String url = "http://localhost:3000/api/product/getProductById/" + productId;


        // Here we are using Netflix Eureka Service Discovery
        String url = "http://ECOMMERCESPRING/api/product/getProductById/" + productId;

        ResponseEntity<ProductDTO> response = restTemplate.getForEntity(url, ProductDTO.class);
        return response.getBody();
    }
}
