package com.deskflow.it;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssetRepository extends JpaRepository<Asset,Long> {
 List<Asset> findAllByOrderByAssetTagAsc();
 List<Asset> findByAssignedUser_EmailOrderByAssetTagAsc(String email);
 long countByStatus(AssetStatus status);
}
