package com.resizer.version1.service;
import java.io.IOException;

public interface ImageService {
    byte[] resize(byte[] input, Integer width, Integer height, Integer scalePercent,
                  boolean maintainAspect, Integer quality, String format) throws IOException;

    byte[] resizeFromUrl(String url, Integer width, Integer height, Integer scalePercent,
                         boolean maintainAspect, Integer quality, String format) throws IOException;

    byte[] compress(byte[] input, Integer quality, Integer targetSize, String format) throws IOException;

    byte[] compressFromUrl(String url, Integer quality, Integer targetSize, String format) throws IOException;

    byte[] convert(byte[] input, String format) throws IOException;

    byte[] convertFromUrl(String url, String format) throws IOException;
}

