package br.com.core.base.api.common.specification;

import br.com.core.base.api.common.domain.BaseCreateAuditEntity;
import br.com.core.base.api.common.domain.BaseCreateAuditEntity_;
import br.com.core.base.api.common.domain.BaseEntity;
import br.com.core.base.api.common.domain.BaseEntity_;
import br.com.core.base.api.common.domain.BaseFullAuditEntity;
import br.com.core.base.api.common.domain.BaseFullAuditEntity_;
import br.com.core.base.api.common.dto.BaseCreateAuditFilter;
import br.com.core.base.api.common.dto.BaseFilter;
import br.com.core.base.api.common.dto.BaseFullAuditFilter;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.metamodel.SingularAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

public abstract class BaseSpecs {

    protected BaseSpecs() {}

    @FunctionalInterface
    public interface PredicateConsumer<T> {
        void accept(SpecBuilder<T> builder);
    }

    public static class SpecBuilder<T> {

        private final Root<T> root;
        private final CriteriaBuilder cb;
        private final List<Predicate> predicates = new ArrayList<>();

        public SpecBuilder(Root<T> root, CriteriaBuilder cb) {
            this.root = root;
            this.cb = cb;
        }

        public SpecBuilder<T> likeIgnoreCase(
                SingularAttribute<? super T, String> attribute, String value) {
            if (StringUtils.hasText(value)) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get(attribute)),
                                SpecUtils.containsIgnoreCase(value),
                                SpecUtils.LIKE_ESCAPE_CHAR));
            }
            return this;
        }

        public <V> SpecBuilder<T> equal(SingularAttribute<? super T, V> attribute, V value) {
            if (value != null) {
                predicates.add(cb.equal(root.get(attribute), value));
            }
            return this;
        }

        public <R, V> SpecBuilder<T> equalNested(
                SingularAttribute<? super T, R> relation,
                SingularAttribute<? super R, V> attribute,
                V value) {
            if (value != null) {
                predicates.add(cb.equal(root.get(relation).get(attribute), value));
            }
            return this;
        }

        public <V> SpecBuilder<T> in(
                SingularAttribute<? super T, V> attribute, Collection<V> values) {
            if (!CollectionUtils.isEmpty(values)) {
                predicates.add(root.get(attribute).in(values));
            }
            return this;
        }

        public <V extends Comparable<? super V>> SpecBuilder<T> greaterThanOrEqualTo(
                SingularAttribute<? super T, V> attribute, V value) {
            if (value != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get(attribute), value));
            }
            return this;
        }

        public <V extends Comparable<? super V>> SpecBuilder<T> lessThanOrEqualTo(
                SingularAttribute<? super T, V> attribute, V value) {
            if (value != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get(attribute), value));
            }
            return this;
        }

        public Root<T> root() {
            return root;
        }

        public CriteriaBuilder cb() {
            return cb;
        }

        public List<Predicate> predicates() {
            return predicates;
        }

        public Predicate build() {
            return cb.and(predicates.toArray(Predicate[]::new));
        }
    }

    protected static <T extends BaseEntity, F extends BaseFilter> Specification<T> buildBaseSpec(
            F filter, PredicateConsumer<T> customPredicates) {
        return (root, query, cb) -> {
            SpecBuilder<T> builder = new SpecBuilder<>(root, cb);
            if (filter != null) {
                addBasePredicates(builder, filter);
                customPredicates.accept(builder);
            }
            return builder.build();
        };
    }

    protected static <T extends BaseCreateAuditEntity, F extends BaseCreateAuditFilter>
            Specification<T> buildCreateAuditSpec(F filter, PredicateConsumer<T> customPredicates) {
        return (root, query, cb) -> {
            SpecBuilder<T> builder = new SpecBuilder<>(root, cb);
            if (filter != null) {
                addCreateAuditPredicates(builder, filter);
                customPredicates.accept(builder);
            }
            return builder.build();
        };
    }

    protected static <T extends BaseFullAuditEntity, F extends BaseFullAuditFilter>
            Specification<T> buildFullAuditSpec(F filter, PredicateConsumer<T> customPredicates) {
        return (root, query, cb) -> {
            SpecBuilder<T> builder = new SpecBuilder<>(root, cb);
            if (filter != null) {
                addFullAuditPredicates(builder, filter);
                customPredicates.accept(builder);
            }
            return builder.build();
        };
    }

    private static <T extends BaseEntity> void addBasePredicates(
            SpecBuilder<T> builder, BaseFilter filter) {
        builder.equal(BaseEntity_.publicId, filter.id());
    }

    private static <T extends BaseCreateAuditEntity> void addCreateAuditPredicates(
            SpecBuilder<T> builder, BaseCreateAuditFilter filter) {
        addBasePredicates(builder, filter);
        builder.greaterThanOrEqualTo(BaseCreateAuditEntity_.createdAt, filter.createdAtFrom())
                .lessThanOrEqualTo(BaseCreateAuditEntity_.createdAt, filter.createdAtTo());
    }

    private static <T extends BaseFullAuditEntity> void addFullAuditPredicates(
            SpecBuilder<T> builder, BaseFullAuditFilter filter) {
        addCreateAuditPredicates(builder, filter);
        builder.greaterThanOrEqualTo(BaseFullAuditEntity_.updatedAt, filter.updatedAtFrom())
                .lessThanOrEqualTo(BaseFullAuditEntity_.updatedAt, filter.updatedAtTo());
    }
}
