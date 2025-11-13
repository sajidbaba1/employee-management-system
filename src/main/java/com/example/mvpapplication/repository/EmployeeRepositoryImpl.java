package com.example.mvpapplication.repository;

import com.example.mvpapplication.model.Employee;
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
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class EmployeeRepositoryImpl implements EmployeeRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Employee> search(String search, String department, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // Data query
        CriteriaQuery<Employee> dataCq = cb.createQuery(Employee.class);
        Root<Employee> dataRoot = dataCq.from(Employee.class);
        List<Predicate> dataPredicates = new ArrayList<>();

        if (StringUtils.hasText(search)) {
            String likePattern = "%" + search.toLowerCase() + "%";
            dataPredicates.add(cb.or(
                    cb.like(cb.lower(dataRoot.get("firstName")), likePattern),
                    cb.like(cb.lower(dataRoot.get("lastName")), likePattern),
                    cb.like(cb.lower(dataRoot.get("email")), likePattern)
            ));
        }

        if (StringUtils.hasText(department)) {
            dataPredicates.add(cb.equal(dataRoot.get("department"), department));
        }

        dataCq.where(dataPredicates.toArray(new Predicate[0]));

        if (pageable.getSort().isSorted()) {
            dataCq.orderBy(
                pageable.getSort().stream()
                    .map(order -> order.isAscending() ? cb.asc(dataRoot.get(order.getProperty())) : cb.desc(dataRoot.get(order.getProperty())))
                    .toList()
            );
        }

        TypedQuery<Employee> query = entityManager.createQuery(dataCq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Employee> employees = query.getResultList();

        // Count query
        CriteriaQuery<Long> countCq = cb.createQuery(Long.class);
        Root<Employee> countRoot = countCq.from(Employee.class);
        List<Predicate> countPredicates = new ArrayList<>();

        if (StringUtils.hasText(search)) {
            String likePattern = "%" + search.toLowerCase() + "%";
            countPredicates.add(cb.or(
                    cb.like(cb.lower(countRoot.get("firstName")), likePattern),
                    cb.like(cb.lower(countRoot.get("lastName")), likePattern),
                    cb.like(cb.lower(countRoot.get("email")), likePattern)
            ));
        }

        if (StringUtils.hasText(department)) {
            countPredicates.add(cb.equal(countRoot.get("department"), department));
        }

        countCq.select(cb.count(countRoot)).where(countPredicates.toArray(new Predicate[0]));
        Long count = entityManager.createQuery(countCq).getSingleResult();

        return new PageImpl<>(employees, pageable, count);
    }
}
