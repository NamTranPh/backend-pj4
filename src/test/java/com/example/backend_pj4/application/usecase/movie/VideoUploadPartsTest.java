package com.example.backend_pj4.application.usecase.movie;

import java.util.List;
import org.junit.jupiter.api.Test;
import com.example.backend_pj4.application.service.VideoUploadParts;
import com.example.backend_pj4.common.constants.UploadConstants;
import com.example.backend_pj4.common.exceptions.CustomException;
import com.example.backend_pj4.domain.model.UploadPart;
import com.example.backend_pj4.domain.model.UploadSession;
import static org.assertj.core.api.Assertions.*;

class VideoUploadPartsTest {
    @Test
    void lastPartAt50GiBAndInvalidParts() {
        long max = UploadConstants.MAX_UPLOAD_SIZE_BYTES;
        long size = UploadConstants.PART_SIZE_BYTES;
        assertThat(VideoUploadParts.size(max, 3200)).isEqualTo(size);
        assertThatThrownBy(() -> VideoUploadParts.size(max, 3201)).isInstanceOf(CustomException.class);
        assertThatThrownBy(() -> VideoUploadParts.validate(max, 1, size, "part-1")).isInstanceOf(CustomException.class);
        assertThatThrownBy(() -> VideoUploadParts.validate(max, 1, size - 1, "0".repeat(32)))
                .isInstanceOf(CustomException.class);
        UploadPart part = UploadPart.builder().partNumber(1).sizeBytes(size).etag("0".repeat(32)).build();
        var incomplete = UploadSession.builder().fileSizeBytes(size + 1).parts(List.of(part)).build();
        assertThatThrownBy(() -> VideoUploadParts.ordered(incomplete)).isInstanceOf(CustomException.class);
        assertThatThrownBy(() -> VideoUploadParts.ordered(incomplete.toBuilder().parts(List.of(part, part)).build()))
                .isInstanceOf(CustomException.class);
    }
}
