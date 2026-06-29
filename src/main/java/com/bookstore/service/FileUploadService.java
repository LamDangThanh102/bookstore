package com.bookstore.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileUploadService {

	@Value("${app.upload.dir}")
	private String upLoadDir; // Giá trị là "uploads"

	public String upload(MultipartFile file, String folder) throws IOException {
		if (file == null || file.isEmpty())
			return null;

		// Kiểm tra định dạng
		String contentType = file.getContentType();
		if (contentType == null || !contentType.startsWith("image/"))
			throw new RuntimeException("Chỉ chấp nhận file ảnh!");

		// Tạo đường dẫn folder: uploads/products
		Path dirPath = Paths.get(upLoadDir, folder);
		if (!Files.exists(dirPath)) {
			Files.createDirectories(dirPath);
		}

		// Tạo tên file duy nhất
		String ext = getExtension(file.getOriginalFilename());
		String fileName = UUID.randomUUID().toString() + "." + ext;
		Path filePath = dirPath.resolve(fileName);

		// FIX SẬP: Dùng try-with-resources để tự động đóng InputStream
		// StandardCopyOption.REPLACE_EXISTING giúp ghi đè nếu trùng (an toàn hơn)
		try (var inputStream = file.getInputStream()) {
			Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
		}

		// Trả về path bắt đầu bằng / để hiển thị trên trình duyệt (Web Path)
		return "/" + upLoadDir + "/" + folder + "/" + fileName;
	}

	public void delete(String imageUrl) {
		if (imageUrl == null || imageUrl.startsWith("http"))
			return; // skip external URLs
		try {
			Path path = Paths.get(upLoadDir).resolve(imageUrl.replaceFirst("^/uploads/", ""));
			Files.deleteIfExists(path);
		} catch (Exception e) {
			log.warn("Không thể xoá file: {}", imageUrl);
		}
	}

	private String getExtension(String filename) {
		if (filename == null || !filename.contains("."))
			return "jpg";
		return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
	}
}