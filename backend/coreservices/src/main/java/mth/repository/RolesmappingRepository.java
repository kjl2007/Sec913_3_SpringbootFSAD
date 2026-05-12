package mth.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import mth.models.Rolesmapping;
import mth.models.RolesmappingId;

@Repository
public interface RolesmappingRepository extends JpaRepository<Rolesmapping, RolesmappingId> {
	public List<Rolesmapping> findByRole(Long role);
	
	@Transactional
	public void deleteByRole(Long role);
}
