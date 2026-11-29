package br.com.bkd.apiprinterapp.repository;

import br.com.bkd.apiprinterapp.model.ServicesPrinter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ServicesPrinterRepository extends JpaRepository<ServicesPrinter, UUID> {

    @Query("""
            select s from ServicesPrinter s
            where lower(s.name) like lower(concat('%', :name, '%'))
              and (:active is null or s.active = :active)
            """)
    Page<ServicesPrinter> search(@Param("name") String name,
                                 @Param("active") Boolean active,
                                 Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
}
