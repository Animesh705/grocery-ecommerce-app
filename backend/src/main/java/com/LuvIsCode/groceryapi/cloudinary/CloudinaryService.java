package com.LuvIsCode.groceryapi.cloudinary;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class CloudinaryService {

	private final CloudinaryProperties cloudinaryProperties;
	private final HttpClient httpClient;
	private final ObjectMapper objectMapper;

	public CloudinaryService(CloudinaryProperties cloudinaryProperties) {
		this.cloudinaryProperties = cloudinaryProperties;
		this.httpClient = HttpClient.newHttpClient();
		this.objectMapper = new ObjectMapper();
	}

	public List<String> uploadImages(List<MultipartFile> images) {
		if (images == null || images.isEmpty()) {
			return List.of();
		}

		List<String> uploadedUrls = new ArrayList<>();
		for (MultipartFile image : images) {
			if (image != null && !image.isEmpty()) {
				uploadedUrls.add(uploadImage(image));
			}
		}
		return uploadedUrls;
	}

	private String uploadImage(MultipartFile image) {
		long timestamp = Instant.now().getEpochSecond();
		String signature = sha1("timestamp=" + timestamp + cloudinaryProperties.getApiSecret());
		String boundary = "----GroceryApiBoundary" + timestamp + System.nanoTime();

		HttpRequest request = HttpRequest.newBuilder()
			.uri(URI.create("https://api.cloudinary.com/v1_1/" + normalizedCloudName() + "/image/upload"))
			.header("Content-Type", "multipart/form-data; boundary=" + boundary)
			.POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody(boundary, image, timestamp, signature)))
			.build();

		try {
			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new ResponseStatusException(
					HttpStatus.BAD_GATEWAY,
					"Cloudinary upload failed: " + cloudinaryErrorMessage(response.body())
				);
			}

			JsonNode json = objectMapper.readTree(response.body());
			String secureUrl = json.path("secure_url").asText(null);
			if (secureUrl == null || secureUrl.isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary upload response missing image URL");
			}
			return secureUrl;
		}
		catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary upload failed");
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary upload interrupted");
		}
	}

	private byte[] multipartBody(String boundary, MultipartFile image, long timestamp, String signature) {
		try {
			ByteArrayOutputStream body = new ByteArrayOutputStream();
			writeFormField(body, boundary, "api_key", cloudinaryProperties.getApiKey());
			writeFormField(body, boundary, "timestamp", String.valueOf(timestamp));
			writeFormField(body, boundary, "signature", signature);
			writeFileField(body, boundary, image);
			body.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
			return body.toByteArray();
		}
		catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to read image file");
		}
	}

	private void writeFormField(ByteArrayOutputStream body, String boundary, String name, String value) throws IOException {
		body.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
		body.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
		body.write(value.getBytes(StandardCharsets.UTF_8));
		body.write("\r\n".getBytes(StandardCharsets.UTF_8));
	}

	private void writeFileField(ByteArrayOutputStream body, String boundary, MultipartFile image) throws IOException {
		String filename = image.getOriginalFilename() == null ? "product-image" : image.getOriginalFilename();
		String contentType = image.getContentType() == null ? "application/octet-stream" : image.getContentType();
		body.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
		body.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n")
			.getBytes(StandardCharsets.UTF_8));
		body.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
		body.write(image.getBytes());
		body.write("\r\n".getBytes(StandardCharsets.UTF_8));
	}

	private String normalizedCloudName() {
		return cloudinaryProperties.getCloudName().trim().toLowerCase(Locale.ROOT);
	}

	private String cloudinaryErrorMessage(String responseBody) {
		try {
			JsonNode json = objectMapper.readTree(responseBody);
			String message = json.path("error").path("message").asText(null);
			if (message != null && !message.isBlank()) {
				return message;
			}
		}
		catch (RuntimeException exception) {
			return "upstream returned an unreadable error";
		}
		return "upstream rejected the upload";
	}

	private String sha1(String value) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-1");
			return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
		}
		catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-1 is not available", exception);
		}
	}
}
