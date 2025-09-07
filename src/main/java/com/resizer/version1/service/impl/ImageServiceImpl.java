package com.resizer.version1.service.impl;
import com.resizer.version1.service.ImageService;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;

@Service
public class ImageServiceImpl implements ImageService {


    @Override
    public byte[] resize(byte[] input, Integer width, Integer height, Integer scalePercent,
                         boolean maintainAspect, Integer quality, String format) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(input));

        Thumbnails.Builder<BufferedImage> builder = Thumbnails.of(image);

        if (scalePercent != null && scalePercent > 0) {
            builder.scale(scalePercent / 100.0);
        } else {
            builder.size(width != null ? width : image.getWidth(),
                    height != null ? height : image.getHeight());
        }

        if (quality != null) builder.outputQuality(quality / 100.0);
        if (StringUtils.hasText(format)) {
            builder.outputFormat(format);
        }else {
            builder.outputFormat("png");
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        builder.toOutputStream(baos);
        return baos.toByteArray();
    }

    @Override
    public byte[] resizeFromUrl(String url, Integer width, Integer height, Integer scalePercent,
                                boolean maintainAspect, Integer quality, String format) throws IOException {
        byte[] data = IOUtils.toByteArray(new URL(url));
        return resize(data, width, height, scalePercent, maintainAspect, quality, format);
    }


    @Override
    public byte[] compress(byte[] input, Integer quality, Integer targetSize, String format) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(input));
        String outFormat = StringUtils.hasText(format) ? format : "png";

        if (targetSize != null && targetSize > 0) {
            return compressToTargetSize(image, outFormat, targetSize);
        }

        double q = quality != null ? quality / 100.0 : 0.8;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        Thumbnails.Builder<BufferedImage> builder = Thumbnails.of(image)
                .scale(1.0)
                .outputQuality(q);

        builder.outputFormat(outFormat);
        builder.toOutputStream(baos);

        return baos.toByteArray();
    }


    private byte[] compressToTargetSize(BufferedImage image, String format, long targetSizeKB) throws IOException {
        long targetSizeBytes = targetSizeKB * 1024;

        double scale = 1.0;
        double quality = 0.95;
        byte[] bestMatch = null;
        long bestDiff = Long.MAX_VALUE;

        for (int attempt = 0; attempt < 20; attempt++) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            Thumbnails.Builder<BufferedImage> builder = Thumbnails.of(image)
                    .scale(scale)
                    .outputQuality(quality)
                    .outputFormat(format);

            builder.toOutputStream(baos);
            byte[] imageBytes = baos.toByteArray();

            long diff = Math.abs(imageBytes.length - targetSizeBytes);
            if (diff < bestDiff) {
                bestDiff = diff;
                bestMatch = imageBytes;
            }

            if (imageBytes.length >= targetSizeBytes * 0.95 && imageBytes.length <= targetSizeBytes * 1.05) {
                break;
            }

            if (imageBytes.length > targetSizeBytes) {
                if (quality > 0.3) {
                    quality -= 0.1;
                } else {
                    scale *= 0.9;
                }
            } else {
                if (quality < 0.95) {
                    quality += 0.05;
                } else {
                    scale *= 1.1;
                }
            }
        }

        return bestMatch;
    }





    @Override
    public byte[] compressFromUrl(String url, Integer quality, Integer targetSize, String format) throws IOException {
        byte[] data = IOUtils.toByteArray(new URL(url));
        return compress(data, quality, targetSize, format);
    }


    @Override
    public byte[] convert(byte[] input, String format) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(input));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, format, baos);
        return baos.toByteArray();
    }

    @Override
    public byte[] convertFromUrl(String url, String format) throws IOException {
        byte[] data = IOUtils.toByteArray(new URL(url));
        return convert(data, format);
    }
}

