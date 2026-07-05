package farid.aghazada.service2.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import farid.aghazada.service2.Entity.WorkloadEntity;

@Repository
public interface WorkloadRepository extends JpaRepository<WorkloadEntity, String> {

}
