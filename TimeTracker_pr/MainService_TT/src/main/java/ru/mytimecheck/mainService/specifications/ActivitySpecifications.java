package ru.mytimecheck.mainService.specifications;

import org.springframework.data.jpa.domain.Specification;
import ru.mytimecheck.mainService.models.entities.Activity;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;
import ru.mytimecheck.mainService.models.enums.ActivityType;

import java.time.OffsetDateTime;

public class ActivitySpecifications {

    public static Specification<Activity> hasActivityType(ActivityType activityType) {
        return (root, query, criteriaBuilder) -> {
            if (activityType == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("activityType"), activityType);
        };
    }

    public static Specification<Activity> hasActivityCategory(ActivityCategory activityCategory) {
        return (root, query, criteriaBuilder) -> {
            if (activityCategory == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("activityCategory"), activityCategory);
        };
    }

    public static Specification<Activity> appNameLikeIgnoreCase(String appName) {
        return (root, query, criteriaBuilder) -> {
            if (appName == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("appName")), "%" + appName.toLowerCase() + "%");
        };
    }

    public static Specification<Activity> urlLikeIgnoreCase(String url) {
        return (root, query, criteriaBuilder) -> {
            if (url == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("url")), "%" + url.toLowerCase() + "%");
        };
    }

    public static Specification<Activity> isConfirmed(Boolean confirmed) {
        return (root, query, criteriaBuilder) -> {
            if (confirmed == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("confirmed"), confirmed);
        };
    }

    public static Specification<Activity> timeBetween(OffsetDateTime startTime, OffsetDateTime endTime) {
        return (root, query, criteriaBuilder) -> {
            if (startTime == null && endTime == null) {
                return criteriaBuilder.conjunction();
            }
            if (startTime == null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("time"), endTime);
            }
            if (endTime == null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("time"), startTime);
            }
            return criteriaBuilder.between(root.get("time"), startTime, endTime);
        };
    }
}
