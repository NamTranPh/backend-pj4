package com.example.backend_pj4.application.service;

import java.util.Comparator;
import java.util.List;

import com.example.backend_pj4.common.constants.ErrorCode;
import com.example.backend_pj4.common.constants.UploadConstants;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.UploadPart;
import com.example.backend_pj4.domain.model.UploadSession;

public final class VideoUploadParts {
    private VideoUploadParts() {}

    public static long size(long fileSize, int number) {
        long offset = (number - 1L) * UploadConstants.PART_SIZE_BYTES;
        if (number < 1 || offset >= fileSize) {
            throw new CustomException(ErrorCode.UPLOAD_INVALID_PART);
        }
        return Math.min(UploadConstants.PART_SIZE_BYTES, fileSize - offset);
    }

    public static String validate(long fileSize, int number, long bytes, String etag) {
        String value = etag == null ? "" : etag.trim().replaceFirst("^\"([^\"]+)\"$", "$1");
        if (size(fileSize, number) != bytes || !value.matches("(?i)[0-9a-f]{32}")) {
            throw new CustomException(ErrorCode.UPLOAD_INVALID_PART);
        }
        return value;
    }

    public static List<UploadPart> ordered(UploadSession session) {
        long bytes = session.getFileSizeBytes();
        List<UploadPart> parts = session.getParts().stream()
                .sorted(Comparator.comparingInt(UploadPart::getPartNumber)).toList();
        if (parts.size() != Math.ceilDiv(bytes, UploadConstants.PART_SIZE_BYTES)) {
            throw new CustomException(ErrorCode.UPLOAD_MISSING_PARTS);
        }
        for (int i = 0; i < parts.size(); i++) {
            UploadPart part = parts.get(i);
            if (part.getPartNumber() != i + 1) {
                throw new CustomException(ErrorCode.UPLOAD_MISSING_PARTS);
            }
            validate(bytes, i + 1, part.getSizeBytes(), part.getEtag());
        }
        return parts;
    }
}
