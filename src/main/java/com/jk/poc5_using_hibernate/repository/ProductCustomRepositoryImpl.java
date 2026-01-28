package com.jk.poc5_using_hibernate.repository;

import com.jk.poc5_using_hibernate.dto.ProductProjection;
import com.jk.poc5_using_hibernate.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ProductCustomRepositoryImpl implements ProductCustomRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<Product> filterProducts(String category, Double minPrice, Double maxPrice, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);

        List<Predicate> predicates = new ArrayList<>();

        // categoy filter
        if (category != null){
            predicates.add(cb.equal(root.get("category"), category));
        }

        // price filter
        if (minPrice != null){
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null){
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        // date range filter
        if (startDate != null){
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
        }
        if (endDate != null){
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        // Sorting from Pageable
        pageable.getSort().forEach(order -> {
            if (order.isAscending())
                cq.orderBy(cb.asc(root.get(order.getProperty())));
            else
                cq.orderBy(cb.desc(root.get(order.getProperty())));
        });

        TypedQuery<Product> query = em.createQuery(cq);

        // pagination
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        // total count query
        var countCq = cb.createQuery(Long.class);
        var countRoot = countCq.from(Product.class);
        countCq.select(cb.count(countRoot)).where(predicates.toArray(new Predicate[0]));
        Long total = em.createQuery(countCq).getSingleResult();

        return new PageImpl<>(query.getResultList(), pageable, total);
    }

    // Projection
    @Override
    public Page<ProductProjection> getNameAndPrice(Pageable pageable) {
        String jpql = "SELECT p.name AS name, p.price AS price FROM Product p";

        TypedQuery<ProductProjection> query = em.createQuery(jpql, ProductProjection.class);

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        return new PageImpl<>(query.getResultList(), pageable, query.getResultList().size());


    }
}
