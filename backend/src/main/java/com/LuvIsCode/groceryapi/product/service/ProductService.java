package com.LuvIsCode.groceryapi.product.service;

import java.util.List;

import com.LuvIsCode.groceryapi.auth.AuthenticatedPrincipalDto;
import com.LuvIsCode.groceryapi.cloudinary.CloudinaryService;
import com.LuvIsCode.groceryapi.product.Product;
import com.LuvIsCode.groceryapi.product.ProductRepository;
import com.LuvIsCode.groceryapi.product.dto.AddProductRequestDto;
import com.LuvIsCode.groceryapi.product.dto.ProductDataDto;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.ObjectMapper;

@Service
public class ProductService {

	private final ProductRepository productRepository;
	private final CloudinaryService cloudinaryService;
	private final ObjectMapper objectMapper;

	public ProductService(ProductRepository productRepository, CloudinaryService cloudinaryService) {
		this.productRepository = productRepository;
		this.cloudinaryService = cloudinaryService;
		this.objectMapper = new ObjectMapper();
	}

	public void addProduct(AddProductRequestDto request, AuthenticatedPrincipalDto seller) {
		ProductDataDto productData = parseProductData(request.getProductData());
		List<String> uploadedImages = cloudinaryService.uploadImages(request.getImages());

		Product product = new Product();
		product.setName(required(productData.getName(), "Product name is required"));
		product.setDescription(required(productData.getDescription(), "Product description is required"));
		product.setBrand(trimToNull(productData.getBrand()));
		product.setCategory(required(productData.getCategory(), "Product category is required"));
		product.setSubCategory(trimToNull(productData.getSubCategory()));
		product.setPrice(request.getPrice());
		product.setDiscountPrice(productData.getDiscountPrice());
		product.setStock(request.getStock());
		product.setSku(trimToNull(productData.getSku()));
		product.setWeight(trimToNull(productData.getWeight()));
		product.setImages(uploadedImages);
		product.setUnit(trimToNull(productData.getUnit()));
		product.setMinOrderQty(productData.getMinOrderQty());
		product.setMaxOrderQty(productData.getMaxOrderQty());
		product.setIsAvailable(productData.getIsAvailable());
		product.setIsFeatured(productData.getIsFeatured());
		product.setTags(productData.getTags());
		product.setSellerId(seller.email());
		product.setDeliveryTime(trimToNull(productData.getDeliveryTime()));
		product.setReturnable(productData.getReturnable());
		product.setCashOnDelivery(productData.getCashOnDelivery());

		productRepository.save(product);
	}

	private ProductDataDto parseProductData(String productData) {
		try {
			return objectMapper.readValue(productData, ProductDataDto.class);
		}
		catch (Exception exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product data must be valid JSON");
		}
	}

	private String required(String value, String message) {
		String trimmed = trimToNull(value);
		if (trimmed == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}
		return trimmed;
	}

	private String trimToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
