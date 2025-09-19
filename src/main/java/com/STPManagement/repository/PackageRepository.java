package com.STPManagement.repository;

import com.STPManagement.entity.Package;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PackageRepository extends JpaRepository<Package, Long> {

    List<Package> findByCategoryAndIsActiveTrue(String category);

    List<Package> findByCategoryAndSubCategoryAndIsActiveTrue(String category, String subCategory);

    @Query("SELECT p FROM Package p WHERE p.category = :category AND p.subCategory = :subCategory AND p.packageName = :packageName AND p.isActive = true")
    Package findByCategoryAndSubCategoryAndPackageName(@Param("category") String category,
                                                      @Param("subCategory") String subCategory,
                                                      @Param("packageName") String packageName);

    List<Package> findByIsActiveTrueOrderByCategory();

    @Query("SELECT DISTINCT p.category FROM Package p WHERE p.isActive = true")
    List<String> findDistinctCategories();

    @Query("SELECT DISTINCT p.subCategory FROM Package p WHERE p.category = :category AND p.isActive = true")
    List<String> findDistinctSubCategoriesByCategory(@Param("category") String category);
}
