package app.task.infrastructure;import org.springframework.data.domain.*;import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;
/** Requêtes de persistance du module tâches. */
public interface TaskRepository extends JpaRepository<TaskEntity,Long>{Page<TaskEntity> findByProjectId(Long projectId,Pageable pageable);@Query("select t from TaskEntity t where lower(t.name) like lower(concat('%',:q,'%')) or lower(coalesce(t.description,'')) like lower(concat('%',:q,'%'))")Page<TaskEntity> search(@Param("q")String q,Pageable pageable);}
