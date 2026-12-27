package com.example.backend_pj4.infrastructure.database.seeders;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.common.constants.enums.GenreStatus;
import com.example.backend_pj4.infrastructure.database.entities.GenreJpaEntity;
import com.example.backend_pj4.infrastructure.database.repositories.GenreJpaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class GenreDataSeeder implements CommandLineRunner {

    private final GenreJpaRepository genreRepository;

    @Override
    @Transactional
    public void run(String... args) {
        List<GenreSeed> genres = List.of(
                new GenreSeed("Hành động", "hanh-dong",
                        "Thể loại phim hành động với những pha võ thuật đỉnh cao, rượt đuổi nghẹt thở và chiến đấu mãn nhãn.",
                        "Swords"),
                new GenreSeed("Khoa học viễn tưởng", "khoa-hoc-vien-tuong",
                        "Phim lấy bối cảnh tương lai, công nghệ cao, du hành vũ trụ hoặc thế giới giả tưởng khoa học.",
                        "Bot"),
                new GenreSeed("Kinh dị", "kinh-di",
                        "Phim kinh dị, rùng rợn, ám ảnh tâm lý hoặc sinh tồn trước các thế lực siêu nhiên.",
                        "Ghost"),
                new GenreSeed("Hài hước", "hai-huoc",
                        "Phim hài, tình huống dở khóc dở cười, mang lại tiếng cười giải trí nhẹ nhàng.",
                        "Smile"),
                new GenreSeed("Tâm lý - Tình cảm", "tam-ly-tinh-cam",
                        "Phim khai thác cảm xúc, mối quan hệ tình yêu, gia đình và những giằng xé nội tâm.",
                        "Heart"),
                new GenreSeed("Hình sự - Tội phạm", "hinh-su-toi-pham",
                        "Phim điều tra, phá án, tội phạm học và đấu trí giữa cảnh sát và tội phạm.",
                        "Fingerprint"),
                new GenreSeed("Phiêu lưu", "phieu-luu",
                        "Hành trình khám phá vùng đất mới, thử thách và mạo hiểm của nhân vật chính.",
                        "Compass"),
                new GenreSeed("Hoạt hình", "hoat-hinh",
                        "Phim hoạt hình, anime, phim dành cho thiếu nhi và gia đình.",
                        "Gamepad2"),
                new GenreSeed("Tài liệu", "tai-lieu",
                        "Phim tài liệu, ghi chép thực tế về khoa học, lịch sử, tự nhiên và đời sống.",
                        "Film"),
                new GenreSeed("Cổ trang - Lịch sử", "co-trang-lich-su",
                        "Phim lấy bối cảnh lịch sử, thời phong kiến, cung đình hoặc chiến tranh cổ đại.",
                        "Crown")
        );

        int inserted = 0;
        for (GenreSeed seed : genres) {
            if (genreRepository.existsBySlug(seed.slug()) || genreRepository.existsByName(seed.name())) {
                continue;
            }

            GenreJpaEntity entity = new GenreJpaEntity();
            entity.setName(seed.name());
            entity.setSlug(seed.slug());
            entity.setDescription(seed.description());
            entity.setIcon(seed.icon());
            entity.setStatus(GenreStatus.ACTIVE);
            genreRepository.save(entity);
            inserted++;
        }

        log.info("Seeded {} default genres", inserted);
    }

    private record GenreSeed(String name, String slug, String description, String icon) {
    }
}
