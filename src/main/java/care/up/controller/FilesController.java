package care.up.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import care.up.service.FilesStorageService;

@RestController
@RequestMapping("/files")
@CrossOrigin
public class FilesController {

	@Autowired
	FilesStorageService storageService;
	@GetMapping("/image/{filename}")

	public ResponseEntity<?> downloadImage(@PathVariable(name = "filename") String filename) {
	    Resource resource = storageService.load(filename);
		System.out.println(resource);

	    if (resource != null) {
	        try {
	            InputStream inputStream = resource.getInputStream();
	            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	            byte[] buffer = new byte[4096];
	            int bytesRead;
	            while ((bytesRead = inputStream.read(buffer)) != -1) {
	                outputStream.write(buffer, 0, bytesRead);
	            }
	            byte[] bytes = outputStream.toByteArray();
            
	            HttpHeaders headers = new HttpHeaders();
	            headers.setContentType(MediaType.IMAGE_JPEG);
	            headers.setContentDispositionFormData(filename, filename);
            
            // Close streams
            inputStream.close();
            outputStream.close();
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(bytes);
        } catch (IOException e) {
            return new ResponseEntity<>("Error reading file!", HttpStatus.NOT_FOUND);
        }
    } else {
        return new ResponseEntity<>("Could not read the file!", HttpStatus.NOT_FOUND);
    }
}

	@GetMapping("/{filename}")
	public ResponseEntity<?> getFile(@PathVariable(name = "filename") String filename) {
		Resource file = storageService.load(filename);
		System.out.println(file);

		if (file != null) {
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
					.body(file);
		} else {
			return new ResponseEntity<>("Could not read the file!", HttpStatus.NOT_FOUND);
		}

	}

	@DeleteMapping("/files/delete/{filename}")
	public ResponseEntity<?> deleteFile(@PathVariable(name = "filename") String filename) {
		if (storageService.deleteFileByName(filename)) {
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
					.body("file deleted successfully");
		} else {
			return new ResponseEntity<>("Could not delete the file!", HttpStatus.NOT_FOUND);
		}

	}
}
