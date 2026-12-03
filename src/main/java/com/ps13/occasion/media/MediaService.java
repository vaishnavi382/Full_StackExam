package com.ps13.occasion.media;

import com.ps13.occasion.common.BadRequestException;
import com.ps13.occasion.common.ResourceNotFoundException;
import com.ps13.occasion.common.UnauthorizedAccessException;
import com.ps13.occasion.occasion.OccasionPage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class MediaService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".webp"
    );

    private final MediaRepository mediaRepository;
    private final Path uploadRootPath;
    private final long maxFileSizeBytes;

    public MediaService(MediaRepository mediaRepository,
                        @Value("${app.upload.dir:uploads}") String uploadDir,
                        @Value("${app.upload.max-file-size-bytes:5242880}") long maxFileSizeBytes) {
        this.mediaRepository = mediaRepository;
        this.uploadRootPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxFileSizeBytes = maxFileSizeBytes;
        try {
            Files.createDirectories(this.uploadRootPath);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize upload directory: " + this.uploadRootPath, e);
        }
    }

    @Transactional
    public void saveImagesForPage(OccasionPage page, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return;
        }
        int nextOrder = page.getMediaList() != null ? page.getMediaList().size() : 0;
        Path pageDir = uploadRootPath.resolve("page-" + page.getId());
        try {
            Files.createDirectories(pageDir);
        } catch (IOException e) {
            throw new BadRequestException("Unable to create image storage folder.");
        }

        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            validateImageFile(file);

            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg";
            String extension = extractExtension(originalName);
            String storedFileName = UUID.randomUUID() + extension;
            Path targetPath = pageDir.resolve(storedFileName).normalize();

            if (!targetPath.startsWith(pageDir)) {
                throw new BadRequestException("Invalid file path.");
            }

            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new BadRequestException("Failed to store uploaded image: " + originalName);
            }

            Media media = new Media();
            media.setOccasionPage(page);
            media.setFileName(storedFileName);
            media.setOriginalFileName(originalName);
            media.setContentType(file.getContentType() != null ? file.getContentType() : "image/jpeg");
            media.setFileSize(file.getSize());
            media.setStoragePath(targetPath.toString());
            media.setPublicUrl("/uploads/page-" + page.getId() + "/" + storedFileName);
            media.setDisplayOrder(nextOrder++);

            mediaRepository.save(media);
        }
    }

    @Transactional
    public void cloneMediaForDuplicate(OccasionPage sourcePage, OccasionPage targetPage) {
        List<Media> sourceMedia = mediaRepository.findByOccasionPageIdOrderByDisplayOrderAscIdAsc(sourcePage.getId());
        if (sourceMedia.isEmpty()) {
            return;
        }
        Path targetDir = uploadRootPath.resolve("page-" + targetPage.getId());
        try {
            Files.createDirectories(targetDir);
        } catch (IOException e) {
            throw new BadRequestException("Unable to create image folder for duplicated page.");
        }

        for (Media item : sourceMedia) {
            Path srcPath = Paths.get(item.getStoragePath());
            String ext = extractExtension(item.getFileName());
            String newFileName = UUID.randomUUID() + ext;
            Path dstPath = targetDir.resolve(newFileName);

            if (Files.exists(srcPath)) {
                try {
                    Files.copy(srcPath, dstPath, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    continue;
                }
            }

            Media copy = new Media();
            copy.setOccasionPage(targetPage);
            copy.setFileName(newFileName);
            copy.setOriginalFileName(item.getOriginalFileName());
            copy.setContentType(item.getContentType());
            copy.setFileSize(item.getFileSize());
            copy.setStoragePath(dstPath.toString());
            copy.setPublicUrl("/uploads/page-" + targetPage.getId() + "/" + newFileName);
            copy.setDisplayOrder(item.getDisplayOrder());
            mediaRepository.save(copy);
        }
    }

    @Transactional
    public void deleteMedia(Long mediaId, Long creatorId, boolean isAdmin) {
        Media media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found."));
        if (!isAdmin && !media.getOccasionPage().getCreator().getId().equals(creatorId)) {
            throw new UnauthorizedAccessException("You are not allowed to delete this image.");
        }
        deletePhysicalFile(media.getStoragePath());
        mediaRepository.delete(media);
    }

    public void deletePhysicalFilesForPage(OccasionPage page) {
        if (page.getMediaList() != null) {
            for (Media media : page.getMediaList()) {
                deletePhysicalFile(media.getStoragePath());
            }
        }
        Path pageDir = uploadRootPath.resolve("page-" + page.getId());
        try {
            Files.deleteIfExists(pageDir);
        } catch (IOException ignored) {
        }
    }

    private void deletePhysicalFile(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(storagePath));
        } catch (IOException ignored) {
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file.getSize() > maxFileSizeBytes) {
            throw new BadRequestException("Image '" + file.getOriginalFilename() + "' exceeds the 5 MB limit.");
        }
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        String ext = extractExtension(originalName);

        if (!ALLOWED_CONTENT_TYPES.contains(contentType) || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BadRequestException("Unsupported image format for '" + file.getOriginalFilename()
                    + "'. Only JPG, JPEG, PNG, and WebP are allowed.");
        }

        // Verify non-WebP image headers with ImageIO; for WebP verify RIFF/WEBP magic bytes
        try (InputStream is = file.getInputStream()) {
            if (".webp".equals(ext)) {
                byte[] header = is.readNBytes(12);
                boolean isWebp = header.length == 12
                        && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                        && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
                if (!isWebp) {
                    throw new BadRequestException("Invalid WebP image file: " + file.getOriginalFilename());
                }
            } else {
                BufferedImage img = ImageIO.read(is);
                if (img == null) {
                    throw new BadRequestException("Invalid or corrupted image file: " + file.getOriginalFilename());
                }
            }
        } catch (IOException e) {
            throw new BadRequestException("Could not read uploaded image: " + file.getOriginalFilename());
        }
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0) {
            return "";
        }
        return filename.substring(idx).toLowerCase();
    }
}
