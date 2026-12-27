package com.example.backend_pj4.infrastructure.database.seeders;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend_pj4.infrastructure.database.entities.MembershipPlanJpaEntity;
import com.example.backend_pj4.infrastructure.database.repositories.MembershipPlanJpaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class MembershipPlanDataSeeder implements CommandLineRunner {

    private final MembershipPlanJpaRepository membershipPlanRepository;

    @Override
    @Transactional
    public void run(String... args) {
        List<MembershipPlanSeed> plans = List.of(
                new MembershipPlanSeed(
                        "Gói Tháng", "goi-thang", new BigDecimal("10000.00"), 30, 2,
                        false, "720p HD",
                        "Không giới hạn băng thông xem phim\n"
                                + "Ưu tiên hỗ trợ kỹ thuật 24/7\n"
                                + "Kho phim chiếu rạp mới nhất",
                        true),
                new MembershipPlanSeed(
                        "Gói Quý (3 tháng)", "goi-quy-3-thang", new BigDecimal("30000.00"), 90, 5,
                        true, "2K QHD",
                        "Không giới hạn băng thông xem phim\n"
                                + "Ưu tiên hỗ trợ kỹ thuật 24/7\n"
                                + "Kho phim chiếu rạp mới nhất",
                        true),
                new MembershipPlanSeed(
                        "Gói Năm (12 tháng)", "goi-nam-12-thang", new BigDecimal("100000.00"), 360, 10,
                        true, "4K Ultra HD",
                        "Tất cả các ưu đãi trong hệ thống\n"
                                + "Không giới hạn băng thông xem phim\n"
                                + "Ưu tiên hỗ trợ kỹ thuật 24/7\n"
                                + "Kho phim chiếu rạp mới nhất, cập nhật nhanh nhất",
                        true)
        );

        int inserted = 0;
        for (MembershipPlanSeed seed : plans) {
            if (membershipPlanRepository.existsBySlug(seed.slug())
                    || membershipPlanRepository.existsByName(seed.name())) {
                continue;
            }

            MembershipPlanJpaEntity entity = new MembershipPlanJpaEntity();
            entity.setName(seed.name());
            entity.setSlug(seed.slug());
            entity.setPrice(seed.price());
            entity.setDurationDays(seed.durationDays());
            entity.setMaxDevices(seed.maxDevices());
            entity.setCanDownload(seed.canDownload());
            entity.setVideoQuality(seed.videoQuality());
            entity.setDescription(seed.description());
            entity.setIsActive(seed.isActive());
            membershipPlanRepository.save(entity);
            inserted++;
        }

        log.info("Seeded {} default membership plans", inserted);
    }

    private record MembershipPlanSeed(
            String name,
            String slug,
            BigDecimal price,
            int durationDays,
            int maxDevices,
            boolean canDownload,
            String videoQuality,
            String description,
            boolean isActive
    ) {
    }
}
